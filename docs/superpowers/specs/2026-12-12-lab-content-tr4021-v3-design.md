# Lab Content v3 — TR4021 (Active Test + Raw Monitor)

> Ngày: 2026-12-12 · Thay nội dung v2 (2026-05-15) của LAB-01..LAB-06, giữ nguyên mã lab.
> Học phần: TR4021 — Kỹ thuật Chẩn đoán và Bảo dưỡng Ô tô (3 TC, 30 tiết thực hành = 6 buổi × 5 tiết).

## 1. Ràng buộc của bench (lý do làm lại)

- Bench: IPC (cụm đồng hồ) + BCM + cụm chìa khóa Ford Ranger, VCI = STM32F103 + MCP2515, tablet chạy app.
- **Không có PCM / cổng OBD-II thật**: BCM không trả lời OBD (mode 01/03) → không dùng màn hình OBD.
- Chỉ dùng 2 công cụ: **Active Test** (app phát frame broadcast để điều khiển đèn báo, kim, cần số, cửa trên IPC) và **Raw Monitor** (xem, lọc, ghi, xuất CSV, Frame Composer gửi frame thủ công).
- CAN 500 kbps, ID 11-bit, DLC 8. Gauge: RPM 0x204 (B3–B4, ×0.5), Speed 0x202 (B6–B7, ×100), Coolant 0x156 (B0, bảng tra). Cần số 0x171, nút điều hướng 0x081. Đèn báo: 0x3B2, 0x3B3, 0x3B4, 0x3C3, 0x416, 0x421, 0x04C.
- Chưa có CAN (không đưa vào bài): còi, khóa/mở cửa, gạt mưa, dây an toàn, ắc quy, dầu, nhiên liệu.
- Bằng chứng tự động: `active_test` = mỗi lần bấm icon/cần số/nút điều hướng khi bước đang mở; `raw_frames` = số frame trong bản ghi "Ghi N giây"; Frame Composer và Gauge Start **không** tự thành bằng chứng → dùng `raw_frames` hoặc `screenshot`.

## 2. Mapping chuẩn đầu ra

| L.O TR4021 | Nội dung | Lab |
|---|---|---|
| L.O.1 Vẽ quy trình chẩn đoán, bảo dưỡng | Lưu đồ chẩn đoán đèn báo / kim / mạng | 03, 05, 06 |
| L.O.2 Thực hiện chẩn đoán, bảo dưỡng cơ bản | Kiểm tra chức năng IPC, đối chiếu giá trị chuẩn, cô lập lỗi | 01–06 |
| L.O.3 Hợp tác nhóm | Phân vai trong nhóm, báo cáo nhóm | Mọi lab |
| L.O.4 Thiết kế báo cáo | Câu hỏi báo cáo nhóm, bảng số liệu, trình bày | Mọi lab (06: thuyết trình) |
| L.O.5 Tuân thủ an toàn | Kiểm tra trước cấp nguồn, 5S, an toàn điện 12 V | 01, 05, 06 |
| L.O.6 Dùng thiết bị chuyên dụng đúng kỹ thuật | VCI + app, Raw Monitor, Active Test, đồng hồ VOM | Mọi lab |

| Chương TR4021 | Lab |
|---|---|
| Ch.3 Lý thuyết chẩn đoán — thông số đặc trưng, tiêu chuẩn | 01, 03 |
| Ch.4.5 Thiết bị chẩn đoán thông dụng | 01, 02, 04 |
| Ch.5 Bảo dưỡng kỹ thuật (kiểm tra định kỳ đèn báo, đồng hồ) | 02, 03 |
| Ch.6 An toàn xưởng — 3S/5S | 05, 06 |

## 3. Sáu bài

| Mã | Tên | Trọng tâm | Công cụ |
|---|---|---|---|
| LAB-01 | Thiết bị chẩn đoán & mạng CAN trên bench | An toàn trước cấp nguồn, kết nối VCI, đọc lưu lượng nền, chu kỳ, ID duy nhất, xuất CSV | Raw Monitor |
| LAB-02 | Kiểm tra đèn báo trên cụm đồng hồ bằng Active Test | Wake-up, bật/tắt từng đèn báo, đối chiếu frame ON/OFF, bit thay đổi, kiểm tra định kỳ đèn báo | Active Test + Raw Monitor |
| LAB-03 | Kiểm tra & hiệu chuẩn đồng hồ RPM / tốc độ / nhiệt độ | Hàm truyền, bảng giá trị đặt ↔ chỉ thị, sai số, lưu đồ kiểm tra đồng hồ | Active Test (Gauge) + Raw Monitor |
| LAB-04 | Giải mã tín hiệu thân xe (cửa, đèn, cần số, điều hướng) | Bit-field, frame gộp nhiều tín hiệu cùng ID, kiểm chứng bằng Frame Composer | Active Test + Raw Monitor (Composer) |
| LAB-05 | Quy trình chẩn đoán & an toàn xưởng | 5 bước chẩn đoán, cô lập lỗi theo chuỗi Tablet → VCI → bus → IPC, 5S | Raw Monitor + Active Test |
| LAB-06 | Tổng hợp — chẩn đoán lỗi do GV tạo | Case study lỗi trên bench, lưu đồ, báo cáo + thuyết trình nhóm | Cả hai |

Mỗi lab: Bước 1 = **Lý thuyết nền** (đọc trên tablet, `none`), 5–7 bước thực hành, 5 câu pre-quiz (trắc nghiệm, chấm tự động), 5 câu post-quiz (trắc nghiệm), 3–5 câu báo cáo nhóm (`report`: tự luận / ảnh).

## 4. Lỗi GV được phép tạo (LAB-05, LAB-06) — an toàn, phục hồi được

1. Đặt sai tốc độ CAN trong app (vd 125 kbps).
2. Rút cáp USB OTG / tắt nguồn VCI.
3. Rút giắc CAN-H hoặc CAN-L tại khối nối dây của VCI (bench tắt nguồn khi tháo/lắp).
4. Ngắt nguồn 12 V cấp cho IPC (cầu chì / công tắc) — tắt nguồn khi thao tác.
5. Chưa wake-up cluster / chìa khóa ở OFF.
6. Bật một đèn báo bằng Frame Composer lặp lại rồi "quên" tắt (đèn không tắt dù tắt icon).

Không dùng: tháo điện trở đầu cuối (vị trí trên bench chưa xác nhận), chập dây nguồn, đảo cực 12 V.
