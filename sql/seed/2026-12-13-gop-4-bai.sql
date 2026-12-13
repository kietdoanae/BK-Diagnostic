-- Gộp 6 bài TR4021 thành 4 bài 3–4 giờ (2026-12-13). Chạy SAU lab-content-v3-tr4021.sql.
-- LAB-04 cũ (tín hiệu thân xe) đã gộp vào LAB-02; LAB-05 + LAB-06 gộp thành LAB-04 mới.
-- Chỉ xoá bài chưa có buổi học (class_sessions FK không cascade nên DELETE sẽ lỗi nếu đã dùng).
BEGIN;
DELETE FROM public.labs l WHERE l.code IN ('LAB-05', 'LAB-06')
   AND NOT EXISTS (SELECT 1 FROM public.class_sessions c WHERE c.lab_id = l.id);
UPDATE public.labs SET is_published = false, updated_at = now() WHERE code IN ('LAB-05', 'LAB-06');
COMMIT;
