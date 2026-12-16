-- 2026-12-16
-- 1) LAB-01, bước "Lý thuyết nền": định nghĩa cột DELAY cho đúng với Raw Monitor
--    (DELAY tính theo cùng CAN ID và cùng chiều, không phải giữa 2 frame liên tiếp bất kỳ).
UPDATE public.lab_steps
SET instruction = replace(instruction,
    'Cột **DELAY** trong Raw Monitor là thời gian giữa 2 frame liên tiếp;',
    'Cột **DELAY** trong Raw Monitor là thời gian tính từ frame trước có cùng CAN ID và cùng chiều;')
WHERE instruction LIKE '%Cột **DELAY** trong Raw Monitor là thời gian giữa 2 frame liên tiếp;%';

-- 2) Khoá search_path cho 5 hàm SECURITY DEFINER còn thiếu (tránh chiếm quyền qua schema giả).
ALTER FUNCTION public.get_activity_logs(integer, integer, text, text) SET search_path = public, pg_temp;
ALTER FUNCTION public.get_export_records(integer, integer, text, text) SET search_path = public, pg_temp;
ALTER FUNCTION public.get_log_stats() SET search_path = public, pg_temp;
ALTER FUNCTION public.prevent_mssv_change() SET search_path = public, pg_temp;
ALTER FUNCTION public.update_profile_fields(text, text) SET search_path = public, pg_temp;
