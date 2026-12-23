-- Ngưỡng đạt quiz đầu buổi mặc định 60 %, khớp với 4 bài thí nghiệm và tài liệu.
-- Chỉ đổi giá trị mặc định cho bản ghi mới; dữ liệu hiện có giữ nguyên.
ALTER TABLE public.labs           ALTER COLUMN pre_quiz_pass_threshold SET DEFAULT 60;
ALTER TABLE public.class_sessions ALTER COLUMN pre_quiz_threshold      SET DEFAULT 60;
