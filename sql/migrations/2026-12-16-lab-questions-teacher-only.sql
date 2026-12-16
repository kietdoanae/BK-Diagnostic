-- 2026-12-16 — Chỉ GV/admin được đọc bảng lab_questions (có cột correct_answer).
--
-- Lỗi tìm thấy khi chạy thử 4 bài (16/12/2026): policy lab_questions_select cho MỌI tài khoản
-- đã đăng nhập đọc câu hỏi của lab đã publish, kể cả cột correct_answer. Một tài khoản role
-- 'student' hoặc 'user' (ai cũng tự đăng ký được ở trang /register) gọi REST
--   GET /rest/v1/lab_questions?select=id,correct_answer
-- là lấy được đáp án của cả 240 câu trắc nghiệm.
--
-- Lab v3 không cần SV đọc bảng này: SV làm quiz trên tablet đăng nhập tài khoản GV, đề bốc qua
-- RPC start_quiz_attempt (SECURITY DEFINER, không trả đáp án). Web chỉ đọc bảng này ở trang GV
-- (Question Bank, Lab Library, Live view, chấm nhóm).
--
-- Giữ nguyên tên policy (số policy vẫn là 26), chỉ đổi điều kiện.

ALTER POLICY lab_questions_select ON public.lab_questions
    USING (public.is_teacher());

-- Kiểm tra:
--   select policyname, qual from pg_policies where tablename = 'lab_questions';
--   → lab_questions_select | is_teacher()
