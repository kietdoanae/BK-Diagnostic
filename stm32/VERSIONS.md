# Phiên bản firmware hộp VCI (STM32F103 + MCP2515)

Số phiên bản khai báo trong `Core/Inc/fw_version.h`. Tệp .bin của từng bản nằm ngoài kho mã, ở `_backup/firmware_2026-12-24/` trong thư mục dự án.

| Phiên bản | Ngày | Tệp .bin | Kích thước | SHA-1 | Trạng thái |
|---|---|---|---|---|---|
| 1.2.1 | 24/12/2026 | BKDiagnostic_banva2_2026-12-24.bin | 18.256 byte | 01c82373ad45a3ab703dd5b31535b784a41e38e2 | Đang chạy trong hộp VCI, nạp 10:13 ngày 24/12/2026, kiểm tra sau nạp đạt |
| 1.2.0 | 24/12/2026 | BKDiagnostic_banva_2026-12-24.bin | 18.076 byte | 4fc3bbb8e9e96e40e7a3465bcccdff8477bb6d96 | Đã nạp 10:01 ngày 24/12/2026, thay bằng 1.2.1 sau 12 phút |
| 1.1.0 | 11/12/2026 | BKDiagnostic_truoc_banva_dung_tu_git.bin | 17.864 byte | 379ae3ffb2bbbe642eb8661d6c87868431ed0ca0 | Dựng lại từ kho mã trước khi vá; không trùng với bản đọc từ mạch |
| 1.0.0 | 15/06/2026 | không lưu | | | Bản chốt trong kho mã, commit 2d0b25d, dùng làm mốc so sánh |

Bản đọc nguyên từ mạch trước khi nạp ngày 24/12/2026 lưu ở `VCI_doc_tu_mach_truoc_khi_nap_2026-12-24.bin` (17.496 byte dùng, SHA-1 ad5ee5f698269d21fd05858bc7d8d4dd0f9697f0). Dùng tệp này nếu cần quay lại đúng trạng thái trước ngày 24/12.

## Nội dung từng bản

**1.2.1 và 1.2.0, ngày 24/12/2026**
- Bật lại kênh nhận UART sau lỗi tràn, lỗi khung, nhiễu; bỏ khung có byte độ dài lớn hơn 13.
- Hủy khung CAN đang treo khi không có nút nào ACK, báo mã lỗi gửi CAN thất bại.
- MCP2515 chỉ nhận khung 11 bit hợp lệ; ghi đủ mask và filter khi khởi tạo.
- Từ chối lệnh gửi có ID lớn hơn 0x7FF hoặc DLC lớn hơn 8.
- Bỏ tốc độ 1 Mbps vì thạch anh 8.000 MHz không đạt được.
- Mỗi lượt đọc tối đa 8 khung CAN để lệnh từ máy tính bảng vẫn được phục vụ.
- Bản 1.2.1 khác 1.2.0 ở mcp2515.c, mcp2515.h và protocol_layer.c; phần khác nhau cụ thể không được ghi lại lúc nạp.

**1.1.0, ngày 11/12/2026**
- Thêm lệnh SET_FILTER 0x21: đặt mask và filter của MCP2515, giữ nguyên sau khi phục hồi bus-off.

**1.0.0**
- Bản chốt trong kho mã tính đến 15/06/2026, dùng làm mốc so sánh. Đã có khung ACK, ERROR, STATUS, UART 460800 bps và phần kiểm tra bus mỗi 200 ms.

## Kiểm tra bản đang chạy

Dựng lại từ mã nguồn hiện tại bằng `build.sh` trong thư mục lưu tệp .bin (arm-none-eabi-gcc 13.3.1) cho ra đúng tệp 1.2.1, trùng SHA-1. Hằng số phiên bản chưa được gửi qua UART, nên ứng dụng chưa đọc được số phiên bản từ hộp VCI.
