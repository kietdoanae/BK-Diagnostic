LAB = {
    "code": "LAB-01",
    "order": 1,
    "title": "Thiết bị chẩn đoán & mạng CAN trên bench",
    "pre_threshold": 60,
    "description": """### Chuẩn đầu ra
- **CĐR01** – Đo, kiểm tra được tín hiệu điện áp của các cảm biến/phần tử chấp hành và thông số vận hành của động cơ. Trong bài này: đo và đọc các thông số đặc trưng của mạng CAN trên bench như tốc độ bus, chu kỳ frame, số ID, chiều truyền; so sánh chìa OFF và ON. Ứng với CĐR1.3, CĐR1.5, CĐR1.6, CĐR1.9, CĐR1.10.
- **CĐR02** – Sử dụng an toàn, đúng kỹ thuật các dụng cụ/thiết bị đo. Trong bài này: kết nối và sử dụng đúng thiết bị chẩn đoán gồm tablet, VCI STM32/MCP2515 và Raw Monitor; đọc điện áp trên màn hình nguồn bench. Ứng với CĐR2.1, CĐR2.2.
- **CĐR03** – Cải thiện khả năng làm việc nhóm. Trong bài này: phân vai đo, thao tác app, ghi số liệu trong nhóm. Ứng với CĐR3.1, CĐR3.2.
- **CĐR04** – Viết được một bài báo cáo thí nghiệm hoàn chỉnh. Trong bài này: báo cáo có bảng số liệu và nhận xét. Ứng với CĐR4.1, CĐR4.3.
- **CĐR05** – Tuân thủ các quy định đặt ra khi thực hiện thí nghiệm. Trong bài này: kiểm tra an toàn điện trước khi cấp nguồn cho bench về cực tính và điện áp 12 V; làm 5S khi kết thúc. Ứng với CĐR5.1, CĐR5.3.

### Thiết bị
- Bench Ford Ranger: cụm đồng hồ (IPC) + BCM + cụm chìa khóa
- VCI: CP2102 + STM32F103 + MCP2515, tablet chạy app BK Diagnostic
- Nguồn bench 12 V có màn hình hiển thị điện áp

### Thời lượng (3 giờ, kể cả chuẩn bị)
Chuẩn bị bench 15' → Pre-quiz 15' → Lý thuyết 25' → Thực hành 1,5 h → Post-quiz 15' → Báo cáo nhóm 20'""",
    "steps": [
        {
            "title": "Lý thuyết nền",
            "evidence_type": "none",
            "required_count": 0,
            "instruction": """### Chuẩn đầu ra: CĐR1.2, CĐR1.3, CĐR2.1, CĐR5.3
Trong bước này: nắm cấu trúc mạng CAN trên bench và cách thiết bị chẩn đoán "nghe" mạng trước khi thực hành.

### Mạng CAN trên bench
- Bench gồm **IPC + BCM + cụm chìa khóa**, nối chung 1 bus CAN gồm 2 dây **CAN-H** và **CAN-L**.
- Tốc độ bus: **500 kbps**, ID **11-bit** (0x000–0x7FF), mỗi frame có **DLC = 8 byte** dữ liệu.
- Tín hiệu vi sai: ở trạng thái lặn (recessive) cả CAN-H và CAN-L khoảng **2,5 V**; trạng thái trội (dominant) CAN-H khoảng **3,5 V**, CAN-L khoảng **1,5 V**.
- Mọi nút trên bus phải cùng tốc độ. Sai tốc độ → không đọc được frame hoặc chỉ thấy lỗi.

### Chuỗi thiết bị chẩn đoán (VCI)
- **Tablet** (app BK Diagnostic) → cáp USB OTG → **CP2102** (chuyển USB sang UART) → **STM32F103** (vi điều khiển, xử lý lệnh) → SPI → **MCP2515** (bộ điều khiển CAN) → bus CAN của bench.
- App gửi lệnh đặt tốc độ CAN ngay khi kết nối USB (mặc định 500 kbps).

### Thông số đặc trưng cần đọc (Ch.3)
- **Chu kỳ frame**: phần lớn ECU phát frame **định kỳ (broadcast)**. Cột **DELAY** trong Raw Monitor là thời gian tính từ frame trước có cùng CAN ID và cùng chiều; DELAY đều khoảng 100 ms nghĩa là ~10 frame/s.
- **RATE**: tổng số frame/giây trên bus. **UNIQUE IDs**: số CAN ID khác nhau đang có.
- **Chiều truyền**: **▲ REQUEST** = frame app gửi xuống bus (TX); **▼ RESPONSE** = frame VCI nhận từ bus (RX).

### An toàn điện (CĐR05)
- Đọc điện áp trên màn hình nguồn bench và kiểm tra **cực tính** (dây đỏ ở cọc +, dây đen ở cọc −) **trước** khi cấp nguồn. Đảo cực có thể làm hỏng BCM/IPC ngay.
- Chỉ tháo/lắp giắc khi đã **ngắt nguồn**. Không để dây hở chạm khung kim loại.""",
            "hint": "Đọc kỹ phần chuỗi thiết bị và ý nghĩa ▲ REQUEST / ▼ RESPONSE — sẽ dùng ở mọi bước sau.",
        },
        {
            "title": "Kiểm tra an toàn trước khi cấp nguồn",
            "evidence_type": "none",
            "required_count": 0,
            "instruction": """### Chuẩn đầu ra: CĐR5.1, CĐR5.3
Trong bước này: xác nhận bench an toàn trước khi cấp điện.

### Các bước
1. Ngắt nguồn bench, chìa khóa ở **OFF**.
2. Kiểm tra dây nguồn: dây đỏ (+) và đen (−) đúng cực, không hở, không chạm khung.
3. Chìa khóa vẫn ở **OFF**, bật nguồn bench và đọc điện áp trên màn hình nguồn. Ghi giá trị đọc được.
4. Kiểm tra giắc CAN-H / CAN-L tại VCI cắm chắc, không lỏng.
5. Sắp xếp khu vực làm việc gọn gàng (5S): dụng cụ không dùng để ngoài bàn.

### Kết quả cần ghi
- Điện áp nguồn đọc được (V) và cực tính (đúng / sai).
- Chụp ảnh màn hình nguồn bench và chỗ đấu dây ở cọc nguồn để nộp ở phần báo cáo nhóm.""",
            "hint": "Điện áp nguồn 12 V hợp lý nằm khoảng 12–14 V. Nếu màn hình nguồn báo quá dòng hoặc điện áp tụt mạnh, ngắt nguồn ngay và kiểm tra lại dây.",
        },
        {
            "title": "Kết nối VCI và kiểm tra trạng thái",
            "evidence_type": "screenshot",
            "required_count": 1,
            "instruction": """### Chuẩn đầu ra: CĐR2.1, CĐR2.2
Trong bước này: kết nối đúng chuỗi tablet → CP2102 → STM32 → MCP2515 → bus.

### Các bước
1. Cấp nguồn bench. Quan sát đèn trên STM32 và MCP2515.
2. Cắm cáp USB OTG từ tablet vào VCI. Cho phép app truy cập thiết bị USB nếu được hỏi.
3. Mở **Raw Monitor**. Kiểm tra thanh trạng thái hiện **USB CONNECTED / ONLINE**.
4. Kiểm tra tốc độ CAN đang là **500 kbps**.
5. Bấm **Chụp màn hình** trong panel lab.

### Kết quả cần ghi
- Trạng thái kết nối và tốc độ CAN.
- Mô tả đèn báo trên STM32 / MCP2515 khi có nguồn.""",
            "hint": "Không thấy USB CONNECTED: rút cắm lại cáp OTG, kiểm tra nguồn VCI.",
        },
        {
            "title": "Nghe lưu lượng nền: chìa khóa OFF và ON",
            "evidence_type": "raw_frames",
            "required_count": 20,
            "instruction": """### Chuẩn đầu ra: CĐR1.5, CĐR1.6, CĐR1.10
Trong bước này: so sánh lưu lượng CAN khi chìa khóa OFF và ON — chỉ nghe, không gửi gì.

### Các bước
1. Trong Raw Monitor chọn filter **▼ RESPONSE**, bấm **CLEAR**.
2. Chìa khóa **OFF**: quan sát 30 giây. Ghi lại **FRAMES**, **RATE**, **UNIQUE IDs**.
3. Bấm **CLEAR**, xoay chìa khóa sang **ON**.
4. Trong panel lab bấm **Ghi N giây**, chọn **30 giây**.
5. Ghi lại FRAMES, RATE, UNIQUE IDs khi chìa ON.

### Kết quả cần ghi
- Bảng so sánh OFF / ON: số frame, RATE, UNIQUE IDs.
- Nhận xét: trạng thái chìa khóa ảnh hưởng thế nào đến lưu lượng bus?""",
            "hint": "Nếu bus im lặng khi chìa ON, kiểm tra tốc độ 500 kbps và giắc CAN; báo GV nếu vẫn không có frame.",
        },
        {
            "title": "Xác định chu kỳ và danh sách ID",
            "evidence_type": "screenshot",
            "required_count": 1,
            "instruction": """### Chuẩn đầu ra: CĐR1.3, CĐR1.9 · Ch.3
Trong bước này: đọc thông số đặc trưng của các frame định kỳ do các ECU trên bench phát ra.

### Các bước
1. Giữ chìa ON, filter **▼ RESPONSE**.
2. Chọn **5 CAN ID** xuất hiện nhiều nhất.
3. Với mỗi ID, xem cột **DELAY** của nhiều frame liên tiếp, ghi chu kỳ trung bình (ms).
4. Ghi byte nào thay đổi theo thời gian, byte nào luôn cố định.
5. Chụp màn hình Raw Monitor có thanh thống kê.

### Kết quả cần ghi
- Bảng: CAN ID, chu kỳ (ms), số frame/giây, byte thay đổi.
- ID nào có chu kỳ nhanh nhất? Chậm nhất?""",
            "hint": "Số frame/giây ≈ 1000 / chu kỳ (ms). Chỉ ghi các ID bạn thật sự thấy trên màn hình.",
        },
        {
            "title": "Phân biệt frame TX của app và RX từ bus",
            "evidence_type": "raw_frames",
            "required_count": 100,
            "instruction": """### Chuẩn đầu ra: CĐR2.1
Trong bước này: phân biệt frame do app gửi (▲ REQUEST) và frame nhận từ bus (▼ RESPONSE).

### Các bước
1. Mở **Active Test**, bấm icon **Bật tắt taplo** (wakeup_taplo) để bật.
2. Quay lại Raw Monitor, chọn filter **▲ REQUEST**.
3. Quan sát CAN ID **0x3B3** và cột DELAY (app gửi lặp khoảng **10 ms**/frame).
4. Trong panel lab bấm **Ghi N giây**, chọn **5 giây**.
5. Chuyển filter về **▼ RESPONSE** rồi so sánh với ▲ REQUEST.
6. Tắt icon Bật tắt taplo trong Active Test.

### Kết quả cần ghi
- Frame 0x3B3 app gửi (8 byte hex) và chu kỳ đo được.
- RATE khi chỉ xem ▲ REQUEST so với ▼ RESPONSE.""",
            "hint": "Mỗi CAN ID app phát lặp 10 ms ≈ 100 frame/s, nên 5 giây đủ vượt 100 frame.",
        },
        {
            "title": "Xuất CSV và kiểm tra dữ liệu",
            "evidence_type": "screenshot",
            "required_count": 1,
            "instruction": """### Chuẩn đầu ra: CĐR2.1
Trong bước này: lưu dữ liệu đo để phân tích và làm báo cáo.

### Các bước
1. Trong Raw Monitor bấm **EXPORT .CSV**.
2. Chờ thông báo lưu/đồng bộ thành công. Ghi tên file.
3. Mở file CSV (tablet hoặc máy tính), kiểm tra có cột chiều truyền (**DIRECTION**) và nguồn (**SOURCE**).
4. Đếm số dòng của 1 CAN ID bạn đã chọn ở bước 5.
5. Chụp màn hình thông báo xuất file thành công.

### Kết quả cần ghi
- Tên file CSV, số dòng, các cột có trong file.""",
            "hint": "Dòng app gửi có SOURCE = active_test; dòng nhận từ bus là chiều RX.",
        },
        {
            "title": "Kết thúc buổi: ngắt nguồn và 5S",
            "evidence_type": "none",
            "required_count": 0,
            "instruction": """### Chuẩn đầu ra: CĐR5.1, CĐR5.3
Trong bước này: kết thúc an toàn, trả bench về trạng thái ban đầu.

### Các bước
1. Tắt mọi icon đang bật trong Active Test.
2. Chìa khóa về **OFF**, rút cáp USB OTG.
3. Ngắt nguồn bench.
4. Thu dọn dây, cáp về vị trí; vệ sinh bàn (5S).

### Kết quả cần ghi
- Checklist kết thúc đã đủ 4 mục.""",
            "hint": "Luôn ngắt nguồn trước khi tháo bất kỳ giắc nào.",
        },
    ],
    "pre": [
        {
            "text": "Bus CAN của bench IPC + BCM Ford Ranger chạy ở tốc độ nào?",
            "options": {"A": "125 kbps", "B": "250 kbps", "C": "500 kbps", "D": "1 Mbps"},
            "answer": "C", "lo": "CĐR01",
            "hint": "Bench dùng CAN 500 kbps, ID 11-bit; app đặt 500 kbps khi kết nối.",
        },
        {
            "text": "Trong chuỗi VCI, linh kiện nào là bộ điều khiển CAN, giao tiếp với STM32 qua SPI?",
            "options": {"A": "MCP2515", "B": "CP2102", "C": "Tablet", "D": "Cụm chìa khóa"},
            "answer": "A", "lo": "CĐR02",
            "hint": "CP2102 chuyển USB ↔ UART; MCP2515 là CAN controller nối với STM32 qua SPI.",
        },
        {
            "text": "Ở trạng thái lặn (recessive), điện áp CAN-H và CAN-L xấp xỉ bao nhiêu?",
            "options": {"A": "CAN-H 5 V, CAN-L 0 V", "B": "Cả hai khoảng 2,5 V", "C": "Cả hai 12 V", "D": "CAN-H 3,5 V, CAN-L 1,5 V"},
            "answer": "B", "lo": "CĐR01",
            "hint": "Recessive: cả hai ~2,5 V (chênh lệch ~0). Dominant: CAN-H ~3,5 V, CAN-L ~1,5 V.",
        },
        {
            "text": "Trước khi cấp nguồn bench, thao tác an toàn đúng là gì?",
            "options": {"A": "Cấp nguồn rồi mới kiểm tra đèn VCI", "B": "Vặn nguồn lên 18 V để bench chắc chắn đủ điện", "C": "Tháo giắc IPC khi đang có điện để kiểm tra", "D": "Đọc điện áp trên màn hình nguồn và kiểm tra đúng cực 12 V"},
            "answer": "D", "lo": "CĐR05",
            "hint": "Đảo cực 12 V có thể làm hỏng BCM/IPC ngay — phải kiểm tra trước khi cấp nguồn.",
        },
        {
            "text": "Một CAN ID có DELAY giữa 2 frame liên tiếp luôn khoảng 100 ms. ID này phát bao nhiêu frame mỗi giây?",
            "options": {"A": "Khoảng 1", "B": "Khoảng 100", "C": "Khoảng 10", "D": "Không xác định được"},
            "answer": "C", "lo": "CĐR01",
            "hint": "Số frame/giây ≈ 1000 / chu kỳ (ms) = 1000 / 100 = 10.",
        },
    ],
    "post": [
        {
            "text": "Trong Raw Monitor, chọn filter ▼ RESPONSE thì bạn đang xem frame nào?",
            "options": {"A": "Frame do app gửi xuống bus", "B": "Frame VCI nhận được từ bus", "C": "Chỉ frame lỗi", "D": "Chỉ frame wake-up"},
            "answer": "B", "lo": "CĐR02",
            "hint": "▼ RESPONSE = RX, nhận từ bus; ▲ REQUEST = TX, app gửi.",
        },
        {
            "text": "Bật icon Bật tắt taplo trong Active Test, filter ▲ REQUEST thấy 0x3B3 với DELAY khoảng 10 ms. Tốc độ phát của ID này xấp xỉ?",
            "options": {"A": "100 frame/s", "B": "10 frame/s", "C": "1 frame/s", "D": "1000 frame/s"},
            "answer": "A", "lo": "CĐR01",
            "hint": "App gửi lặp mỗi 10 ms → 1000 / 10 = 100 frame/s.",
        },
        {
            "text": "Raw Monitor báo USB CONNECTED nhưng ▼ RESPONSE không có frame nào khi chìa ON. Cần kiểm tra gì trước?",
            "options": {"A": "Cài lại app", "B": "Thay tablet khác", "C": "Đổi sang màn hình OBD", "D": "Tốc độ CAN 500 kbps và giắc CAN-H/CAN-L tại VCI"},
            "answer": "D", "lo": "CĐR01",
            "hint": "Có USB nghĩa là tablet–VCI ổn; mất frame thường do sai tốc độ hoặc dây CAN.",
        },
        {
            "text": "Khi chìa khóa OFF, số frame/s và UNIQUE IDs giảm rõ so với ON. Giải thích hợp lý nhất?",
            "options": {"A": "VCI bị hỏng khi chìa OFF", "B": "Bus đổi sang 125 kbps", "C": "Các ECU ngừng hoặc giảm phát frame khi không có nguồn ON/ở chế độ ngủ", "D": "App tự xóa frame"},
            "answer": "C", "lo": "CĐR01",
            "hint": "ECU thân xe giảm giao tiếp hoặc ngủ khi chìa OFF để tiết kiệm điện.",
        },
        {
            "text": "Trong file CSV xuất từ Raw Monitor, cột nào giúp tách frame app gửi khỏi frame nhận từ bus?",
            "options": {"A": "DLC", "B": "DIRECTION / SOURCE", "C": "Timestamp", "D": "CAN ID"},
            "answer": "B", "lo": "CĐR01",
            "hint": "DIRECTION cho biết TX/RX; SOURCE = active_test với frame do Active Test gửi.",
        },
    ],
    "report": [
        {
            "type": "free_text",
            "text": "Bảng thông số mạng CAN quan sát được: so sánh chìa OFF / ON (FRAMES, RATE, UNIQUE IDs) và 5 CAN ID chính (chu kỳ ms, frame/s, byte thay đổi). Nhận xét kết quả. (CĐR01, CĐR04)",
            "hint": "Chỉ ghi số liệu nhóm đo thật trên bench.",
        },
        {
            "type": "image_upload",
            "text": "Ảnh màn hình nguồn bench (điện áp 12 V) và chỗ đấu dây đỏ/đen ở cọc nguồn trước khi cấp điện, ghi giá trị đọc được. (CĐR05)",
            "hint": "Ảnh rõ số trên màn hình nguồn và hai cọc (+)/(−).",
        },
        {
            "type": "image_upload",
            "text": "Sơ đồ khối chuỗi thiết bị chẩn đoán: tablet → CP2102 → STM32 → MCP2515 → bus CAN (IPC, BCM, chìa khóa), ghi chuẩn giao tiếp từng đoạn. (CĐR04, CĐR02)",
            "hint": "Vẽ tay hoặc vẽ máy, ghi USB / UART / SPI / CAN trên từng mũi tên.",
        },
        {
            "type": "free_text",
            "text": "Phân công công việc trong nhóm (ai đo, ai thao tác app, ai ghi số liệu) và các điểm an toàn nhóm đã thực hiện. (CĐR03, CĐR05)",
            "hint": "Ghi họ tên và vai trò từng thành viên có mặt.",
        },
    ],
}
