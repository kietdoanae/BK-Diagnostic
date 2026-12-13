# Ngân hàng câu hỏi (Question Bank) — TR4021

> Ngày: 2026-12-13 · Bản đơn giản (người dùng chốt 2026-12-13): **không** thống kê % đúng, **không** pool chọn tay / tỷ lệ độ khó.
> Web có một nơi chứa toàn bộ câu hỏi để giảng viên xem, sửa, thêm, import/export, xoá. Mỗi lượt quiz tablet **bốc ngẫu nhiên** N câu của lab.

## 1. Hiện trạng

- Câu hỏi nằm trong `lab_questions` (gắn với 1 lab, phase `pre_lab` / `post_lab` / `report`).
- Tablet hiện toàn bộ câu theo thứ tự cố định; `submit_quiz_attempt` chấm trên toàn bộ câu.
- Web chỉ sửa được từng câu trong "Quản lý nội dung" của từng lab; không có chỗ xem tổng, không import hàng loạt.

## 2. Thiết kế

### 2.1 Dữ liệu — giữ `lab_questions` làm ngân hàng
Thêm cột:
| cột | ghi chú |
|---|---|
| code | `Q-0001`… tự sinh, unique; khoá khi import cập nhật |
| lo | text, tuỳ chọn (vd `L.O.2, L.O.6`) |
| status | `active` / `archived` (mặc định active). Câu archived không bị bốc |
| updated_at | |

`labs` thêm `quiz_pre_count`, `quiz_post_count` (số câu bốc mỗi lượt, mặc định 10).
Bảng mới `quiz_draws` (đề đã phát): `id, session_id, student_id, phase, question_ids uuid[], attempt_id, created_at`. `quiz_attempts` thêm `draw_id`.

Câu báo cáo nhóm (`report`) không đổi, không hiện trong ngân hàng.

### 2.2 Bốc đề và chấm
- `start_quiz_attempt(session, student, phase)`: kiểm tra như cũ (buổi mở, quiz mở, SV thuộc lớp, còn lượt) → bốc ngẫu nhiên `quiz_*_count` câu `active` của lab/phase (ưu tiên câu SV chưa gặp ở lượt trước trong buổi) → ghi `quiz_draws` → trả câu **không kèm đáp án**.
- `submit_quiz_attempt(..., draw_id)`: chỉ chấm câu trong draw; draw phải đúng SV/buổi/phase, chưa nộp. Tablet trộn thứ tự đáp án khi hiển thị nhưng gửi chữ cái gốc.
- Bản 4 tham số cũ vẫn giữ (app cũ dùng được, chấm trên toàn bộ câu active) cho tới khi mọi tablet đã cập nhật.

### 2.3 Xoá
RPC `delete_lab_questions(ids)`: câu chưa từng xuất hiện trong bài làm → xoá hẳn; câu đã có SV làm → chuyển `archived` (giữ lịch sử điểm). Trả về số câu đã xoá / đã lưu trữ.

### 2.4 Web — thẻ "Ngân hàng câu hỏi" (/teach, /admin)
- Lọc: tìm theo mã/nội dung · Lab · Đầu buổi/Cuối buổi · Trạng thái. Đầu trang: số câu theo lab × đầu/cuối, cảnh báo lab có ít câu hơn số câu cần bốc.
- Bảng: Mã · Lab · Loại · Câu hỏi · Đáp án đúng · L.O · Trạng thái · Sửa.
- Thêm / Sửa (modal): lab, loại, câu hỏi, A–D, đáp án, giải thích, L.O, trạng thái.
- Chọn nhiều → Lưu trữ · Khôi phục · Xoá · Chuyển lab/loại · Xuất Excel.
- **Import Excel**: tải template; cột `Mã` (trống = câu mới) · `Lab` (LAB-01…) · `Loại` (Đầu buổi/Cuối buổi) · `Câu hỏi` · `A` · `B` · `C` · `D` · `Đáp án` · `Giải thích` · `L.O`. Xem trước từng dòng (Mới / Cập nhật / Lỗi / Trùng nội dung) rồi mới import. **Xuất Excel** cùng định dạng.
- Form sửa lab: thêm "Số câu quiz đầu buổi / cuối buổi mỗi lượt".

### 2.5 Tablet
Bấm "Bắt đầu làm bài" → gọi `start_quiz_attempt` → hiện câu đã bốc, đáp án trộn thứ tự → nộp kèm `draw_id`. Thoát giữa chừng không tính lượt.

## 3. Dữ liệu ban đầu
60 câu hiện có + 180 câu mới (`sql/seed/lab_v3/bank/lab0N_bank.py`) → mỗi lab 20 đầu + 20 cuối. Sau khi nạp, **web là nguồn chính**.

## 4. Kiểm thử
Bốc đúng N câu, không lấy câu archived, pool < N thì phát hết; 2 SV nhận đề khác nhau; trộn đáp án vẫn chấm đúng; draw sai SV/đã nộp bị từ chối; xoá câu đã dùng → lưu trữ; import mới/cập nhật/lỗi; export → import lại không đổi; bảng điểm cũ không đổi.
