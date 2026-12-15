-- 2026-12-15: sửa tên bài cũ trong ngân hàng câu hỏi sau khi gộp 6 bài thành 4 (2026-12-13).
-- LAB-02 = LAB-02 + LAB-04 cũ; LAB-04 = LAB-05 + LAB-06 cũ. Chỉ đổi question_text; giữ mã câu, đáp án, phương án, gợi ý.
-- Seed tương ứng: sql/seed/lab_v3/bank/lab02_bank.py, lab04_bank.py (đã chạy lại build_seed.py).
-- Backup: _backup/2026-12-15_sua-ten-bai-cu/. Mỗi UPDATE chỉ chạy nếu câu còn đúng nội dung cũ.
BEGIN;
-- Q-0140 (pre_lab): Các lỗi GV được phép tạo trên bench trong LAB-05 có đặc điểm chung nào?
UPDATE public.lab_questions SET question_text = $q$Các lỗi GV được phép tạo trên bench trong LAB-04 có đặc điểm chung nào?$q$
  WHERE code = 'Q-0140' AND question_text = $q$Các lỗi GV được phép tạo trên bench trong LAB-05 có đặc điểm chung nào?$q$;
-- Q-0142 (pre_lab): Quy tắc an toàn nào sau đây đúng với bench trong LAB-05?
UPDATE public.lab_questions SET question_text = $q$Quy tắc an toàn nào sau đây đúng với bench trong LAB-04?$q$
  WHERE code = 'Q-0142' AND question_text = $q$Quy tắc an toàn nào sau đây đúng với bench trong LAB-05?$q$;
-- Q-0148 (pre_lab): Vì sao LAB-05 không dùng màn hình OBD để đọc mã lỗi khi chẩn đoán?
UPDATE public.lab_questions SET question_text = $q$Vì sao LAB-04 không dùng màn hình OBD để đọc mã lỗi khi chẩn đoán?$q$
  WHERE code = 'Q-0148' AND question_text = $q$Vì sao LAB-05 không dùng màn hình OBD để đọc mã lỗi khi chẩn đoán?$q$;
-- Q-0151 (pre_lab): Chức năng "Ghi N giây" trong Raw Monitor dùng để làm gì trong LAB-05?
UPDATE public.lab_questions SET question_text = $q$Chức năng “Ghi N giây” trong Raw Monitor dùng để làm gì trong LAB-04?$q$
  WHERE code = 'Q-0151' AND question_text = $q$Chức năng "Ghi N giây" trong Raw Monitor dùng để làm gì trong LAB-05?$q$;
-- Q-0343 (pre_lab): Trong LAB-04, Frame Composer của Raw Monitor dùng để làm gì?
UPDATE public.lab_questions SET question_text = $q$Trong LAB-02, Frame Composer của Raw Monitor dùng để làm gì?$q$
  WHERE code = 'Q-0343' AND question_text = $q$Trong LAB-04, Frame Composer của Raw Monitor dùng để làm gì?$q$;
-- Q-0466 (pre_lab): Lỗi nào sau đây thuộc danh sách lỗi GV được phép tạo trên bench ở LAB-06?
UPDATE public.lab_questions SET question_text = $q$Lỗi nào sau đây thuộc danh sách lỗi GV được phép tạo trên bench ở LAB-04?$q$
  WHERE code = 'Q-0466' AND question_text = $q$Lỗi nào sau đây thuộc danh sách lỗi GV được phép tạo trên bench ở LAB-06?$q$;
-- Q-0471 (pre_lab): Thứ tự đúng của chuỗi khoanh vùng lỗi dùng trong LAB-06 là gì?
UPDATE public.lab_questions SET question_text = $q$Thứ tự đúng của chuỗi khoanh vùng lỗi dùng trong LAB-04 là gì?$q$
  WHERE code = 'Q-0471' AND question_text = $q$Thứ tự đúng của chuỗi khoanh vùng lỗi dùng trong LAB-06 là gì?$q$;
-- Q-0473 (pre_lab): Vì sao LAB-06 không dùng màn hình OBD để đọc mã lỗi trên bench?
UPDATE public.lab_questions SET question_text = $q$Vì sao LAB-04 không dùng màn hình OBD để đọc mã lỗi trên bench?$q$
  WHERE code = 'Q-0473' AND question_text = $q$Vì sao LAB-06 không dùng màn hình OBD để đọc mã lỗi trên bench?$q$;
COMMIT;
