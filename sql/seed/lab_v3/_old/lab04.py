LAB = {
    "code": "LAB-04",
    "order": 4,
    "title": "Giải mã tín hiệu thân xe (cửa, đèn, cần số, điều hướng)",
    "pre_threshold": 60,
    "description": """### Mục tiêu (L.O.2, L.O.6 — Ch.4.5)
Sau buổi này, sinh viên có thể:
1. Giải mã tín hiệu dạng bit-field trong frame CAN (mỗi bit là 1 cờ trạng thái)
2. Giải thích frame gộp: nhiều tín hiệu cùng nằm trong 1 CAN ID
3. Suy luận frame cho trạng thái chưa thử, rồi kiểm chứng bằng Active Test và Frame Composer
4. Nêu nguyên tắc an toàn khi gửi frame lên mạng CAN của xe thật

### Thiết bị
- Bench IPC + BCM + cụm chìa khóa Ford Ranger, VCI (STM32 + MCP2515), tablet chạy app BK Diagnostic
- Màn hình **Active Test** (nút cửa, xi-nhan, cần số, nút điều hướng) và **Raw Monitor** (Frame Composer)

### Thời lượng
5 tiết: Pre-quiz 15' → Lý thuyết 20' → Thực hành 2,5 h → Post-quiz 30' → Báo cáo nhóm 30'""",
    "steps": [
        {
            "title": "Lý thuyết nền — bit-field và frame gộp",
            "evidence_type": "none",
            "required_count": 0,
            "instruction": """### Mục tiêu (L.O.2, L.O.6)
Đọc được trạng thái cửa, cần số, nút điều hướng từ các byte trong frame CAN.

### Bit-field
- 1 byte = 8 bit (bit 0 … bit 7). Mỗi bit có thể là 1 cờ bật/tắt
- Ví dụ 0x21 = 0010 0001 → bit 5 và bit 0 đang bật
- Đổi hex sang nhị phân từng nửa byte: 2 = 0010, 1 = 0001

### Tín hiệu trên bench
- **Cửa — CAN 0x3B3**, frame nền (tất cả cửa đóng): 44 88 C0 0C E6 00 00 00
- Cửa tài: B7 = 11 · cửa phụ: B7 = 21 · cửa sau trái: B6 = 01, B7 = 01 · cửa sau phải: B6 = 02, B7 = 01
- **Cần số — CAN 0x171**: B0 = 36, **B1** = P 00 · R 20 · N 40 · D 60 · S 80. App gửi lặp mỗi 100 ms
- **Nút điều hướng — CAN 0x081**: bit 0 DOWN, bit 1 LEFT, bit 2 RIGHT, bit 3 UP, bit 4 OK, đặt ở **cả B0 và B2**. Bấm → gửi PRESS, sau 100 ms gửi RELEASE (toàn 00)
- **Xi-nhan / hazard — CAN 0x3B2**: app gửi mỗi 10 ms, bit của đèn bật/tắt luân phiên mỗi 500 ms (nháy)

### Frame gộp
- Nhiều tín hiệu cùng 1 CAN ID được gửi trong **1 frame**. App lấy frame OFF làm nền, rồi bật thêm các bit khác nhau giữa ON và OFF của từng tín hiệu
- Ví dụ ESP + ABS (0x416): 40 00 02 12 00 50 80 02

### An toàn
- Trên xe thật, CAN nối nhiều ECU quan trọng. **Không gửi frame chưa hiểu ý nghĩa** lên xe thật. Bench này chỉ dùng cho học tập""",
            "hint": "Tập đổi nhanh hex ↔ nhị phân, các bước sau cần dùng liên tục.",
        },
        {
            "title": "Chuẩn bị: wake-up và ghi frame nền 0x3B3",
            "evidence_type": "screenshot",
            "required_count": 1,
            "instruction": """### Các bước
1. Kiểm tra bench theo checklist an toàn, chìa khóa ON, cắm USB — chờ cụm đồng hồ sáng sau wake-up
2. Mở **Raw Monitor**, chọn Filter **▲ REQUEST**
3. Mở **Active Test**, xác định vị trí các nút chữ ở đáy màn hình (cửa tài, cửa phụ, cửa sau trái, cửa sau phải, Hill descent), vùng cần số và nút ▲▼◀▶ OK trên ảnh cụm đồng hồ
4. Phân công: 1 người thao tác, 1 người quan sát cụm đồng hồ, 1 người ghi bảng bit

### Kết quả cần ghi
- Chụp màn hình Raw Monitor có frame 0x3B3 lúc tất cả cửa đóng (frame nền)""",
            "hint": "Nếu chưa thấy 0x3B3, bật rồi tắt 1 nút cửa để app bắt đầu gửi ID này.",
        },
        {
            "title": "Giải mã tín hiệu 4 cửa",
            "evidence_type": "active_test",
            "required_count": 4,
            "instruction": """### Các bước
1. Bật **cửa tài**, quan sát cụm đồng hồ và frame 0x3B3 trong Raw Monitor; tắt lại
2. Lặp lại lần lượt với cửa phụ, cửa sau trái, cửa sau phải (mỗi lần chỉ bật 1 cửa)
3. Với mỗi cửa, so frame ON với frame nền: byte nào đổi, đổi thành giá trị gì
4. Đổi byte đổi sang nhị phân, xác định bit nào bật

### Kết quả cần ghi
- Bảng: cửa | B6 (hex, nhị phân) | B7 (hex, nhị phân) | bit bật | hiển thị trên cụm đồng hồ
- Nhận xét: có bit nào xuất hiện ở **mọi** cửa không? Nhóm đoán bit đó có ý nghĩa gì?""",
            "hint": "11 = 0001 0001, 21 = 0010 0001: cả hai cùng có bit 0.",
        },
        {
            "title": "Frame gộp: dự đoán rồi kiểm chứng",
            "evidence_type": "active_test",
            "required_count": 2,
            "instruction": """### Các bước
1. Trên giấy, **dự đoán** frame 0x3B3 khi cửa tài và cửa phụ cùng mở (gộp bit của 2 cửa)
2. Bật cửa tài, rồi bật thêm cửa phụ. Đọc frame 0x3B3 trong Raw Monitor, so với dự đoán
3. Dự đoán tiếp frame khi **cả 4 cửa** cùng mở, rồi bật đủ 4 cửa để kiểm chứng
4. Tắt hết các cửa, xác nhận frame trở về frame nền

### Kết quả cần ghi
- Frame dự đoán và frame thực tế cho 2 trường hợp; đúng / sai, nếu sai giải thích vì sao
- Thông báo trên cụm đồng hồ khi nhiều cửa cùng mở""",
            "hint": "Gộp bit = phép OR từng byte: 0x11 OR 0x21 = 0x31.",
        },
        {
            "title": "Xi-nhan và hazard: đo chu kỳ nháy",
            "evidence_type": "raw_frames",
            "required_count": 300,
            "instruction": """### Các bước
1. Bật **xi-nhan trái** trong Active Test
2. Bấm **Ghi N giây** trong panel bước, chọn 10 giây
3. Trong Raw Monitor, theo dõi frame 0x3B2: frame gửi dày (cột DELAY khoảng 10 ms) nhưng nội dung đổi qua lại giữa 2 giá trị
4. Ước lượng chu kỳ nháy: sau bao lâu nội dung frame đổi một lần? So với nhịp đèn trên cụm đồng hồ
5. Tắt xi-nhan trái, lặp lại nhanh với xi-nhan phải và hazard, ghi frame ON của từng loại

### Kết quả cần ghi
- Chu kỳ gửi frame (ms) và chu kỳ đổi trạng thái (ms) đo được
- Frame ON của xi-nhan trái, phải, hazard; byte nào khác nhau giữa 3 trường hợp
- Bản ghi frame ≥ 300 frame""",
            "hint": "Có thể xuất CSV và xem cột thời gian để đo chính xác thời điểm nội dung đổi.",
        },
        {
            "title": "Cần số P – R – N – D – S",
            "evidence_type": "active_test",
            "required_count": 5,
            "instruction": """### Các bước
1. Trên ảnh cụm đồng hồ, bấm lần lượt **P, R, N, D, S**
2. Mỗi lần, quan sát chữ hiển thị trên cụm đồng hồ và frame 0x171 trong Raw Monitor
3. Đổi B1 sang nhị phân cho từng số; tìm quy luật (bit nào thay đổi theo số)
4. Quan sát cột DELAY: frame 0x171 được gửi lặp với chu kỳ bao nhiêu?

### Kết quả cần ghi
- Bảng: số | frame 0x171 | B1 (hex, nhị phân) | hiển thị trên cụm đồng hồ
- Chu kỳ gửi 0x171""",
            "hint": "20 = 0010 0000, 40 = 0100 0000, 60 = 0110 0000: giá trị số nằm ở các bit cao của B1.",
        },
        {
            "title": "Nút điều hướng: suy luận frame UP và kiểm chứng",
            "evidence_type": "active_test",
            "required_count": 4,
            "instruction": """### Các bước
1. Bấm lần lượt **DOWN, LEFT, RIGHT, OK** (chưa bấm UP). Ghi frame PRESS và RELEASE 0x081 của từng nút
2. Từ quy luật bit, **dự đoán frame PRESS của UP**
3. Mở **Frame Composer**: CAN ID = 081, Data = frame UP dự đoán, bấm **GỬI 1 LẦN**; ngay sau đó gửi 1 lần frame RELEASE (00 00 00 00 00 00 00 00)
4. Quan sát menu trên cụm đồng hồ có chuyển như khi bấm UP không
5. Bấm UP trong Active Test, so frame app gửi với frame dự đoán

### Kết quả cần ghi
- Bảng: nút | frame PRESS | bit bật
- Frame UP dự đoán, kết quả gửi bằng Frame Composer, frame UP của app; khoảng cách PRESS → RELEASE đo ở cột DELAY""",
            "hint": "DOWN = bit 0 → 01 00 01 00 …; UP = bit 3 → giá trị 0x08.",
        },
        {
            "title": "Hai nguồn cùng một CAN ID — quan sát xung đột và xuất dữ liệu",
            "evidence_type": "screenshot",
            "required_count": 1,
            "instruction": """### Các bước
1. Bật rồi tắt 1 nút cửa để app đang gửi frame nền 0x3B3 (mỗi 10 ms)
2. Mở **Frame Composer**: CAN ID = 3B3, Data = frame cửa tài mở (44 88 C0 0C E6 00 00 11), Interval = 100 ms, bấm **LẶP LẠI**
3. Quan sát cảnh báo cửa trên cụm đồng hồ: ổn định hay chập chờn? Trong Raw Monitor, 0x3B3 xen kẽ những nội dung nào?
4. Bấm **DỪNG**. Bấm **EXPORT .CSV** để lưu dữ liệu buổi

### Kết quả cần ghi
- Chụp màn hình Raw Monitor lúc hai nội dung 0x3B3 xen kẽ
- Nhận xét: vì sao hai nguồn cùng gửi 1 CAN ID gây hiện tượng này; liên hệ lỗi trên xe thật khi lắp thêm thiết bị gửi frame""",
            "hint": "Cụm đồng hồ dùng frame mới nhất nhận được — frame nào đến sau sẽ ghi đè.",
        },
    ],
    "pre": [
        {
            "text": "1 byte dữ liệu trong frame CAN chứa tối đa bao nhiêu cờ bật/tắt độc lập?",
            "options": {"A": "4", "B": "8", "C": "16", "D": "64"},
            "answer": "B",
            "hint": "1 byte = 8 bit, mỗi bit 1 cờ.",
        },
        {
            "text": "Giá trị 0x21 ở dạng nhị phân có những bit nào đang bật?",
            "options": {"A": "Bit 2 và bit 1", "B": "Bit 5 và bit 1", "C": "Bit 5 và bit 0", "D": "Bit 4 và bit 0"},
            "answer": "C",
            "hint": "0x21 = 0010 0001 → bit 5 và bit 0.",
        },
        {
            "text": "Trên bench, frame 0x171 khi chọn số D là:",
            "options": {
                "A": "36 60 00 00 00 00 00 00",
                "B": "36 00 00 00 00 00 00 00",
                "C": "60 36 00 00 00 00 00 00",
                "D": "36 80 00 00 00 00 00 00",
            },
            "answer": "A",
            "hint": "B0 = 36 cố định; B1: P 00, R 20, N 40, D 60, S 80.",
        },
        {
            "text": "Cửa tài mở: B7 = 0x11; cửa phụ mở: B7 = 0x21. Khi cả hai cùng mở, frame gộp có B7 bằng bao nhiêu?",
            "options": {"A": "0x32", "B": "0x10", "C": "0x01", "D": "0x31"},
            "answer": "D",
            "hint": "Gộp bit = OR: 0001 0001 OR 0010 0001 = 0011 0001 = 0x31.",
        },
        {
            "text": "Vì sao Active Test gửi frame đèn báo / cửa lặp lại liên tục (mỗi 10 ms) thay vì chỉ gửi 1 lần?",
            "options": {
                "A": "Để tăng tốc độ CAN lên 1 Mbps",
                "B": "Vì tín hiệu broadcast trên CAN được phát định kỳ; ECU nhận cần thấy frame liên tục để giữ trạng thái",
                "C": "Vì mỗi frame chỉ chứa được 1 bit",
                "D": "Để xóa lỗi trong BCM",
            },
            "answer": "B",
            "hint": "Tín hiệu trạng thái trên CAN là broadcast định kỳ; mất frame thì ECU nhận coi như mất tín hiệu.",
        },
    ],
    "post": [
        {
            "text": "Nút điều hướng dùng bit 0 DOWN, 1 LEFT, 2 RIGHT, 3 UP, 4 OK ở cả B0 và B2. Frame PRESS của UP là:",
            "options": {
                "A": "03 00 03 00 00 00 00 00",
                "B": "10 00 10 00 00 00 00 00",
                "C": "08 00 08 00 00 00 00 00",
                "D": "08 00 00 00 00 00 00 00",
            },
            "answer": "C",
            "hint": "Bit 3 = 0x08, đặt ở cả B0 và B2.",
        },
        {
            "text": "Xi-nhan trái bật: app gửi 0x3B2 mỗi 10 ms. Trong bản ghi 10 giây, có khoảng bao nhiêu frame 0x3B2 chiều ▲ REQUEST?",
            "options": {"A": "Khoảng 1000", "B": "Khoảng 20", "C": "Khoảng 100", "D": "Khoảng 10"},
            "answer": "A",
            "hint": "10 s / 10 ms = 1000 frame. Nháy 500 ms chỉ làm nội dung đổi khoảng 20 lần.",
        },
        {
            "text": "Frame 0x416 = 40 00 02 12 00 E3 80 02 (Hill descent). Biết Traction ON có B5 = E3, ABS ON có B6 = 80. Frame này là:",
            "options": {
                "A": "Frame lỗi do CRC sai",
                "B": "Frame OFF của ESP",
                "C": "Frame wake-up của cụm đồng hồ",
                "D": "Frame gộp bit của Traction và ABS",
            },
            "answer": "D",
            "hint": "B5 từ Traction, B6 từ ABS, các byte còn lại là frame nền 0x416.",
        },
        {
            "text": "Frame Composer gửi lặp 0x3B3 (cửa tài mở) trong lúc app vẫn gửi frame nền 0x3B3. Cảnh báo cửa chập chờn. Nguyên nhân là gì?",
            "options": {
                "A": "Tốc độ CAN sai",
                "B": "Hai nguồn cùng gửi 1 CAN ID với nội dung khác nhau, frame đến sau ghi đè frame trước",
                "C": "Cụm đồng hồ hỏng",
                "D": "DLC của frame bằng 0",
            },
            "answer": "B",
            "hint": "Cùng ID nhưng 2 nội dung xen kẽ → trạng thái đổi liên tục.",
        },
        {
            "text": "Nguyên tắc nào đúng khi thử gửi frame CAN tự tạo?",
            "options": {
                "A": "Gửi thử mọi giá trị lên xe khách hàng để tìm chức năng ẩn",
                "B": "Chỉ cần đúng CAN ID là an toàn",
                "C": "Chỉ gửi frame đã hiểu ý nghĩa, thử trên bench; không gửi frame chưa rõ lên xe thật",
                "D": "Gửi lặp liên tục với chu kỳ nhỏ nhất có thể",
            },
            "answer": "C",
            "hint": "Frame sai có thể kích hoạt chức năng ngoài ý muốn hoặc làm ECU khác hiểu sai trạng thái.",
        },
    ],
    "report": [
        {
            "type": "image_upload",
            "text": "Ảnh bảng giải mã bit-field: 4 cửa (B6, B7), cần số (B1), 5 nút điều hướng (B0/B2) — có cột hex, nhị phân và bit bật.",
            "hint": "Mỗi bảng ghi rõ CAN ID.",
        },
        {
            "type": "free_text",
            "text": "Frame gộp: trình bày dự đoán và kết quả thực tế cho trường hợp 2 cửa trước và 4 cửa cùng mở. Bit chung xuất hiện ở mọi cửa có thể mang ý nghĩa gì?",
            "hint": "Dẫn frame cụ thể ghi được.",
        },
        {
            "type": "free_text",
            "text": "Nút UP: frame nhóm dự đoán, kết quả gửi bằng Frame Composer, frame app gửi. Chu kỳ nháy xi-nhan nhóm đo được và cách đo.",
            "hint": "Nêu số liệu đo từ DELAY hoặc file CSV.",
        },
        {
            "type": "free_text",
            "text": "Từ thí nghiệm hai nguồn cùng gửi 0x3B3: giải thích hiện tượng, và nêu 2 nguyên tắc an toàn khi kỹ thuật viên dùng thiết bị gửi frame CAN trên xe thật. Ghi phân công của nhóm.",
            "hint": "Liên hệ thiết bị lắp thêm (camera, định vị…) trên xe thật.",
        },
    ],
}
