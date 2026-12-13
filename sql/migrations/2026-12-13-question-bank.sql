-- Ngân hàng câu hỏi + bốc đề ngẫu nhiên. Spec: docs/superpowers/specs/2026-12-13-question-bank-design.md
BEGIN;

-- ── 1. lab_questions = ngân hàng ───────────────────────────────────────────
CREATE SEQUENCE IF NOT EXISTS public.lab_question_code_seq;
ALTER TABLE public.lab_questions
    ADD COLUMN IF NOT EXISTS code       text,
    ADD COLUMN IF NOT EXISTS lo         text,
    ADD COLUMN IF NOT EXISTS status     text NOT NULL DEFAULT 'active',
    ADD COLUMN IF NOT EXISTS updated_at timestamptz NOT NULL DEFAULT now();

DO $$ BEGIN
    ALTER TABLE public.lab_questions ADD CONSTRAINT lab_questions_status_check CHECK (status IN ('active','archived'));
EXCEPTION WHEN duplicate_object THEN NULL; END $$;

-- Mã cho câu cũ: theo lab, phase, thứ tự
DO $$ DECLARE r record; BEGIN
    FOR r IN SELECT q.id FROM public.lab_questions q JOIN public.labs l ON l.id = q.lab_id
              WHERE q.code IS NULL
              ORDER BY l.order_index, l.code,
                       CASE q.phase WHEN 'pre_lab' THEN 1 WHEN 'post_lab' THEN 2 ELSE 3 END, q.question_order
    LOOP
        UPDATE public.lab_questions SET code = 'Q-' || lpad(nextval('public.lab_question_code_seq')::text, 4, '0')
         WHERE id = r.id;
    END LOOP;
END $$;

ALTER TABLE public.lab_questions
    ALTER COLUMN code SET DEFAULT 'Q-' || lpad(nextval('public.lab_question_code_seq')::text, 4, '0');
CREATE UNIQUE INDEX IF NOT EXISTS lab_questions_code_key ON public.lab_questions(code);

CREATE OR REPLACE FUNCTION public.lab_questions_touch() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN NEW.updated_at := now(); RETURN NEW; END $$;
DROP TRIGGER IF EXISTS trg_lab_questions_touch ON public.lab_questions;
CREATE TRIGGER trg_lab_questions_touch BEFORE UPDATE ON public.lab_questions
    FOR EACH ROW EXECUTE FUNCTION public.lab_questions_touch();

-- ── 2. Số câu bốc mỗi lượt ────────────────────────────────────────────────
ALTER TABLE public.labs
    ADD COLUMN IF NOT EXISTS quiz_pre_count  int NOT NULL DEFAULT 10 CHECK (quiz_pre_count  BETWEEN 1 AND 50),
    ADD COLUMN IF NOT EXISTS quiz_post_count int NOT NULL DEFAULT 10 CHECK (quiz_post_count BETWEEN 1 AND 50);

-- ── 3. Đề đã phát ─────────────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS public.quiz_draws (
    id           uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    session_id   uuid NOT NULL REFERENCES public.class_sessions(id) ON DELETE CASCADE,
    student_id   uuid NOT NULL REFERENCES public.class_students(id) ON DELETE CASCADE,
    phase        text NOT NULL CHECK (phase IN ('pre','post')),
    question_ids uuid[] NOT NULL,
    attempt_id   uuid REFERENCES public.quiz_attempts(id) ON DELETE SET NULL,
    created_at   timestamptz NOT NULL DEFAULT now()
);
CREATE INDEX IF NOT EXISTS quiz_draws_sess_student ON public.quiz_draws(session_id, student_id, phase);
ALTER TABLE public.quiz_draws ENABLE ROW LEVEL SECURITY;
DROP POLICY IF EXISTS quiz_draws_teacher ON public.quiz_draws;
CREATE POLICY quiz_draws_teacher ON public.quiz_draws FOR SELECT TO authenticated
    USING (EXISTS (SELECT 1 FROM public.class_sessions s WHERE s.id = session_id AND public.can_manage_class(s.class_id)));

ALTER TABLE public.quiz_attempts ADD COLUMN IF NOT EXISTS draw_id uuid REFERENCES public.quiz_draws(id) ON DELETE SET NULL;

-- ── 4. Kiểm tra chung trước khi làm quiz ──────────────────────────────────
CREATE OR REPLACE FUNCTION public._quiz_guard(p_session_id uuid, p_student_id uuid, p_phase text)
RETURNS public.class_sessions LANGUAGE plpgsql SECURITY DEFINER SET search_path = public AS $$
DECLARE v_sess public.class_sessions; v_lab public.labs; v_no int;
BEGIN
    SELECT * INTO v_sess FROM public.class_sessions WHERE id = p_session_id;
    IF v_sess.id IS NULL THEN RAISE EXCEPTION 'Session not found'; END IF;
    IF NOT public.can_manage_class(v_sess.class_id) THEN RAISE EXCEPTION 'Not allowed'; END IF;
    IF v_sess.status <> 'OPEN' THEN RAISE EXCEPTION 'Session is closed'; END IF;
    IF p_phase NOT IN ('pre','post') THEN RAISE EXCEPTION 'Invalid phase'; END IF;
    IF p_phase = 'pre'  AND NOT v_sess.pre_quiz_open  THEN RAISE EXCEPTION 'Pre-quiz is not open'; END IF;
    IF p_phase = 'post' AND NOT v_sess.post_quiz_open THEN RAISE EXCEPTION 'Post-quiz is not open'; END IF;
    IF NOT EXISTS (SELECT 1 FROM public.class_students WHERE id = p_student_id AND class_id = v_sess.class_id) THEN
        RAISE EXCEPTION 'Student not in class';
    END IF;
    SELECT * INTO v_lab FROM public.labs WHERE id = v_sess.lab_id;
    SELECT count(*) INTO v_no FROM public.quiz_attempts
     WHERE session_id = p_session_id AND student_id = p_student_id AND phase = p_phase;
    IF v_no >= v_lab.max_quiz_attempts THEN RAISE EXCEPTION 'No attempts left'; END IF;
    RETURN v_sess;
END $$;
REVOKE ALL ON FUNCTION public._quiz_guard(uuid, uuid, text) FROM PUBLIC;

-- ── 5. Bốc đề ─────────────────────────────────────────────────────────────
CREATE OR REPLACE FUNCTION public.start_quiz_attempt(p_session_id uuid, p_student_id uuid, p_phase text)
RETURNS jsonb LANGUAGE plpgsql SECURITY DEFINER SET search_path = public AS $$
DECLARE
    v_sess  public.class_sessions;
    v_n     int;
    v_seen  uuid[];
    v_ids   uuid[];
    v_draw  uuid;
BEGIN
    v_sess := public._quiz_guard(p_session_id, p_student_id, p_phase);
    SELECT CASE p_phase WHEN 'pre' THEN quiz_pre_count ELSE quiz_post_count END INTO v_n
      FROM public.labs WHERE id = v_sess.lab_id;

    SELECT coalesce(array_agg(DISTINCT x), '{}') INTO v_seen
      FROM public.quiz_draws d, unnest(d.question_ids) x
     WHERE d.session_id = p_session_id AND d.student_id = p_student_id AND d.phase = p_phase;

    -- câu chưa gặp được ưu tiên, sau đó ngẫu nhiên
    SELECT array_agg(id) INTO v_ids FROM (
        SELECT q.id FROM public.lab_questions q
         WHERE q.lab_id = v_sess.lab_id
           AND q.phase = CASE p_phase WHEN 'pre' THEN 'pre_lab' ELSE 'post_lab' END
           AND q.question_type = 'multiple_choice' AND q.correct_answer IS NOT NULL
           AND q.status = 'active'
         ORDER BY (q.id = ANY (v_seen)), random()
         LIMIT v_n
    ) t;
    IF v_ids IS NULL THEN RAISE EXCEPTION 'Lab has no % quiz questions', p_phase; END IF;

    INSERT INTO public.quiz_draws (session_id, student_id, phase, question_ids)
    VALUES (p_session_id, p_student_id, p_phase, v_ids) RETURNING id INTO v_draw;

    RETURN jsonb_build_object(
        'draw_id', v_draw,
        'questions', (SELECT jsonb_agg(jsonb_build_object(
                          'id', q.id, 'question_order', o.ord, 'question_type', q.question_type,
                          'question_text', q.question_text, 'options', q.options, 'points', q.points)
                        ORDER BY o.ord)
                      FROM unnest(v_ids) WITH ORDINALITY o(qid, ord)
                      JOIN public.lab_questions q ON q.id = o.qid));
END $$;
GRANT EXECUTE ON FUNCTION public.start_quiz_attempt(uuid, uuid, text) TO authenticated;

-- ── 6. Chấm (bản mới, theo đề đã phát) ────────────────────────────────────
CREATE OR REPLACE FUNCTION public.submit_quiz_attempt(
    p_session_id uuid, p_student_id uuid, p_phase text, p_answers jsonb, p_draw_id uuid)
RETURNS public.quiz_attempts LANGUAGE plpgsql SECURITY DEFINER SET search_path = public AS $$
DECLARE
    v_sess    public.class_sessions;
    v_draw    public.quiz_draws;
    v_total   int := 0;
    v_correct int := 0;
    v_q       record;
    v_score   numeric(5,2);
    v_no      int;
    v_row     public.quiz_attempts;
BEGIN
    v_sess := public._quiz_guard(p_session_id, p_student_id, p_phase);
    SELECT * INTO v_draw FROM public.quiz_draws WHERE id = p_draw_id FOR UPDATE;
    IF v_draw.id IS NULL OR v_draw.session_id <> p_session_id OR v_draw.student_id <> p_student_id
       OR v_draw.phase <> p_phase THEN RAISE EXCEPTION 'Invalid draw'; END IF;
    IF v_draw.attempt_id IS NOT NULL THEN RAISE EXCEPTION 'Draw already submitted'; END IF;

    FOR v_q IN SELECT id, correct_answer, points FROM public.lab_questions WHERE id = ANY (v_draw.question_ids) LOOP
        v_total := v_total + v_q.points;
        IF upper(trim(p_answers ->> v_q.id::text)) = upper(trim(v_q.correct_answer)) THEN
            v_correct := v_correct + v_q.points;
        END IF;
    END LOOP;
    IF v_total = 0 THEN RAISE EXCEPTION 'Draw has no questions'; END IF;
    v_score := round(v_correct * 100.0 / v_total, 2);

    SELECT count(*) + 1 INTO v_no FROM public.quiz_attempts
     WHERE session_id = p_session_id AND student_id = p_student_id AND phase = p_phase;
    INSERT INTO public.quiz_attempts (session_id, student_id, phase, answers, score_percent, passed, attempt_no, draw_id)
    VALUES (p_session_id, p_student_id, p_phase, p_answers, v_score,
            CASE WHEN p_phase = 'pre' THEN v_score >= v_sess.pre_quiz_threshold ELSE true END, v_no, p_draw_id)
    RETURNING * INTO v_row;
    UPDATE public.quiz_draws SET attempt_id = v_row.id WHERE id = p_draw_id;
    RETURN v_row;
END $$;
GRANT EXECUTE ON FUNCTION public.submit_quiz_attempt(uuid, uuid, text, jsonb, uuid) TO authenticated;

-- Bản 4 tham số cũ (app chưa cập nhật): chấm trên toàn bộ câu active
CREATE OR REPLACE FUNCTION public.submit_quiz_attempt(
    p_session_id uuid, p_student_id uuid, p_phase text, p_answers jsonb)
RETURNS public.quiz_attempts LANGUAGE plpgsql SECURITY DEFINER SET search_path = public AS $$
DECLARE
    v_sess public.class_sessions; v_total int := 0; v_correct int := 0; v_q record;
    v_score numeric(5,2); v_no int; v_row public.quiz_attempts;
BEGIN
    v_sess := public._quiz_guard(p_session_id, p_student_id, p_phase);
    FOR v_q IN SELECT id, correct_answer, points FROM public.lab_questions
               WHERE lab_id = v_sess.lab_id
                 AND phase = CASE p_phase WHEN 'pre' THEN 'pre_lab' ELSE 'post_lab' END
                 AND question_type = 'multiple_choice' AND correct_answer IS NOT NULL AND status = 'active'
    LOOP
        v_total := v_total + v_q.points;
        IF upper(trim(p_answers ->> v_q.id::text)) = upper(trim(v_q.correct_answer)) THEN
            v_correct := v_correct + v_q.points;
        END IF;
    END LOOP;
    IF v_total = 0 THEN RAISE EXCEPTION 'Lab has no % quiz questions', p_phase; END IF;
    v_score := round(v_correct * 100.0 / v_total, 2);
    SELECT count(*) + 1 INTO v_no FROM public.quiz_attempts
     WHERE session_id = p_session_id AND student_id = p_student_id AND phase = p_phase;
    INSERT INTO public.quiz_attempts (session_id, student_id, phase, answers, score_percent, passed, attempt_no)
    VALUES (p_session_id, p_student_id, p_phase, p_answers, v_score,
            CASE WHEN p_phase = 'pre' THEN v_score >= v_sess.pre_quiz_threshold ELSE true END, v_no)
    RETURNING * INTO v_row;
    RETURN v_row;
END $$;
GRANT EXECUTE ON FUNCTION public.submit_quiz_attempt(uuid, uuid, text, jsonb) TO authenticated;

-- ── 7. Xoá an toàn ────────────────────────────────────────────────────────
CREATE OR REPLACE FUNCTION public.delete_lab_questions(p_ids uuid[])
RETURNS jsonb LANGUAGE plpgsql SECURITY DEFINER SET search_path = public AS $$
DECLARE v_used uuid[]; v_del int; v_arc int;
BEGIN
    IF NOT public.is_teacher() THEN RAISE EXCEPTION 'Not allowed'; END IF;
    SELECT coalesce(array_agg(q.id), '{}') INTO v_used FROM public.lab_questions q
     WHERE q.id = ANY (p_ids)
       AND (EXISTS (SELECT 1 FROM public.quiz_attempts a WHERE a.answers ? q.id::text)
            OR EXISTS (SELECT 1 FROM public.quiz_draws d WHERE q.id = ANY (d.question_ids)));
    UPDATE public.lab_questions SET status = 'archived' WHERE id = ANY (v_used) AND status <> 'archived';
    GET DIAGNOSTICS v_arc = ROW_COUNT;
    DELETE FROM public.lab_questions WHERE id = ANY (p_ids) AND NOT (id = ANY (v_used));
    GET DIAGNOSTICS v_del = ROW_COUNT;
    RETURN jsonb_build_object('deleted', v_del, 'archived', v_arc, 'kept', cardinality(v_used));
END $$;
GRANT EXECUTE ON FUNCTION public.delete_lab_questions(uuid[]) TO authenticated;

COMMIT;
