LAB = {
    "code": "LAB-02",
    "order": 2,
    "title": "Kiểm tra đèn báo trên cụm đồng hồ bằng Active Test",
    "pre_threshold": 60,
    "description": """### Mục tiêu (L.O.2, L.O.6 · Ch.4.5, Ch.5)
- **L.O.6**: dùng Active Test để điều khiển trực tiếp đèn báo trên cụm đồng hồ (IPC).
- **L.O.2**: kiểm tra chức năng từng đèn báo, đọc frame ON/OFF, xác định byte/bit điều khiển; dùng kết quả để khoanh vùng lỗi đèn báo.
- **Ch.5**: kiểm tra đèn báo trong bảo dưỡng định kỳ (bulb check khi bật khóa).

### Thiết bị
- Bench Ford Ranger: IPC + BCM + cụm chìa khóa
- VCI STM32 + MCP2515, tablet chạy app BK Diagnostic (Active Test, Raw Monitor)

### Thời lượng
5 tiết: Pre-quiz → Lý thuyết nền → Thực hành → Post-quiz → Báo cáo nhóm""",
    "steps": [
        {
            "title": "Lý thuyết nền",
            "evidence_type": "none",
            "required_count": 0,
            "instruction": """### Mục tiêu (L.O.2, L.O.6)
Hiểu Active Test là gì và cách dùng nó để kiểm tra đèn báo.

### Đèn báo trên cụm đồng hồ
- Trên xe, các ECU (động cơ, ABS, túi khí…) gửi trạng thái qua CAN; **IPC** đọc frame và bật/tắt đèn báo tương ứng.
- **Bulb check** (Ch.5): khi bật khóa ON, các đèn cảnh báo sáng vài giây rồi tắt để tự kiểm tra. Đèn không sáng lúc này = hỏng đèn/mạch hiển thị, làm che giấu lỗi thật → phải sửa.

### Active Test trên bench
- Bench không có ECU động cơ/ABS thật. App **phát thay** frame broadcast của các ECU đó để điều khiển đèn trên IPC.
- Bấm icon → app gửi **frame ON lặp mỗi 10 ms**. Bấm lại → bỏ bit của đèn đó; app vẫn gửi **frame OFF mỗi 10 ms** để giữ đèn tắt.
- Xi-nhan / Hazard: bit nháy luân phiên **500 ms** (sáng 500 ms, tắt 500 ms), frame vẫn gửi mỗi 10 ms.
- Mọi frame Active Test hiện trong Raw Monitor với filter **▲ REQUEST** (SOURCE = active_test).

### Ý nghĩa chẩn đoán
- Active Test bật được đèn → **IPC và đèn tốt**; nếu trên xe đèn không sáng thì lỗi nằm ở phía cảm biến / ECU gửi / mạng.
- Active Test không bật được đèn (frame đã gửi đúng) → nghi **IPC hoặc đèn**.

### Đọc frame ON/OFF
- Mỗi frame 8 byte B0…B7. So sánh frame ON và OFF để tìm **byte thay đổi**, rồi đổi sang nhị phân để biết **bit** điều khiển.
- Ví dụ Check Engine (0x421): ON 0C 4A 06 12 00 50 00 02, OFF 00 4A 06 12 00 50 00 02 → chỉ **B0** đổi 0x0C → 0x00 (bit 2 và bit 3).
- Nhiều đèn cùng CAN ID được **gộp vào 1 frame**: ESP (B5 = 50) + ABS (B6 = 80) trên 0x416 → **40 00 02 12 00 50 80 02**.""",
            "hint": "Nắm chắc: ON lặp 10 ms, OFF vẫn gửi 10 ms, xi-nhan nháy 500 ms, đèn cùng ID được gộp frame.",
        },
        {
            "title": "Đánh thức cụm đồng hồ (wake-up)",
            "evidence_type": "active_test",
            "required_count": 1,
            "instruction": """### Mục tiêu (L.O.6)
Đưa IPC về trạng thái hoạt động trước khi kiểm tra đèn.

### Các bước
1. Cấp nguồn bench, chìa khóa **ON**, kết nối USB (app tự gửi chuỗi 22 frame wake-up khi vừa kết nối).
2. Quan sát IPC: đèn nền, kim, đèn báo có thực hiện bulb check không.
3. Mở **Active Test**, bấm icon **Bật tắt taplo** để bật.
4. Ghi lại thay đổi trên IPC.

### Kết quả cần ghi
- Đèn nào sáng trong lúc bulb check (nếu có).
- Trạng thái IPC trước và sau khi bật Bật tắt taplo.""",
            "hint": "IPC không sáng: kiểm tra USB CONNECTED và chìa khóa ON, rồi rút cắm lại USB để gửi lại wake-up.",
        },
        {
            "title": "Bật/tắt từng đèn cảnh báo",
            "evidence_type": "active_test",
            "required_count": 6,
            "instruction": """### Mục tiêu (L.O.2)
Kiểm tra chức năng ít nhất **6 đèn cảnh báo** trên IPC.

### Các bước
1. Lần lượt bật rồi tắt từng đèn (mỗi đèn 2 lần bấm): **Check Engine, ABS, ESP, Túi khí (Airbag), Cảnh báo phanh, Áp suất lốp (TPMS)**. Có thể thêm Cảnh báo chống trơn trượt, đèn pha, sương mù.
2. Mỗi lần chỉ bật **1 đèn**, xác nhận đèn sáng đúng vị trí trên IPC rồi tắt.
3. Ghi kết quả Đạt / Không đạt cho từng đèn.

### Kết quả cần ghi
- Bảng: tên đèn, CAN ID, sáng đúng (Đạt/Không), tắt đúng (Đạt/Không).""",
            "hint": "Bằng chứng chỉ đếm lần BẬT icon (tắt không tính): bật đủ 6 đèn khác nhau là đạt.",
        },
        {
            "title": "Quan sát frame Active Test trong Raw Monitor",
            "evidence_type": "raw_frames",
            "required_count": 200,
            "instruction": """### Mục tiêu (L.O.6)
Thấy frame app gửi khi một đèn đang bật.

### Các bước
1. Trong Active Test bật đèn **Check Engine** (0x421).
2. Mở Raw Monitor, filter **▲ REQUEST**, bấm **CLEAR**.
3. Quan sát 0x421: dữ liệu 8 byte và cột **DELAY** (khoảng 10 ms).
4. Trong panel lab bấm **Ghi N giây**, chọn **5 giây**.
5. Quay lại Active Test, tắt Check Engine; xem lại Raw Monitor: 0x421 vẫn được gửi nhưng là frame OFF.

### Kết quả cần ghi
- Frame 0x421 lúc ON và lúc OFF (8 byte hex).
- Chu kỳ gửi đo được (ms).""",
            "hint": "App gửi ~100 frame/s mỗi CAN ID, 5 giây là đủ 200 frame.",
        },
        {
            "title": "Xác định byte và bit điều khiển từng đèn",
            "evidence_type": "screenshot",
            "required_count": 1,
            "instruction": """### Mục tiêu (L.O.2)
Tìm byte/bit điều khiển của mỗi đèn đã kiểm tra.

### Các bước
1. Với mỗi đèn ở bước 3: bật đèn, đọc frame ON trong Raw Monitor (▲ REQUEST); tắt đèn, đọc frame OFF.
2. So sánh 8 byte, đánh dấu byte khác nhau.
3. Đổi byte khác nhau sang nhị phân, xác định bit nào đổi.
4. Chụp màn hình Raw Monitor lúc 1 đèn đang ON.

### Kết quả cần ghi
- Bảng: tên đèn, CAN ID, frame ON, frame OFF, byte thay đổi, bit thay đổi.
- Đèn nào dùng chung CAN ID với nhau?""",
            "hint": "Ví dụ ABS 0x416: B6 đổi 0x80 → 0x00 = bit 7. Đèn dùng chung 0x416: ESP, ABS, chống trơn trượt.",
        },
        {
            "title": "Frame gộp nhiều đèn cùng CAN ID",
            "evidence_type": "active_test",
            "required_count": 2,
            "instruction": """### Mục tiêu (L.O.2)
Kiểm chứng cách nhiều đèn cùng CAN ID được gộp trong 1 frame.

### Các bước
1. Tắt hết đèn. Bật **ESP**, rồi bật thêm **ABS**.
2. Trong Raw Monitor (▲ REQUEST) đọc frame 0x416.
3. So sánh với giá trị dự đoán **40 00 02 12 00 50 80 02**.
4. Xác nhận cả 2 đèn đều sáng trên IPC. Sau đó tắt cả 2.

### Kết quả cần ghi
- Frame 0x416 đo được khi bật cả ESP + ABS, có khớp dự đoán không.
- Giải thích vì sao 2 đèn không ghi đè nhau.""",
            "hint": "Nền = frame OFF; mỗi đèn chỉ ghi các bit của riêng nó (ESP: B5 = 50, ABS: B6 = 80).",
        },
        {
            "title": "Xi-nhan và đèn cảnh báo nguy hiểm",
            "evidence_type": "raw_frames",
            "required_count": 200,
            "instruction": """### Mục tiêu (L.O.2)
Quan sát tín hiệu nháy của xi-nhan trên CAN.

### Các bước
1. Trong Active Test bật **Xi-nhan trái**. Quan sát IPC nháy.
2. Raw Monitor filter ▲ REQUEST, theo dõi **0x3B2**: frame đổi luân phiên giữa ON và OFF.
3. Trong panel lab bấm **Ghi N giây**, chọn **5 giây**.
4. Tắt xi-nhan trái; lặp lại nhanh với **Xi-nhan phải** và **Hazard**, quan sát. Tắt hết.

### Kết quả cần ghi
- Frame 0x3B2 lúc sáng và lúc tắt của xi-nhan trái.
- Chu kỳ nháy (ms) và tần số (Hz).""",
            "hint": "Sáng 500 ms + tắt 500 ms = 1 chu kỳ 1 s (1 Hz). Frame vẫn gửi mỗi 10 ms.",
        },
        {
            "title": "Kết thúc: tắt toàn bộ và kết luận",
            "evidence_type": "screenshot",
            "required_count": 1,
            "instruction": """### Mục tiêu (L.O.2 · Ch.5)
Đưa IPC về trạng thái không lỗi và kết luận kết quả kiểm tra.

### Các bước
1. Tắt mọi icon trong Active Test. Xác nhận IPC không còn đèn cảnh báo nào do app bật.
2. Chụp màn hình Active Test (tất cả icon đã tắt).
3. Chìa khóa OFF, rút USB, ngắt nguồn, dọn bàn (5S).

### Kết quả cần ghi
- Kết luận: các đèn đã kiểm tra Đạt / Không đạt.
- Nếu một đèn không sáng khi Active Test: lỗi nghi ở đâu?""",
            "hint": "Active Test gửi đúng frame mà đèn không sáng → nghi IPC/đèn.",
        },
    ],
    "pre": [
        {
            "text": "Trên bench, Active Test làm sáng đèn báo trên IPC bằng cách nào?",
            "options": {"A": "Đọc mã lỗi OBD-II từ BCM", "B": "App phát thay frame broadcast của ECU tương ứng lên bus CAN", "C": "Cấp điện trực tiếp vào bóng đèn", "D": "Ghi lại firmware IPC"},
            "answer": "B",
            "hint": "Bench không có ECU động cơ/ABS; app phát frame broadcast thay chúng.",
        },
        {
            "text": "Active Test bật được đèn ABS trên IPC bình thường, nhưng trên xe thật đèn ABS không bao giờ sáng khi có lỗi ABS. Lỗi nhiều khả năng nằm ở đâu?",
            "options": {"A": "Bóng đèn ABS trên IPC", "B": "Phần mềm Active Test", "C": "Phía ECU ABS / cảm biến / mạng gửi tín hiệu", "D": "Nguồn tablet"},
            "answer": "C",
            "hint": "Active Test chứng minh IPC + đèn tốt → khoanh vùng lỗi về phía nguồn tín hiệu.",
        },
        {
            "text": "Bulb check khi bật khóa ON có mục đích gì trong bảo dưỡng?",
            "options": {"A": "Xóa mã lỗi", "B": "Hiệu chuẩn kim đồng hồ", "C": "Sạc ắc quy", "D": "Tự kiểm tra đèn cảnh báo còn hoạt động, tránh che giấu lỗi thật"},
            "answer": "D",
            "hint": "Đèn không sáng khi bulb check = hỏng đèn/mạch, lỗi thật sẽ không được báo.",
        },
        {
            "text": "Byte B0 của frame Check Engine đổi từ 0x0C (ON) sang 0x00 (OFF). Những bit nào thay đổi?",
            "options": {"A": "Bit 2 và bit 3", "B": "Bit 0 và bit 1", "C": "Bit 4 và bit 5", "D": "Bit 7"},
            "answer": "A",
            "hint": "0x0C = 0000 1100b → bit 2 và bit 3.",
        },
        {
            "text": "Khi bật 1 đèn bằng Active Test, app gửi frame ON như thế nào?",
            "options": {"A": "Gửi 1 lần duy nhất", "B": "Gửi mỗi 1 giây", "C": "Lặp liên tục mỗi 10 ms cho đến khi bấm tắt", "D": "Chỉ gửi khi IPC hỏi"},
            "answer": "C",
            "hint": "Frame broadcast được phát định kỳ; app lặp 10 ms để IPC giữ trạng thái.",
        },
    ],
    "post": [
        {
            "text": "Bật ESP rồi bật thêm ABS. Frame 0x416 trong Raw Monitor là gì?",
            "options": {"A": "40 00 02 12 00 50 00 02", "B": "40 00 02 12 00 00 80 02", "C": "40 00 02 12 00 00 00 02", "D": "40 00 02 12 00 50 80 02"},
            "answer": "D",
            "hint": "Frame gộp: ESP ghi B5 = 50, ABS ghi B6 = 80 trên cùng nền OFF.",
        },
        {
            "text": "Đèn Túi khí (0x04C): ON 40 AF FF 12 00 50 00 02, OFF 00 AF FF 12 00 50 00 02. Byte nào điều khiển đèn?",
            "options": {"A": "B0", "B": "B1", "C": "B5", "D": "B7"},
            "answer": "A",
            "hint": "Chỉ B0 khác nhau (0x40 ↔ 0x00).",
        },
        {
            "text": "Xi-nhan trái đang bật. Chu kỳ nháy quan sát được là bao nhiêu?",
            "options": {"A": "10 ms", "B": "Khoảng 1 s (sáng 500 ms, tắt 500 ms)", "C": "100 ms", "D": "5 s"},
            "answer": "B",
            "hint": "Bit nháy đổi mỗi 500 ms; frame vẫn gửi mỗi 10 ms.",
        },
        {
            "text": "Đã tắt hết đèn trên 0x416 nhưng Raw Monitor (▲ REQUEST) vẫn thấy 0x416 gửi mỗi 10 ms. Điều này là gì?",
            "options": {"A": "Lỗi app, phải khởi động lại", "B": "BCM đang phát 0x416", "C": "Bình thường: app tiếp tục gửi frame OFF để giữ đèn tắt", "D": "VCI bị kẹt bộ đệm"},
            "answer": "C",
            "hint": "Sau khi tắt hết icon trên 1 ID, app vẫn gửi frame OFF mỗi 10 ms.",
        },
        {
            "text": "Active Test gửi đúng frame bật đèn Cảnh báo phanh (thấy trong ▲ REQUEST) nhưng đèn trên IPC không sáng, các đèn khác vẫn sáng. Kết luận hợp lý?",
            "options": {"A": "Nghi đèn/mạch hiển thị của đèn đó trên IPC", "B": "Bus CAN đứt", "C": "Sai tốc độ CAN", "D": "Tablet hỏng"},
            "answer": "A",
            "hint": "Các đèn khác sáng → bus và tốc độ ổn; chỉ 1 đèn lỗi → khoanh vùng tại IPC/đèn đó.",
        },
    ],
    "report": [
        {
            "type": "free_text",
            "text": "Bảng kết quả kiểm tra đèn báo: tên đèn, CAN ID, frame ON, frame OFF, byte/bit thay đổi, Đạt/Không đạt. Kết luận tình trạng cụm đồng hồ. (L.O.2, L.O.4)",
            "hint": "Tối thiểu 6 đèn; chỉ ghi số liệu nhóm đo được.",
        },
        {
            "type": "image_upload",
            "text": "Ảnh IPC khi bật đồng thời ESP + ABS, kèm ảnh Raw Monitor hiện frame 0x416 tương ứng. (L.O.6)",
            "hint": "Ảnh rõ cả 2 đèn trên cụm đồng hồ.",
        },
        {
            "type": "image_upload",
            "text": "Lưu đồ chẩn đoán: \"Đèn cảnh báo không sáng khi bulb check\" — dùng Active Test để khoanh vùng lỗi giữa IPC/đèn và phía ECU/cảm biến/mạng. (L.O.1, L.O.4)",
            "hint": "Có điểm quyết định: Active Test bật được đèn? Có → kiểm tra phía tín hiệu; Không → kiểm tra IPC/đèn.",
        },
        {
            "type": "free_text",
            "text": "Phân công trong nhóm (thao tác Active Test, đọc Raw Monitor, ghi bảng, kiểm tra IPC) và đánh giá mức đóng góp của từng thành viên. (L.O.3)",
            "hint": "Ghi họ tên và vai trò từng thành viên có mặt.",
        },
    ],
}
