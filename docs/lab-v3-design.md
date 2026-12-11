# Lab v3 — Thiết kế đơn giản hóa (bản đề xuất 2026-12-11)

## 1. Bối cảnh & ràng buộc (đã chốt với chủ dự án)

- Mỗi buổi học: 1 lớp (vd 20 SV) chia nhóm (vd 4 nhóm × 5).
- **Chỉ 1 bộ tablet + 1 box CAN cho cả lớp** → các nhóm thay phiên dùng chung.
- Mọi thao tác của SV (quiz, thực hành, nộp bài) làm **trên tablet**; quiz làm **lần lượt từng SV**.
- GV tạo lớp, chia nhóm trên web.
- Pre-quiz: GV bật quiz ngay trên lớp, SV làm, **đạt ngưỡng mới được tham gia thực hành**.
- Chấm điểm theo rubric, **xuất Excel**.

Hệ thống lab v2 hiện có chưa từng chạy thật (DB: 0 nhóm, 0 buổi, 0 evidence) → thay thế được, chỉ giữ nội dung lab (6 lab / 44 bước / 61 câu hỏi).

## 2. Vì sao làm lại (tóm tắt đánh giá v2)

| Vấn đề v2 | Hệ quả |
|---|---|
| 2 thiết bị, SV đăng nhập riêng, mã 6 số, chọn xe 2 lần | ~12 thao tác trước khi bắt đầu |
| Điều khiển bước ở web, thao tác ở app | Trưởng nhóm chạy qua lại 2 máy |
| App đẩy toàn bộ traffic CAN liên tục vào Postgres | Rác dữ liệu, tốn quota; lỗi upload bị bỏ qua |
| Tiến độ đếm theo số dòng (mỗi dòng ~100 frame) | Ngưỡng "≥200 frame" thực chất cần ~20.000 frame |
| 20/44 bước cần screenshot nhưng app không chụp/gửi được | Phải chuyển ảnh thủ công sang web |
| Nhóm gắn cứng 1 lab | GV tạo nhóm lại cho từng lab |
| Không có cột điểm | Rubric chỉ nằm trên giấy, không xuất được bảng điểm |
| Mỗi SV 1 PDF | 5 PDF gần giống nhau / nhóm |

## 3. Mô hình sử dụng mới

### 3.1 Vai trò thiết bị
- **Tablet = trạm thực hành (kiosk)**: đăng nhập bằng tài khoản GV (hoặc tài khoản "trạm" do GV tạo). SV **không cần tài khoản**.
- **Web = bàn làm việc của GV**: lớp, nhóm, nội dung lab, buổi học, chấm điểm, xuất Excel.

### 3.2 Một buổi học diễn ra thế nào
1. **GV mở buổi** (web hoặc ngay trên tablet): chọn Lớp + Lab → "Mở buổi".
2. **Pre-quiz (trên tablet, lần lượt)**: GV bấm "Bật quiz" → màn hình quiz hiện danh sách lớp theo nhóm → SV chạm vào tên mình → nhập 3 số cuối MSSV để xác nhận → làm quiz → thấy điểm ngay → bấm "Xong" trả máy cho bạn kế tiếp. Trượt thì được làm lại (GV đặt số lần tối đa).
3. **Thực hành theo lượt nhóm**: màn hình "Buổi học" hiện 4 thẻ nhóm với trạng thái (Quiz 4/5 đạt · Bước 0/7). Nhóm đến lượt chạm thẻ nhóm → tick thành viên có mặt (SV chưa đạt quiz bị khóa, có ⚠) → "Bắt đầu".
4. **Làm từng bước**: panel "Bước 3/7" luôn hiện ở cạnh màn hình Raw Monitor / Active Test / OBD, gồm hướng dẫn, gợi ý và nút:
   - **Ghi bằng chứng**: tùy loại bước —
     - `raw_frames`: ghi snapshot N giây từ Raw Monitor (lưu 1 file CSV, đếm đúng số frame thật);
     - `active_test`: lệnh Active Test gửi trong lúc bước đang mở tự gắn vào bước;
     - `screenshot`: chụp màn hình app ngay trong app;
     - `none`: chỉ cần bấm "Xong bước".
   - **Xong bước** → tự sang bước kế. Đủ điều kiện mới bật được nút (hoặc GV cho qua).
   - Mất mạng: lưu tạm trên máy, có mạng tự gửi lại.
5. **Tạm dừng / đổi nhóm**: nhóm hết giờ bấm "Tạm dừng" → nhóm sau vào; nhóm trước quay lại thì làm tiếp đúng bước đang dở.
6. **Kết thúc nhóm**: trả lời câu hỏi báo cáo **1 lần cho cả nhóm** (tự luận/ảnh), rồi post-quiz trắc nghiệm **từng SV lần lượt** (giống pre-quiz, ngắn).
7. **GV đóng buổi** → hệ thống tự tính điểm phần tự động; GV vào web chấm phần báo cáo → xuất Excel.

### 3.3 Màn hình web cho GV (4 mục)
1. **Lớp học**: tạo lớp, import Excel (MSSV, Họ tên), **chia nhóm tự động** (n nhóm) rồi kéo-thả chỉnh. Nhóm dùng chung cho mọi lab của lớp.
2. **Nội dung lab**: giữ editor lab/bước/câu hỏi hiện có.
3. **Buổi học**: mở/đóng buổi, bật/tắt quiz, bảng theo dõi trực tiếp từng nhóm.
4. **Chấm điểm**: mỗi nhóm 1 trang (checklist bước + bằng chứng xem/tải được + câu trả lời) → nhập điểm báo cáo → tổng theo rubric → **Xuất Excel** cả lớp; tải PDF báo cáo nhóm.

### 3.4 Rubric mặc định (GV sửa được theo lab)
| Thành phần | Trọng số | Nguồn |
|---|---|---|
| Pre-quiz | 20% | Tự động, cá nhân |
| Hoàn thành thực hành | 40% | Tự động = % bước đạt, theo nhóm (chỉ SV có mặt) |
| Post-quiz | 25% | Tự động, cá nhân |
| Báo cáo nhóm | 15% | GV chấm tay |

## 4. Dữ liệu (Supabase) — v3

Giữ: `labs`, `lab_steps`, `lab_questions` (thêm `phase = 'report'` cho câu hỏi báo cáo nhóm).

Mới:
- `classes` (id, code, name, semester, teacher_id)
- `class_students` (id, class_id, mssv, full_name, group_no) — **không cần auth user**
- `class_sessions` (id, class_id, lab_id, status OPEN/CLOSED, quiz_open, pre_quiz_threshold, opened_at, closed_at)
- `quiz_attempts` (id, session_id, student_id, phase pre/post, answers, score_percent, passed, attempt_no, created_at)
- `group_runs` (id, session_id, group_no, present_student_ids[], status NOT_STARTED/RUNNING/PAUSED/DONE, current_step_id, completed_step_ids[], report_answers, started_at, finished_at)
- `run_evidence` (id, run_id, step_id, type, summary jsonb {frames, ids, duration_ms…}, storage_path, created_at) — dữ liệu thô nằm ở Storage, không đổ từng frame vào Postgres
- `grades` (session_id, student_id, report_score, teacher_note) + view `v_grades` tính tổng theo rubric

Bỏ (sau khi backup): `lab_groups`, `lab_group_members`, `lab_sessions`, `lab_evidence`, `lab_pre_quiz_submissions`, `lab_post_submissions`, `lab_reports` và RPC liên quan.

Quyền: GV chỉ thấy lớp của mình; tablet đăng nhập tài khoản GV/trạm nên ghi được dữ liệu buổi của lớp đó.

## 5. Kế hoạch làm (đề xuất)

| Giai đoạn | Nội dung | Kiểm thử |
|---|---|---|
| P1 — DB | Backup nội dung + schema cũ; migration v3; RLS; seed lớp mẫu | Script SQL kiểm tra |
| P2 — Web GV | Lớp & nhóm (import Excel, chia tự động), Buổi học, Chấm điểm + Excel | Chạy local, tài khoản test_instructor |
| P3 — App trạm | Màn hình Buổi học, Quiz lần lượt, Chọn nhóm, Panel bước + Ghi bằng chứng, Tạm dừng/đổi nhóm, Báo cáo nhóm, hàng đợi offline | Trên tablet thật + bench |
| P4 — Hoàn thiện | PDF báo cáo nhóm, cập nhật hướng dẫn GV, chạy thử 1 buổi giả lập 4 nhóm | End-to-end |

Phần Active Test / Raw Monitor chỉ thêm "móc" ghi bằng chứng; sẽ backup trước khi sửa (quy tắc dự án).
