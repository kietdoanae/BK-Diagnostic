# Ngân hàng câu hỏi bổ sung cho LAB-02 — Kiểm tra đèn báo trên cụm đồng hồ bằng Active Test.
# Số liệu CAN lấy từ lab02.py, spec v3 và app/src/main/assets/can_config/ford_ranger_dashboard.json.

PRE_EXTRA = [
    {
        "text": "Trên xe thật, đèn ABS trên cụm đồng hồ sáng theo cơ chế nào?",
        "options": {
            "A": "IPC tự đo tốc độ bánh xe và tự bật đèn",
            "B": "BCM cấp điện trực tiếp cho bóng đèn ABS",
            "C": "ECU ABS gửi trạng thái qua CAN, IPC đọc frame và bật đèn",
            "D": "Cảm biến tốc độ bánh xe nối thẳng vào bóng đèn",
        },
        "answer": "C",
        "hint": "Các ECU gửi trạng thái qua CAN; IPC chỉ đọc frame và hiển thị đèn tương ứng.",
    },
    {
        "text": "Ngay khi vừa kết nối USB với VCI, app tự động làm gì để chuẩn bị cho IPC?",
        "options": {
            "A": "Gửi một chuỗi 22 frame wake-up",
            "B": "Bật lần lượt mọi đèn cảnh báo",
            "C": "Đọc mã lỗi đang lưu trong BCM",
            "D": "Đổi tốc độ CAN về 125 kbps",
        },
        "answer": "A",
        "hint": "App tự gửi chuỗi 22 frame wake-up khi vừa kết nối để đánh thức cụm đồng hồ.",
    },
    {
        "text": "Muốn xem riêng các frame do Active Test gửi ra, cần chọn filter nào trong Raw Monitor?",
        "options": {
            "A": "▼ RESPONSE",
            "B": "▲ REQUEST",
            "C": "Lọc theo DLC = 8",
            "D": "Không lọc, xem toàn bộ bus",
        },
        "answer": "B",
        "hint": "Frame Active Test hiện với filter ▲ REQUEST (SOURCE = active_test).",
    },
    {
        "text": "Đã bật bench nhưng IPC không sáng sau khi kết nối. Thao tác kiểm tra đầu tiên hợp lý là gì?",
        "options": {
            "A": "Thay cụm đồng hồ mới",
            "B": "Tháo điện trở đầu cuối để đo lại",
            "C": "Bật đồng thời mọi icon Active Test",
            "D": "Kiểm tra USB CONNECTED, chìa khóa ON, rồi rút cắm lại USB",
        },
        "answer": "D",
        "hint": "Rút cắm lại USB khiến app gửi lại chuỗi wake-up; chìa khóa phải ở ON.",
    },
    {
        "text": "Trong một byte, bit 7 tương ứng với giá trị mặt nạ (mask) hex nào?",
        "options": {"A": "0x80", "B": "0x07", "C": "0x70", "D": "0x01"},
        "answer": "A",
        "hint": "Bit 7 = 1000 0000b = 0x80.",
    },
    {
        "text": "Khi xi-nhan đang bật trong Active Test, điều gì thay đổi theo nhịp 500 ms?",
        "options": {
            "A": "CAN ID của frame xi-nhan",
            "B": "Chu kỳ gửi frame, từ 10 ms lên 500 ms",
            "C": "Nội dung bit xi-nhan, luân phiên sáng và tắt",
            "D": "Tốc độ bus, luân phiên 500 kbps và 125 kbps",
        },
        "answer": "C",
        "hint": "Frame vẫn gửi mỗi 10 ms; chỉ bit của đèn đổi ON/OFF mỗi 500 ms.",
    },
    {
        "text": "Thứ tự kết thúc buổi thực hành LAB-02 nào là đúng?",
        "options": {
            "A": "Ngắt nguồn → rút USB → tắt icon → chìa khóa OFF → 5S",
            "B": "Tắt mọi icon → chìa khóa OFF → rút USB → ngắt nguồn → 5S",
            "C": "Rút USB → tắt icon → ngắt nguồn → chìa khóa OFF → 5S",
            "D": "Chìa khóa OFF → ngắt nguồn → tắt icon → rút USB → 5S",
        },
        "answer": "B",
        "hint": "Tắt icon để IPC hết đèn do app bật, rồi chìa khóa OFF, rút USB, ngắt nguồn, dọn bàn.",
    },
    {
        "text": "Vì sao bước kiểm tra đèn yêu cầu mỗi lần chỉ bật 1 đèn?",
        "options": {
            "A": "Vì app chỉ gửi được 1 CAN ID tại một thời điểm",
            "B": "Vì bật 2 đèn cùng lúc sẽ làm hỏng IPC",
            "C": "Vì bus CAN 500 kbps quá tải khi có 2 đèn",
            "D": "Để xác nhận chắc chắn đèn sáng đúng vị trí ứng với icon",
        },
        "answer": "D",
        "hint": "Bật từng đèn giúp đối chiếu rõ icon nào điều khiển đèn nào trên IPC.",
    },
    {
        "text": "Thông số mạng CAN trên bench LAB-02 là gì?",
        "options": {
            "A": "500 kbps, ID 11-bit, mỗi frame 8 byte",
            "B": "250 kbps, ID 29-bit, mỗi frame 8 byte",
            "C": "500 kbps, ID 29-bit, mỗi frame 4 byte",
            "D": "125 kbps, ID 11-bit, mỗi frame 6 byte",
        },
        "answer": "A",
        "hint": "Bench dùng CAN 500 kbps, ID 11-bit, DLC 8 (B0…B7).",
    },
    {
        "text": "Đang bật ESP, bấm thêm ABS (cùng CAN ID). Vì sao đèn ESP không bị tắt?",
        "options": {
            "A": "Vì ABS được gửi trên một CAN ID khác",
            "B": "Vì app gộp frame, mỗi đèn chỉ ghi các bit của riêng nó",
            "C": "Vì IPC tự nhớ trạng thái ESP trong 10 giây",
            "D": "Vì app gửi xen kẽ frame ESP rồi frame ABS",
        },
        "answer": "B",
        "hint": "Đèn cùng ID được gộp vào 1 frame; mỗi đèn chỉ sửa các bit khác nhau giữa ON và OFF của nó.",
    },
    {
        "text": "Những đèn nào trong Active Test dùng chung CAN ID 0x416?",
        "options": {
            "A": "Check Engine, Túi khí, Áp suất lốp",
            "B": "Xi-nhan trái, Xi-nhan phải, Hazard",
            "C": "ESP, ABS, Cảnh báo chống trơn trượt",
            "D": "Cảnh báo phanh, Đèn pha, Sương mù",
        },
        "answer": "C",
        "hint": "0x416 chứa ESP (B5), ABS (B6) và Cảnh báo chống trơn trượt (B5).",
    },
    {
        "text": "Khi bật khóa ON, một đèn cảnh báo sáng trong bulb check nhưng vẫn sáng mãi sau đó. Điều này cho biết gì?",
        "options": {
            "A": "Bóng đèn đó đã cháy",
            "B": "Bulb check đang diễn ra bình thường",
            "C": "IPC bị mất wake-up",
            "D": "Hệ thống tương ứng đang báo lỗi thật, cần chẩn đoán tiếp",
        },
        "answer": "D",
        "hint": "Đèn bình thường phải tắt sau vài giây; sáng mãi nghĩa là ECU đang báo lỗi.",
    },
    {
        "text": "Điểm khác nhau chính giữa Active Test và Raw Monitor là gì?",
        "options": {
            "A": "Active Test chủ động gửi frame điều khiển; Raw Monitor quan sát và ghi lưu lượng",
            "B": "Active Test chỉ đọc frame; Raw Monitor chỉ gửi frame điều khiển",
            "C": "Active Test dùng CAN; Raw Monitor dùng đường K-Line",
            "D": "Active Test đọc mã lỗi; Raw Monitor xóa mã lỗi",
        },
        "answer": "A",
        "hint": "Active Test phát frame để kích hoạt đèn; Raw Monitor để xem, lọc, ghi frame.",
    },
    {
        "text": "Vì sao LAB-02 không dùng màn hình đọc mã lỗi OBD trên bench?",
        "options": {
            "A": "Vì OBD chỉ chạy ở tốc độ 125 kbps",
            "B": "Vì bench không có PCM, BCM không trả lời yêu cầu OBD",
            "C": "Vì OBD làm tắt cụm đồng hồ",
            "D": "Vì app chưa có kết nối USB với VCI",
        },
        "answer": "B",
        "hint": "Bench chỉ có IPC + BCM + khóa; không có PCM nên không đọc được OBD mode 01/03.",
    },
    {
        "text": "Bước bật/tắt đèn cảnh báo được tính bằng chứng như thế nào?",
        "options": {
            "A": "Tính cả lần bật và lần tắt, cần 6 lần bấm",
            "B": "Tính số frame ghi được, cần 200 frame",
            "C": "Chỉ tính lần BẬT icon, cần bật đủ 6 đèn khác nhau",
            "D": "Chỉ tính ảnh chụp IPC, cần 6 ảnh",
        },
        "answer": "C",
        "hint": "Bằng chứng active_test chỉ đếm lần bật icon; tắt không tính.",
    },
]

POST_EXTRA = [
    {
        "text": "Đèn Áp suất lốp (0x3B4): ON 88 07 00 00 00 00 00 00, OFF 00 07 00 00 00 00 00 00. Những bit nào điều khiển đèn?",
        "options": {
            "A": "B1, bit 0, bit 1 và bit 2",
            "B": "B0, bit 0 và bit 4",
            "C": "B0, bit 7 duy nhất",
            "D": "B0, bit 3 và bit 7",
        },
        "answer": "D",
        "hint": "Chỉ B0 đổi: 0x88 = 1000 1000b → bit 3 và bit 7.",
    },
    {
        "text": "Đèn Cảnh báo phanh (0x3C3): ON 4C 48 10 01 10 00 00 02, OFF 4C 48 00 01 10 00 00 02. Byte và bit điều khiển là gì?",
        "options": {
            "A": "B2, bit 4",
            "B": "B4, bit 4",
            "C": "B2, bit 1",
            "D": "B0, bit 6",
        },
        "answer": "A",
        "hint": "Chỉ B2 đổi 0x10 ↔ 0x00; 0x10 = 0001 0000b → bit 4. B4 = 0x10 ở cả hai frame.",
    },
    {
        "text": "Đèn ESP trên 0x416 đổi B5 từ 0x00 (OFF) sang 0x50 (ON). Những bit nào được bật?",
        "options": {
            "A": "Bit 0 và bit 5",
            "B": "Bit 4 và bit 6",
            "C": "Bit 5 và bit 7",
            "D": "Bit 2 và bit 3",
        },
        "answer": "B",
        "hint": "0x50 = 0101 0000b → bit 4 và bit 6.",
    },
    {
        "text": "Cảnh báo chống trơn trượt ghi B5 = 0xE3 trên 0x416 (OFF là 0x00). Có bao nhiêu bit bằng 1 trong byte này?",
        "options": {"A": "3 bit", "B": "4 bit", "C": "5 bit", "D": "6 bit"},
        "answer": "C",
        "hint": "0xE3 = 1110 0011b → bit 0, 1, 5, 6, 7 = 5 bit.",
    },
    {
        "text": "Chỉ bật Check Engine, bấm Ghi N giây chọn 5 giây. Bản ghi có khoảng bao nhiêu frame 0x421 (▲ REQUEST)?",
        "options": {"A": "Khoảng 500", "B": "Khoảng 50", "C": "Khoảng 10", "D": "Khoảng 5000"},
        "answer": "A",
        "hint": "Gửi mỗi 10 ms = 100 frame/s; 5 s × 100 = 500 frame.",
    },
    {
        "text": "Bật đồng thời ESP và ABS. Trong Raw Monitor (▲ REQUEST), CAN ID 0x416 xuất hiện như thế nào?",
        "options": {
            "A": "Hai luồng 0x416 riêng, mỗi luồng 10 ms",
            "B": "Một luồng 0x416 chứa frame gộp, gửi mỗi 10 ms",
            "C": "Hai frame 0x416 xen kẽ, mỗi frame 500 ms",
            "D": "Một luồng 0x416 nhưng chỉ chứa bit của ABS",
        },
        "answer": "B",
        "hint": "Mỗi CAN ID chỉ có 1 luồng gửi; frame của luồng là frame gộp các đèn đang bật.",
    },
    {
        "text": "Chỉ bật Xi-nhan trái. Trong Raw Monitor, frame 0x3B2 đổi luân phiên giữa hai nội dung nào?",
        "options": {
            "A": "44 88 C0 0C 18 50 00 00 và 00 00 00 00 00 00 00 00",
            "B": "00 00 00 00 18 00 40 00 và 00 00 00 00 00 00 00 00",
            "C": "44 88 C0 0C 10 50 40 C0 và 00 00 00 00 00 00 00 00",
            "D": "44 88 C0 0C 10 50 40 C0 và 44 88 C0 0C 18 50 00 00",
        },
        "answer": "C",
        "hint": "Xi-nhan trái: nửa sáng gửi frame ON 44 88 C0 0C 10 50 40 C0, nửa tắt gửi frame OFF toàn 00.",
    },
    {
        "text": "Xi-nhan nháy với nửa chu kỳ sáng 500 ms, frame gửi mỗi 10 ms. Trong một nửa chu kỳ sáng có khoảng bao nhiêu frame mang bit xi-nhan?",
        "options": {"A": "1 frame", "B": "5 frame", "C": "100 frame", "D": "50 frame"},
        "answer": "D",
        "hint": "500 ms / 10 ms = 50 frame.",
    },
    {
        "text": "Bật Check Engine: ▲ REQUEST thấy 0x421 đúng frame ON, nhưng IPC tối hoàn toàn, không đèn nền, không đèn nào sáng. Nghi ngờ hợp lý nhất?",
        "options": {
            "A": "IPC chưa được đánh thức hoặc mất nguồn (chìa khóa, 12 V)",
            "B": "Bóng đèn Check Engine bị cháy",
            "C": "Byte B0 của frame ON bị sai",
            "D": "App gửi nhầm bit 2 thay vì bit 3",
        },
        "answer": "A",
        "hint": "Cả IPC tối dù frame đúng → lỗi chung (wake-up/nguồn), không phải riêng đèn MIL.",
    },
    {
        "text": "Bấm icon Check Engine nhưng ▲ REQUEST không có frame 0x421 nào và IPC không đổi. Bước khoanh vùng tiếp theo?",
        "options": {
            "A": "Kết luận IPC hỏng và thay mới",
            "B": "Kết luận bóng đèn Check Engine bị cháy",
            "C": "Kiểm tra phía phát: kết nối app – VCI (USB CONNECTED)",
            "D": "Đổi CAN ID sang 0x416 rồi thử lại",
        },
        "answer": "C",
        "hint": "Chưa có frame được gửi thì chưa thể kết luận về IPC; kiểm tra phía phát trước.",
    },
    {
        "text": "Đang bật ESP và ABS, sau đó tắt ESP. Frame 0x416 lúc này là gì?",
        "options": {
            "A": "40 00 02 12 00 50 00 02",
            "B": "40 00 02 12 00 00 00 02",
            "C": "00 00 02 12 00 00 80 02",
            "D": "40 00 02 12 00 00 80 02",
        },
        "answer": "D",
        "hint": "Chỉ còn ABS: nền 40 00 02 12 00 00 00 02, ABS ghi B6 = 80.",
    },
    {
        "text": "Frame ON của Check Engine có B0 = 0x0C. Giá trị thập phân của B0 là bao nhiêu?",
        "options": {"A": "11", "B": "12", "C": "13", "D": "14"},
        "answer": "B",
        "hint": "0x0C = 0 × 16 + 12 = 12.",
    },
    {
        "text": "Xi-nhan trái đang nháy. Cột DELAY của 0x3B2 trong Raw Monitor hiển thị khoảng bao nhiêu?",
        "options": {"A": "Khoảng 10 ms", "B": "Khoảng 500 ms", "C": "Khoảng 1000 ms", "D": "Khoảng 100 ms"},
        "answer": "A",
        "hint": "DELAY đo khoảng cách giữa 2 frame; frame vẫn gửi mỗi 10 ms, chỉ nội dung nháy 500 ms.",
    },
    {
        "text": "Bật ESP (0x416) và Check Engine (0x421), ghi 5 giây. Tổng số frame Active Test trong bản ghi khoảng bao nhiêu?",
        "options": {"A": "Khoảng 100", "B": "Khoảng 250", "C": "Khoảng 500", "D": "Khoảng 1000"},
        "answer": "D",
        "hint": "2 CAN ID × 100 frame/s × 5 s = 1000 frame.",
    },
    {
        "text": "Phép toán nào giữa frame ON và frame OFF cho ra mặt nạ các bit điều khiển đèn?",
        "options": {
            "A": "ON AND OFF",
            "B": "ON OR OFF",
            "C": "ON XOR OFF",
            "D": "ON cộng OFF",
        },
        "answer": "C",
        "hint": "XOR cho bit = 1 đúng tại vị trí ON và OFF khác nhau (vd ABS: 0x80 XOR 0x00 = 0x80).",
    },
]
