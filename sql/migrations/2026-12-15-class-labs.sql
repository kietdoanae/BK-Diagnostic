-- Labs assigned to a class (web: Class → Labs → Add lab).
-- Running a lab still happens on the test bench (class_sessions); this table only says
-- which labs the class is meant to do, in which order.
CREATE TABLE IF NOT EXISTS public.class_labs (
    class_id   uuid        NOT NULL REFERENCES public.classes(id) ON DELETE CASCADE,
    lab_id     uuid        NOT NULL REFERENCES public.labs(id) ON DELETE CASCADE,
    added_by   uuid        DEFAULT auth.uid() REFERENCES auth.users(id),
    added_at   timestamptz NOT NULL DEFAULT now(),
    PRIMARY KEY (class_id, lab_id)
);
ALTER TABLE public.class_labs ENABLE ROW LEVEL SECURITY;
DROP POLICY IF EXISTS class_labs_teacher ON public.class_labs;
CREATE POLICY class_labs_teacher ON public.class_labs FOR ALL TO authenticated
    USING (public.can_manage_class(class_id)) WITH CHECK (public.can_manage_class(class_id));
GRANT SELECT, INSERT, UPDATE, DELETE ON public.class_labs TO authenticated;

-- Backfill: every lab a class already ran counts as assigned.
INSERT INTO public.class_labs (class_id, lab_id, added_by, added_at)
SELECT class_id, lab_id, min(opened_by::text)::uuid, min(opened_at)
FROM public.class_sessions GROUP BY class_id, lab_id
ON CONFLICT DO NOTHING;
