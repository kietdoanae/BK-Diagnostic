"""Bài 4 – gộp LAB-05 (quy trình chẩn đoán) và LAB-06 (chẩn đoán lỗi do GV tạo), 2026-12-13. Bản cũ: _old/lab05.py, _old/lab06.py.
22/12/2026: sửa theo bản soát REVIEW_LAB-04 (bảng giờ 240', lỗi tốc độ CAN cần kết nối lại VCI, danh sách 5 lỗi bốc thăm, bước 6 và 9 đổi bằng chứng)."""
LAB = {
    "code": "LAB-04",
    "order": 4,
    "title": "Quy trình chẩn đoán và chẩn đoán lỗi trên mạng CAN",
    "pre_threshold": 60,
    "description": """### Chuẩn đầu ra
- **CĐR01** – Đo, kiểm tra được tín hiệu điện áp của các cảm biến/phần tử chấp hành và thông số vận hành của động cơ. Trong bài này: áp dụng quy trình chẩn đoán 5 bước; dùng số liệu Raw Monitor (FRAMES, RATE, UNIQUE IDs, ▲/▼) và Active Test để khoanh vùng lỗi trong chuỗi máy tính bảng → USB → VCI → bus CAN → IPC; vẽ lưu đồ chẩn đoán; tính chênh lệch so với baseline. Ứng với CĐR1.5, 1.8, 1.9, 1.10.
- **CĐR02** – Sử dụng an toàn, đúng kỹ thuật các dụng cụ/thiết bị đo. Trong bài này: đọc điện áp trên màn hình nguồn bench và kiểm tra cực tính trước khi cấp nguồn; dùng đúng chức năng của thiết bị chẩn đoán. Ứng với CĐR2.1, 2.2.
- **CĐR03** – Cải thiện khả năng làm việc nhóm. Trong bài này: phân vai, phối hợp khi chẩn đoán lỗi chưa biết trước. Ứng với CĐR3.1, 3.2.
- **CĐR04** – Viết được một bài báo cáo thí nghiệm hoàn chỉnh. Trong bài này: báo cáo có bảng số liệu từng lỗi, biểu đồ cột RATE, lưu đồ và nhận xét. Ứng với CĐR4.1, 4.2, 4.3.
- **CĐR05** – Tuân thủ các quy định đặt ra khi thực hiện thí nghiệm. Trong bài này: làm 5S và giữ an toàn điện 12 V trong suốt buổi. Ứng với CĐR5.1, 5.3.

### Thiết bị
- Bench IPC + BCM + cụm chìa khóa Ford Ranger, nguồn 12 V DC có màn hình
- VCI (STM32 + MCP2515), cáp USB OTG, máy tính bảng có app BK Diagnostic
- Phiếu kiểm tra 5S, giấy A3 vẽ lưu đồ

### Thời lượng (4 giờ, kể cả chuẩn bị)
Chuẩn bị bench, 5S, phân vai 10' → Quiz đầu buổi 15' → Lý thuyết 15' → An toàn và ghi baseline 15' → 3 lỗi mẫu + lưu đồ 75' → 2 case bốc thăm 60' → So baseline, trả bench 15' → Báo cáo nhóm + quiz cuối buổi 35'""",
    "steps": [
        {
            "title": "Lý thuyết nền – An toàn xưởng và quy trình chẩn đoán",
            "evidence_type": "none",
            "required_count": 0,
            "hint": "Đọc kỹ trước khi thao tác. GV có thể hỏi nhanh từng nhóm.",
            "instruction": """### Chuẩn đầu ra: CĐR1.8, CĐR5.1, CĐR5.3
Trong bước này: nắm quy tắc an toàn và quy trình chẩn đoán dùng trong buổi.

### 5S tại bench
- **Sàng lọc**: chỉ để trên bàn dụng cụ cần cho bài.
- **Sắp xếp**: máy tính bảng, VCI và cáp đặt cố định, dây không vắt ngang lối đi.
- **Sạch sẽ**: không để nước, đồ ăn gần bench.
- **Săn sóc**: kiểm tra cáp, giắc trước và sau buổi.
- **Sẵn sàng**: trả bench về trạng thái chuẩn khi kết thúc.

### An toàn điện 12 V
- **Tắt nguồn** bench trước khi tháo hoặc cắm giắc, dây CAN, cầu chì.
- Trước khi cấp nguồn, kiểm tra **đúng cực** và đọc điện áp trên màn hình nguồn. Đảo cực có thể làm hỏng ECU.
- Không chập dây, không tháo điện trở đầu cuối của bus.

### Quy trình chẩn đoán 5 bước
1. **Xác nhận triệu chứng**: mô tả đúng điều quan sát được, chưa vội kết luận.
2. **Thu thập dữ liệu** bằng Raw Monitor và Active Test: FRAMES, RATE, UNIQUE IDs, frame ở ▲ REQUEST và ▼ RESPONSE, cột DELAY.
3. **Đưa giả thuyết**: lỗi nằm ở khâu nào trong chuỗi máy tính bảng → USB → VCI → bus → IPC.
4. **Kiểm tra cô lập**: mỗi lần chỉ thay đổi **một** yếu tố và ghi kết quả.
5. **Sửa và xác nhận**: so số liệu với baseline, thử lại chức năng.

### Dấu hiệu theo từng khâu
- Raw Monitor báo **VCI Offline**: lỗi nằm ở khâu máy tính bảng, cáp USB hoặc VCI.
- **VCI Online** nhưng ▼ RESPONSE không có frame mới: xem IPC đã được đánh thức chưa, sau đó mới tới tốc độ CAN và đường bus.
- VCI Online, ▼ RESPONSE vẫn có frame mới, có frame ở ▲ REQUEST nhưng IPC không phản ứng: lỗi nằm phía IPC, cần xem trạng thái khóa điện app đang phát ở 0x3B3, chuỗi đánh thức và nguồn.
- App ghi frame vào ▲ REQUEST ngay trước khi đẩy xuống VCI. Frame có ở ▲ REQUEST chỉ chứng tỏ app đã gửi, chưa chứng tỏ frame đã lên bus; phải xem thêm VCI Online và ▼ RESPONSE.
- Đèn báo không tắt dù đã tắt icon: có nguồn khác đang gửi frame lặp, thường là FRAME COMPOSER.
- Sai tốc độ CAN và rút giắc CAN tại khối nối VCI cho cùng một biểu hiện trên app: VCI Online và ▼ RESPONSE không có frame nào. Khi rút giắc tại VCI, bus của bench chỉ còn một điện trở 120 Ω ở phía hộp mô hình. Dây giữa IPC và BCM ngắn nên hai ECU này có thể vẫn trao đổi được với nhau, nhưng máy tính bảng không thấy frame nào. Muốn phân biệt hai lỗi, mở Settings → CAN Bus Speed xem giá trị và quan sát IPC.

### Lỗi trên bus CAN
- Mỗi nút CAN có hai bộ đếm lỗi: TEC đếm lỗi khi phát, REC đếm lỗi khi nhận. Bộ đếm tăng khi nút phát hiện lỗi và giảm dần khi truyền, nhận thành công.
- Khi cả hai bộ đếm còn từ 127 trở xuống, nút ở trạng thái **error active**. Nút này phát error frame mỗi khi thấy lỗi, làm frame đang truyền bị hủy để các nút khác cùng biết.
- Khi TEC hoặc REC vượt 127, nút chuyển sang **error passive**. Nút vẫn phát và nhận được, nhưng khi thấy lỗi chỉ phát cờ lỗi gồm 6 bit lặn, không phá được frame của nút khác.
- Khi TEC vượt 255, nút vào trạng thái **bus-off** và tách khỏi bus, không phát gì nữa cho tới khi khôi phục hoặc được khởi động lại.
- VCI chạy ở chế độ normal. Khi bị đặt sai tốc độ, VCI thấy mọi frame trên bus đều sai và phát error frame. Nếu còn luồng frame OFF của Active Test đang chạy, VCI vẫn cố phát, lần phát nào cũng hỏng nên TEC tăng nhanh: VCI sang error passive rồi vào bus-off. MCP2515 tự khôi phục sau khi thấy đủ 128 lần 11 bit lặn liên tiếp trên bus, rồi quá trình này lặp lại. Vì vậy trong lỗi sai tốc độ CAN, IPC có thể báo lỗi hoặc có biểu hiện bất thường.
- Bus CAN tốc độ cao cần hai điện trở 120 Ω ở hai đầu để chống phản xạ tín hiệu. Hai điện trở song song cho khoảng 60 Ω giữa CAN-H và CAN-L. Thiếu một điện trở thì điện trở bus tăng lên 120 Ω, tín hiệu phản xạ ở đầu hở làm sườn xung bị méo; bus ngắn như bench có thể vẫn chạy nhưng dễ lỗi khi dây dài. Thừa một điện trở thì ba điện trở song song chỉ còn khoảng 40 Ω, bộ phát phải cấp dòng lớn hơn và biên độ tín hiệu vi sai giảm.

### Lưu ý khi dùng app trong bài này
- Bài này không dùng màn hình OBD-II. Mở màn hình OBD-II thì app dừng mọi luồng phát của Active Test và FRAME COMPOSER, đồng thời đổi cấu hình VCI, nên lỗi GV đang tạo có thể mất.
- Tốc độ chọn trong **Settings → CAN Bus Speed** chỉ có hiệu lực khi VCI kết nối lại: bấm **Disconnect** rồi **Connect**.
- Thiết lập tốc độ lưu theo tài khoản đăng nhập trên máy tính bảng, nên cuối buổi phải kiểm tra đã về 500 kbps. Không chọn 1000 kbps: bus của bench chạy 500 kbps, và module MCP2515 dùng thạch anh 8.000 MHz không tạo được đúng tốc độ 1000 kbps.
- App gửi chuỗi frame đánh thức cho IPC khi mở màn hình Active Test lúc VCI đang kết nối. Muốn gửi lại thì thoát ra rồi mở lại Active Test. Màn hình IPC chỉ sáng khi app phát frame nền của 0x3B3, tức sau khi bấm một nút cửa.
- Sau khi đã bật rồi tắt một icon, app vẫn phát frame OFF của icon đó mỗi 10 ms, nên RATE của ▲ REQUEST không về 0.""",
        },
        {
            "title": "An toàn, 5S và ghi baseline",
            "evidence_type": "raw_frames",
            "required_count": 30,
            "hint": "Baseline là mốc so sánh cho mọi lỗi sau; phải ghi trước khi GV tạo lỗi.",
            "instruction": """### Chuẩn đầu ra: CĐR2.1, CĐR2.2, CĐR5.1, CĐR5.3
### Các bước
1. Thực hiện 5S tại bench; kiểm tra bằng mắt giắc IPC, BCM, VCI và dây.
2. Xác nhận dây đỏ ở cọc +, dây đen ở cọc − của nguồn bench, rồi cấp nguồn. Đọc điện áp trên màn hình nguồn.
3. Cắm cáp USB OTG, bấm **Connect**, mở Active Test: app gửi chuỗi đánh thức. Bật rồi tắt nút **Driver door** để màn hình IPC sáng.
4. Kiểm tra Settings → CAN Bus Speed là 500 kbps; nếu khác thì chọn lại 500 kbps rồi bấm Disconnect và Connect. Mở Raw Monitor, bấm **CLEAR**, chọn **▼ RESPONSE**. Sau khoảng 30 s ghi FRAMES, RATE, UNIQUE IDs rồi bấm **Record 30 s** trong panel để lưu baseline.
5. Active Test: bật rồi tắt 1 đèn báo, xác nhận IPC phản ứng; ở Raw Monitor chọn **▲ REQUEST** thấy frame app gửi.

### Kết quả cần ghi
- Điện áp đọc trên màn hình nguồn lúc đầu buổi (V) và cực tính.
- FRAMES, RATE (frame/s) và UNIQUE IDs của ▼ RESPONSE lúc ghi baseline.""",
        },
        {
            "title": "Lỗi mẫu 1 – Sai tốc độ CAN (GV tạo)",
            "evidence_type": "screenshot",
            "required_count": 1,
            "hint": "Chỉ thay đổi một yếu tố mỗi lần. Sai tốc độ CAN thì VCI không đọc được frame hợp lệ.",
            "instruction": """### Chuẩn đầu ra: CĐR1.5, CĐR1.10
### Các bước
1. GV bấm STOP nếu FRAME COMPOSER đang gửi lặp (REPEAT), vào Settings → CAN Bus Speed chọn 125 hoặc 250 kbps, rồi bấm Disconnect và Connect để VCI nhận tốc độ mới. Nhóm không xem lúc GV thao tác.
2. **Xác nhận triệu chứng**: trạng thái VCI, ▼ RESPONSE có frame mới không, IPC có biểu hiện gì. Ở lỗi này chưa bấm thêm lệnh Active Test cho tới khi sửa xong.
3. **Thu thập dữ liệu**: ở Raw Monitor bấm **CLEAR**, chọn **▼ RESPONSE**, sau khoảng 30 s ghi FRAMES, RATE, UNIQUE IDs và so với baseline.
4. **Đưa giả thuyết** và **kiểm tra cô lập**: mở Settings, đọc giá trị CAN Bus Speed.
5. **Sửa và xác nhận**: chọn lại 500 kbps, bấm Disconnect rồi Connect, mở lại Active Test; bấm CLEAR rồi so số liệu với baseline; bấm Take screenshot.

### Kết quả cần ghi
- Triệu chứng; số liệu lúc lỗi và sau khi sửa; nguyên nhân; thời gian chẩn đoán.""",
        },
        {
            "title": "Lỗi mẫu 2 – Mất kết nối máy tính bảng với VCI (GV tạo)",
            "evidence_type": "screenshot",
            "required_count": 1,
            "hint": "Kiểm tra từ khâu gần máy tính bảng nhất trước.",
            "instruction": """### Chuẩn đầu ra: CĐR1.5, CĐR1.10
### Các bước
1. GV rút cáp USB OTG ở phía máy tính bảng hoặc phía VCI.
2. **Xác nhận triệu chứng**: ô trạng thái VCI trên Raw Monitor là Online hay Offline, danh sách frame có cập nhật không.
3. **Thu thập dữ liệu**: thử gửi lệnh Active Test, ghi phản hồi của app. Nếu Raw Monitor không cập nhật, ghi dấu – cho FRAMES, RATE, UNIQUE IDs.
4. **Kiểm tra cô lập** theo thứ tự: cáp OTG phía máy tính bảng, rồi giắc USB của VCI, cuối cùng thử cáp OTG khác.
5. **Sửa và xác nhận**: cắm lại cáp, cho phép truy cập USB nếu Android hỏi, bấm Connect, mở lại Active Test, gửi một lệnh rồi bấm Take screenshot.

### Kết quả cần ghi
- Thông báo của app khi lỗi; thứ tự điểm đã kiểm tra và kết quả từng điểm; thời gian chẩn đoán.""",
        },
        {
            "title": "Lỗi mẫu 3 – IPC không phản ứng với lệnh (GV tạo)",
            "evidence_type": "active_test",
            "required_count": 2,
            "hint": "Có frame ở ▲ REQUEST nhưng IPC không phản ứng thì khoanh vùng phía IPC: đọc B0 của 0x3B3 ở ▲ REQUEST, rồi tới chuỗi đánh thức.",
            "instruction": """### Chuẩn đầu ra: CĐR1.5, CĐR1.10
### Các bước
1. GV mở Active Test, bật rồi tắt icon **Cluster wake-up**. Từ lúc này app phát 0x3B3 với B0 = 0x10, tức báo khóa ở LOCK. Nhóm không xem lúc GV thao tác.
2. **Xác nhận triệu chứng**: bật một đèn cảnh báo trong Active Test, ví dụ ABS hoặc Check Engine, quan sát IPC. Chưa bấm icon Cluster wake-up, Lights on và các nút cửa.
3. **Thu thập dữ liệu**: bấm **CLEAR**; ▲ REQUEST có frame lệnh không? Chọn ▼ RESPONSE, sau khoảng 30 s ghi FRAMES, RATE, UNIQUE IDs và so với baseline.
4. **Kiểm tra cô lập**: ở ▲ REQUEST đọc frame 0x3B3 app đang phát và xem B0. B0 = 0x10 là app đang báo khóa ở LOCK. Không tháo giắc hay dây nguồn IPC.
5. **Sửa và xác nhận**: bật icon Cluster wake-up để app phát lại trạng thái ON; nếu màn hình IPC chưa sáng thì bật rồi tắt nút Driver door. Bật lại ít nhất 2 đèn báo; GV xác nhận bằng mắt IPC phản ứng đúng.

### Kết quả cần ghi
- Dữ liệu TX / RX lúc lỗi; nguyên nhân; các đèn dùng để xác nhận.""",
        },
        {
            "title": "Vẽ lưu đồ chẩn đoán chung",
            "evidence_type": "none",
            "required_count": 0,
            "hint": "Gợi ý ô quyết định: VCI có Online không? ▼ RESPONSE có frame mới không? Lệnh Active Test có tác dụng không?",
            "instruction": """### Chuẩn đầu ra: CĐR1.8, CĐR3.1
### Các bước
1. Cả nhóm vẽ trên giấy A3 lưu đồ chẩn đoán chung cho 3 lỗi mẫu theo chuỗi máy tính bảng → USB → VCI → bus → IPC.
2. Mỗi ô quyết định ghi câu hỏi Có/Không và dữ liệu dùng để trả lời: Raw Monitor, Active Test hay Settings.
3. Đưa GV xem lưu đồ rồi bấm **Step done**. Lưu đồ dùng tiếp cho 2 case bốc thăm và nộp kèm báo cáo giấy.""",
        },
        {
            "title": "Case bốc thăm A – lỗi chưa biết trước",
            "evidence_type": "screenshot",
            "required_count": 1,
            "hint": "Đừng sửa ngay khi đoán được. Thu dữ liệu chứng minh giả thuyết trước.",
            "instruction": """### Chuẩn đầu ra: CĐR1.10, CĐR3.1, CĐR5.3
### Lỗi GV có thể tạo
- Sai tốc độ CAN: Settings → CAN Bus Speed đặt 125 hoặc 250 kbps.
- Cáp USB OTG bị rút.
- Icon Cluster wake-up bị tắt, app phát 0x3B3 báo khóa ở LOCK.
- Một frame được phát lặp bằng FRAME COMPOSER ở tab SEND của Raw Monitor.
- Giắc CAN bị rút tại khối nối VCI. GV rút khi đã tắt nguồn bench.

Bốc thăm trong cả 5 case. Nếu trúng lỗi đã làm ở phần lỗi mẫu, GV tạo lỗi theo cách khác lần trước, ví dụ đặt 125 kbps thay cho 250 kbps, hoặc rút cáp OTG ở đầu còn lại. Nhóm **không được** tháo điện trở đầu cuối, chập dây hay đảo cực.

### Các bước
1. Bốc thăm case, báo GV tạo lỗi.
2. Thực hiện đủ 5 bước chẩn đoán; tắt nguồn trước khi chạm dây, giắc.
3. Sau khi sửa, nếu màn hình IPC chưa sáng thì bật rồi tắt nút Driver door. Bấm Take screenshot ở Raw Monitor hoặc Active Test; bổ sung nhánh lưu đồ.

### Kết quả cần ghi
- Triệu chứng | số liệu so với baseline | giả thuyết | nguyên nhân thật | cách xác nhận | thời gian.""",
        },
        {
            "title": "Case bốc thăm B – xác nhận bằng Active Test",
            "evidence_type": "active_test",
            "required_count": 2,
            "hint": "Xác nhận cuối cùng: bật/tắt ít nhất 2 chức năng sau khi sửa.",
            "instruction": """### Chuẩn đầu ra: CĐR1.10, CĐR3.2
### Các bước
1. Bốc thăm case thứ hai, khác case A, báo GV tạo lỗi.
2. Thực hiện 5 bước chẩn đoán. Nếu nghi frame lặp, xem SEND LOG ở tab SEND.
3. **Sửa và xác nhận**: dùng Active Test bật rồi tắt ít nhất 2 đèn báo hoặc cần số; GV xác nhận bằng mắt IPC phản ứng đúng.
4. Hoàn thiện lưu đồ.

### Kết quả cần ghi
- Như case A; thêm: dữ liệu nào giúp phân biệt case B với case A.""",
        },
        {
            "title": "So sánh baseline cuối buổi, xuất dữ liệu và trả bench",
            "evidence_type": "raw_frames",
            "required_count": 30,
            "hint": "Bench phải trở về đúng trạng thái baseline trước khi rời bàn.",
            "instruction": """### Chuẩn đầu ra: CĐR1.9, CĐR4.1, CĐR4.2, CĐR4.3, CĐR5.1
### Các bước
1. Kiểm tra bench đã hết lỗi: Settings → CAN Bus Speed là 500 kbps, FRAME COMPOSER không còn gửi lặp, giắc CAN tại khối nối VCI đã cắm chặt, 0x3B3 ở ▲ REQUEST không còn B0 = 0x10. Thiết lập tốc độ lưu theo tài khoản nên buổi sau vẫn giữ. Bật rồi tắt 1 đèn báo trong Active Test, xác nhận IPC phản ứng đúng.
2. Ở Raw Monitor bấm CLEAR, chọn ▼ RESPONSE. Sau khoảng 30 s ghi FRAMES, RATE, UNIQUE IDs rồi bấm **Record 30 s** để lưu bản ghi cuối buổi. Đọc điện áp trên màn hình nguồn.
3. So với baseline đầu buổi, tính chênh lệch (%).
4. Chọn ALL, bấm **PAUSE** rồi **EXPORT .CSV**. Tệp chứa danh sách đang hiển thị, tối đa 50.000 frame gần nhất, lưu trong thư mục Download của máy tính bảng (thông báo ghi Saved to Downloads). Bấm **RESUME**.
5. Rút cáp USB OTG, ngắt nguồn bench, rồi sắp xếp cáp, dụng cụ và vệ sinh bàn theo 5S.

### Kết quả cần ghi
- Bảng so sánh baseline đầu / cuối buổi (điện áp, FRAMES, RATE, UNIQUE IDs) và chênh lệch (%).
- Biểu đồ cột RATE của baseline và 3 lỗi mẫu, vẽ trong báo cáo.
- Xác nhận đã trả bench.""",
        },
    ],
    "pre": [
        {
            "text": "Trước khi tháo hoặc cắm giắc dây CAN trên bench, việc đầu tiên cần làm là gì?",
            "options": {"A": "Tắt nguồn bench", "B": "Tăng tốc độ CAN lên 1000 kbps", "C": "Xóa log Raw Monitor", "D": "Bật tất cả đèn báo bằng Active Test"},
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
            "text": "Nếu tốc độ CAN của VCI khác với tốc độ thật của bus (500 kbps), điều gì xảy ra?",
            "options": {"A": "IPC tự đổi tốc độ theo app", "B": "Dữ liệu vẫn đọc đúng nhưng chậm hơn", "C": "Đèn báo trên IPC sáng hết", "D": "VCI không đọc được frame hợp lệ từ bus"},
            "answer": "D", "lo": "CĐR01",
            "hint": "Các nút trên bus phải cùng tốc độ bit; sai tốc độ thì không giải mã được frame.",
        },
        {
            "text": "Khi kiểm tra cô lập lỗi, vì sao mỗi lần chỉ nên thay đổi một yếu tố?",
            "options": {"A": "Để biết chắc thay đổi nào làm triệu chứng thay đổi", "B": "Để tiết kiệm pin máy tính bảng", "C": "Vì app chỉ cho phép một thao tác", "D": "Để Raw Monitor ghi được nhiều frame hơn"},
            "answer": "A", "lo": "CĐR01",
            "hint": "Thay nhiều thứ cùng lúc thì không xác định được nguyên nhân thật.",
        },
    ],
    "post": [
        {
            "text": "Raw Monitor báo VCI Offline và danh sách frame không cập nhật. Khâu nào nên kiểm tra trước tiên?",
            "options": {"A": "Đèn báo trên IPC", "B": "Cáp USB OTG giữa máy tính bảng và VCI", "C": "Đồng hồ vòng tua", "D": "Vị trí cần số"},
            "answer": "B", "lo": "CĐR01",
            "hint": "Mất kết nối VCI → kiểm tra khâu gần máy tính bảng nhất: cáp OTG phía máy tính bảng, rồi phía VCI.",
        },
        {
            "text": "Raw Monitor bộ lọc ▲ REQUEST có frame do app gửi, nhưng IPC không phản ứng với lệnh Active Test. Giả thuyết hợp lý nhất là gì?",
            "options": {"A": "Cáp USB bị rút", "B": "Máy tính bảng hết bộ nhớ", "C": "IPC chưa sẵn sàng (đang nhận trạng thái LOCK hoặc chưa được đánh thức)", "D": "Tệp CSV bị lỗi"},
            "answer": "C", "lo": "CĐR01",
            "hint": "Lệnh đã ra tới VCI → khoanh vùng phía IPC.",
        },
        {
            "text": "Mục đích của việc ghi baseline khi hệ thống bình thường là gì?",
            "options": {"A": "Để tăng tốc độ bus", "B": "Để xóa lỗi trong IPC", "C": "Để mở khóa Active Test", "D": "Có mốc so sánh số liệu khi xuất hiện lỗi"},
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
            "options": {"A": "Đổi CAN Bus Speed trong Settings", "B": "Rút cáp USB OTG", "C": "Đảo cực nguồn 12 V của IPC", "D": "Tắt icon Cluster wake-up"},
            "answer": "C", "lo": "CĐR05",
            "hint": "Đảo cực, chập dây có thể làm hỏng ECU – không bao giờ dùng để tạo lỗi.",
        },
    ],
    "report": [
        {
            "type": "free_text",
            "text": "Mô tả lưu đồ chẩn đoán của nhóm cho chuỗi máy tính bảng → USB → VCI → bus → IPC (3 lỗi mẫu + 2 case): liệt kê các ô quyết định theo thứ tự, mỗi ô ghi câu hỏi Có/Không và dữ liệu dùng để trả lời. Lưu đồ vẽ tay nộp kèm báo cáo giấy. (CĐR01)",
            "hint": "Ô đầu tiên nên hỏi VCI có Online không.",
            "lo": "CĐR01",
        },
        {
            "type": "free_text",
            "text": "Bảng tổng hợp 5 lỗi (3 mẫu + 2 case): Triệu chứng | Số liệu Raw Monitor / Active Test (FRAMES, RATE, UNIQUE IDs) | Giả thuyết | Nguyên nhân thật | Cách xác nhận | Thời gian chẩn đoán. (CĐR01, CĐR04)",
            "hint": "Viết theo đúng 5 bước của quy trình chẩn đoán.",
            "lo": "CĐR01",
        },
        {
            "type": "free_text",
            "text": "Số liệu an toàn và baseline: điện áp đọc trên màn hình nguồn đầu buổi và cuối buổi (V); FRAMES, RATE và UNIQUE IDs của ▼ RESPONSE đầu buổi và cuối buổi, chênh lệch (%). Bench đã trở về trạng thái bình thường chưa? Nhận xét. (CĐR04, CĐR05)",
            "hint": "Nêu số liệu cụ thể, chênh lệch = (cuối − đầu) / đầu × 100 %.",
            "lo": "CĐR04",
        },
        {
            "type": "free_text",
            "text": "Tự đánh giá theo CĐR01–CĐR05: mỗi CĐR nêu một minh chứng nhóm làm được trong buổi; nêu tình huống suýt mất an toàn nếu có. (CĐR01–CĐR05)",
            "hint": "Vd CĐR05: đọc điện áp, kiểm tra cực tính, tắt nguồn trước khi thao tác giắc.",
            "lo": "CĐR05",
        },
        {
            "type": "free_text",
            "text": "Phân công vai trò trong nhóm (thao tác, ghi số liệu, vẽ lưu đồ) và nhận xét cách phối hợp khi chẩn đoán case chưa biết trước. (CĐR03)",
            "hint": "Ghi họ tên và vai trò từng thành viên có mặt.",
            "lo": "CĐR03",
        },
    ],
}
