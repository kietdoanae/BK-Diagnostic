"""Bài 4 — gộp LAB-05 (quy trình chẩn đoán) và LAB-06 (chẩn đoán lỗi do GV tạo), 2026-12-13. Bản cũ: _old/lab05.py, _old/lab06.py."""
LAB = {
    "code": "LAB-04",
    "order": 4,
    "title": "Quy trình chẩn đoán và chẩn đoán lỗi trên mạng CAN",
    "pre_threshold": 60,
    "description": """### Chuẩn đầu ra
- **CĐR01** – Đo, kiểm tra được tín hiệu điện áp của các cảm biến/phần tử chấp hành và thông số vận hành của động cơ. Trong bài này: áp dụng quy trình chẩn đoán 5 bước; dùng số liệu Raw Monitor (FRAMES, RATE, UNIQUE IDs, ▲/▼) và Active Test để khoanh vùng lỗi trong chuỗi Tablet → USB → VCI → bus CAN → IPC; vẽ lưu đồ chẩn đoán. Ứng với CĐR1.5, CĐR1.8, CĐR1.9, CĐR1.10.
- **CĐR02** – Sử dụng an toàn, đúng kỹ thuật các dụng cụ/thiết bị đo. Trong bài này: kiểm tra điện áp trên màn hình nguồn bench và cực tính trước khi cấp nguồn; dùng đúng thiết bị chẩn đoán. Ứng với CĐR2.1, CĐR2.2.
- **CĐR03** – Cải thiện khả năng làm việc nhóm. Trong bài này: phân vai, phối hợp khi chẩn đoán lỗi chưa biết trước. Ứng với CĐR3.1, CĐR3.2.
- **CĐR04** – Viết được một bài báo cáo thí nghiệm hoàn chỉnh. Trong bài này: báo cáo có bảng số liệu từng lỗi, lưu đồ và nhận xét. Ứng với CĐR4.1, CĐR4.3.
- **CĐR05** – Tuân thủ các quy định đặt ra khi thực hiện thí nghiệm. Trong bài này: làm 5S và giữ an toàn điện 12 V trong suốt buổi. Ứng với CĐR5.1, CĐR5.3.

### Thiết bị
- Bench IPC + BCM + cụm chìa khóa Ford Ranger, VCI (STM32 + MCP2515), tablet có app BK Diagnostic
- Phiếu kiểm tra 5S, giấy A3 vẽ lưu đồ

### Thời lượng (4 giờ, kể cả chuẩn bị)
Chuẩn bị + 5S 15' → Pre-quiz 15' → Lý thuyết 15' → 3 lỗi mẫu có hướng dẫn 60' → 2 case bốc thăm 50' → Trả bench 10' → Post-quiz 15' → Báo cáo nhóm 30'""",
    "steps": [
        {
            "title": "Lý thuyết nền — An toàn xưởng và quy trình chẩn đoán",
            "evidence_type": "none",
            "required_count": 0,
            "hint": "Đọc kỹ trước khi thao tác. GV có thể hỏi nhanh từng nhóm.",
            "instruction": """### Chuẩn đầu ra: CĐR1.8, CĐR5.1, CĐR5.3
Trong bước này: nắm quy tắc an toàn và quy trình chẩn đoán dùng trong buổi.

### 5S tại bench
- **Sàng lọc**: chỉ để trên bàn dụng cụ cần cho bài
- **Sắp xếp**: tablet, VCI, cáp đặt cố định, dây không vắt ngang lối đi
- **Sạch sẽ**: không để nước, đồ ăn gần bench
- **Săn sóc**: kiểm tra cáp, giắc trước và sau buổi
- **Sẵn sàng**: trả bench về trạng thái chuẩn khi kết thúc

### An toàn điện 12 V
- **Tắt nguồn** bench trước khi tháo hoặc cắm giắc, dây CAN, cầu chì
- Kiểm tra **đúng cực** (+/−) và điện áp trên màn hình nguồn trước khi cấp nguồn; đảo cực có thể hỏng ECU
- Không chập dây, không tháo điện trở đầu cuối của bus

### Quy trình chẩn đoán 5 bước
1. **Xác nhận triệu chứng**: mô tả đúng điều quan sát được, chưa vội kết luận
2. **Thu thập dữ liệu**: Raw Monitor (FRAMES, RATE, UNIQUE IDs, ▲ REQUEST / ▼ RESPONSE, DELAY) và Active Test
3. **Đưa giả thuyết**: lỗi nằm ở khâu nào trong chuỗi Tablet → USB → VCI → bus → IPC
4. **Kiểm tra cô lập**: mỗi lần chỉ thay đổi **một** yếu tố, ghi kết quả
5. **Sửa và xác nhận**: so số liệu với baseline, thử lại chức năng

### Dấu hiệu theo từng khâu
- App báo mất kết nối VCI → khâu Tablet / USB / VCI
- Có kết nối nhưng không có frame hợp lệ → tốc độ CAN hoặc đường bus
- Có frame TX nhưng IPC không phản ứng → IPC (nguồn, wake-up, chìa khóa)
- Đèn báo không tắt dù đã tắt icon → có nguồn khác đang gửi frame lặp (Frame Composer)""",
        },
        {
            "title": "An toàn, 5S và ghi baseline",
            "evidence_type": "raw_frames",
            "required_count": 30,
            "hint": "Baseline là mốc so sánh cho mọi lỗi sau; phải ghi trước khi GV tạo lỗi.",
            "instruction": """### Chuẩn đầu ra: CĐR2.2, CĐR5.1, CĐR5.3
### Các bước
1. Thực hiện 5S tại bench; kiểm tra bằng mắt giắc IPC, BCM, VCI và dây.
2. Đọc điện áp trên màn hình nguồn bench, xác nhận dây đỏ ở cọc (+), dây đen ở cọc (−), rồi cấp nguồn cho bench.
3. Kết nối tablet với VCI, mở Raw Monitor ở 500 kbps, filter **▼ RESPONSE**.
4. Ghi FRAMES, RATE, UNIQUE IDs; dùng **Ghi N giây** (30 giây) lưu baseline.
5. Active Test: bật rồi tắt 1 đèn báo, xác nhận IPC phản ứng; filter **▲ REQUEST** thấy frame app gửi.

### Kết quả cần ghi
- 3 lần đo điện áp (V), trung bình, cực tính.
- RATE (frame/s) và số UNIQUE IDs của baseline.""",
        },
        {
            "title": "Lỗi mẫu 1 — Sai tốc độ CAN (GV tạo)",
            "evidence_type": "screenshot",
            "required_count": 1,
            "hint": "Chỉ thay đổi một yếu tố mỗi lần. Sai tốc độ CAN thì VCI không đọc được frame hợp lệ.",
            "instruction": """### Chuẩn đầu ra: CĐR1.5, CĐR1.10
### Các bước
1. GV đổi cấu hình tốc độ CAN trong app (nhóm không xem lúc GV thao tác).
2. **Xác nhận triệu chứng** trên Raw Monitor và Active Test.
3. **Thu thập dữ liệu**: FRAMES, RATE, UNIQUE IDs, so với baseline.
4. **Đưa giả thuyết** và **kiểm tra cô lập**: kiểm tra cấu hình tốc độ CAN.
5. **Sửa và xác nhận**: đặt lại 500 kbps, xác nhận số liệu trở về như baseline; chụp màn hình.

### Kết quả cần ghi
- Triệu chứng; số liệu lúc lỗi và sau khi sửa; nguyên nhân; thời gian chẩn đoán.""",
        },
        {
            "title": "Lỗi mẫu 2 — Mất kết nối tablet với VCI (GV tạo)",
            "evidence_type": "screenshot",
            "required_count": 1,
            "hint": "Kiểm tra từ khâu gần tablet nhất trước.",
            "instruction": """### Chuẩn đầu ra: CĐR1.5, CĐR1.10
### Các bước
1. GV tạo lỗi ở khâu kết nối (cáp USB OTG hoặc nguồn VCI).
2. **Xác nhận triệu chứng**: trạng thái kết nối trên app, Raw Monitor có cập nhật không.
3. **Thu thập dữ liệu**: thử gửi lệnh Active Test, ghi phản hồi của app.
4. **Kiểm tra cô lập** theo thứ tự: cáp OTG → giắc USB của VCI → đèn nguồn VCI.
5. **Sửa và xác nhận**: khôi phục kết nối, gửi lại một lệnh Active Test, chụp màn hình.

### Kết quả cần ghi
- Thông báo app khi lỗi; thứ tự điểm đã kiểm tra và kết quả từng điểm; thời gian chẩn đoán.""",
        },
        {
            "title": "Lỗi mẫu 3 — IPC không phản ứng với lệnh (GV tạo)",
            "evidence_type": "active_test",
            "required_count": 2,
            "hint": "Có frame TX trong Raw Monitor nhưng IPC không phản ứng → khoanh vùng ở IPC: nguồn, chìa khóa, wake-up.",
            "instruction": """### Chuẩn đầu ra: CĐR1.5, CĐR1.10
### Các bước
1. GV đưa bench về trạng thái IPC chưa sẵn sàng (vd chìa khóa OFF hoặc chưa wake-up).
2. **Xác nhận triệu chứng**: bật một đèn báo trong Active Test, quan sát IPC.
3. **Thu thập dữ liệu**: ▲ REQUEST — lệnh có được gửi không? ▼ RESPONSE — có frame từ bus không?
4. **Kiểm tra cô lập**: chìa khóa, wake-up, nguồn IPC (tắt nguồn khi thao tác giắc).
5. **Sửa và xác nhận**: bật lại ít nhất 2 đèn báo, xác nhận IPC phản ứng đúng.

### Kết quả cần ghi
- Dữ liệu TX / RX lúc lỗi; nguyên nhân; các đèn dùng để xác nhận.""",
        },
        {
            "title": "Vẽ lưu đồ chẩn đoán chung",
            "evidence_type": "screenshot",
            "required_count": 1,
            "hint": "Ô quyết định: có kết nối VCI? có frame RX? lệnh có tác dụng?",
            "instruction": """### Chuẩn đầu ra: CĐR1.8, CĐR3.1
### Các bước
1. Cả nhóm vẽ lưu đồ chẩn đoán chung cho 3 lỗi mẫu theo chuỗi Tablet → USB → VCI → bus → IPC.
2. Mỗi ô quyết định ghi rõ dữ liệu dùng để trả lời (Raw Monitor hay Active Test).
3. Chụp ảnh lưu đồ. Lưu đồ này dùng tiếp cho 2 case bốc thăm.""",
        },
        {
            "title": "Case bốc thăm A — lỗi chưa biết trước",
            "evidence_type": "screenshot",
            "required_count": 1,
            "hint": "Đừng sửa ngay khi đoán được. Thu dữ liệu chứng minh giả thuyết trước.",
            "instruction": """### Chuẩn đầu ra: CĐR1.10, CĐR3.1, CĐR5.3
Trong bước này: lỗi chỉ thuộc nhóm an toàn, phục hồi được: cấu hình app, kết nối USB/VCI, dây CAN tại khối nối VCI, nguồn IPC, chìa khóa/wake-up, frame lặp từ Frame Composer. Nhóm **không được** tháo điện trở đầu cuối, chập dây hay đảo cực.

### Các bước
1. Bốc thăm case, báo GV tạo lỗi.
2. Thực hiện đủ 5 bước chẩn đoán; tắt nguồn trước khi chạm dây, giắc.
3. Chụp màn hình Raw Monitor / Active Test sau khi sửa; bổ sung nhánh lưu đồ.

### Kết quả cần ghi
- Triệu chứng | số liệu so với baseline | giả thuyết | nguyên nhân thật | cách xác nhận | thời gian.""",
        },
        {
            "title": "Case bốc thăm B — xác nhận bằng Active Test",
            "evidence_type": "active_test",
            "required_count": 2,
            "hint": "Xác nhận cuối cùng: bật/tắt ít nhất 2 chức năng sau khi sửa.",
            "instruction": """### Chuẩn đầu ra: CĐR1.10, CĐR3.2
### Các bước
1. Bốc thăm case thứ hai, báo GV tạo lỗi.
2. Thực hiện 5 bước chẩn đoán (kể cả SEND LOG nếu nghi Frame Composer).
3. **Sửa và xác nhận**: dùng Active Test bật rồi tắt ít nhất 2 đèn báo hoặc cần số.
4. Hoàn thiện lưu đồ.

### Kết quả cần ghi
- Như case A; thêm: dữ liệu nào giúp phân biệt case B với case A.""",
        },
        {
            "title": "So sánh baseline cuối buổi, xuất dữ liệu và trả bench",
            "evidence_type": "screenshot",
            "required_count": 1,
            "hint": "Bench phải trở về đúng trạng thái baseline trước khi rời bàn.",
            "instruction": """### Chuẩn đầu ra: CĐR4.1, CĐR4.3, CĐR5.1
### Các bước
1. Ghi lại một bản baseline 30 giây sau khi sửa xong, so RATE và UNIQUE IDs với đầu buổi.
2. **EXPORT .CSV** dữ liệu Raw Monitor; chụp ảnh lưu đồ hoàn chỉnh.
3. Tắt nguồn bench, rút USB, sắp xếp cáp, dụng cụ, vệ sinh bàn theo 5S.

### Kết quả cần ghi
- Bảng so sánh baseline đầu / cuối buổi và sai lệch (%).
- Xác nhận đã trả bench.""",
        },
    ],
    "pre": [
        {
            "text": "Trước khi tháo hoặc cắm giắc dây CAN trên bench, việc đầu tiên cần làm là gì?",
            "options": {"A": "Tắt nguồn bench", "B": "Tăng tốc độ CAN lên 1 Mbps", "C": "Xoá log Raw Monitor", "D": "Bật tất cả đèn báo bằng Active Test"},
            "answer": "A", "lo": "CĐR05",
            "hint": "Quy tắc an toàn điện: luôn tắt nguồn trước khi thao tác giắc, dây, cầu chì.",
        },
        {
            "text": "Trong quy trình chẩn đoán 5 bước, bước nào đứng ngay sau \"Thu thập dữ liệu\"?",
            "options": {"A": "Sửa và xác nhận", "B": "Xác nhận triệu chứng", "C": "Đưa giả thuyết", "D": "Vệ sinh bench"},
            "answer": "C", "lo": "CĐR01",
            "hint": "Thứ tự: xác nhận triệu chứng → thu thập dữ liệu → đưa giả thuyết → kiểm tra cô lập → sửa và xác nhận.",
        },
        {
            "text": "Chữ S nào trong 5S tương ứng với việc \"chỉ giữ trên bàn những dụng cụ cần cho bài\"?",
            "options": {"A": "Sạch sẽ", "B": "Sàng lọc", "C": "Săn sóc", "D": "Sẵn sàng"},
            "answer": "B", "lo": "CĐR05",
            "hint": "Sàng lọc = loại bỏ thứ không cần thiết khỏi khu vực làm việc.",
        },
        {
            "text": "Nếu cấu hình tốc độ CAN trong app khác với tốc độ thật của bus (500 kbps), điều gì xảy ra?",
            "options": {"A": "IPC tự đổi tốc độ theo app", "B": "Dữ liệu vẫn đọc đúng nhưng chậm hơn", "C": "Đèn báo trên IPC sáng hết", "D": "VCI không đọc được frame hợp lệ từ bus"},
            "answer": "D", "lo": "CĐR02",
            "hint": "Các nút trên bus phải cùng tốc độ bit; sai tốc độ thì không giải mã được frame.",
        },
        {
            "text": "Khi kiểm tra cô lập lỗi, vì sao mỗi lần chỉ nên thay đổi một yếu tố?",
            "options": {"A": "Để biết chắc thay đổi nào làm triệu chứng thay đổi", "B": "Để tiết kiệm pin tablet", "C": "Vì app chỉ cho phép một thao tác", "D": "Để Raw Monitor ghi được nhiều frame hơn"},
            "answer": "A", "lo": "CĐR01",
            "hint": "Thay nhiều thứ cùng lúc thì không xác định được nguyên nhân thật.",
        },
    ],
    "post": [
        {
            "text": "App báo mất kết nối VCI và Raw Monitor không cập nhật. Khâu nào nên kiểm tra trước tiên?",
            "options": {"A": "Đèn báo trên IPC", "B": "Cáp USB OTG giữa tablet và VCI", "C": "Tốc độ kim RPM", "D": "Vị trí cần số"},
            "answer": "B", "lo": "CĐR01",
            "hint": "Mất kết nối VCI → kiểm tra khâu gần tablet nhất: cáp OTG, giắc USB, nguồn VCI.",
        },
        {
            "text": "Raw Monitor filter ▲ REQUEST có frame do app gửi, nhưng IPC không phản ứng với lệnh Active Test. Giả thuyết hợp lý nhất là gì?",
            "options": {"A": "Cáp USB bị rút", "B": "Tablet hết bộ nhớ", "C": "IPC chưa sẵn sàng (nguồn, chìa khóa hoặc chưa wake-up)", "D": "File CSV bị lỗi"},
            "answer": "C", "lo": "CĐR01",
            "hint": "Lệnh đã ra tới VCI → khoanh vùng phía IPC.",
        },
        {
            "text": "Mục đích của việc ghi baseline khi hệ thống bình thường là gì?",
            "options": {"A": "Để tăng tốc độ bus", "B": "Để xoá lỗi trong IPC", "C": "Để mở khóa Active Test", "D": "Có mốc so sánh số liệu khi xuất hiện lỗi"},
            "answer": "D", "lo": "CĐR01",
            "hint": "So RATE, UNIQUE IDs lúc lỗi với baseline giúp nhận ra bất thường.",
        },
        {
            "text": "Sau khi sửa lỗi, bước \"xác nhận\" đúng là gì?",
            "options": {"A": "Kiểm tra lại chức năng và so số liệu với baseline", "B": "Tắt nguồn và kết thúc ngay", "C": "Chỉ xem app còn kết nối", "D": "Đổi sang tốc độ CAN khác để thử"},
            "answer": "A", "lo": "CĐR01",
            "hint": "Xác nhận = chứng minh hệ thống đã trở về trạng thái bình thường.",
        },
        {
            "text": "Việc nào sau đây KHÔNG được làm khi tạo lỗi trên bench?",
            "options": {"A": "Đổi tốc độ CAN trong app", "B": "Rút cáp USB OTG", "C": "Đảo cực nguồn 12 V của IPC", "D": "Để chìa khóa ở OFF"},
            "answer": "C", "lo": "CĐR05",
            "hint": "Đảo cực, chập dây có thể làm hỏng ECU — không bao giờ dùng để tạo lỗi.",
        },
    ],
    "report": [
        {
            "type": "image_upload",
            "text": "Lưu đồ chẩn đoán hoàn chỉnh của nhóm cho chuỗi Tablet → USB → VCI → bus → IPC (3 lỗi mẫu + 2 case), có ô quyết định Có/Không. (CĐR01, CĐR04)",
            "hint": "Mỗi ô quyết định ghi rõ dữ liệu dùng để trả lời.",
        },
        {
            "type": "free_text",
            "text": "Bảng 5 lỗi (3 mẫu + 2 case): Triệu chứng | Số liệu Raw Monitor / Active Test (FRAMES, RATE, UNIQUE IDs) | Giả thuyết | Nguyên nhân thật | Cách xác nhận | Thời gian chẩn đoán. (CĐR01)",
            "hint": "Viết theo đúng 5 bước của quy trình chẩn đoán.",
        },
        {
            "type": "free_text",
            "text": "Số liệu an toàn và baseline: 3 lần đo điện áp nguồn (V, trung bình), RATE và UNIQUE IDs đầu buổi / cuối buổi, sai lệch (%). Bench đã trở về trạng thái bình thường chưa? Nhận xét. (CĐR02, CĐR04)",
            "hint": "Nêu số liệu cụ thể.",
        },
        {
            "type": "free_text",
            "text": "Tự đánh giá theo CĐR01 – CĐR05: mỗi CĐR nêu một minh chứng nhóm làm được trong buổi; nêu tình huống suýt mất an toàn (nếu có). (CĐR04, CĐR05)",
            "hint": "Vd CĐR05: đo điện áp, tắt nguồn trước khi thao tác giắc.",
        },
        {
            "type": "free_text",
            "text": "Phân công vai trò trong nhóm (thao tác, ghi số liệu, vẽ lưu đồ) và nhận xét cách phối hợp khi chẩn đoán case chưa biết trước. (CĐR03)",
            "hint": "Ghi họ tên và vai trò từng thành viên có mặt.",
        },
    ],
}
