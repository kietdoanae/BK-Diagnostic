LAB = {
    "code": "LAB-03",
    "order": 3,
    "title": "Kiểm tra và hiệu chuẩn đồng hồ vòng tua, tốc độ, nhiệt độ",
    "pre_threshold": 60,
    "description": """### Chuẩn đầu ra
- **CĐR01** – Đo, kiểm tra được tín hiệu điện áp của các cảm biến/phần tử chấp hành và thông số vận hành của động cơ. Trong bài này: giải thích hàm truyền giá trị vật lý → giá trị thô (raw) → byte trong frame CAN của đồng hồ vòng tua, tốc độ và của frame nhiệt độ nước; lập bảng hiệu chuẩn vòng tua và tốc độ, tính sai số và đánh giá đồng hồ tốc độ theo UN R39; vẽ lưu đồ kiểm tra khi đồng hồ chỉ sai hoặc không chỉ. Ứng với CĐR1.3, 1.5, 1.8, 1.9, 1.10.
- **CĐR02** – Sử dụng an toàn, đúng kỹ thuật các dụng cụ/thiết bị đo. Trong bài này: dùng đúng GAUGE CONTROL, Raw Monitor và FRAME COMPOSER; nêu được các nguồn sai số khi đọc đồng hồ. Ứng với CĐR2.1, 2.3.
- **CĐR03** – Cải thiện khả năng làm việc nhóm. Trong bài này: phân vai trong nhóm khi đặt giá trị, đọc đồng hồ và ghi số liệu. Ứng với CĐR3.1, 3.2.
- **CĐR04** – Viết được một bài báo cáo thí nghiệm hoàn chỉnh. Trong bài này: lập bảng hiệu chuẩn giá trị đặt ↔ đồng hồ chỉ ↔ frame ghi được, vẽ đồ thị, có sai số và nhận xét. Ứng với CĐR4.1, 4.2, 4.3.
- **CĐR05** – Tuân thủ các quy định đặt ra khi thực hiện thí nghiệm. Trong bài này: tuân thủ nội quy phòng thí nghiệm, trả bench về trạng thái chuẩn. Ứng với CĐR5.1, 5.2.

### Thiết bị
- Bench IPC + BCM + cụm chìa khóa Ford Ranger, VCI (STM32 + MCP2515) lấy nguồn qua USB OTG, máy tính bảng chạy app BK Diagnostic
- Màn hình **Active Test** (panel **GAUGE CONTROL**) và **Raw Monitor** (tab MONITOR và tab SEND)

### Thời lượng (4 giờ, kể cả chuẩn bị)
Chuẩn bị bench, phân vai 15' → Kiểm tra đầu vào 15' → Ôn lý thuyết nền 20' → Thực hành 2,5 h → Câu hỏi báo cáo nhóm + kiểm tra cuối giờ 35' → Thu dọn, trả bench 5' (tổng 240')

Thời lượng tính cho một nhóm trên một bench. Mỗi nhóm dùng một bench; lớp có nhiều nhóm mà chỉ có một bench thì chia thành nhiều buổi.""",
    "steps": [
        {
            "title": "Lý thuyết nền – hàm truyền của đồng hồ",
            "evidence_type": "none",
            "required_count": 0,
            "instruction": """### Chuẩn đầu ra: CĐR1.3, CĐR1.5, CĐR2.3
Trong bước này: hiểu cách cụm đồng hồ (IPC) biến byte trong frame CAN thành giá trị hiển thị, để kiểm tra và hiệu chuẩn đồng hồ.

### Ba đại lượng trong GAUGE CONTROL
- **Đồng hồ vòng tua** hiện trên màn hình bên phải của cụm đồng hồ, nhận giá trị từ CAN 0x204. Giá trị thô (raw) bằng INT(RPM × 0,5), tức app bỏ phần lẻ. Raw nằm ở **B3 là byte cao, B4 là byte thấp**. Độ phân giải là 2 rpm, thanh trượt đặt được từ 0 đến 7000 rpm.
- **Đồng hồ tốc độ** là đồng hồ kim, nhận giá trị từ CAN 0x202. Raw bằng tốc độ tính theo km/h nhân 100, nằm ở **B6 là byte cao, B7 là byte thấp**; khi đang phát, B4 luôn là F0. Frame có độ phân giải 0,01 km/h nhưng thanh trượt chỉ đặt được số nguyên km/h, từ 0 đến 220 km/h. Giá trị lẻ phải gửi bằng FRAME COMPOSER.
- **Nhiệt độ nước làm mát**: app phát giá trị này bằng CAN 0x156. Giá trị nằm ở **B0**, còn B4 luôn là 07. Thanh trượt đặt được từ 60 đến 120 °C. B0 là hàm từng đoạn theo nhiệt độ đặt T, gồm hai đoạn gần tuyến tính và bão hòa ở 60 °C và 120 °C:
- Khi T ≤ 60 °C, B0 bằng 110, đây là mức bão hòa dưới.
- Khi 60 < T ≤ 90 °C, B0 = INT(T × 7/6) + 40, tức B0 tăng khoảng 1,17 cho mỗi °C.
- Khi 90 < T < 120 °C, B0 = INT((T − 90) × 37/30) + 145, tức B0 tăng khoảng 1,23 cho mỗi °C.
- Khi T ≥ 120 °C, B0 bằng 182, đây là mức bão hòa trên.
- Hàm truyền của 0x156 lấy theo cấu hình của app; bench không có hộp động cơ nên không có frame 0x156 gốc để đối chiếu. Ở lần kiểm ngày 24/12/2026, số nhiệt độ trên màn hình cụm đồng hồ chưa thay đổi theo frame này. Vì vậy trong bài, vòng tua và tốc độ được hiệu chuẩn trên đồng hồ, còn nhiệt độ nước chỉ kiểm tra ở phía frame.

### Ví dụ tính
1. 3000 rpm cho raw 1500, tức 0x05DC, nên frame 0x204 là **00 00 00 05 DC 00 00 00**.
2. 60 km/h cho raw 6000, tức 0x1770, nên frame 0x202 là **00 00 00 00 F0 00 17 70**.
3. 90 °C cho B0 = INT(90 × 7/6) + 40 = 105 + 40 = 145, tức 0x91, nên frame 0x156 là **91 00 00 00 07 00 00 00**.

### Cách app gửi
- Bấm nút **GAUGE** trong Active Test để mở panel **GAUGE CONTROL**, có ba thanh trượt RPM, SPEED và COOLANT.
- Bấm **START** thì cứ mỗi 100 ms app gửi một lượt ba frame theo thứ tự RPM, tốc độ, nhiệt độ. Mỗi ID có chu kỳ 100 ms, cả ba ID cộng lại khoảng 30 frame/s.
- Bấm **STOP** thì app ngừng phát và gửi một lần ba frame đưa các giá trị về 0 rpm, 0 km/h và 60 °C: frame RPM toàn 00, frame tốc độ toàn 00, kể cả B4 vốn là F0 khi đang phát, và frame nhiệt độ 6E 00 00 00 07 00 00 00. Ba thanh trượt cũng trở về 0, 0 và 60 °C.
- Mọi frame app gửi đều hiện trong Raw Monitor ở bộ lọc **▲ REQUEST**. Cột DECODED ghi giá trị app đã gửi, ví dụ "Gauge RPM=3000".
- Kéo thanh trượt đến khi số hiển thị đúng giá trị cần đặt. Nếu không dừng đúng được thì lấy giá trị app hiển thị làm giá trị đặt, rồi tính frame, B0 hoặc giới hạn R39 theo giá trị đó.
- Cụm đồng hồ thường lọc và giảm chấn giá trị hiển thị, nên kim và số trên màn hình không nhảy ngay theo frame mà đi dần tới giá trị mới. Chờ đồng hồ đứng yên rồi mới đọc.

### Sai số và tiêu chuẩn
- Sai số tuyệt đối bằng giá trị đồng hồ chỉ trừ giá trị đặt. Sai số tương đối bằng sai số tuyệt đối chia cho giá trị đặt, nhân 100 %.
- **Sai số hệ thống** lặp lại theo cùng một chiều ở mọi lần đo, ví dụ đồng hồ luôn chỉ cao hơn giá trị đặt một lượng gần như không đổi. Sai số này đến từ hiệu chuẩn hoặc thiết kế, nên có thể bù được.
- **Sai số ngẫu nhiên** thay đổi không theo quy luật giữa các lần đo, ví dụ do góc nhìn hoặc do ước lượng giữa hai vạch. Sai số này giảm khi đo nhiều lần rồi lấy trung bình.
- Theo UN R39, tốc độ hiển thị không được nhỏ hơn tốc độ thật và phải thỏa 0 ≤ Vchỉ − Vthật ≤ 0,1 × Vthật + 4 km/h. Vì vậy đồng hồ tốc độ thường được chỉnh để chỉ cao hơn tốc độ thật một chút.
- Trên bench, tốc độ thật là giá trị đặt trong frame 0x202. Bất đẳng thức của R39 dùng ở đây để luyện cách đánh giá và kết luận, không thay cho phép thử R39 trên xe, vốn kiểm tra cả cảm biến, lốp và đồng hồ.
- Kiểm tra đồng hồ là một hạng mục trong bảo dưỡng định kỳ. Đồng hồ chỉ sai làm người lái đánh giá sai tình trạng xe.""",
            "hint": "Đọc kỹ 3 ví dụ tính, các bước sau đều dùng lại cách tính này.",
        },
        {
            "title": "Chuẩn bị: đánh thức IPC, mở GAUGE CONTROL và Raw Monitor",
            "evidence_type": "screenshot",
            "required_count": 1,
            "instruction": """### Chuẩn đầu ra: CĐR2.1, CĐR3.1, CĐR5.1, CĐR5.2

### Các bước
1. Kiểm tra bench theo checklist an toàn: dây đỏ ở cọc +, dây đen ở cọc −, dây không chạm chập. Cấp nguồn bench, đọc điện áp trên màn hình nguồn.
2. Cắm cáp USB OTG vào VCI, bấm **Connect** cạnh ô trạng thái VCI trên thanh tiêu đề. Kiểm tra **Settings → CAN Bus Speed** là 500 kbps. Khi VCI đã kết nối, mở màn hình **Active Test**: app tự gửi chuỗi đánh thức cụm đồng hồ và báo "Cluster wake-up sent".
3. Bật rồi tắt nút **Driver door** ở đáy màn hình: app phát frame nền của 0x3B3 và màn hình cụm đồng hồ sáng lên. Nếu chưa sáng, thoát ra rồi mở lại Active Test và làm lại.
4. Bấm nút **GAUGE** để mở panel **GAUGE CONTROL**, để RPM và SPEED ở 0, COOLANT ở 60 °C, chưa bấm START.
5. Mở **Raw Monitor**, tab MONITOR, chọn bộ lọc **▲ REQUEST** để chỉ xem frame app gửi.
6. Phân công trong nhóm: một người thao tác máy tính bảng, một người đọc đồng hồ, một người ghi bảng số liệu.

### Kết quả cần ghi
- Bấm **Take screenshot** trong panel bước khi Raw Monitor đã hiện frame đánh thức.""",
            "hint": "Cụm đồng hồ không sáng thì kiểm tra nguồn bench, cáp USB, VCI đã Connect, rồi mở lại Active Test và bật, tắt lại nút Driver door. Vẫn không được mới báo GV.",
        },
        {
            "title": "Kiểm tra đồng hồ vòng tua tại 5 điểm",
            "evidence_type": "raw_frames",
            "required_count": 1000,
            "instruction": """### Chuẩn đầu ra: CĐR1.3, CĐR1.5, CĐR1.9, CĐR2.1, CĐR2.3, CĐR3.2

### Các bước
1. Trên giấy, tính trước frame 0x204 cho 5 điểm: 1000, 2000, 3000, 5000, 7000 rpm. Ví dụ 2000 rpm cho raw 1000, tức 0x03E8, nên B3 là 03 và B4 là E8.
2. Trong GAUGE CONTROL, kéo thanh trượt RPM đến 1000 rồi bấm **START**.
3. Chờ đồng hồ ổn định. Trong panel bước chọn **10s** rồi bấm **Record 10 s**; trong lúc ghi, đọc vòng tua trên màn hình bên phải của cụm đồng hồ và ghi vào bảng.
4. Lặp lại cho 4 điểm còn lại, mỗi điểm một bản ghi Record 10 s. Có thể đổi thanh trượt trong khi vẫn START.
5. Trong Raw Monitor, so frame 0x204 thực tế với frame đã tính. Cột DECODED cho biết giá trị app đã gửi.

### Kết quả cần ghi
- Bảng: RPM đặt, frame 0x204 tính, frame 0x204 ghi được, RPM đồng hồ chỉ, sai số tuyệt đối, sai số %.
- Các bản ghi frame của 5 điểm. Panel cộng dồn số frame của các bản ghi, cần ít nhất 1000 frame.""",
            "hint": "7000 rpm cho raw 3500, tức 0x0DAC, frame là 00 00 00 0D AC 00 00 00. Ghi đúng giá trị đọc được trên màn hình bên phải.",
        },
        {
            "title": "Kiểm tra đồng hồ tốc độ tại 5 điểm",
            "evidence_type": "raw_frames",
            "required_count": 1000,
            "instruction": """### Chuẩn đầu ra: CĐR1.9, CĐR1.10

### Các bước
1. Tính trước frame 0x202 cho 5 điểm: 20, 40, 60, 100, 120 km/h. Ví dụ 40 km/h cho raw 4000, tức 0x0FA0, nên B6 là 0F và B7 là A0.
2. Kéo thanh trượt SPEED đến từng điểm trong lúc app vẫn đang phát, không bấm STOP.
3. Ở mỗi điểm, chờ kim ổn định, trong panel bước chọn **10s** rồi bấm **Record 10 s** và đọc kim tốc độ.
4. Kiểm tra trong Raw Monitor: khi app đang phát, B4 luôn là F0, giá trị nằm ở B6 và B7.

### Kết quả cần ghi
- Bảng giống bước RPM, thêm cột **đạt / không đạt** theo UN R39: tốc độ hiển thị không nhỏ hơn tốc độ đặt và không lớn hơn 1,1 × tốc độ đặt + 4 km/h.
- Các bản ghi frame của 5 điểm, tổng ít nhất 1000 frame.""",
            "hint": "100 km/h cho raw 10.000, tức 0x2710, frame là 00 00 00 00 F0 00 27 10. Ở 60 km/h, giới hạn trên của R39 là 1,1 × 60 + 4 = 70 km/h.",
        },
        {
            "title": "Kiểm tra frame nhiệt độ nước – hàm truyền từng đoạn",
            "evidence_type": "raw_frames",
            "required_count": 1400,
            "instruction": """### Chuẩn đầu ra: CĐR1.9, CĐR1.10

### Các bước
1. Tính trước byte B0 của frame 0x156 cho 7 điểm: 60, 70, 80, 90, 100, 110, 120 °C, theo hàm từng đoạn ở mục 2.4.1.
2. Kéo thanh trượt COOLANT đến từng điểm trong lúc app vẫn đang phát, không bấm STOP.
3. Ở mỗi điểm, trong panel bước chọn **10s** rồi bấm **Record 10 s**; trong lúc ghi, đọc số nhiệt độ nước trên màn hình cụm đồng hồ và ghi vào bảng, kể cả khi số đó không đổi.
4. Đối chiếu byte B0 ghi được trong Raw Monitor với bảng đã tính, đánh dấu khớp hoặc không khớp cho từng điểm.
5. Nhận xét: frame app gửi có đúng hàm truyền không? Số nhiệt độ trên cụm đồng hồ có thay đổi theo frame không? Nếu frame đúng mà đồng hồ không đổi, nêu ít nhất hai giả thuyết và cách kiểm tra từng giả thuyết.

### Kết quả cần ghi
- Bảng: nhiệt độ đặt, B0 tính (hex), B0 ghi được, khớp hay không, số nhiệt độ trên cụm đồng hồ.
- Nhận xét và các giả thuyết của nhóm, dẫn số liệu ở 7 điểm.
- Các bản ghi frame của 7 điểm, tổng ít nhất 1400 frame.""",
            "hint": "70 °C cho B0 = INT(81,67) + 40 = 121, tức 0x79. 100 °C cho B0 = INT(12,33) + 145 = 157, tức 0x9D. Từ 120 °C trở lên, B0 là 182, tức 0xB6. Gợi ý giả thuyết: sai CAN ID hoặc sai vị trí byte, hoặc cụm đồng hồ cần thêm một frame khác mới nhận nhiệt độ.",
        },
        {
            "title": "Kiểm chứng hàm truyền bằng FRAME COMPOSER",
            "evidence_type": "screenshot",
            "required_count": 1,
            "instruction": """### Chuẩn đầu ra: CĐR1.5, CĐR2.1

### Các bước
1. Trong GAUGE CONTROL bấm **STOP**: app ngừng phát và gửi một lần ba frame đưa các giá trị về 0 rpm, 0 km/h và 60 °C.
2. Nhóm tự chọn một giá trị RPM chưa đo, ví dụ 2500 rpm, rồi tự tính frame 0x204. Với 2500 rpm, raw là 1250, tức 0x04E2, frame là 00 00 00 04 E2 00 00 00.
3. Mở **Raw Monitor**, tab **SEND**. Trong khung **FRAME COMPOSER** nhập CAN ID (hex) là 204, Data là 8 byte vừa tính, Interval (ms) là 100, rồi bấm **REPEAT**.
4. Đọc vòng tua trên cụm đồng hồ, so với giá trị nhóm chọn.
5. Bấm **STOP** trong FRAME COMPOSER, quan sát đồng hồ vòng tua trong khoảng 5 s. Sau đó bấm **SEND ONCE** với cùng frame đó và quan sát tiếp.

### Kết quả cần ghi
- Chụp màn hình khung FRAME COMPOSER đang gửi lặp, thấy cả SEND LOG.
- Ghi giá trị chọn, frame tính, giá trị đồng hồ chỉ, nhận xét khi chỉ gửi một lần so với khi gửi lặp.""",
            "hint": "Vòng tua không lên thì kiểm tra ô CAN ID đã nhập 204 (ô này nhận số hex), Data đủ 8 byte, byte cao ở B3.",
        },
        {
            "title": "Xuất dữ liệu và tổng hợp bảng hiệu chuẩn",
            "evidence_type": "screenshot",
            "required_count": 1,
            "instruction": """### Chuẩn đầu ra: CĐR1.9, CĐR2.3, CĐR4.1, CĐR4.2, CĐR4.3

### Các bước
1. Trong GAUGE CONTROL đặt lại một điểm bất kỳ, ví dụ 3000 rpm, 60 km/h, 90 °C, bấm **START**. Trong Raw Monitor bấm **CLEAR** rồi chờ khoảng 20 s.
2. Trong Raw Monitor, tab MONITOR, chọn bộ lọc **▲ REQUEST**, bấm **PAUSE** rồi bấm **EXPORT .CSV**. Khi thông báo Saved to Downloads hiện, bấm **Take screenshot**.
3. Bấm **RESUME**, rồi bấm **STOP** trong GAUGE CONTROL.
4. Mở tệp CSV trong thư mục Download của máy tính bảng hoặc chép sang máy tính. Lọc cột ADDRESS lần lượt theo 204, 202 và 156; đếm số dòng của mỗi ID trong 10 s liên tiếp theo TIMESTAMP_MS, rồi tính chu kỳ gửi trung bình bằng 10.000 / số dòng (ms). Phần đếm này có thể làm sau buổi. Số liệu của các mục 3.5–3.7 vẫn lấy từ bảng đọc đồng hồ và các bản ghi Record.
5. Hoàn thiện 3 bảng RPM, tốc độ, nhiệt độ trên giấy hoặc Excel. Với vòng tua và tốc độ, vẽ đồ thị giá trị đồng hồ chỉ theo giá trị đặt; với nhiệt độ, vẽ B0 ghi được theo nhiệt độ đặt.
6. Với đồng hồ vòng tua và đồng hồ tốc độ, ghi sai số lớn nhất và vị trí xảy ra. Với nhiệt độ nước không tính sai số của đồng hồ; ghi số điểm B0 ghi được khớp với B0 tính và nhận xét ở Bước 5 mục 3.7.
7. Kết luận cho đồng hồ vòng tua và đồng hồ tốc độ: **đạt / cần hiệu chỉnh / hỏng**, kèm lý do. Với nhiệt độ nước, kết luận frame app gửi **đúng / sai hàm truyền**.

### Kết quả cần ghi
- Chụp màn hình thông báo xuất CSV thành công.
- Số dòng trong 10 s và chu kỳ gửi của 0x204, 0x202, 0x156 tính từ tệp CSV.
- 3 bảng số liệu và đồ thị nộp trong báo cáo giấy.""",
            "hint": "Sai số tương đối lớn ở giá trị nhỏ là bình thường, hãy giải thích vì sao.",
        },
        {
            "title": "Vẽ lưu đồ kiểm tra đồng hồ",
            "evidence_type": "none",
            "required_count": 0,
            "instruction": """### Chuẩn đầu ra: CĐR1.8, CĐR1.10
Trong bước này: vẽ lưu đồ chẩn đoán cho triệu chứng **"đồng hồ không chỉ hoặc chỉ sai"** chỉ dùng Raw Monitor và Active Test.

### Gợi ý các nút quyết định
1. Cụm đồng hồ có sáng không? Xét nguồn và việc đánh thức qua Active Test.
2. VCI có Online không? ▼ RESPONSE có frame mới từ bus không? Nếu không, xét cáp USB, Settings → CAN Bus Speed và giắc CAN.
3. Frame của đồng hồ đang xét, tức 0x204, 0x202 hoặc 0x156, có xuất hiện trong Raw Monitor ở ▲ REQUEST không?
4. Giá trị trong frame có đúng với giá trị đặt không? Tính ngược từ byte để kiểm tra.
5. Chu kỳ gửi có đều khoảng 100 ms không? Xem cột DELAY của các dòng cùng CAN ID.
6. Frame đúng mà đồng hồ vẫn sai thì nghi phía cụm đồng hồ: cơ cấu kim, hiệu chuẩn, hoặc cụm đồng hồ không nhận frame đó.

### Trước khi rời bàn
- Bấm **STOP** trong GAUGE CONTROL và FRAME COMPOSER nếu còn đang gửi, rút cáp USB OTG, ngắt nguồn bench, dọn bàn theo 5S.

### Kết quả cần ghi
- Lưu đồ vẽ tay hoặc vẽ máy, có ký hiệu bắt đầu, quyết định, hành động và kết luận.
- Nộp lưu đồ trong báo cáo giấy.""",
            "hint": "Mỗi nút quyết định phải trả lời được bằng một thao tác cụ thể trên app.",
        },
    ],
    "pre": [
        {
            "text": "Đồng hồ vòng tua dùng công thức raw = RPM × 0,5. Muốn đồng hồ chỉ 3000 rpm thì giá trị raw là bao nhiêu?",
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
            "text": "Khi bấm START trong panel GAUGE CONTROL, app gửi frame RPM / tốc độ / nhiệt độ với chu kỳ bao nhiêu?",
            "options": {"A": "10 ms", "B": "100 ms", "C": "500 ms", "D": "Chỉ gửi 1 lần"},
            "answer": "B", "lo": "CĐR02",
            "hint": "Gauge gửi 3 frame mỗi 100 ms (≈ 30 frame/s).",
        },
        {
            "text": "Đặt tốc độ 100 km/h, đồng hồ chỉ 104 km/h. Sai số tương đối là:",
            "options": {"A": "−4 %", "B": "+4 %", "C": "+104 %", "D": "+0,4 %"},
            "answer": "B", "lo": "CĐR01",
            "hint": "(104 − 100) / 100 × 100 % = +4 %.",
        },
    ],
    "post": [
        {
            "text": "Theo hàm truyền app dùng, đặt COOLANT 85 °C thì byte B0 của frame 0x156 là bao nhiêu? (60 < T ≤ 90: INT(T × 7/6) + 40)",
            "options": {"A": "0x55", "B": "0x6E", "C": "0xB6", "D": "0x8B"},
            "answer": "D", "lo": "CĐR01",
            "hint": "85 × 7/6 = 99,17 → INT = 99; 99 + 40 = 139 = 0x8B.",
        },
        {
            "text": "Raw Monitor ghi được frame 0x204: 00 00 00 0B B8 00 00 00. Đồng hồ vòng tua phải chỉ bao nhiêu?",
            "options": {"A": "6000 rpm", "B": "3000 rpm", "C": "1500 rpm", "D": "3000 km/h"},
            "answer": "A", "lo": "CĐR01",
            "hint": "0x0BB8 = 3000 = raw; RPM = raw / 0,5 = 6000.",
        },
        {
            "text": "Theo UN R39, khi xe chạy thật 50 km/h, đồng hồ tốc độ được phép hiển thị trong khoảng nào?",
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
            "text": "Đồng hồ vòng tua không lên dù đã đặt thanh trượt 3000 rpm. Bước kiểm tra đầu tiên hợp lý nhất trên app là gì?",
            "options": {
                "A": "Thay cụm đồng hồ",
                "B": "Kiểm tra đã bấm START chưa và frame 0x204 có xuất hiện trong Raw Monitor (▲ REQUEST) với giá trị đúng không",
                "C": "Đổi tốc độ CAN sang 125 kbps",
                "D": "Tắt toàn bộ đèn báo",
            },
            "answer": "B", "lo": "CĐR01",
            "hint": "Đi từ nguồn tín hiệu: có frame chưa → giá trị đúng chưa → rồi mới nghi phía cụm đồng hồ.",
        },
        {
            "text": "Khi bấm STOP trong panel GAUGE CONTROL, app gửi gì?",
            "options": {
                "A": "Không gửi gì, đồng hồ giữ nguyên",
                "B": "Gửi lại chuỗi đánh thức cụm đồng hồ",
                "C": "Frame RPM 7000 để đồng hồ về vạch cuối",
                "D": "1 lần RPM = 0, tốc độ = 0, nhiệt độ = 60 °C",
            },
            "answer": "D", "lo": "CĐR02",
            "hint": "Frame tốc độ khi STOP là toàn 00 (B4 = 00); frame nhiệt độ là 6E 00 00 00 07 00 00 00 (60 °C → 110 = 0x6E).",
        },
    ],
    "report": [
        {
            "type": "free_text",
            "text": "Tóm tắt 3 bảng số liệu (RPM, tốc độ, nhiệt độ): với mỗi bảng, nêu số điểm đã đo và số điểm frame ghi được khớp với frame tính; với vòng tua và tốc độ, nêu thêm giá trị đặt và giá trị đồng hồ chỉ ở điểm lệch nhiều nhất. Bảng đầy đủ và đồ thị nộp trong báo cáo giấy. (CĐR01, CĐR04)",
            "hint": "Dẫn số liệu cụ thể từ bảng, có đơn vị.",
            "lo": "CĐR04",
        },
        {
            "type": "free_text",
            "text": "Phân tích sai số: đồng hồ vòng tua và đồng hồ tốc độ, đồng hồ nào có sai số lớn nhất, ở dải nào? Đồng hồ tốc độ có đạt UN R39 ở cả 5 điểm không? Kết luận đạt / cần hiệu chỉnh / hỏng cho từng đồng hồ. (CĐR01, CĐR04)",
            "hint": "Dẫn số liệu cụ thể từ bảng.",
            "lo": "CĐR01",
        },
        {
            "type": "free_text",
            "text": "Nhiệt độ nước: ở 7 điểm 60–120 °C, B0 ghi được có khớp với B0 tính không? Số nhiệt độ trên cụm đồng hồ có thay đổi theo frame 0x156 không? Nếu frame đúng mà đồng hồ không đổi, nêu hai giả thuyết và cách kiểm tra từng giả thuyết. (CĐR01, CĐR04)",
            "hint": "Trả lời dựa trên số liệu nhóm đo, dẫn B0 và số đọc trên cụm đồng hồ ở các điểm.",
            "lo": "CĐR01",
        },
        {
            "type": "free_text",
            "text": "Lưu đồ kiểm tra \"đồng hồ không chỉ hoặc chỉ sai\" của nhóm: liệt kê các nút quyết định theo thứ tự, mỗi nút ghi thao tác trên app dùng để trả lời. Lưu đồ vẽ đầy đủ nộp trong báo cáo giấy. (CĐR01)",
            "hint": "Có điểm bắt đầu, các nút quyết định, hành động và kết luận.",
            "lo": "CĐR01",
        },
        {
            "type": "free_text",
            "text": "Phân công trong nhóm (ai thao tác máy tính bảng, ai đọc đồng hồ, ai ghi số liệu) và 1 khó khăn nhóm gặp khi đo, cách đã xử lý. (CĐR03)",
            "hint": "Ngắn gọn, nêu tên từng thành viên.",
            "lo": "CĐR03",
        },
    ],
}
