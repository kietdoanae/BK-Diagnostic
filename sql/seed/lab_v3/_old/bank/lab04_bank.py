"""Ngân hàng câu hỏi bổ sung cho LAB-04 — Giải mã tín hiệu thân xe.

Số liệu lấy từ lab04.py, lab02.py và spec 2026-12-12-lab-content-tr4021-v3-design.md.
"""

PRE_EXTRA = [
    {
        "text": "Giá trị 0x60 (B1 của cần số D) ở dạng nhị phân có những bit nào đang bật?",
        "options": {
            "A": "Bit 6 và bit 5",
            "B": "Bit 6 và bit 0",
            "C": "Bit 2 và bit 1",
            "D": "Bit 7 và bit 6",
        },
        "answer": "A",
        "hint": "0x60 = 0110 0000 → bit 6 và bit 5.",
    },
    {
        "text": "Giá trị 0xC0 (B2 trong frame nền 0x3B3) viết ở dạng nhị phân là:",
        "options": {
            "A": "0000 1100",
            "B": "1010 0000",
            "C": "1100 0000",
            "D": "1100 1100",
        },
        "answer": "C",
        "hint": "C = 1100, 0 = 0000 → 1100 0000.",
    },
    {
        "text": "Theo cách đánh số bit trong bài, bit 0 của một byte là:",
        "options": {
            "A": "Bit cao nhất, nằm bên trái",
            "B": "Bit thấp nhất, nằm bên phải",
            "C": "Bit thứ tư, nằm giữa byte",
            "D": "Bit chẵn lẻ do CAN tự thêm",
        },
        "answer": "B",
        "hint": "Bit 0 là bit có trọng số nhỏ nhất (giá trị 0x01), ở vị trí ngoài cùng bên phải.",
    },
    {
        "text": "Nút OK trên 0x081 dùng bit 4. Giá trị hex của riêng bit này là:",
        "options": {"A": "0x04", "B": "0x40", "C": "0x08", "D": "0x10"},
        "answer": "D",
        "hint": "Bit 4 = 2^4 = 16 = 0x10.",
    },
    {
        "text": "Frame CAN trên bench có DLC 8. Các byte dữ liệu được đánh số như thế nào?",
        "options": {
            "A": "B1 đến B8",
            "B": "B0 đến B8",
            "C": "B0 đến B7",
            "D": "B0 đến B15",
        },
        "answer": "C",
        "hint": "8 byte đánh số từ 0: B0 … B7.",
    },
    {
        "text": "Bench dùng CAN ID 11-bit. Giá trị CAN ID lớn nhất có thể có là:",
        "options": {"A": "0x7FF", "B": "0xFFF", "C": "0x3FF", "D": "0x1FFF"},
        "answer": "A",
        "hint": "11 bit đều bằng 1 = 2^11 − 1 = 2047 = 0x7FF.",
    },
    {
        "text": "Theo tài liệu bài, tín hiệu hai cửa sau làm thay đổi byte nào của 0x3B3 mà hai cửa trước không làm đổi?",
        "options": {"A": "B0", "B": "B6", "C": "B4", "D": "B2"},
        "answer": "B",
        "hint": "Cửa sau trái B6 = 01, cửa sau phải B6 = 02; cửa trước chỉ đổi B7.",
    },
    {
        "text": "Trong LAB-04, Frame Composer của Raw Monitor dùng để làm gì?",
        "options": {
            "A": "Tự động giải mã ý nghĩa từng bit của frame",
            "B": "Đọc mã lỗi đang lưu trong BCM và IPC",
            "C": "Đổi tốc độ CAN của VCI khi đang chạy",
            "D": "Gửi thủ công frame với CAN ID và dữ liệu tự nhập",
        },
        "answer": "D",
        "hint": "Composer cho nhập CAN ID, Data, rồi GỬI 1 LẦN hoặc LẶP LẠI theo Interval.",
    },
    {
        "text": "Trong Raw Monitor, chọn Filter ▲ REQUEST để xem loại frame nào?",
        "options": {
            "A": "Frame do IPC phản hồi về VCI",
            "B": "Frame do app gửi xuống bus",
            "C": "Chỉ các frame bị lỗi CRC",
            "D": "Chỉ các frame của chuỗi wake-up",
        },
        "answer": "B",
        "hint": "▲ REQUEST là chiều app → VCI → bus, đúng các frame Active Test phát ra.",
    },
    {
        "text": "Theo tài liệu bài, app gửi lặp frame cần số 0x171 với chu kỳ bao nhiêu?",
        "options": {"A": "10 ms", "B": "500 ms", "C": "100 ms", "D": "1000 ms"},
        "answer": "C",
        "hint": "0x171 được gửi lặp mỗi 100 ms; khác với đèn báo/cửa gửi mỗi 10 ms.",
    },
    {
        "text": "Khi bấm 1 nút điều hướng trong Active Test, app gửi những frame 0x081 nào?",
        "options": {
            "A": "Frame PRESS, sau 100 ms gửi frame RELEASE toàn 00",
            "B": "Chỉ 1 frame PRESS rồi dừng hẳn",
            "C": "Frame PRESS lặp mỗi 10 ms đến khi tắt app",
            "D": "Frame RELEASE trước, sau 100 ms gửi PRESS",
        },
        "answer": "A",
        "hint": "Mô phỏng nhấn rồi nhả: PRESS → 100 ms → RELEASE (00 00 00 00 00 00 00 00).",
    },
    {
        "text": "Vào bước chuẩn bị nhưng Raw Monitor chưa thấy CAN ID 0x3B3. Nên làm gì trước?",
        "options": {
            "A": "Đổi tốc độ CAN của app sang 125 kbps",
            "B": "Rút điện trở đầu cuối của bus rồi cắm lại",
            "C": "Gửi frame 0x3B3 tùy ý bằng Frame Composer",
            "D": "Bật rồi tắt 1 nút cửa để app bắt đầu gửi ID này",
        },
        "answer": "D",
        "hint": "App chỉ bắt đầu phát 0x3B3 khi có thao tác với nút cửa.",
    },
    {
        "text": "Thứ tự chuẩn bị đúng trước khi giải mã tín hiệu cửa là:",
        "options": {
            "A": "Cắm USB → bật Frame Composer → chìa khóa ON → kiểm tra bench",
            "B": "Kiểm tra checklist an toàn → chìa khóa ON → cắm USB → chờ cụm đồng hồ sáng",
            "C": "Chìa khóa OFF → cắm USB → mở Raw Monitor → bật cửa",
            "D": "Mở Active Test → bật 4 cửa → cắm USB → chìa khóa ON",
        },
        "answer": "B",
        "hint": "Kiểm tra an toàn trước, rồi cấp nguồn, kết nối VCI và chờ wake-up hoàn tất.",
    },
    {
        "text": "Nhóm 3 người làm bước giải mã cửa. Phân công nào đúng với hướng dẫn bài?",
        "options": {
            "A": "Cả 3 cùng thao tác tablet để làm nhanh hơn",
            "B": "1 người thao tác, 2 người đọc trước bài lab sau",
            "C": "1 người thao tác, 1 người quan sát cụm đồng hồ, 1 người ghi bảng bit",
            "D": "1 người thao tác, 1 người đo điện áp CAN-H, 1 người chụp ảnh",
        },
        "answer": "C",
        "hint": "Hướng dẫn bước chuẩn bị chia rõ 3 vai: thao tác, quan sát IPC, ghi bảng bit.",
    },
    {
        "text": "Với tín hiệu cùng 1 CAN ID, app tạo frame gộp theo cách nào?",
        "options": {
            "A": "Lấy frame OFF làm nền, bật thêm các bit khác nhau giữa ON và OFF của từng tín hiệu",
            "B": "Gửi lần lượt từng frame ON riêng, mỗi frame dùng 1 CAN ID mới",
            "C": "Cộng giá trị thập phân các frame ON lại rồi chia đều cho 8 byte",
            "D": "Chỉ gửi frame ON của tín hiệu bật sau cùng, bỏ qua tín hiệu trước",
        },
        "answer": "A",
        "hint": "Frame gộp = frame nền OFF + bit riêng của từng tín hiệu đang bật.",
    },
]

POST_EXTRA = [
    {
        "text": "Bật đủ 4 cửa trong Active Test. Frame 0x3B3 đúng phải là:",
        "options": {
            "A": "44 88 C0 0C E6 00 02 31",
            "B": "44 88 C0 0C E6 00 03 33",
            "C": "44 88 C0 0C E6 00 03 31",
            "D": "44 88 C0 0C E6 00 01 32",
        },
        "answer": "C",
        "hint": "B6 = 01 OR 02 = 03; B7 = 11 OR 21 OR 01 OR 01 = 31.",
    },
    {
        "text": "Chỉ mở cửa sau trái và cửa sau phải. B6 và B7 của 0x3B3 là:",
        "options": {
            "A": "B6 = 03, B7 = 01",
            "B": "B6 = 03, B7 = 02",
            "C": "B6 = 02, B7 = 01",
            "D": "B6 = 01, B7 = 03",
        },
        "answer": "A",
        "hint": "B6 = 01 OR 02 = 03; cả hai cửa sau đều có B7 = 01.",
    },
    {
        "text": "Raw Monitor ghi được 0x3B3 = 44 88 C0 0C E6 00 02 01. Cửa nào đang mở?",
        "options": {
            "A": "Cửa tài",
            "B": "Cửa sau trái",
            "C": "Cửa phụ",
            "D": "Cửa sau phải",
        },
        "answer": "D",
        "hint": "B6 = 02, B7 = 01 là mã của cửa sau phải.",
    },
    {
        "text": "Raw Monitor ghi được 0x3B3 = 44 88 C0 0C E6 00 01 01. Cửa nào đang mở?",
        "options": {
            "A": "Cửa sau phải",
            "B": "Cửa sau trái",
            "C": "Cửa tài và cửa phụ",
            "D": "Cả 4 cửa",
        },
        "answer": "B",
        "hint": "B6 = 01, B7 = 01 là mã của cửa sau trái.",
    },
    {
        "text": "So bảng 4 cửa, bit nào bật ở mọi trường hợp có cửa mở?",
        "options": {
            "A": "Bit 4 của B7",
            "B": "Bit 1 của B6",
            "C": "Bit 5 của B7",
            "D": "Bit 0 của B7",
        },
        "answer": "D",
        "hint": "B7 = 11, 21, 01, 01: cả 4 giá trị đều có bit 0 bật.",
    },
    {
        "text": "So frame cửa tài (B7 = 0x11) với cửa phụ (B7 = 0x21), bit nào chỉ riêng cửa phụ có?",
        "options": {
            "A": "Bit 5 của B7",
            "B": "Bit 4 của B7",
            "C": "Bit 1 của B7",
            "D": "Bit 0 của B7",
        },
        "answer": "A",
        "hint": "0x21 = 0010 0001, 0x11 = 0001 0001 → bit 5 chỉ có ở cửa phụ.",
    },
    {
        "text": "Raw Monitor ghi 0x171 = 36 40 00 00 00 00 00 00. Cụm đồng hồ phải hiển thị số nào?",
        "options": {"A": "R", "B": "N", "C": "D", "D": "S"},
        "answer": "B",
        "hint": "B1 = 40 tương ứng số N (P 00, R 20, N 40, D 60, S 80).",
    },
    {
        "text": "Lấy B1 của 0x171 dịch phải 5 bit (B1 >> 5). Kết quả với số S là bao nhiêu?",
        "options": {"A": "2", "B": "3", "C": "4", "D": "8"},
        "answer": "C",
        "hint": "0x80 = 1000 0000, dịch phải 5 bit được 100b = 4 (P0, R1, N2, D3, S4).",
    },
    {
        "text": "Đang chọn số D, ghi 10 giây. Raw Monitor (▲ REQUEST) có khoảng bao nhiêu frame 0x171?",
        "options": {
            "A": "Khoảng 10",
            "B": "Khoảng 1000",
            "C": "Khoảng 50",
            "D": "Khoảng 100",
        },
        "answer": "D",
        "hint": "0x171 gửi mỗi 100 ms: 10 s / 100 ms = 100 frame.",
    },
    {
        "text": "Xi-nhan trái bật: 0x3B2 gửi mỗi 10 ms, nội dung đổi mỗi 500 ms. Mỗi nội dung lặp liên tiếp khoảng bao nhiêu frame?",
        "options": {
            "A": "Khoảng 5 frame",
            "B": "Khoảng 50 frame",
            "C": "Khoảng 500 frame",
            "D": "Khoảng 1000 frame",
        },
        "answer": "B",
        "hint": "500 ms / 10 ms = 50 frame cùng nội dung rồi mới đổi.",
    },
    {
        "text": "Với nhịp đổi trạng thái 500 ms, một chu kỳ nháy đầy đủ (sáng + tắt) của xi-nhan dài bao lâu?",
        "options": {"A": "1 s", "B": "500 ms", "C": "250 ms", "D": "10 ms"},
        "answer": "A",
        "hint": "Sáng 500 ms + tắt 500 ms = 1 s cho một lần nháy.",
    },
    {
        "text": "Raw Monitor thấy 0x081 = 04 00 04 00 00 00 00 00 rồi 100 ms sau là toàn 00. Nút nào vừa được bấm?",
        "options": {"A": "LEFT", "B": "UP", "C": "RIGHT", "D": "DOWN"},
        "answer": "C",
        "hint": "0x04 = bit 2 = RIGHT, đặt ở B0 và B2.",
    },
    {
        "text": "Một nhóm soạn frame UP bằng Composer là 08 00 00 00 00 00 00 00. So với frame UP app gửi, frame này sai ở đâu?",
        "options": {
            "A": "Sai CAN ID, phải dùng 0x171",
            "B": "Thiếu bit 3 ở B2, app đặt 0x08 ở cả B0 và B2",
            "C": "Sai giá trị, UP phải là 0x03 ở B0",
            "D": "Thiếu byte B7 = FF để báo kết thúc",
        },
        "answer": "B",
        "hint": "Tín hiệu nút điều hướng đặt ở cả B0 và B2: frame UP đúng là 08 00 08 00 00 00 00 00.",
    },
    {
        "text": "App gửi frame nền 0x3B3 mỗi 10 ms, Composer gửi frame cửa tài mở mỗi 100 ms. Trong 1 giây, tỉ lệ frame trên bus xấp xỉ:",
        "options": {
            "A": "10 frame nền : 100 frame cửa mở",
            "B": "50 frame nền : 50 frame cửa mở",
            "C": "1 frame nền : 1 frame cửa mở",
            "D": "100 frame nền : 10 frame cửa mở",
        },
        "answer": "D",
        "hint": "1 s / 10 ms = 100 frame nền; 1 s / 100 ms = 10 frame cửa mở.",
    },
    {
        "text": "Bấm cửa tài: Raw Monitor (▲ REQUEST) thấy 0x3B3 có B7 = 11 đúng chuẩn, nhưng cụm đồng hồ không báo gì. Khoanh vùng hợp lý nhất?",
        "options": {
            "A": "Phía IPC: nguồn, chìa khóa hoặc chưa wake-up",
            "B": "App giải mã sai bit cửa tài",
            "C": "Frame nền 0x3B3 của app bị sai byte B2",
            "D": "Tablet chưa xuất file CSV của buổi",
        },
        "answer": "A",
        "hint": "Frame gửi đi đã đúng, nên lỗi nằm sau bus: IPC chưa sẵn sàng.",
    },
]
