"""Bài 2 — gộp LAB-02 (đèn báo) và LAB-04 cũ (tín hiệu thân xe), 2026-12-13. Bản cũ: _old/lab02.py, _old/lab04.py."""
LAB = {
    "code": "LAB-02",
    "order": 2,
    "title": "Đèn báo và tín hiệu thân xe trên cụm đồng hồ — kiểm tra bằng Active Test",
    "pre_threshold": 60,
    "description": """### Chuẩn đầu ra
- **CĐR01** – Đo, kiểm tra được tín hiệu điện áp của các cảm biến/phần tử chấp hành và thông số vận hành của động cơ. Trong bài này: kiểm tra chức năng đèn báo trên cụm đồng hồ (IPC); đọc frame ON/OFF, giải mã byte/bit của đèn, cửa, cần số, nút điều hướng; đo chu kỳ nháy xi-nhan; kết luận tình trạng IPC. Ứng với CĐR1.2, CĐR1.4, CĐR1.5, CĐR1.9, CĐR1.10.
- **CĐR02** – Sử dụng an toàn, đúng kỹ thuật các dụng cụ/thiết bị đo. Trong bài này: dùng đúng Active Test, Raw Monitor và Frame Composer; nêu nguyên tắc an toàn khi gửi frame CAN. Ứng với CĐR2.1, CĐR2.2.
- **CĐR03** – Cải thiện khả năng làm việc nhóm. Trong bài này: làm việc theo nhóm 3 vai gồm thao tác, quan sát IPC, ghi bảng. Ứng với CĐR3.1, CĐR3.2.
- **CĐR04** – Viết được một bài báo cáo thí nghiệm hoàn chỉnh. Trong bài này: nộp báo cáo có số liệu và nhận xét. Ứng với CĐR4.1, CĐR4.3.
- **CĐR05** – Tuân thủ các quy định đặt ra khi thực hiện thí nghiệm. Trong bài này: tuân thủ nội quy phòng thí nghiệm và nguyên tắc an toàn khi gửi frame. Ứng với CĐR5.2, CĐR5.3.

### Thiết bị
- Bench Ford Ranger: IPC + BCM + cụm chìa khóa
- VCI STM32 + MCP2515, tablet chạy app BK Diagnostic (Active Test, Raw Monitor, Frame Composer)

### Thời lượng (3,5 giờ, kể cả chuẩn bị)
Chuẩn bị bench 15' → Pre-quiz 15' → Lý thuyết 20' → Thực hành 2 h → Post-quiz 15' → Báo cáo nhóm 25'""",
    "steps": [
        {
            "title": "Lý thuyết nền — Active Test, bit-field và frame gộp",
            "evidence_type": "none",
            "required_count": 0,
            "instruction": """### Chuẩn đầu ra: CĐR1.2, CĐR1.9, CĐR2.1
Trong bước này: hiểu cách Active Test điều khiển IPC và cách đọc trạng thái từ từng bit trong frame CAN.

### Đèn báo và bulb check
- Trên xe, các ECU (động cơ, ABS, túi khí…) gửi trạng thái qua CAN; **IPC** đọc frame và bật/tắt đèn báo tương ứng.
- **Bulb check**: khi bật khóa ON, các đèn cảnh báo sáng vài giây rồi tắt. Đèn không sáng lúc này = hỏng đèn/mạch hiển thị, lỗi thật sẽ bị che giấu.

### Active Test trên bench
- Bench không có ECU động cơ/ABS thật. App **phát thay** frame broadcast của các ECU đó.
- Bấm icon → app gửi **frame ON lặp mỗi 10 ms**. Bấm lại → app vẫn gửi **frame OFF mỗi 10 ms** để giữ đèn tắt.
- Xi-nhan / hazard (0x3B2): bit đèn đổi luân phiên **500 ms**, frame vẫn gửi mỗi 10 ms.
- Cần số (0x171) gửi lặp mỗi 100 ms. Nút điều hướng (0x081): PRESS, sau 100 ms gửi RELEASE (toàn 00).
- Mọi frame Active Test hiện trong Raw Monitor với filter **▲ REQUEST**.

### Bit-field
- 1 byte = 8 bit (bit 0 … bit 7), mỗi bit có thể là 1 cờ bật/tắt. Ví dụ 0x21 = 0010 0001 → bit 5 và bit 0.
- Check Engine (0x421): ON 0C 4A 06 12 00 50 00 02, OFF 00 4A 06 12 00 50 00 02 → chỉ **B0** đổi (bit 2 và bit 3).
- Cửa (0x3B3) nền: 44 88 C0 0C E6 00 00 00. Cần số (0x171): B0 = 36, **B1** = P 00 · R 20 · N 40 · D 60 · S 80.
- Nút điều hướng (0x081): bit 0 DOWN, 1 LEFT, 2 RIGHT, 3 UP, 4 OK, đặt ở **cả B0 và B2**.

### Frame gộp
- Nhiều tín hiệu cùng 1 CAN ID được gửi trong **1 frame**: app lấy frame OFF làm nền rồi OR thêm bit của từng tín hiệu.
- Ví dụ ESP + ABS (0x416): 40 00 02 12 00 50 80 02.

### Ý nghĩa chẩn đoán và an toàn
- Active Test bật được đèn → IPC và đèn tốt; lỗi trên xe nằm ở phía cảm biến / ECU gửi / mạng.
- Frame gửi đúng mà đèn không sáng → nghi IPC hoặc đèn.
- **Không gửi frame chưa hiểu ý nghĩa** lên xe thật. Bench chỉ dùng cho học tập.""",
            "hint": "Tập đổi nhanh hex ↔ nhị phân; các bước sau dùng liên tục.",
        },
        {
            "title": "Chuẩn bị: an toàn, wake-up và ghi frame nền",
            "evidence_type": "screenshot",
            "required_count": 1,
            "instruction": """### Chuẩn đầu ra: CĐR2.2, CĐR3.1, CĐR5.3
### Các bước
1. Kiểm tra bench theo checklist an toàn; phân vai: 1 người thao tác, 1 người quan sát IPC, 1 người ghi bảng.
2. Chìa khóa **ON**, cắm USB (app tự gửi chuỗi wake-up). Ghi lại các đèn sáng trong lúc bulb check.
3. Mở **Active Test**, bấm **Bật tắt taplo**; ghi trạng thái IPC trước và sau.
4. Mở **Raw Monitor**, filter **▲ REQUEST**, bấm **CLEAR**. Bật rồi tắt 1 nút cửa để app bắt đầu gửi 0x3B3.

### Kết quả cần ghi
- Danh sách đèn sáng khi bulb check.
- Chụp màn hình Raw Monitor có frame nền 0x3B3 (tất cả cửa đóng).""",
            "hint": "IPC không sáng: kiểm tra USB CONNECTED và chìa khóa ON, rút cắm lại USB để gửi lại wake-up.",
        },
        {
            "title": "Kiểm tra 6 đèn cảnh báo",
            "evidence_type": "active_test",
            "required_count": 6,
            "instruction": """### Chuẩn đầu ra: CĐR1.5, CĐR1.10
### Các bước
1. Lần lượt bật rồi tắt: **Check Engine, ABS, ESP, Túi khí, Cảnh báo phanh, Áp suất lốp (TPMS)**. Mỗi lần chỉ bật **1 đèn**.
2. Xác nhận đèn sáng đúng vị trí trên IPC rồi tắt.
3. Với mỗi đèn, đọc frame ON và frame OFF trong Raw Monitor (▲ REQUEST); đánh dấu byte khác nhau, đổi sang nhị phân, tìm bit đổi.

### Kết quả cần ghi
- Bảng: tên đèn | CAN ID | frame ON | frame OFF | byte/bit đổi | sáng đúng | tắt đúng.
- Đèn nào dùng chung CAN ID?""",
            "hint": "Bằng chứng chỉ đếm lần BẬT icon. Ví dụ ABS 0x416: B6 đổi 0x80 → 0x00 = bit 7.",
        },
        {
            "title": "Đo chu kỳ gửi frame Active Test",
            "evidence_type": "raw_frames",
            "required_count": 200,
            "instruction": """### Chuẩn đầu ra: CĐR1.9, CĐR2.1
### Các bước
1. Bật **Check Engine** (0x421). Raw Monitor filter ▲ REQUEST, bấm **CLEAR**.
2. Trong panel lab bấm **Ghi N giây**, chọn **5 giây**.
3. Đọc cột **DELAY** của 0x421 ở 10 dòng liên tiếp; tính trung bình, giá trị nhỏ nhất, lớn nhất.
4. Tắt Check Engine; xác nhận 0x421 vẫn được gửi nhưng là frame OFF.

### Kết quả cần ghi
- Bảng 10 giá trị DELAY (ms), trung bình, sai lệch so với 10 ms danh định.
- Số frame 0x421 ghi được trong 5 giây, so với số lý thuyết (500).""",
            "hint": "App gửi ~100 frame/s mỗi CAN ID; 5 giây đủ 200 frame.",
        },
        {
            "title": "Frame gộp: đèn ESP + ABS và cửa xe",
            "evidence_type": "active_test",
            "required_count": 6,
            "instruction": """### Chuẩn đầu ra: CĐR1.9, CĐR1.10
### Các bước
1. Tắt hết đèn. Bật **ESP**, rồi bật thêm **ABS**. Đọc 0x416, so với dự đoán 40 00 02 12 00 50 80 02. Tắt cả hai.
2. Lần lượt bật từng cửa (**tài, phụ, sau trái, sau phải**), mỗi lần 1 cửa; ghi B6, B7 của 0x3B3 so với frame nền.
3. Trên giấy **dự đoán** frame khi cửa tài + cửa phụ cùng mở, rồi khi cả 4 cửa cùng mở. Bật để kiểm chứng.
4. Tắt hết cửa, xác nhận 0x3B3 trở về frame nền.

### Kết quả cần ghi
- Bảng cửa: B6 (hex, nhị phân) | B7 (hex, nhị phân) | bit bật | hiển thị trên IPC.
- Frame dự đoán và frame đo được cho ESP+ABS, 2 cửa, 4 cửa; đúng/sai, giải thích.
- Bit nào xuất hiện ở mọi cửa? Nhóm đoán ý nghĩa của bit đó.""",
            "hint": "Gộp bit = OR từng byte: 0x11 OR 0x21 = 0x31.",
        },
        {
            "title": "Xi-nhan và hazard: đo chu kỳ nháy",
            "evidence_type": "raw_frames",
            "required_count": 300,
            "instruction": """### Chuẩn đầu ra: CĐR1.9, CĐR2.3
### Các bước
1. Bật **xi-nhan trái**. Bấm **Ghi N giây**, chọn **10 giây**.
2. Trong Raw Monitor theo dõi 0x3B2: frame gửi dày (DELAY ≈ 10 ms) nhưng nội dung đổi qua lại giữa 2 giá trị.
3. **EXPORT .CSV**; từ cột thời gian, đo 5 lần thời điểm nội dung đổi → chu kỳ sáng, chu kỳ tắt.
4. Tắt xi-nhan trái; lặp nhanh với xi-nhan phải và hazard, ghi frame ON của từng loại.

### Kết quả cần ghi
- Bảng 5 lần đo chu kỳ đổi trạng thái (ms), trung bình, sai số so với 500 ms.
- Tần số nháy (Hz). Frame ON của trái, phải, hazard; byte nào khác nhau.""",
            "hint": "Sáng 500 ms + tắt 500 ms = 1 chu kỳ 1 s (1 Hz).",
        },
        {
            "title": "Cần số và nút điều hướng: suy luận rồi kiểm chứng",
            "evidence_type": "active_test",
            "required_count": 9,
            "instruction": """### Chuẩn đầu ra: CĐR1.9, CĐR1.10, CĐR2.1
### Các bước
1. Trên ảnh cụm đồng hồ, bấm lần lượt **P, R, N, D, S**. Ghi frame 0x171, đổi B1 sang nhị phân, tìm quy luật.
2. Bấm **DOWN, LEFT, RIGHT, OK** (chưa bấm UP). Ghi frame PRESS 0x081 của từng nút.
3. Từ quy luật bit, **dự đoán frame PRESS của UP**.
4. Mở **Frame Composer**: ID 081, Data = frame UP dự đoán, **GỬI 1 LẦN**; ngay sau đó gửi 1 lần frame RELEASE (00 00 00 00 00 00 00 00). Menu IPC có chuyển như khi bấm UP không?
5. Bấm UP trong Active Test, so frame app gửi với frame dự đoán.

### Kết quả cần ghi
- Bảng số: số | frame 0x171 | B1 (hex, nhị phân) | hiển thị. Chu kỳ gửi 0x171 đo ở DELAY.
- Bảng nút: nút | frame PRESS | bit bật. Frame UP dự đoán và kết quả kiểm chứng.""",
            "hint": "DOWN = bit 0 → 01 00 01 00 …; UP = bit 3 → 0x08.",
        },
        {
            "title": "Hai nguồn cùng một CAN ID",
            "evidence_type": "screenshot",
            "required_count": 1,
            "instruction": """### Chuẩn đầu ra: CĐR1.10, CĐR5.3
### Các bước
1. Bật rồi tắt 1 nút cửa để app đang gửi frame nền 0x3B3 mỗi 10 ms.
2. **Frame Composer**: ID 3B3, Data = 44 88 C0 0C E6 00 00 11 (cửa tài mở), Interval 100 ms, bấm **LẶP LẠI**.
3. Quan sát cảnh báo cửa trên IPC: ổn định hay chập chờn? Trong Raw Monitor, 0x3B3 xen kẽ những nội dung nào?
4. Bấm **DỪNG**.

### Kết quả cần ghi
- Chụp màn hình Raw Monitor lúc hai nội dung 0x3B3 xen kẽ.
- Giải thích hiện tượng; liên hệ lỗi trên xe thật khi lắp thêm thiết bị gửi frame.""",
            "hint": "IPC dùng frame mới nhất nhận được — frame nào đến sau sẽ ghi đè.",
        },
        {
            "title": "Kết thúc: tắt toàn bộ, xuất dữ liệu và trả bench",
            "evidence_type": "screenshot",
            "required_count": 1,
            "instruction": """### Chuẩn đầu ra: CĐR4.1, CĐR5.1, CĐR5.3
### Các bước
1. Tắt mọi icon trong Active Test. Xác nhận IPC không còn đèn cảnh báo nào do app bật; chụp màn hình Active Test.
2. **EXPORT .CSV** dữ liệu Raw Monitor của buổi.
3. Chìa khóa OFF, rút USB, ngắt nguồn, dọn bàn (5S).

### Kết quả cần ghi
- Kết luận: các đèn và tín hiệu đã kiểm tra Đạt / Không đạt; tình trạng IPC.
- Nếu một đèn không sáng khi Active Test: lỗi nghi ở đâu?""",
            "hint": "Active Test gửi đúng frame mà đèn không sáng → nghi IPC/đèn.",
        },
    ],
    "pre": [
        {
            "text": "Trên bench, Active Test làm sáng đèn báo trên IPC bằng cách nào?",
            "options": {"A": "Đọc mã lỗi OBD-II từ BCM", "B": "App phát thay frame broadcast của ECU tương ứng lên bus CAN", "C": "Cấp điện trực tiếp vào bóng đèn", "D": "Ghi lại firmware IPC"},
            "answer": "B", "lo": "CĐR01",
            "hint": "Bench không có ECU động cơ/ABS; app phát frame broadcast thay chúng.",
        },
        {
            "text": "Active Test bật được đèn ABS trên IPC bình thường, nhưng trên xe thật đèn ABS không bao giờ sáng khi có lỗi ABS. Lỗi nhiều khả năng nằm ở đâu?",
            "options": {"A": "Bóng đèn ABS trên IPC", "B": "Phần mềm Active Test", "C": "Phía ECU ABS / cảm biến / mạng gửi tín hiệu", "D": "Nguồn tablet"},
            "answer": "C", "lo": "CĐR01",
            "hint": "Active Test chứng minh IPC + đèn tốt → khoanh vùng lỗi về phía nguồn tín hiệu.",
        },
        {
            "text": "Bulb check khi bật khóa ON có mục đích gì trong bảo dưỡng?",
            "options": {"A": "Xóa mã lỗi", "B": "Hiệu chuẩn kim đồng hồ", "C": "Sạc ắc quy", "D": "Tự kiểm tra đèn cảnh báo còn hoạt động, tránh che giấu lỗi thật"},
            "answer": "D", "lo": "CĐR01",
            "hint": "Đèn không sáng khi bulb check = hỏng đèn/mạch, lỗi thật sẽ không được báo.",
        },
        {
            "text": "Byte B0 của frame Check Engine đổi từ 0x0C (ON) sang 0x00 (OFF). Những bit nào thay đổi?",
            "options": {"A": "Bit 2 và bit 3", "B": "Bit 0 và bit 1", "C": "Bit 4 và bit 5", "D": "Bit 7"},
            "answer": "A", "lo": "CĐR01",
            "hint": "0x0C = 0000 1100b → bit 2 và bit 3.",
        },
        {
            "text": "Khi bật 1 đèn bằng Active Test, app gửi frame ON như thế nào?",
            "options": {"A": "Gửi 1 lần duy nhất", "B": "Gửi mỗi 1 giây", "C": "Lặp liên tục mỗi 10 ms cho đến khi bấm tắt", "D": "Chỉ gửi khi IPC hỏi"},
            "answer": "C", "lo": "CĐR01",
            "hint": "Frame broadcast được phát định kỳ; app lặp 10 ms để IPC giữ trạng thái.",
        },
    ],
    "post": [
        {
            "text": "Bật ESP rồi bật thêm ABS. Frame 0x416 trong Raw Monitor là gì?",
            "options": {"A": "40 00 02 12 00 50 00 02", "B": "40 00 02 12 00 00 80 02", "C": "40 00 02 12 00 00 00 02", "D": "40 00 02 12 00 50 80 02"},
            "answer": "D", "lo": "CĐR01",
            "hint": "Frame gộp: ESP ghi B5 = 50, ABS ghi B6 = 80 trên cùng nền OFF.",
        },
        {
            "text": "Đèn Túi khí (0x04C): ON 40 AF FF 12 00 50 00 02, OFF 00 AF FF 12 00 50 00 02. Byte nào điều khiển đèn?",
            "options": {"A": "B0", "B": "B1", "C": "B5", "D": "B7"},
            "answer": "A", "lo": "CĐR01",
            "hint": "Chỉ B0 khác nhau (0x40 ↔ 0x00).",
        },
        {
            "text": "Xi-nhan trái đang bật. Chu kỳ nháy quan sát được là bao nhiêu?",
            "options": {"A": "10 ms", "B": "Khoảng 1 s (sáng 500 ms, tắt 500 ms)", "C": "100 ms", "D": "5 s"},
            "answer": "B", "lo": "CĐR01",
            "hint": "Bit nháy đổi mỗi 500 ms; frame vẫn gửi mỗi 10 ms.",
        },
        {
            "text": "Đã tắt hết đèn trên 0x416 nhưng Raw Monitor (▲ REQUEST) vẫn thấy 0x416 gửi mỗi 10 ms. Điều này là gì?",
            "options": {"A": "Lỗi app, phải khởi động lại", "B": "BCM đang phát 0x416", "C": "Bình thường: app tiếp tục gửi frame OFF để giữ đèn tắt", "D": "VCI bị kẹt bộ đệm"},
            "answer": "C", "lo": "CĐR01",
            "hint": "Sau khi tắt hết icon trên 1 ID, app vẫn gửi frame OFF mỗi 10 ms.",
        },
        {
            "text": "Active Test gửi đúng frame bật đèn Cảnh báo phanh (thấy trong ▲ REQUEST) nhưng đèn trên IPC không sáng, các đèn khác vẫn sáng. Kết luận hợp lý?",
            "options": {"A": "Nghi đèn/mạch hiển thị của đèn đó trên IPC", "B": "Bus CAN đứt", "C": "Sai tốc độ CAN", "D": "Tablet hỏng"},
            "answer": "A", "lo": "CĐR01",
            "hint": "Các đèn khác sáng → bus và tốc độ ổn; chỉ 1 đèn lỗi → khoanh vùng tại IPC/đèn đó.",
        },
    ],
    "report": [
        {
            "type": "free_text",
            "text": "Bảng kết quả 6 đèn cảnh báo: tên đèn, CAN ID, frame ON, frame OFF, byte/bit thay đổi, Đạt/Không đạt. Viết 1 đoạn nhận xét tình trạng cụm đồng hồ. (CĐR01, CĐR04)",
            "hint": "Chỉ ghi số liệu nhóm đo được.",
        },
        {
            "type": "image_upload",
            "text": "Ảnh bảng giải mã bit-field: 4 cửa (B6, B7), cần số (B1), 5 nút điều hướng (B0/B2) — có cột hex, nhị phân và bit bật; kèm ảnh IPC khi bật ESP + ABS. (CĐR01)",
            "hint": "Mỗi bảng ghi rõ CAN ID.",
        },
        {
            "type": "free_text",
            "text": "Số liệu đo thời gian: chu kỳ gửi 0x421 (10 giá trị DELAY), chu kỳ nháy xi-nhan (5 lần đo), chu kỳ 0x171. Tính trung bình, sai số so với giá trị danh định và giải thích nguyên nhân sai lệch. (CĐR01, CĐR02)",
            "hint": "Sai lệch có thể do bộ đệm USB, thời điểm app ghi nhận frame, độ phân giải đồng hồ tablet.",
        },
        {
            "type": "free_text",
            "text": "Frame gộp và hai nguồn cùng 0x3B3: so sánh dự đoán với kết quả (ESP+ABS, 2 cửa, 4 cửa, nút UP); giải thích hiện tượng chập chờn và nêu 2 nguyên tắc an toàn khi gửi frame CAN trên xe thật. (CĐR01, CĐR05)",
            "hint": "Liên hệ thiết bị lắp thêm (camera, định vị…) trên xe thật.",
        },
        {
            "type": "free_text",
            "text": "Phân công trong nhóm (thao tác, quan sát IPC, ghi bảng) và tự đánh giá đóng góp của từng thành viên. (CĐR03)",
            "hint": "Ghi họ tên và vai trò từng thành viên có mặt.",
        },
    ],
}
