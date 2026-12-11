-- ════════════════════════════════════════════════════════════════════════════
--  Lab v3 — trạm thực hành dùng chung (1 tablet / lớp), SV không cần tài khoản.
--  Thiết kế: docs/lab-v3-design.md
--  Backup trước khi chạy: _backup/2026-12-11_truoc-LabV3-DB/
--  Giữ nguyên: labs, lab_steps, lab_questions (nội dung bài lab).
--  Bỏ: hệ thống nhóm/buổi/bằng chứng v2 (chưa từng có dữ liệu thật).
-- ════════════════════════════════════════════════════════════════════════════

BEGIN;

-- ── 0. Gỡ v2 ────────────────────────────────────────────────────────────────
DO $$
DECLARE v_jobid bigint;
BEGIN
    SELECT jobid INTO v_jobid FROM cron.job WHERE jobname = 'lab_expire_old_sessions';
    IF v_jobid IS NOT NULL THEN PERFORM cron.unschedule(v_jobid); END IF;
EXCEPTION WHEN undefined_table THEN NULL;
END $$;

DROP TABLE IF EXISTS public.lab_reports              CASCADE;
DROP TABLE IF EXISTS public.lab_post_submissions     CASCADE;
DROP TABLE IF EXISTS public.lab_pre_quiz_submissions CASCADE;
DROP TABLE IF EXISTS public.lab_evidence             CASCADE;
DROP TABLE IF EXISTS public.lab_sessions             CASCADE;
DROP TABLE IF EXISTS public.lab_group_members        CASCADE;
DROP TABLE IF EXISTS public.lab_groups               CASCADE;

DROP FUNCTION IF EXISTS public.start_lab_session(uuid);
DROP FUNCTION IF EXISTS public.validate_lab_code(text);
DROP FUNCTION IF EXISTS public.submit_pre_quiz(uuid, jsonb);
DROP FUNCTION IF EXISTS public.set_current_step(uuid, uuid);
DROP FUNCTION IF EXISTS public.end_current_step(uuid);
DROP FUNCTION IF EXISTS public.expire_old_sessions();
DROP FUNCTION IF EXISTS public.lab_evidence_assign_step();
DROP FUNCTION IF EXISTS public.complete_lab_session(uuid);
DROP FUNCTION IF EXISTS public.user_is_in_group(uuid);
DROP FUNCTION IF EXISTS public.generate_lab_session_code();
DROP FUNCTION IF EXISTS public.lab_group_members_check_unique_lab();

-- ── 1. Helpers ──────────────────────────────────────────────────────────────
-- GV = instructor / admin / moderator (is_staff() chỉ gồm admin+moderator)
CREATE OR REPLACE FUNCTION public.is_teacher()
RETURNS boolean LANGUAGE sql STABLE SECURITY DEFINER SET search_path = public AS $$
    SELECT EXISTS (SELECT 1 FROM public.profiles
                   WHERE id = auth.uid() AND role IN ('admin','moderator','instructor'));
$$;
GRANT EXECUTE ON FUNCTION public.is_teacher() TO authenticated;

-- ── 2. Nội dung lab: bổ sung ────────────────────────────────────────────────
ALTER TABLE public.labs
    ADD COLUMN IF NOT EXISTS rubric jsonb NOT NULL
        DEFAULT '{"pre_quiz":20,"practice":40,"post_quiz":25,"report":15}'::jsonb,
    ADD COLUMN IF NOT EXISTS max_quiz_attempts int NOT NULL DEFAULT 3;

-- phase 'report' = câu hỏi báo cáo nhóm (trả lời 1 lần / nhóm)
ALTER TABLE public.lab_questions DROP CONSTRAINT IF EXISTS lab_questions_phase_check;
ALTER TABLE public.lab_questions ADD CONSTRAINT lab_questions_phase_check
    CHECK (phase IN ('pre_lab','post_lab','report'));
-- Câu post_lab dạng tự luận/ảnh của v2 → chuyển thành câu báo cáo nhóm
UPDATE public.lab_questions SET phase = 'report'
 WHERE phase = 'post_lab' AND question_type IN ('free_text','image_upload');

-- ── 3. Lớp & sinh viên ──────────────────────────────────────────────────────
CREATE TABLE public.classes (
    id          uuid        PRIMARY KEY DEFAULT gen_random_uuid(),
    code        text        NOT NULL,
    name        text        NOT NULL,
    semester    text,
    group_count int         NOT NULL DEFAULT 4 CHECK (group_count BETWEEN 1 AND 20),
    teacher_id  uuid        NOT NULL DEFAULT auth.uid() REFERENCES auth.users(id),
    created_at  timestamptz NOT NULL DEFAULT now(),
    UNIQUE (teacher_id, code)
);

CREATE TABLE public.class_students (
    id         uuid        PRIMARY KEY DEFAULT gen_random_uuid(),
    class_id   uuid        NOT NULL REFERENCES public.classes(id) ON DELETE CASCADE,
    mssv       text        NOT NULL,
    full_name  text        NOT NULL,
    group_no   int         CHECK (group_no IS NULL OR group_no >= 1),
    created_at timestamptz NOT NULL DEFAULT now(),
    UNIQUE (class_id, mssv)
);
CREATE INDEX idx_class_students_class ON public.class_students(class_id, group_no);

CREATE OR REPLACE FUNCTION public.can_manage_class(p_class uuid)
RETURNS boolean LANGUAGE sql STABLE SECURITY DEFINER SET search_path = public AS $$
    SELECT public.is_staff() OR EXISTS (
        SELECT 1 FROM public.classes c WHERE c.id = p_class AND c.teacher_id = auth.uid());
$$;
GRANT EXECUTE ON FUNCTION public.can_manage_class(uuid) TO authenticated;

-- ── 4. Buổi học ─────────────────────────────────────────────────────────────
CREATE TABLE public.class_sessions (
    id                 uuid        PRIMARY KEY DEFAULT gen_random_uuid(),
    class_id           uuid        NOT NULL REFERENCES public.classes(id) ON DELETE CASCADE,
    lab_id             uuid        NOT NULL REFERENCES public.labs(id),
    status             text        NOT NULL DEFAULT 'OPEN' CHECK (status IN ('OPEN','CLOSED')),
    pre_quiz_open      boolean     NOT NULL DEFAULT false,
    post_quiz_open     boolean     NOT NULL DEFAULT false,
    pre_quiz_threshold int         NOT NULL DEFAULT 70,
    opened_by          uuid        DEFAULT auth.uid() REFERENCES auth.users(id),
    opened_at          timestamptz NOT NULL DEFAULT now(),
    closed_at          timestamptz
);
-- Mỗi lớp chỉ 1 buổi đang mở
CREATE UNIQUE INDEX idx_class_sessions_one_open ON public.class_sessions(class_id) WHERE status = 'OPEN';
CREATE INDEX idx_class_sessions_class ON public.class_sessions(class_id, opened_at DESC);

CREATE OR REPLACE FUNCTION public.session_class(p_session uuid)
RETURNS uuid LANGUAGE sql STABLE SECURITY DEFINER SET search_path = public AS $$
    SELECT class_id FROM public.class_sessions WHERE id = p_session;
$$;

-- ── 5. Quiz (cá nhân, làm lần lượt trên tablet) ─────────────────────────────
CREATE TABLE public.quiz_attempts (
    id            uuid         PRIMARY KEY DEFAULT gen_random_uuid(),
    session_id    uuid         NOT NULL REFERENCES public.class_sessions(id) ON DELETE CASCADE,
    student_id    uuid         NOT NULL REFERENCES public.class_students(id) ON DELETE CASCADE,
    phase         text         NOT NULL CHECK (phase IN ('pre','post')),
    answers       jsonb        NOT NULL DEFAULT '{}',   -- { question_id: "A" }
    score_percent numeric(5,2) NOT NULL,
    passed        boolean      NOT NULL,
    attempt_no    int          NOT NULL,
    created_at    timestamptz  NOT NULL DEFAULT now(),
    UNIQUE (session_id, student_id, phase, attempt_no)
);
CREATE INDEX idx_quiz_attempts_session ON public.quiz_attempts(session_id, student_id, phase);

-- ── 6. Lượt thực hành của nhóm ──────────────────────────────────────────────
CREATE TABLE public.group_runs (
    id                  uuid        PRIMARY KEY DEFAULT gen_random_uuid(),
    session_id          uuid        NOT NULL REFERENCES public.class_sessions(id) ON DELETE CASCADE,
    group_no            int         NOT NULL,
    present_student_ids uuid[]      NOT NULL DEFAULT '{}',
    status              text        NOT NULL DEFAULT 'NOT_STARTED'
                        CHECK (status IN ('NOT_STARTED','RUNNING','PAUSED','DONE')),
    current_step_id     uuid        REFERENCES public.lab_steps(id),
    completed_step_ids  uuid[]      NOT NULL DEFAULT '{}',
    report_answers      jsonb       NOT NULL DEFAULT '{}',  -- { question_id: text | storage_path }
    started_at          timestamptz,
    finished_at         timestamptz,
    updated_at          timestamptz NOT NULL DEFAULT now(),
    UNIQUE (session_id, group_no)
);

-- ── 7. Bằng chứng (dữ liệu thô ở Storage bucket 'lab-evidence') ─────────────
CREATE TABLE public.run_evidence (
    id            uuid        PRIMARY KEY DEFAULT gen_random_uuid(),
    run_id        uuid        NOT NULL REFERENCES public.group_runs(id) ON DELETE CASCADE,
    step_id       uuid        REFERENCES public.lab_steps(id),
    evidence_type text        NOT NULL CHECK (evidence_type IN ('raw_frames','active_test','screenshot','note')),
    summary       jsonb       NOT NULL DEFAULT '{}',  -- {frames, unique_ids, duration_ms, can_id, data, text…}
    storage_path  text,                               -- lab-evidence/<session>/<run>/<file>
    client_id     text        UNIQUE,                 -- idempotency cho hàng đợi offline của app
    created_by    uuid        DEFAULT auth.uid() REFERENCES auth.users(id),
    created_at    timestamptz NOT NULL DEFAULT now()
);
CREATE INDEX idx_run_evidence_run ON public.run_evidence(run_id, step_id);

-- ── 8. Điểm GV chấm tay ─────────────────────────────────────────────────────
CREATE TABLE public.grades (
    session_id   uuid         NOT NULL REFERENCES public.class_sessions(id) ON DELETE CASCADE,
    student_id   uuid         NOT NULL REFERENCES public.class_students(id) ON DELETE CASCADE,
    report_score numeric(5,2) CHECK (report_score IS NULL OR report_score BETWEEN 0 AND 100),
    teacher_note text,
    updated_at   timestamptz  NOT NULL DEFAULT now(),
    PRIMARY KEY (session_id, student_id)
);

-- updated_at triggers (dùng lại lab_touch_updated_at của v2)
CREATE TRIGGER trg_group_runs_updated_at BEFORE UPDATE ON public.group_runs
    FOR EACH ROW EXECUTE FUNCTION public.lab_touch_updated_at();
CREATE TRIGGER trg_grades_updated_at BEFORE UPDATE ON public.grades
    FOR EACH ROW EXECUTE FUNCTION public.lab_touch_updated_at();

-- ── 9. RPC ──────────────────────────────────────────────────────────────────
-- Chấm quiz phía server: chỉ đếm câu multiple_choice có correct_answer.
CREATE OR REPLACE FUNCTION public.submit_quiz_attempt(
    p_session_id uuid, p_student_id uuid, p_phase text, p_answers jsonb)
RETURNS public.quiz_attempts
LANGUAGE plpgsql SECURITY DEFINER SET search_path = public AS $$
DECLARE
    v_sess    public.class_sessions;
    v_lab     public.labs;
    v_total   int := 0;
    v_correct int := 0;
    v_q       record;
    v_score   numeric(5,2);
    v_no      int;
    v_row     public.quiz_attempts;
BEGIN
    SELECT * INTO v_sess FROM public.class_sessions WHERE id = p_session_id;
    IF v_sess.id IS NULL THEN RAISE EXCEPTION 'Session not found'; END IF;
    IF NOT public.can_manage_class(v_sess.class_id) THEN RAISE EXCEPTION 'Not allowed'; END IF;
    IF v_sess.status <> 'OPEN' THEN RAISE EXCEPTION 'Session is closed'; END IF;
    IF p_phase NOT IN ('pre','post') THEN RAISE EXCEPTION 'Invalid phase'; END IF;
    IF p_phase = 'pre'  AND NOT v_sess.pre_quiz_open  THEN RAISE EXCEPTION 'Pre-quiz is not open'; END IF;
    IF p_phase = 'post' AND NOT v_sess.post_quiz_open THEN RAISE EXCEPTION 'Post-quiz is not open'; END IF;
    IF NOT EXISTS (SELECT 1 FROM public.class_students
                   WHERE id = p_student_id AND class_id = v_sess.class_id) THEN
        RAISE EXCEPTION 'Student not in class';
    END IF;

    SELECT * INTO v_lab FROM public.labs WHERE id = v_sess.lab_id;
    SELECT count(*) + 1 INTO v_no FROM public.quiz_attempts
     WHERE session_id = p_session_id AND student_id = p_student_id AND phase = p_phase;
    IF v_no > v_lab.max_quiz_attempts THEN RAISE EXCEPTION 'No attempts left'; END IF;

    FOR v_q IN SELECT id, correct_answer, points FROM public.lab_questions
               WHERE lab_id = v_sess.lab_id
                 AND phase = CASE p_phase WHEN 'pre' THEN 'pre_lab' ELSE 'post_lab' END
                 AND question_type = 'multiple_choice' AND correct_answer IS NOT NULL
    LOOP
        v_total := v_total + v_q.points;
        IF upper(trim(p_answers ->> v_q.id::text)) = upper(trim(v_q.correct_answer)) THEN
            v_correct := v_correct + v_q.points;
        END IF;
    END LOOP;

    IF v_total = 0 THEN RAISE EXCEPTION 'Lab has no % quiz questions', p_phase; END IF;
    v_score := round(v_correct * 100.0 / v_total, 2);

    INSERT INTO public.quiz_attempts (session_id, student_id, phase, answers, score_percent, passed, attempt_no)
    VALUES (p_session_id, p_student_id, p_phase, p_answers, v_score,
            CASE WHEN p_phase = 'pre' THEN v_score >= v_sess.pre_quiz_threshold ELSE true END, v_no)
    RETURNING * INTO v_row;
    RETURN v_row;
END $$;
GRANT EXECUTE ON FUNCTION public.submit_quiz_attempt(uuid, uuid, text, jsonb) TO authenticated;

-- ── 10. Bảng điểm (view) ────────────────────────────────────────────────────
-- practice_percent = % bước nhóm đã hoàn thành, chỉ tính cho SV có mặt trong lượt.
CREATE OR REPLACE VIEW public.v_grades WITH (security_invoker = true) AS
WITH steps AS (
    SELECT lab_id, count(*) AS n FROM public.lab_steps GROUP BY lab_id
), best AS (
    SELECT session_id, student_id,
           max(score_percent) FILTER (WHERE phase = 'pre')  AS pre_score,
           bool_or(passed)    FILTER (WHERE phase = 'pre')  AS pre_passed,
           max(score_percent) FILTER (WHERE phase = 'post') AS post_score
    FROM public.quiz_attempts GROUP BY session_id, student_id
)
SELECT
    s.id            AS session_id,
    s.class_id,
    s.lab_id,
    st.id           AS student_id,
    st.mssv,
    st.full_name,
    st.group_no,
    b.pre_score,
    coalesce(b.pre_passed, false) AS pre_passed,
    b.post_score,
    CASE WHEN r.id IS NULL OR NOT (st.id = ANY (r.present_student_ids)) THEN 0
         ELSE round(cardinality(r.completed_step_ids) * 100.0 / greatest(sp.n, 1), 2)
    END             AS practice_percent,
    (st.id = ANY (coalesce(r.present_student_ids, '{}'))) AS was_present,
    g.report_score,
    g.teacher_note,
    round(
        coalesce(b.pre_score, 0)  * (l.rubric->>'pre_quiz')::numeric  / 100 +
        CASE WHEN r.id IS NULL OR NOT (st.id = ANY (r.present_student_ids)) THEN 0
             ELSE cardinality(r.completed_step_ids) * 100.0 / greatest(sp.n, 1) END
                                  * (l.rubric->>'practice')::numeric  / 100 +
        coalesce(b.post_score, 0) * (l.rubric->>'post_quiz')::numeric / 100 +
        coalesce(g.report_score, 0) * (l.rubric->>'report')::numeric  / 100
    , 2)            AS total_score
FROM public.class_sessions s
JOIN public.labs l            ON l.id = s.lab_id
JOIN public.class_students st ON st.class_id = s.class_id
LEFT JOIN steps sp            ON sp.lab_id = s.lab_id
LEFT JOIN best b              ON b.session_id = s.id AND b.student_id = st.id
LEFT JOIN public.group_runs r ON r.session_id = s.id AND r.group_no = st.group_no
LEFT JOIN public.grades g     ON g.session_id = s.id AND g.student_id = st.id;

-- ── 11. RLS ─────────────────────────────────────────────────────────────────
ALTER TABLE public.classes        ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.class_students ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.class_sessions ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.quiz_attempts  ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.group_runs     ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.run_evidence   ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.grades         ENABLE ROW LEVEL SECURITY;

CREATE POLICY classes_teacher ON public.classes FOR ALL TO authenticated
    USING (teacher_id = auth.uid() OR public.is_staff())
    WITH CHECK (public.is_teacher() AND (teacher_id = auth.uid() OR public.is_staff()));

CREATE POLICY class_students_teacher ON public.class_students FOR ALL TO authenticated
    USING (public.can_manage_class(class_id)) WITH CHECK (public.can_manage_class(class_id));

CREATE POLICY class_sessions_teacher ON public.class_sessions FOR ALL TO authenticated
    USING (public.can_manage_class(class_id)) WITH CHECK (public.can_manage_class(class_id));

-- quiz_attempts: chỉ đọc trực tiếp; ghi qua RPC submit_quiz_attempt
CREATE POLICY quiz_attempts_read ON public.quiz_attempts FOR SELECT TO authenticated
    USING (public.can_manage_class(public.session_class(session_id)));

CREATE POLICY group_runs_teacher ON public.group_runs FOR ALL TO authenticated
    USING (public.can_manage_class(public.session_class(session_id)))
    WITH CHECK (public.can_manage_class(public.session_class(session_id)));

CREATE POLICY run_evidence_teacher ON public.run_evidence FOR ALL TO authenticated
    USING (EXISTS (SELECT 1 FROM public.group_runs r WHERE r.id = run_id
                   AND public.can_manage_class(public.session_class(r.session_id))))
    WITH CHECK (EXISTS (SELECT 1 FROM public.group_runs r WHERE r.id = run_id
                   AND public.can_manage_class(public.session_class(r.session_id))));

CREATE POLICY grades_teacher ON public.grades FOR ALL TO authenticated
    USING (public.can_manage_class(public.session_class(session_id)))
    WITH CHECK (public.can_manage_class(public.session_class(session_id)));

-- Nội dung lab: GV (kể cả instructor) được sửa
DROP POLICY IF EXISTS labs_teacher_write ON public.labs;
CREATE POLICY labs_teacher_write ON public.labs FOR ALL TO authenticated
    USING (public.is_teacher()) WITH CHECK (public.is_teacher());
DROP POLICY IF EXISTS lab_steps_teacher_write ON public.lab_steps;
CREATE POLICY lab_steps_teacher_write ON public.lab_steps FOR ALL TO authenticated
    USING (public.is_teacher()) WITH CHECK (public.is_teacher());
DROP POLICY IF EXISTS lab_questions_teacher_write ON public.lab_questions;
CREATE POLICY lab_questions_teacher_write ON public.lab_questions FOR ALL TO authenticated
    USING (public.is_teacher()) WITH CHECK (public.is_teacher());

-- ── 12. Realtime (bảng theo dõi trực tiếp trên web) ─────────────────────────
ALTER PUBLICATION supabase_realtime ADD TABLE public.class_sessions, public.group_runs,
    public.run_evidence, public.quiz_attempts;

-- ── 13. Storage bucket cho bằng chứng ───────────────────────────────────────
INSERT INTO storage.buckets (id, name, public) VALUES ('lab-evidence', 'lab-evidence', false)
ON CONFLICT (id) DO NOTHING;

DROP POLICY IF EXISTS lab_evidence_teacher_rw ON storage.objects;
CREATE POLICY lab_evidence_teacher_rw ON storage.objects FOR ALL TO authenticated
    USING (bucket_id = 'lab-evidence' AND public.is_teacher())
    WITH CHECK (bucket_id = 'lab-evidence' AND public.is_teacher());

COMMIT;
