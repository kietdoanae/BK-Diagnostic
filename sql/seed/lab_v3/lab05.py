LAB = {
    "code": "LAB-05",
    "order": 5,
    "title": "Quy trình chẩn đoán & an toàn xưởng",
    "pre_threshold": 60,
    "description": """### Mục tiêu (L.O.1, L.O.2, L.O.5 — Ch.3, Ch.6)
Sau buổi này, sinh viên có thể:
1. Áp dụng 5S/3S và quy tắc an toàn điện 12 V tại bench chẩn đoán (L.O.5)
2. Vẽ quy trình chẩn đoán 5 bước cho một lỗi giao tiếp trên bench (L.O.1)
3. Cô lập lỗi theo chuỗi Tablet → USB → VCI → bus CAN → IPC bằng Raw Monitor và Active Test (L.O.2)

### Thiết bị
- Bench IPC + BCM + cụm chìa khóa Ford Ranger, VCI (STM32 + MCP2515), tablet có app BK Diagnostic
- Đồng hồ VOM, phiếu kiểm tra 5S

### Thời lượng
5 tiết: Pre-quiz → Lý thuyết nền → Thực hành theo cặp nhóm → Post-quiz → Báo cáo nhóm""",
    "steps": [
        {
            "title": "Lý thuyết nền — An toàn xưởng & quy trình chẩn đoán",
            "evidence_type": "none",
            "required_count": 0,
            "hint": "Đọc kỹ trước khi thao tác. GV có thể hỏi nhanh từng nhóm.",
            "instruction": """### Mục tiêu (L.O.1, L.O.2, L.O.5)
Nắm quy tắc an toàn và quy trình chẩn đoán dùng trong buổi.

### 5S tại bench
- **Sàng lọc**: chỉ để trên bàn dụng cụ cần cho bài
- **Sắp xếp**: tablet, VCI, VOM, cáp đặt cố định, dây không vắt ngang lối đi
- **Sạch sẽ**: không để nước, đồ ăn gần bench
- **Săn sóc**: kiểm tra cáp, giắc trước và sau buổi
- **Sẵn sàng**: trả bench về trạng thái chuẩn khi kết thúc

### An toàn điện 12 V
- **Tắt nguồn** bench trước khi tháo hoặc cắm giắc, dây CAN, cầu chì
- Kiểm tra **đúng cực** (+/−) bằng VOM trước khi cấp nguồn; đảo cực có thể hỏng ECU
- Không chập dây, không tháo điện trở đầu cuối của bus
- Cáp USB OTG cắm/rút nhẹ tay, không kéo dây

### Quy trình chẩn đoán 5 bước
1. **Xác nhận triệu chứng**: mô tả đúng điều quan sát được
2. **Thu thập dữ liệu**: Raw Monitor (có frame RX? frame TX? tốc độ?), Active Test (lệnh có tác dụng?)
3. **Đưa giả thuyết**: lỗi nằm ở khâu nào trong chuỗi Tablet → USB → VCI → bus → IPC
4. **Kiểm tra cô lập**: mỗi lần chỉ thay đổi **một** yếu tố, ghi kết quả
5. **Sửa và xác nhận**: khắc phục rồi kiểm tra lại toàn bộ chức năng

### Dấu hiệu theo từng khâu
- App báo mất kết nối VCI → nghi khâu Tablet / USB / VCI
- Có kết nối nhưng không có frame hợp lệ → nghi cấu hình tốc độ CAN hoặc đường bus
- Có frame, lệnh gửi đi nhưng IPC không phản ứng → nghi IPC (nguồn, wake-up, chìa khóa)""",
        },
        {
            "title": "Kiểm tra an toàn & 5S trước khi cấp nguồn",
            "evidence_type": "screenshot",
            "required_count": 1,
            "hint": "Đo điện áp nguồn ở trạng thái chưa nối vào bench nếu GV yêu cầu. Ghi đúng giá trị đọc được.",
            "instruction": """### Các bước
1. Thực hiện 5S tại bench: dọn dụng cụ thừa, sắp xếp cáp
2. Kiểm tra bằng mắt: giắc IPC, BCM, VCI cắm chắc, dây không trầy
3. Dùng VOM đo điện áp nguồn cấp bench, xác nhận đúng cực (+/−)
4. Cấp nguồn, xoay chìa khóa theo hướng dẫn của GV
5. Kết nối tablet với VCI qua USB OTG, mở app, chụp màn hình trạng thái kết nối

### Kết quả cần ghi
- Điện áp nguồn đo được (V) và cực tính
- Danh sách mục 5S đã làm
- Ảnh màn hình app đã kết nối VCI""",
        },
        {
            "title": "Ghi dữ liệu chuẩn (baseline) khi hệ thống bình thường",
            "evidence_type": "raw_frames",
            "required_count": 30,
            "hint": "Baseline là mốc so sánh cho các lỗi sau. Nếu chưa đủ frame, ghi thêm một lần nữa.",
            "instruction": """### Các bước
1. Mở Raw Monitor, xác nhận tốc độ CAN 500 kbps
2. Chọn filter **▼ RESPONSE**, quan sát FRAMES, RATE, UNIQUE IDs
3. Dùng **Ghi N giây** (chọn 30 giây) để lưu bản ghi baseline
4. Sang Active Test, bật rồi tắt một đèn báo bất kỳ, xác nhận IPC phản ứng
5. Quay lại Raw Monitor, chọn **▲ REQUEST**, xác nhận thấy frame do app gửi

### Kết quả cần ghi
- RATE (frame/s) và số UNIQUE IDs khi bình thường
- Đèn báo đã thử và phản ứng của IPC
- Kết luận: chuỗi Tablet → USB → VCI → bus → IPC đang hoạt động""",
        },
        {
            "title": "Lỗi 1 — Sai tốc độ CAN (GV tạo)",
            "evidence_type": "screenshot",
            "required_count": 1,
            "hint": "Chỉ thay đổi một yếu tố mỗi lần. Sai tốc độ CAN thì VCI không đọc được frame hợp lệ.",
            "instruction": """### Các bước
1. GV đổi cấu hình tốc độ CAN trong app (nhóm không xem lúc GV thao tác)
2. **Xác nhận triệu chứng**: quan sát Raw Monitor và Active Test, mô tả điều thấy được
3. **Thu thập dữ liệu**: ghi FRAMES, RATE, UNIQUE IDs, so với baseline
4. **Đưa giả thuyết**: lỗi ở khâu nào trong chuỗi? Vì sao?
5. **Kiểm tra cô lập**: kiểm tra cấu hình tốc độ CAN trong app
6. **Sửa và xác nhận**: đặt lại 500 kbps, xác nhận số liệu trở về như baseline; chụp màn hình

### Kết quả cần ghi
- Triệu chứng quan sát được (tự mô tả)
- Số liệu Raw Monitor lúc lỗi và sau khi sửa
- Nguyên nhân và cách xác nhận đã sửa""",
        },
        {
            "title": "Lỗi 2 — Mất kết nối tablet với VCI (GV tạo)",
            "evidence_type": "screenshot",
            "required_count": 1,
            "hint": "Rút USB thì app mất kết nối VCI. Kiểm tra từ khâu gần tablet nhất trước.",
            "instruction": """### Các bước
1. GV tạo lỗi ở khâu kết nối (cáp USB OTG hoặc nguồn VCI)
2. **Xác nhận triệu chứng**: trạng thái kết nối trên app, Raw Monitor có cập nhật không
3. **Thu thập dữ liệu**: thử gửi lệnh Active Test, ghi phản hồi của app
4. **Đưa giả thuyết** và **kiểm tra cô lập** theo thứ tự: cáp OTG → giắc USB của VCI → đèn nguồn VCI
5. **Sửa và xác nhận**: khôi phục kết nối, gửi lại một lệnh Active Test, chụp màn hình

### Kết quả cần ghi
- Thông báo / trạng thái app hiển thị khi lỗi
- Thứ tự các điểm đã kiểm tra và kết quả từng điểm
- Thời gian từ lúc phát hiện đến khi sửa xong""",
        },
        {
            "title": "Lỗi 3 — IPC không phản ứng với lệnh (GV tạo)",
            "evidence_type": "active_test",
            "required_count": 2,
            "hint": "Có frame TX trong Raw Monitor nhưng IPC không phản ứng → khoanh vùng ở IPC: nguồn, chìa khóa, wake-up.",
            "instruction": """### Các bước
1. GV đưa bench về trạng thái IPC chưa sẵn sàng (vd chìa khóa ở OFF hoặc chưa wake-up)
2. **Xác nhận triệu chứng**: bật một đèn báo trong Active Test, quan sát IPC
3. **Thu thập dữ liệu**: Raw Monitor filter **▲ REQUEST** — lệnh có được gửi ra không? Filter **▼ RESPONSE** — có frame từ bus không?
4. **Đưa giả thuyết**: lỗi nằm ở khâu nào, dựa trên dữ liệu vừa thu
5. **Kiểm tra cô lập**: kiểm tra chìa khóa, wake-up cluster, nguồn IPC (tắt nguồn khi thao tác giắc)
6. **Sửa và xác nhận**: bật lại ít nhất 2 đèn báo bằng Active Test, xác nhận IPC phản ứng đúng

### Kết quả cần ghi
- Dữ liệu TX / RX lúc lỗi
- Nguyên nhân tìm được
- Các đèn báo dùng để xác nhận sau khi sửa""",
        },
        {
            "title": "Vẽ lưu đồ chẩn đoán & trả bench (5S)",
            "evidence_type": "screenshot",
            "required_count": 1,
            "hint": "Lưu đồ có ô quyết định (Có/Không) cho từng câu hỏi: có kết nối VCI? có frame RX? lệnh có tác dụng?",
            "instruction": """### Các bước
1. Cả nhóm vẽ lưu đồ chẩn đoán chung cho 3 lỗi vừa làm, theo chuỗi Tablet → USB → VCI → bus → IPC
2. Mỗi ô quyết định ghi rõ dữ liệu dùng để trả lời (Raw Monitor hay Active Test)
3. Chụp ảnh lưu đồ
4. Tắt nguồn bench, rút USB, sắp xếp cáp và dụng cụ theo 5S

### Kết quả cần ghi
- Ảnh lưu đồ chẩn đoán
- Xác nhận bench đã trả về trạng thái chuẩn""",
        },
    ],
    "pre": [
        {
            "text": "Trước khi tháo hoặc cắm giắc dây CAN trên bench, việc đầu tiên cần làm là gì?",
            "options": {"A": "Tắt nguồn bench", "B": "Tăng tốc độ CAN lên 1 Mbps", "C": "Xoá log Raw Monitor", "D": "Bật tất cả đèn báo bằng Active Test"},
            "answer": "A",
            "hint": "Quy tắc an toàn điện: luôn tắt nguồn trước khi thao tác giắc, dây, cầu chì.",
        },
        {
            "text": "Trong quy trình chẩn đoán 5 bước, bước nào đứng ngay sau \"Thu thập dữ liệu\"?",
            "options": {"A": "Sửa và xác nhận", "B": "Xác nhận triệu chứng", "C": "Đưa giả thuyết", "D": "Vệ sinh bench"},
            "answer": "C",
            "hint": "Thứ tự: xác nhận triệu chứng → thu thập dữ liệu → đưa giả thuyết → kiểm tra cô lập → sửa và xác nhận.",
        },
        {
            "text": "Chữ S nào trong 5S tương ứng với việc \"chỉ giữ trên bàn những dụng cụ cần cho bài\"?",
            "options": {"A": "Sạch sẽ", "B": "Sàng lọc", "C": "Săn sóc", "D": "Sẵn sàng"},
            "answer": "B",
            "hint": "Sàng lọc = loại bỏ thứ không cần thiết khỏi khu vực làm việc.",
        },
        {
            "text": "Nếu cấu hình tốc độ CAN trong app khác với tốc độ thật của bus (500 kbps), điều gì xảy ra?",
            "options": {"A": "IPC tự đổi tốc độ theo app", "B": "Dữ liệu vẫn đọc đúng nhưng chậm hơn", "C": "Đèn báo trên IPC sáng hết", "D": "VCI không đọc được frame hợp lệ từ bus"},
            "answer": "D",
            "hint": "Các nút trên bus phải cùng tốc độ bit; sai tốc độ thì không giải mã được frame.",
        },
        {
            "text": "Khi kiểm tra cô lập lỗi, vì sao mỗi lần chỉ nên thay đổi một yếu tố?",
            "options": {"A": "Để biết chắc thay đổi nào làm triệu chứng thay đổi", "B": "Để tiết kiệm pin tablet", "C": "Vì app chỉ cho phép một thao tác", "D": "Để Raw Monitor ghi được nhiều frame hơn"},
            "answer": "A",
            "hint": "Thay nhiều thứ cùng lúc thì không xác định được nguyên nhân thật.",
        },
    ],
    "post": [
        {
            "text": "App báo mất kết nối VCI và Raw Monitor không cập nhật. Khâu nào nên kiểm tra trước tiên?",
            "options": {"A": "Đèn báo trên IPC", "B": "Cáp USB OTG giữa tablet và VCI", "C": "Tốc độ kim RPM", "D": "Vị trí cần số"},
            "answer": "B",
            "hint": "Mất kết nối VCI → kiểm tra khâu gần tablet nhất: cáp OTG, giắc USB, nguồn VCI.",
        },
        {
            "text": "Raw Monitor filter ▲ REQUEST có frame do app gửi, nhưng IPC không phản ứng với lệnh Active Test. Giả thuyết hợp lý nhất là gì?",
            "options": {"A": "Cáp USB bị rút", "B": "Tablet hết bộ nhớ", "C": "IPC chưa sẵn sàng (nguồn, chìa khóa hoặc chưa wake-up)", "D": "File CSV bị lỗi"},
            "answer": "C",
            "hint": "Lệnh đã ra tới VCI → khoanh vùng phía IPC.",
        },
        {
            "text": "Mục đích của việc ghi baseline khi hệ thống bình thường là gì?",
            "options": {"A": "Để tăng tốc độ bus", "B": "Để xoá lỗi trong IPC", "C": "Để mở khóa Active Test", "D": "Có mốc so sánh số liệu khi xuất hiện lỗi"},
            "answer": "D",
            "hint": "So RATE, UNIQUE IDs lúc lỗi với baseline giúp nhận ra bất thường.",
        },
        {
            "text": "Sau khi sửa lỗi, bước \"xác nhận\" đúng là gì?",
            "options": {"A": "Kiểm tra lại chức năng và so số liệu với baseline", "B": "Tắt nguồn và kết thúc ngay", "C": "Chỉ xem app còn kết nối", "D": "Đổi sang tốc độ CAN khác để thử"},
            "answer": "A",
            "hint": "Xác nhận = chứng minh hệ thống đã trở về trạng thái bình thường.",
        },
        {
            "text": "Việc nào sau đây KHÔNG được làm khi tạo lỗi trên bench?",
            "options": {"A": "Đổi tốc độ CAN trong app", "B": "Rút cáp USB OTG", "C": "Đảo cực nguồn 12 V của IPC", "D": "Để chìa khóa ở OFF"},
            "answer": "C",
            "hint": "Đảo cực, chập dây có thể làm hỏng ECU — không bao giờ dùng để tạo lỗi.",
        },
    ],
    "report": [
        {
            "type": "image_upload",
            "text": "Tải lên lưu đồ chẩn đoán của nhóm cho chuỗi Tablet → USB → VCI → bus → IPC (có ô quyết định Có/Không).",
            "hint": "Mỗi ô quyết định ghi rõ dữ liệu dùng để trả lời.",
        },
        {
            "type": "free_text",
            "text": "Với từng lỗi (1, 2, 3): mô tả triệu chứng, dữ liệu thu được, giả thuyết, nguyên nhân thật và cách xác nhận đã sửa.",
            "hint": "Viết theo đúng 5 bước của quy trình chẩn đoán.",
        },
        {
            "type": "free_text",
            "text": "Nhóm đã thực hiện 5S và an toàn điện thế nào trong buổi? Có tình huống nào suýt mất an toàn không?",
            "hint": "Nêu cụ thể: điện áp đo được, lúc nào tắt nguồn, sắp xếp cáp ra sao.",
        },
        {
            "type": "free_text",
            "text": "Phân công vai trò trong nhóm (người thao tác, người ghi số liệu, người vẽ lưu đồ...) và nhận xét về cách phối hợp.",
            "hint": "L.O.3 — hợp tác nhóm.",
        },
    ],
}
