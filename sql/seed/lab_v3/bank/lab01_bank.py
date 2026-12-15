"""Ngân hàng câu hỏi bổ sung LAB-01 — Thiết bị chẩn đoán & mạng CAN trên bench.

Số liệu lấy từ lab01.py, lab02.py, lab04.py và spec 2026-12-12-lab-content-tr4021-v3-design.md.
"""

PRE_EXTRA = [
    {
        "text": "ID CAN 11-bit nằm trong dải 0x000–0x7FF. Dải này cho tối đa bao nhiêu ID khác nhau?",
        "options": {"A": "256 ID", "B": "1024 ID", "C": "2048 ID", "D": "4096 ID"},
        "answer": "C", "lo": "CĐR01",
        "hint": "11 bit cho 2^11 = 2048 giá trị, từ 0x000 đến 0x7FF.",
    },
    {
        "text": "Trên bench, mỗi frame có DLC = 8. Thông số này cho biết điều gì?",
        "options": {
            "A": "Frame có 8 byte dữ liệu (B0–B7)",
            "B": "Frame được gửi lặp 8 lần mỗi giây",
            "C": "CAN ID của frame dài 8 bit",
            "D": "Bus có tối đa 8 ECU tham gia",
        },
        "answer": "A", "lo": "CĐR01",
        "hint": "DLC (Data Length Code) là số byte dữ liệu của frame; DLC 8 = 8 byte B0…B7.",
    },
    {
        "text": "Trong chuỗi VCI, CP2102 đảm nhận chức năng gì?",
        "options": {
            "A": "Điều khiển CAN, phát frame lên bus",
            "B": "Chuyển đổi USB sang UART",
            "C": "Xử lý lệnh từ app và giải mã frame",
            "D": "Ổn áp nguồn 12 V cho IPC",
        },
        "answer": "B", "lo": "CĐR02",
        "hint": "CP2102 nối tablet (USB OTG) với STM32 qua UART; MCP2515 mới là bộ điều khiển CAN.",
    },
    {
        "text": "STM32F103 giao tiếp với MCP2515 bằng chuẩn nào?",
        "options": {"A": "UART", "B": "USB", "C": "CAN", "D": "SPI"},
        "answer": "D", "lo": "CĐR02",
        "hint": "Chuỗi: Tablet → USB → CP2102 → UART → STM32 → SPI → MCP2515 → CAN.",
    },
    {
        "text": "Ở trạng thái trội (dominant), điện áp vi sai CAN-H trừ CAN-L xấp xỉ bao nhiêu?",
        "options": {"A": "Khoảng 0 V", "B": "Khoảng 1 V", "C": "Khoảng 2 V", "D": "Khoảng 5 V"},
        "answer": "C", "lo": "CĐR01",
        "hint": "Dominant: CAN-H ~3,5 V, CAN-L ~1,5 V → chênh lệch ~2 V.",
    },
    {
        "text": "Trong bài này, điện áp nguồn 12 V được kiểm tra bằng cách nào trước khi cấp điện cho bench?",
        "options": {"A": "Đọc trên màn hình hiển thị của nguồn bench", "B": "Đọc giá trị RATE trong Raw Monitor", "C": "Nhìn độ sáng đèn nền IPC", "D": "Đếm số frame trên bus mỗi giây"},
        "answer": "A", "lo": "CĐR01",
        "hint": "Nguồn bench có màn hình hiển thị điện áp ngõ ra, đọc trực tiếp trên đó.",
    },
    {
        "text": "Khi nối nguồn, dây đỏ của bench bị bắt vào cọc (−) của nguồn. Điều gì có thể xảy ra khi cấp điện?",
        "options": {
            "A": "Không sao, ECU tự đổi cực",
            "B": "Chỉ đổi chiều hiển thị ▲/▼ trong Raw Monitor",
            "C": "Bus CAN tự chuyển sang 250 kbps",
            "D": "Bench bị đảo cực, có thể hỏng BCM/IPC ngay",
        },
        "answer": "D", "lo": "CĐR02",
        "hint": "Dây đỏ luôn vào cọc (+), dây đen vào cọc (−); kiểm tra trước khi cấp điện.",
    },
    {
        "text": "Giá trị điện áp nguồn nào dưới đây hợp lý để cấp cho bench 12 V?",
        "options": {"A": "5,2 V", "B": "9,0 V", "C": "13,2 V", "D": "18,5 V"},
        "answer": "C", "lo": "CĐR02",
        "hint": "Nguồn 12 V hợp lý nằm trong khoảng 12–14 V.",
    },
    {
        "text": "Thời điểm đúng để tháo hoặc lắp giắc CAN-H/CAN-L tại VCI là khi nào?",
        "options": {
            "A": "Khi chìa khóa ở ON để thấy ngay kết quả",
            "B": "Sau khi đã ngắt nguồn bench",
            "C": "Khi Raw Monitor đang ghi N giây",
            "D": "Khi app đang gửi frame Active Test",
        },
        "answer": "B", "lo": "CĐR05",
        "hint": "Quy tắc an toàn CĐR05: chỉ tháo/lắp giắc khi đã ngắt nguồn.",
    },
    {
        "text": "Nếu app đặt tốc độ CAN khác với tốc độ của các nút trên bus, điều gì sẽ xảy ra?",
        "options": {
            "A": "App tự giảm tốc độ bus của IPC và BCM",
            "B": "Frame vẫn đọc được nhưng chậm hơn",
            "C": "Không đọc được frame hoặc chỉ thấy lỗi",
            "D": "Chỉ đọc được các ID nhỏ hơn 0x100",
        },
        "answer": "C", "lo": "CĐR02",
        "hint": "Mọi nút trên bus phải cùng tốc độ; sai tốc độ thì VCI không giải mã được frame.",
    },
    {
        "text": "Thông số RATE trên thanh thống kê của Raw Monitor thể hiện điều gì?",
        "options": {
            "A": "Tổng số frame mỗi giây trên bus",
            "B": "Tốc độ bit của bus CAN (kbps)",
            "C": "Số CAN ID khác nhau đang có",
            "D": "Thời gian giữa 2 frame liên tiếp",
        },
        "answer": "A", "lo": "CĐR01",
        "hint": "RATE = frame/giây; UNIQUE IDs = số ID khác nhau; DELAY = khoảng cách giữa 2 frame.",
    },
    {
        "text": "Ở tốc độ 500 kbps, thời gian của một bit trên bus CAN là bao nhiêu?",
        "options": {"A": "0,5 µs", "B": "2 µs", "C": "5 µs", "D": "20 µs"},
        "answer": "B", "lo": "CĐR01",
        "hint": "Thời gian bit = 1 / 500 000 bit/s = 2 µs.",
    },
    {
        "text": "Frame định kỳ (broadcast) do ECU trên bench phát có đặc điểm nào?",
        "options": {
            "A": "Chỉ xuất hiện khi app gửi yêu cầu",
            "B": "Chỉ phát một lần khi vừa cấp nguồn",
            "C": "Luôn có CAN ID lớn hơn 0x700",
            "D": "ECU tự phát lặp theo chu kỳ, không cần yêu cầu",
        },
        "answer": "D", "lo": "CĐR01",
        "hint": "Phần lớn ECU phát frame broadcast theo chu kỳ; cột DELAY cho biết chu kỳ đó.",
    },
    {
        "text": "Vì sao bài LAB-01 không dùng màn hình đọc OBD trên bench?",
        "options": {
            "A": "Bench không có PCM, BCM không trả lời yêu cầu OBD",
            "B": "OBD chỉ chạy ở tốc độ CAN 125 kbps",
            "C": "VCI không có bộ điều khiển CAN",
            "D": "OBD chỉ dùng được khi chìa khóa ở OFF",
        },
        "answer": "A", "lo": "CĐR01",
        "hint": "Bench chỉ có IPC + BCM + chìa khóa; không có PCM nên dùng Raw Monitor và Active Test.",
    },
    {
        "text": "Trong 5S, việc đưa dụng cụ không dùng cho bài ra khỏi bàn thực hành thuộc bước nào?",
        "options": {"A": "Sạch sẽ", "B": "Săn sóc", "C": "Sẵn sàng", "D": "Sàng lọc"},
        "answer": "D", "lo": "CĐR05",
        "hint": "Sàng lọc: chỉ giữ trên bàn những dụng cụ cần cho bài.",
    },
]

POST_EXTRA = [
    {
        "text": "Chìa ON, Ghi N giây trong 30 giây được FRAMES = 3000. RATE trung bình của bus xấp xỉ bao nhiêu?",
        "options": {"A": "30 frame/s", "B": "100 frame/s", "C": "300 frame/s", "D": "3000 frame/s"},
        "answer": "B", "lo": "CĐR01",
        "hint": "RATE ≈ 3000 frame / 30 s = 100 frame/s.",
    },
    {
        "text": "Một CAN ID có DELAY ổn định khoảng 50 ms. ID này phát xấp xỉ bao nhiêu frame mỗi giây?",
        "options": {"A": "5 frame/s", "B": "50 frame/s", "C": "2 frame/s", "D": "20 frame/s"},
        "answer": "D", "lo": "CĐR01",
        "hint": "Số frame/giây ≈ 1000 / 50 = 20.",
    },
    {
        "text": "Bus có 3 ID định kỳ với chu kỳ 20 ms, 100 ms và 500 ms. Tổng RATE của 3 ID này xấp xỉ?",
        "options": {"A": "62 frame/s", "B": "26 frame/s", "C": "620 frame/s", "D": "52 frame/s"},
        "answer": "A", "lo": "CĐR01",
        "hint": "1000/20 + 1000/100 + 1000/500 = 50 + 10 + 2 = 62 frame/s.",
    },
    {
        "text": "Bật Bật tắt taplo, Ghi N giây trong 5 giây. Chỉ tính riêng 0x3B3 (gửi mỗi 10 ms), bản ghi có khoảng bao nhiêu frame?",
        "options": {"A": "50 frame", "B": "100 frame", "C": "500 frame", "D": "5000 frame"},
        "answer": "C", "lo": "CĐR01",
        "hint": "10 ms/frame → 100 frame/s × 5 s = 500 frame.",
    },
    {
        "text": "CAN ID 0x3B3 đổi sang hệ thập phân bằng bao nhiêu?",
        "options": {"A": "947", "B": "953", "C": "3113", "D": "835"},
        "answer": "A", "lo": "CĐR01",
        "hint": "0x3B3 = 3×256 + 11×16 + 3 = 947.",
    },
    {
        "text": "Khi so sánh các frame của cùng một ID, byte B0 đổi từ 0x00 sang 0x04. Bit nào đã thay đổi?",
        "options": {"A": "Bit 4", "B": "Bit 0", "C": "Bit 1", "D": "Bit 2"},
        "answer": "D", "lo": "CĐR01",
        "hint": "0x04 = 0000 0100 nhị phân → bit 2 (đếm từ bit 0 bên phải).",
    },
    {
        "text": "Raw Monitor ghi frame 0x3B3: 44 88 C0 0C E6 00 00 00. Giá trị byte B3 là bao nhiêu?",
        "options": {"A": "0xC0", "B": "0x0C", "C": "0xE6", "D": "0x88"},
        "answer": "B", "lo": "CĐR01",
        "hint": "Đếm từ B0: B0 = 44, B1 = 88, B2 = C0, B3 = 0C.",
    },
    {
        "text": "Trong file CSV xuất ra, một dòng có SOURCE = active_test. Dòng này là frame gì?",
        "options": {
            "A": "Frame IPC phát định kỳ lên bus",
            "B": "Frame BCM trả lời yêu cầu của app",
            "C": "Frame app gửi xuống bus qua Active Test",
            "D": "Frame lỗi do MCP2515 ghi nhận",
        },
        "answer": "C", "lo": "CĐR01",
        "hint": "SOURCE = active_test đánh dấu frame do Active Test phát (chiều TX).",
    },
    {
        "text": "Cắm cáp OTG nhưng Raw Monitor không hiện USB CONNECTED. Bước xử lý đầu tiên hợp lý là gì?",
        "options": {
            "A": "Đổi tốc độ CAN sang 125 kbps",
            "B": "Rút cắm lại cáp OTG và kiểm tra nguồn VCI",
            "C": "Tháo giắc CAN-H khi bench đang có điện",
            "D": "Xoay chìa khóa về OFF rồi Export CSV",
        },
        "answer": "B", "lo": "CĐR02",
        "hint": "Chưa có USB CONNECTED là lỗi khâu tablet–VCI; tốc độ CAN chưa liên quan.",
    },
    {
        "text": "Đo nguồn đạt 12,6 V, đúng cực. Thứ tự kết nối tiếp theo nào đúng với hướng dẫn bài?",
        "options": {
            "A": "Cắm OTG → mở Raw Monitor → cấp nguồn bench → kiểm tra 500 kbps",
            "B": "Mở Raw Monitor → kiểm tra 500 kbps → cắm OTG → cấp nguồn bench",
            "C": "Kiểm tra 500 kbps → cấp nguồn bench → mở Raw Monitor → cắm OTG",
            "D": "Cấp nguồn bench → cắm OTG → mở Raw Monitor → kiểm tra 500 kbps",
        },
        "answer": "D", "lo": "CĐR01",
        "hint": "Cấp nguồn, quan sát đèn VCI, cắm OTG, mở Raw Monitor xác nhận USB CONNECTED rồi kiểm tra tốc độ.",
    },
    {
        "text": "▲ REQUEST có 0x3B3 lặp đều 10 ms, ▼ RESPONSE vẫn có frame, nhưng IPC không sáng khi bật Bật tắt taplo. Nên khoanh vùng ở đâu?",
        "options": {
            "A": "Phía IPC: nguồn IPC, chìa khóa, wake-up",
            "B": "Cáp USB OTG giữa tablet và VCI",
            "C": "Tốc độ CAN đặt sai trong app",
            "D": "Chip CP2102 trong VCI bị hỏng",
        },
        "answer": "A", "lo": "CĐR01",
        "hint": "Có TX và RX đúng nghĩa là tablet–VCI–bus ổn; lệnh tới nhưng IPC không phản ứng → nghi IPC.",
    },
    {
        "text": "Bảng so sánh ghi UNIQUE IDs: chìa OFF = 3, chìa ON = 9. Kết luận nào đúng?",
        "options": {
            "A": "Bus đổi tốc độ khi xoay chìa khóa",
            "B": "VCI bỏ sót 6 ID khi chìa ở OFF",
            "C": "Có 6 CAN ID chỉ được phát khi chìa ở ON",
            "D": "Mỗi ECU phát thêm 6 frame khi chìa ON",
        },
        "answer": "C", "lo": "CĐR01",
        "hint": "UNIQUE IDs đếm số ID khác nhau; tăng từ 3 lên 9 nghĩa là thêm 6 ID xuất hiện khi chìa ON.",
    },
    {
        "text": "Cột DELAY của một ID đọc được 90, 110, 100, 95 ms. Chu kỳ ghi vào bảng nên là bao nhiêu?",
        "options": {"A": "Khoảng 90 ms", "B": "Khoảng 100 ms", "C": "Khoảng 110 ms", "D": "Khoảng 395 ms"},
        "answer": "B", "lo": "CĐR01",
        "hint": "Trung bình (90 + 110 + 100 + 95) / 4 ≈ 99 ms → chu kỳ khoảng 100 ms.",
    },
    {
        "text": "Bản ghi 30 giây có một ID chu kỳ 100 ms. Lọc ID này trong file CSV, số dòng xấp xỉ bao nhiêu?",
        "options": {"A": "30 dòng", "B": "100 dòng", "C": "3000 dòng", "D": "300 dòng"},
        "answer": "D", "lo": "CĐR01",
        "hint": "100 ms/frame → 10 frame/s × 30 s = 300 dòng.",
    },
    {
        "text": "Kết thúc buổi thực hành, thứ tự thao tác nào đúng?",
        "options": {
            "A": "Tắt icon Active Test → chìa OFF, rút OTG → ngắt nguồn bench → 5S",
            "B": "Ngắt nguồn bench → tắt icon Active Test → rút OTG → 5S",
            "C": "Rút OTG → tháo giắc CAN → tắt icon Active Test → ngắt nguồn",
            "D": "5S → ngắt nguồn bench → tắt icon Active Test → chìa OFF",
        },
        "answer": "A", "lo": "CĐR05",
        "hint": "Tắt lệnh đang phát trước, rồi chìa OFF và rút OTG, ngắt nguồn, cuối cùng dọn dẹp 5S.",
    },
]
