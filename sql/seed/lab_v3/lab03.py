LAB = {
    "code": "LAB-03",
    "order": 3,
    "title": "Kiểm tra & hiệu chuẩn đồng hồ RPM / tốc độ / nhiệt độ",
    "pre_threshold": 60,
    "description": """### Chuẩn đầu ra
- **CĐR01** – Đo, kiểm tra được tín hiệu điện áp của các cảm biến/phần tử chấp hành và thông số vận hành của động cơ. Trong bài này: giải thích hàm truyền giá trị vật lý → giá trị thô (raw) → byte trong frame CAN của kim RPM, tốc độ, nhiệt độ nước; đánh giá đồng hồ tốc độ theo tiêu chuẩn sai số cho phép; vẽ lưu đồ kiểm tra khi kim đồng hồ chỉ sai hoặc không chỉ. Ứng với CĐR1.2, CĐR1.5, CĐR1.8, CĐR1.9, CĐR1.10.
- **CĐR02** – Sử dụng an toàn, đúng kỹ thuật các dụng cụ/thiết bị đo. Trong bài này: dùng đúng Gauge Control, Raw Monitor và Frame Composer; tính sai số tuyệt đối và tương đối của từng kim. Ứng với CĐR2.1, CĐR2.3.
- **CĐR04** – Viết được một bài báo cáo thí nghiệm hoàn chỉnh. Trong bài này: lập bảng hiệu chuẩn giá trị đặt ↔ kim chỉ ↔ frame ghi được, có sai số và nhận xét. Ứng với CĐR4.1, CĐR4.3.

### Thiết bị
- Bench IPC + BCM + cụm chìa khóa Ford Ranger, VCI (STM32 + MCP2515), tablet chạy app BK Diagnostic
- Màn hình **Active Test → Gauge Control** và **Raw Monitor**

### Thời lượng (4 giờ, kể cả chuẩn bị)
Chuẩn bị bench 15' → Pre-quiz 15' → Lý thuyết 20' → Thực hành 2,5 h → Post-quiz 15' → Báo cáo nhóm 25'""",
    "steps": [
        {
            "title": "Lý thuyết nền — hàm truyền của kim đồng hồ",
            "evidence_type": "none",
            "required_count": 0,
            "instruction": """### Chuẩn đầu ra: CĐR1.2, CĐR1.9, CĐR2.3
Trong bước này: hiểu cách cụm đồng hồ (IPC) biến byte trong frame CAN thành vị trí kim, để kiểm tra và hiệu chuẩn đồng hồ.

### Ba kim trên bench
- **RPM — CAN 0x204**: raw = RPM × 0,5; **B3 = byte cao, B4 = byte thấp**. Độ phân giải 2 rpm. Dải slider 0–7000 rpm
- **Tốc độ — CAN 0x202**: raw = km/h × 100; **B6 = byte cao, B7 = byte thấp**, B4 luôn = F0. Độ phân giải 0,01 km/h. Dải 0–220 km/h
- **Nhiệt độ nước — CAN 0x156**: giá trị ở **B0**, B4 luôn = 07. Bảng tra 3 đoạn: T ≤ 60 °C → 110; 60 < T ≤ 90 → INT(T × 7/6) + 40; 90 < T < 120 → INT((T − 90) × 37/30) + 145; T ≥ 120 °C → 182. Dải 60–120 °C

### Ví dụ tính
1. 3000 rpm → raw 1500 = 0x05DC → frame 0x204: **00 00 00 05 DC 00 00 00**
2. 60 km/h → raw 6000 = 0x1770 → frame 0x202: **00 00 00 00 F0 00 17 70**
3. 90 °C → INT(105) + 40 = 145 = 0x91 → frame 0x156: **91 00 00 00 07 00 00 00**

### Cách app gửi
- Bấm **Start** trong Gauge Control: app gửi lần lượt RPM → Speed → Coolant, **mỗi 100 ms** (≈ 30 frame/s)
- Bấm **Stop**: gửi 1 lần RPM = 0, Speed = 0, Coolant = 60 °C (frame 6E 00 00 00 07 00 00 00)
- Mọi frame app gửi đều hiện trong Raw Monitor với chiều **▲ REQUEST**

### Sai số và tiêu chuẩn
- Sai số tuyệt đối = giá trị kim chỉ − giá trị đặt; sai số tương đối = sai số tuyệt đối / giá trị đặt × 100 %
- Đồng hồ tốc độ (UN ECE R39): tốc độ hiển thị **không được nhỏ hơn** tốc độ thật và **không lớn hơn 110 % tốc độ thật + 4 km/h**
- Kiểm tra đồng hồ là một hạng mục trong bảo dưỡng định kỳ: đồng hồ sai làm người lái đánh giá sai tình trạng xe""",
            "hint": "Đọc kỹ 3 ví dụ tính — các bước sau đều dùng lại cách tính này.",
        },
        {
            "title": "Chuẩn bị: wake-up IPC, mở Gauge Control và Raw Monitor",
            "evidence_type": "screenshot",
            "required_count": 1,
            "instruction": """### Các bước
1. Kiểm tra bench theo checklist an toàn (nguồn 12 V đúng cực, dây không chạm chập), chìa khóa ở vị trí ON
2. Cắm USB OTG vào VCI, chờ app báo USB CONNECTED — app tự gửi chuỗi wake-up, cụm đồng hồ sáng
3. Mở **Active Test → Gauge Control**, để mọi slider ở 0 (nhiệt độ 60 °C), chưa bấm Start
4. Mở **Raw Monitor**, chọn Filter **▲ REQUEST** để chỉ xem frame app gửi
5. Phân công trong nhóm: 1 người thao tác tablet, 1 người đọc kim, 1 người ghi bảng số liệu

### Kết quả cần ghi
- Chụp màn hình Raw Monitor (bấm **Chụp màn hình** trong panel bước) khi đã thấy frame wake-up""",
            "hint": "Cụm đồng hồ không sáng → kiểm tra chìa khóa ON và cáp USB trước khi báo GV.",
        },
        {
            "title": "Kiểm tra kim RPM tại 5 điểm",
            "evidence_type": "raw_frames",
            "required_count": 200,
            "instruction": """### Các bước
1. Trên giấy, tính trước frame 0x204 cho 5 điểm: 1000, 2000, 3000, 5000, 7000 rpm (vd 2000 rpm → raw 1000 = 0x03E8 → B3 = 03, B4 = E8)
2. Đặt slider RPM = 1000, bấm **Start**
3. Bấm **Ghi N giây** trong panel bước, chọn 10 giây, trong lúc ghi đọc kim RPM
4. Lặp lại cho 4 điểm còn lại (có thể đổi slider trong khi vẫn Start)
5. Trong Raw Monitor, so frame 0x204 thực tế với frame bạn tính

### Kết quả cần ghi
- Bảng: RPM đặt | frame 0x204 tính | frame 0x204 ghi được | RPM kim chỉ | sai số tuyệt đối | sai số %
- Bản ghi frame (panel tự đếm, cần ≥ 200 frame)""",
            "hint": "7000 rpm → raw 3500 = 0x0DAC → 00 00 00 0D AC 00 00 00. Đọc kim theo vạch gần nhất, ghi cả ước lượng.",
        },
        {
            "title": "Kiểm tra đồng hồ tốc độ tại 5 điểm",
            "evidence_type": "raw_frames",
            "required_count": 200,
            "instruction": """### Các bước
1. Tính trước frame 0x202 cho 5 điểm: 20, 40, 60, 100, 120 km/h (vd 40 km/h → raw 4000 = 0x0FA0 → B6 = 0F, B7 = A0)
2. Đặt slider Speed theo từng điểm, giữ Start
3. Bấm **Ghi N giây** (chọn 10 giây) và đọc kim tốc độ ở mỗi điểm
4. Kiểm tra trong Raw Monitor: B4 luôn = F0, giá trị nằm ở B6–B7

### Kết quả cần ghi
- Bảng giống bước RPM, thêm cột: **đạt / không đạt** theo UN ECE R39 (hiển thị ≥ tốc độ đặt và ≤ 1,1 × tốc độ đặt + 4 km/h)
- Bản ghi frame ≥ 200 frame""",
            "hint": "100 km/h → raw 10000 = 0x2710 → 00 00 00 00 F0 00 27 10. Ở 60 km/h, giới hạn trên R39 là 1,1 × 60 + 4 = 70 km/h.",
        },
        {
            "title": "Kiểm tra kim nhiệt độ nước — quan sát tính phi tuyến",
            "evidence_type": "raw_frames",
            "required_count": 200,
            "instruction": """### Các bước
1. Tính trước byte B0 của frame 0x156 cho 60, 70, 80, 90, 100, 110, 120 °C theo bảng tra 3 đoạn
2. Lần lượt đặt slider nhiệt độ, giữ Start, bấm **Ghi N giây** (chọn 10 giây)
3. Quan sát vị trí kim ở mỗi điểm: kim có di chuyển đều theo nhiệt độ không? Đoạn nào kim gần như đứng yên, đoạn nào kim đi nhanh?
4. Đối chiếu byte B0 ghi được trong Raw Monitor với bảng bạn tính

### Kết quả cần ghi
- Bảng: °C đặt | B0 tính (hex) | B0 ghi được | vị trí kim (C / giữa / H, hoặc số vạch)
- Nhận xét: có vùng nhiệt độ nào kim không đổi dù giá trị đặt thay đổi không? Ghi lại, sẽ thảo luận trong báo cáo
- Bản ghi frame ≥ 200 frame""",
            "hint": "70 °C → INT(81,67) + 40 = 121 = 0x79; 100 °C → INT(12,33) + 145 = 157 = 0x9D; ≥ 120 °C → 182 = 0xB6.",
        },
        {
            "title": "Kiểm chứng hàm truyền bằng Frame Composer",
            "evidence_type": "screenshot",
            "required_count": 1,
            "instruction": """### Các bước
1. Trong Gauge Control bấm **Stop** (app ngừng gửi gauge, kim về 0)
2. Nhóm tự chọn 1 giá trị RPM chưa đo (vd 2500 rpm), tự tính frame 0x204 (2500 → raw 1250 = 0x04E2 → 00 00 00 04 E2 00 00 00)
3. Mở **Raw Monitor → Frame Composer**: CAN ID = 204, Data = 8 byte vừa tính, Interval = 100 ms, bấm **LẶP LẠI**
4. Đọc kim RPM, so với giá trị nhóm chọn
5. Bấm **DỪNG**. Thử thêm: bấm **GỬI 1 LẦN** cùng frame đó và quan sát kim có giữ được giá trị không

### Kết quả cần ghi
- Chụp màn hình Frame Composer đang LẶP LẠI kèm danh sách frame ▲ REQUEST
- Ghi: giá trị chọn, frame tính, kim chỉ, nhận xét khi chỉ gửi 1 lần so với gửi lặp""",
            "hint": "Nếu kim không lên: kiểm tra ô CAN ID nhập 204 (ô đã là hex), Data đủ 8 byte, byte cao ở B3.",
        },
        {
            "title": "Xuất dữ liệu và tổng hợp bảng hiệu chuẩn",
            "evidence_type": "screenshot",
            "required_count": 1,
            "instruction": """### Các bước
1. Trong Raw Monitor bấm **EXPORT .CSV** để lưu toàn bộ frame của buổi
2. Hoàn thiện 3 bảng (RPM, tốc độ, nhiệt độ) trên giấy hoặc Excel
3. Với mỗi kim, ghi sai số lớn nhất và vị trí xảy ra
4. Kết luận cho từng kim: **đạt / cần hiệu chỉnh / hỏng**, kèm lý do

### Kết quả cần ghi
- Chụp màn hình thông báo xuất CSV thành công
- Ảnh 3 bảng hiệu chuẩn nộp ở phần báo cáo nhóm""",
            "hint": "Sai số tương đối lớn ở giá trị nhỏ là bình thường — giải thích vì sao.",
        },
        {
            "title": "Vẽ lưu đồ kiểm tra đồng hồ",
            "evidence_type": "none",
            "required_count": 0,
            "instruction": """### Chuẩn đầu ra: CĐR1.8, CĐR1.10
Trong bước này: vẽ lưu đồ chẩn đoán cho triệu chứng **"kim đồng hồ không chỉ hoặc chỉ sai"** chỉ dùng Raw Monitor và Active Test.

### Gợi ý các nút quyết định
1. Cụm đồng hồ có sáng không (nguồn, chìa khóa, wake-up)?
2. Frame của kim (0x204 / 0x202 / 0x156) có xuất hiện trong Raw Monitor không?
3. Giá trị trong frame có đúng với giá trị đặt không (tính ngược từ byte)?
4. Chu kỳ gửi có đều khoảng 100 ms không (cột DELAY)?
5. Frame đúng mà kim vẫn sai → nghi ngờ phía cụm đồng hồ (cơ cấu kim, hiệu chuẩn)

### Kết quả cần ghi
- Lưu đồ vẽ tay hoặc vẽ máy, có ký hiệu bắt đầu / quyết định / hành động / kết luận
- Nộp ảnh lưu đồ ở phần báo cáo nhóm""",
            "hint": "Mỗi nút quyết định phải trả lời được bằng 1 thao tác cụ thể trên app.",
        },
    ],
    "pre": [
        {
            "text": "Kim RPM dùng công thức raw = RPM × 0,5. Muốn kim chỉ 3000 rpm thì giá trị raw là bao nhiêu?",
            "options": {"A": "6000", "B": "3000", "C": "1500", "D": "750"},
            "answer": "C", "lo": "CĐR01",
            "hint": "3000 × 0,5 = 1500 = 0x05DC.",
        },
        {
            "text": "Trong frame RPM (CAN 0x204), giá trị raw nằm ở byte nào?",
            "options": {
                "A": "B3 = byte cao, B4 = byte thấp",
                "B": "B0 = byte cao, B1 = byte thấp",
                "C": "B6 = byte cao, B7 = byte thấp",
                "D": "Chỉ nằm ở B0",
            },
            "answer": "A", "lo": "CĐR01",
            "hint": "RPM: B3–B4 (big-endian). Tốc độ mới nằm ở B6–B7.",
        },
        {
            "text": "Frame tốc độ (CAN 0x202) cho 60 km/h, biết raw = km/h × 100, giá trị ở B6–B7, B4 = F0. Frame đúng là:",
            "options": {
                "A": "00 00 00 00 F0 00 00 3C",
                "B": "00 00 00 17 70 00 00 00",
                "C": "17 70 00 00 F0 00 00 00",
                "D": "00 00 00 00 F0 00 17 70",
            },
            "answer": "D", "lo": "CĐR01",
            "hint": "60 × 100 = 6000 = 0x1770 → B6 = 17, B7 = 70.",
        },
        {
            "text": "Khi bấm Start trong Gauge Control, app gửi frame RPM / tốc độ / nhiệt độ với chu kỳ bao nhiêu?",
            "options": {"A": "10 ms", "B": "100 ms", "C": "500 ms", "D": "Chỉ gửi 1 lần"},
            "answer": "B", "lo": "CĐR01",
            "hint": "Gauge gửi 3 frame mỗi 100 ms (≈ 30 frame/s).",
        },
        {
            "text": "Đặt tốc độ 100 km/h, kim chỉ 104 km/h. Sai số tương đối là:",
            "options": {"A": "−4 %", "B": "+4 %", "C": "+104 %", "D": "+0,4 %"},
            "answer": "B", "lo": "CĐR02",
            "hint": "(104 − 100) / 100 × 100 % = +4 %.",
        },
    ],
    "post": [
        {
            "text": "Muốn kim nhiệt độ chỉ 90 °C, byte B0 của frame 0x156 phải là bao nhiêu? (60 < T ≤ 90: INT(T × 7/6) + 40)",
            "options": {"A": "0x5A", "B": "0x6E", "C": "0xB6", "D": "0x91"},
            "answer": "D", "lo": "CĐR01",
            "hint": "90 × 7/6 = 105; 105 + 40 = 145 = 0x91.",
        },
        {
            "text": "Raw Monitor ghi được frame 0x204: 00 00 00 0D AC 00 00 00. Kim RPM phải chỉ bao nhiêu?",
            "options": {"A": "7000 rpm", "B": "3500 rpm", "C": "1750 rpm", "D": "3500 km/h"},
            "answer": "A", "lo": "CĐR01",
            "hint": "0x0DAC = 3500 = raw; RPM = raw / 0,5 = 7000.",
        },
        {
            "text": "Theo UN ECE R39, khi xe chạy thật 50 km/h, đồng hồ tốc độ được phép hiển thị trong khoảng nào?",
            "options": {
                "A": "45–55 km/h",
                "B": "50–55 km/h",
                "C": "50–59 km/h",
                "D": "40–60 km/h",
            },
            "answer": "C", "lo": "CĐR01",
            "hint": "Không nhỏ hơn tốc độ thật; tối đa 1,1 × 50 + 4 = 59 km/h.",
        },
        {
            "text": "Kim RPM không lên dù đã đặt slider 3000 rpm. Bước kiểm tra đầu tiên hợp lý nhất trên app là gì?",
            "options": {
                "A": "Thay cụm đồng hồ",
                "B": "Kiểm tra đã bấm Start chưa và frame 0x204 có xuất hiện trong Raw Monitor (▲ REQUEST) với giá trị đúng không",
                "C": "Đổi tốc độ CAN sang 125 kbps",
                "D": "Tắt toàn bộ đèn báo",
            },
            "answer": "B", "lo": "CĐR01",
            "hint": "Đi từ nguồn tín hiệu: có frame chưa → giá trị đúng chưa → rồi mới nghi phía cụm đồng hồ.",
        },
        {
            "text": "Khi bấm Stop trong Gauge Control, app gửi gì?",
            "options": {
                "A": "Không gửi gì, kim giữ nguyên",
                "B": "Chuỗi wake-up 22 frame",
                "C": "Frame RPM 7000 để kim về vạch cuối",
                "D": "1 lần RPM = 0, tốc độ = 0, nhiệt độ = 60 °C",
            },
            "answer": "D", "lo": "CĐR02",
            "hint": "Frame nhiệt độ khi Stop là 6E 00 00 00 07 00 00 00 (60 °C → 110 = 0x6E).",
        },
    ],
    "report": [
        {
            "type": "image_upload",
            "text": "Ảnh 3 bảng hiệu chuẩn (RPM, tốc độ, nhiệt độ): giá trị đặt, frame tính, frame ghi được, kim chỉ, sai số tuyệt đối và tương đối. (CĐR01, CĐR04)",
            "hint": "Bảng rõ chữ, có tên nhóm và ngày đo.",
        },
        {
            "type": "free_text",
            "text": "Phân tích sai số: kim nào có sai số lớn nhất, ở dải nào? Đồng hồ tốc độ có đạt UN ECE R39 ở cả 5 điểm không? Kết luận đạt / cần hiệu chỉnh / hỏng cho từng kim. (CĐR01, CĐR04)",
            "hint": "Dẫn số liệu cụ thể từ bảng.",
        },
        {
            "type": "free_text",
            "text": "Kim nhiệt độ: có vùng nào kim gần như đứng yên dù giá trị đặt thay đổi không? Theo nhóm, vì sao nhà sản xuất có thể thiết kế kim như vậy, và điều đó ảnh hưởng gì khi dùng kim để chẩn đoán nhiệt độ động cơ? (CĐR01, CĐR04)",
            "hint": "Trả lời dựa trên quan sát thực tế của nhóm.",
        },
        {
            "type": "image_upload",
            "text": "Ảnh lưu đồ kiểm tra \"kim đồng hồ không chỉ hoặc chỉ sai\" của nhóm. (CĐR01)",
            "hint": "Có ký hiệu bắt đầu, quyết định, hành động, kết luận.",
        },
        {
            "type": "free_text",
            "text": "Phân công trong nhóm (ai thao tác tablet, ai đọc kim, ai ghi số liệu) và 1 khó khăn nhóm gặp khi đo, cách đã xử lý. (CĐR03)",
            "hint": "Ngắn gọn, nêu tên từng thành viên.",
        },
    ],
}
