-- 2026-12-24 – Bài 3 (LAB-03) và các câu liên quan ở LAB-04: sửa theo kết quả thử trên bench ngày 24/12/2026.
-- Vòng tua hiện trên màn hình bên phải của cụm đồng hồ (không phải kim); số nhiệt độ nước trên cụm đồng hồ chưa thay đổi
-- theo frame 0x156 của app, nên bước nhiệt độ chuyển thành kiểm tra frame và hàm truyền.
-- Sinh tự động bằng cách so seed ở commit trước với seed hiện tại (sql/seed/lab_v3).
-- ĐÃ CHẠY trên cơ sở dữ liệu ngày 2026-12-24 (53 câu lệnh, câu SELECT kiểm tra trả về 0 dòng; so lại toàn bộ 4 bài với seed: 0 dòng lệch).
--
-- Cách khớp dòng: mã bài (labs.code) + step_order, hoặc mã bài + phase + question_order.
-- Mỗi UPDATE có thêm điều kiện "giá trị hiện tại = giá trị seed cũ"; câu SELECT kiểm tra ở cuối phải trả về rỗng.
-- Không đổi correct_answer, lo, points, evidence_type, required_count, số bước, số câu.
-- Tổng số câu lệnh UPDATE: 53.

BEGIN;

-- ═══ LAB-01 ═══

-- ═══ LAB-02 ═══

-- ═══ LAB-03 ═══
-- LAB-03 labs.description
UPDATE public.labs SET description = $md$### Chuẩn đầu ra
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

Thời lượng tính cho một nhóm trên một bench. Mỗi nhóm dùng một bench; lớp có nhiều nhóm mà chỉ có một bench thì chia thành nhiều buổi.$md$, updated_at = now()
WHERE code = 'LAB-03' AND description = $md$### Chuẩn đầu ra
- **CĐR01** – Đo, kiểm tra được tín hiệu điện áp của các cảm biến/phần tử chấp hành và thông số vận hành của động cơ. Trong bài này: giải thích hàm truyền giá trị vật lý → giá trị thô (raw) → byte trong frame CAN của kim RPM, tốc độ, nhiệt độ nước; lập bảng hiệu chuẩn, tính sai số và đánh giá đồng hồ tốc độ theo UN R39; vẽ lưu đồ kiểm tra khi kim đồng hồ chỉ sai hoặc không chỉ. Ứng với CĐR1.3, 1.5, 1.8, 1.9, 1.10.
- **CĐR02** – Sử dụng an toàn, đúng kỹ thuật các dụng cụ/thiết bị đo. Trong bài này: dùng đúng GAUGE CONTROL, Raw Monitor và FRAME COMPOSER; nêu được các nguồn sai số khi đọc kim. Ứng với CĐR2.1, 2.3.
- **CĐR03** – Cải thiện khả năng làm việc nhóm. Trong bài này: phân vai trong nhóm khi chỉnh kim, đọc kim và ghi số liệu. Ứng với CĐR3.1, 3.2.
- **CĐR04** – Viết được một bài báo cáo thí nghiệm hoàn chỉnh. Trong bài này: lập bảng hiệu chuẩn giá trị đặt ↔ kim chỉ ↔ frame ghi được, vẽ đồ thị, có sai số và nhận xét. Ứng với CĐR4.1, 4.2, 4.3.
- **CĐR05** – Tuân thủ các quy định đặt ra khi thực hiện thí nghiệm. Trong bài này: tuân thủ nội quy phòng thí nghiệm, trả bench về trạng thái chuẩn. Ứng với CĐR5.1, 5.2.

### Thiết bị
- Bench IPC + BCM + cụm chìa khóa Ford Ranger, VCI (STM32 + MCP2515) lấy nguồn qua USB OTG, máy tính bảng chạy app BK Diagnostic
- Màn hình **Active Test** (panel **GAUGE CONTROL**) và **Raw Monitor** (tab MONITOR và tab SEND)

### Thời lượng (4 giờ, kể cả chuẩn bị)
Chuẩn bị bench, phân vai 15' → Kiểm tra đầu vào 15' → Ôn lý thuyết nền 20' → Thực hành 2,5 h → Câu hỏi báo cáo nhóm + kiểm tra cuối giờ 35' → Thu dọn, trả bench 5' (tổng 240')

Thời lượng tính cho một nhóm trên một bench. Mỗi nhóm dùng một bench; lớp có nhiều nhóm mà chỉ có một bench thì chia thành nhiều buổi.$md$;
-- LAB-03 step_order 1: title
UPDATE public.lab_steps SET title = $md$Lý thuyết nền – hàm truyền của đồng hồ$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND step_order = 1 AND title = $md$Lý thuyết nền – hàm truyền của kim đồng hồ$md$;
-- LAB-03 step_order 1: instruction
UPDATE public.lab_steps SET instruction = $md$### Chuẩn đầu ra: CĐR1.3, CĐR1.5, CĐR2.3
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
- Kiểm tra đồng hồ là một hạng mục trong bảo dưỡng định kỳ. Đồng hồ chỉ sai làm người lái đánh giá sai tình trạng xe.$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND step_order = 1 AND instruction = $md$### Chuẩn đầu ra: CĐR1.3, CĐR1.5, CĐR2.3
Trong bước này: hiểu cách cụm đồng hồ (IPC) biến byte trong frame CAN thành vị trí kim, để kiểm tra và hiệu chuẩn đồng hồ.

### Ba kim trên bench
- **Kim vòng tua** nhận giá trị từ CAN 0x204. Giá trị thô (raw) bằng INT(RPM × 0,5), tức app bỏ phần lẻ. Raw nằm ở **B3 là byte cao, B4 là byte thấp**. Độ phân giải là 2 rpm, thanh trượt đặt được từ 0 đến 7000 rpm.
- **Kim tốc độ** nhận giá trị từ CAN 0x202. Raw bằng tốc độ tính theo km/h nhân 100, nằm ở **B6 là byte cao, B7 là byte thấp**; khi đang phát, B4 luôn là F0. Frame có độ phân giải 0,01 km/h nhưng thanh trượt chỉ đặt được số nguyên km/h, từ 0 đến 220 km/h. Giá trị lẻ phải gửi bằng FRAME COMPOSER.
- **Kim nhiệt độ nước làm mát** nhận giá trị từ CAN 0x156. Giá trị nằm ở **B0**, còn B4 luôn là 07. Thanh trượt đặt được từ 60 đến 120 °C. B0 là hàm từng đoạn theo nhiệt độ đặt T, gồm hai đoạn gần tuyến tính và bão hòa ở 60 °C và 120 °C:
- Khi T ≤ 60 °C, B0 bằng 110, đây là mức bão hòa dưới.
- Khi 60 < T ≤ 90 °C, B0 = INT(T × 7/6) + 40, tức B0 tăng khoảng 1,17 cho mỗi °C.
- Khi 90 < T < 120 °C, B0 = INT((T − 90) × 37/30) + 145, tức B0 tăng khoảng 1,23 cho mỗi °C.
- Khi T ≥ 120 °C, B0 bằng 182, đây là mức bão hòa trên.

### Ví dụ tính
1. 3000 rpm cho raw 1500, tức 0x05DC, nên frame 0x204 là **00 00 00 05 DC 00 00 00**.
2. 60 km/h cho raw 6000, tức 0x1770, nên frame 0x202 là **00 00 00 00 F0 00 17 70**.
3. 90 °C cho B0 = INT(90 × 7/6) + 40 = 105 + 40 = 145, tức 0x91, nên frame 0x156 là **91 00 00 00 07 00 00 00**.

### Cách app gửi
- Bấm nút **GAUGE** trong Active Test để mở panel **GAUGE CONTROL**, có ba thanh trượt RPM, SPEED và COOLANT.
- Bấm **START** thì cứ mỗi 100 ms app gửi một lượt ba frame theo thứ tự RPM, tốc độ, nhiệt độ. Mỗi ID có chu kỳ 100 ms, cả ba ID cộng lại khoảng 30 frame/s.
- Bấm **STOP** thì app ngừng phát và gửi một lần ba frame đưa kim về 0 rpm, 0 km/h và 60 °C: frame RPM toàn 00, frame tốc độ toàn 00, kể cả B4 vốn là F0 khi đang phát, và frame nhiệt độ 6E 00 00 00 07 00 00 00. Ba thanh trượt cũng trở về 0, 0 và 60 °C.
- Mọi frame app gửi đều hiện trong Raw Monitor ở bộ lọc **▲ REQUEST**. Cột DECODED ghi giá trị app đã gửi, ví dụ "Gauge RPM=3000".
- Kéo thanh trượt đến khi số hiển thị đúng giá trị cần đặt. Nếu không dừng đúng được thì lấy giá trị app hiển thị làm giá trị đặt, rồi tính frame, B0 hoặc giới hạn R39 theo giá trị đó.
- Cụm đồng hồ thường lọc và giảm chấn chuyển động của kim, nên kim không nhảy ngay theo frame mà đi dần tới vị trí mới. Chờ kim đứng yên rồi mới đọc.

### Sai số và tiêu chuẩn
- Sai số tuyệt đối bằng giá trị kim chỉ trừ giá trị đặt. Sai số tương đối bằng sai số tuyệt đối chia cho giá trị đặt, nhân 100 %.
- **Sai số hệ thống** lặp lại theo cùng một chiều ở mọi lần đo, ví dụ kim luôn chỉ cao hơn giá trị đặt một lượng gần như không đổi. Sai số này đến từ hiệu chuẩn hoặc thiết kế, nên có thể bù được.
- **Sai số ngẫu nhiên** thay đổi không theo quy luật giữa các lần đo, ví dụ do góc nhìn hoặc do ước lượng giữa hai vạch. Sai số này giảm khi đo nhiều lần rồi lấy trung bình.
- Theo UN R39, tốc độ hiển thị không được nhỏ hơn tốc độ thật và phải thỏa 0 ≤ Vchỉ − Vthật ≤ 0,1 × Vthật + 4 km/h. Vì vậy đồng hồ tốc độ thường được chỉnh để chỉ cao hơn tốc độ thật một chút.
- Trên bench, tốc độ thật là giá trị đặt trong frame 0x202. Bất đẳng thức của R39 dùng ở đây để luyện cách đánh giá và kết luận, không thay cho phép thử R39 trên xe, vốn kiểm tra cả cảm biến, lốp và đồng hồ.
- Kiểm tra đồng hồ là một hạng mục trong bảo dưỡng định kỳ. Đồng hồ chỉ sai làm người lái đánh giá sai tình trạng xe.$md$;
-- LAB-03 step_order 2: instruction
UPDATE public.lab_steps SET instruction = $md$### Chuẩn đầu ra: CĐR2.1, CĐR3.1, CĐR5.1, CĐR5.2

### Các bước
1. Kiểm tra bench theo checklist an toàn: dây đỏ ở cọc +, dây đen ở cọc −, dây không chạm chập. Cấp nguồn bench, đọc điện áp trên màn hình nguồn.
2. Cắm cáp USB OTG vào VCI, bấm **Connect** cạnh ô trạng thái VCI trên thanh tiêu đề. Kiểm tra **Settings → CAN Bus Speed** là 500 kbps. Khi VCI đã kết nối, mở màn hình **Active Test**: app tự gửi chuỗi đánh thức cụm đồng hồ và báo "Cluster wake-up sent".
3. Bật rồi tắt nút **Driver door** ở đáy màn hình: app phát frame nền của 0x3B3 và màn hình cụm đồng hồ sáng lên. Nếu chưa sáng, thoát ra rồi mở lại Active Test và làm lại.
4. Bấm nút **GAUGE** để mở panel **GAUGE CONTROL**, để RPM và SPEED ở 0, COOLANT ở 60 °C, chưa bấm START.
5. Mở **Raw Monitor**, tab MONITOR, chọn bộ lọc **▲ REQUEST** để chỉ xem frame app gửi.
6. Phân công trong nhóm: một người thao tác máy tính bảng, một người đọc đồng hồ, một người ghi bảng số liệu.

### Kết quả cần ghi
- Bấm **Take screenshot** trong panel bước khi Raw Monitor đã hiện frame đánh thức.$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND step_order = 2 AND instruction = $md$### Chuẩn đầu ra: CĐR2.1, CĐR3.1, CĐR5.1, CĐR5.2

### Các bước
1. Kiểm tra bench theo checklist an toàn: dây đỏ ở cọc +, dây đen ở cọc −, dây không chạm chập. Cấp nguồn bench, đọc điện áp trên màn hình nguồn.
2. Cắm cáp USB OTG vào VCI, bấm **Connect** cạnh ô trạng thái VCI trên thanh tiêu đề. Kiểm tra **Settings → CAN Bus Speed** là 500 kbps. Khi VCI đã kết nối, mở màn hình **Active Test**: app tự gửi chuỗi đánh thức cụm đồng hồ và báo "Cluster wake-up sent".
3. Bật rồi tắt nút **Driver door** ở đáy màn hình: app phát frame nền của 0x3B3 và màn hình cụm đồng hồ sáng lên. Nếu chưa sáng, thoát ra rồi mở lại Active Test và làm lại.
4. Bấm nút **GAUGE** để mở panel **GAUGE CONTROL**, để RPM và SPEED ở 0, COOLANT ở 60 °C, chưa bấm START.
5. Mở **Raw Monitor**, tab MONITOR, chọn bộ lọc **▲ REQUEST** để chỉ xem frame app gửi.
6. Phân công trong nhóm: một người thao tác máy tính bảng, một người đọc kim, một người ghi bảng số liệu.

### Kết quả cần ghi
- Bấm **Take screenshot** trong panel bước khi Raw Monitor đã hiện frame đánh thức.$md$;
-- LAB-03 step_order 3: title
UPDATE public.lab_steps SET title = $md$Kiểm tra đồng hồ vòng tua tại 5 điểm$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND step_order = 3 AND title = $md$Kiểm tra kim RPM tại 5 điểm$md$;
-- LAB-03 step_order 3: instruction
UPDATE public.lab_steps SET instruction = $md$### Chuẩn đầu ra: CĐR1.3, CĐR1.5, CĐR1.9, CĐR2.1, CĐR2.3, CĐR3.2

### Các bước
1. Trên giấy, tính trước frame 0x204 cho 5 điểm: 1000, 2000, 3000, 5000, 7000 rpm. Ví dụ 2000 rpm cho raw 1000, tức 0x03E8, nên B3 là 03 và B4 là E8.
2. Trong GAUGE CONTROL, kéo thanh trượt RPM đến 1000 rồi bấm **START**.
3. Chờ đồng hồ ổn định. Trong panel bước chọn **10s** rồi bấm **Record 10 s**; trong lúc ghi, đọc vòng tua trên màn hình bên phải của cụm đồng hồ và ghi vào bảng.
4. Lặp lại cho 4 điểm còn lại, mỗi điểm một bản ghi Record 10 s. Có thể đổi thanh trượt trong khi vẫn START.
5. Trong Raw Monitor, so frame 0x204 thực tế với frame đã tính. Cột DECODED cho biết giá trị app đã gửi.

### Kết quả cần ghi
- Bảng: RPM đặt, frame 0x204 tính, frame 0x204 ghi được, RPM đồng hồ chỉ, sai số tuyệt đối, sai số %.
- Các bản ghi frame của 5 điểm. Panel cộng dồn số frame của các bản ghi, cần ít nhất 1000 frame.$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND step_order = 3 AND instruction = $md$### Chuẩn đầu ra: CĐR1.3, CĐR1.5, CĐR1.9, CĐR2.1, CĐR2.3, CĐR3.2

### Các bước
1. Trên giấy, tính trước frame 0x204 cho 5 điểm: 1000, 2000, 3000, 5000, 7000 rpm. Ví dụ 2000 rpm cho raw 1000, tức 0x03E8, nên B3 là 03 và B4 là E8.
2. Trong GAUGE CONTROL, kéo thanh trượt RPM đến 1000 rồi bấm **START**.
3. Chờ kim ổn định. Trong panel bước chọn **10s** rồi bấm **Record 10 s**; trong lúc ghi, đọc kim RPM và ghi vào bảng.
4. Lặp lại cho 4 điểm còn lại, mỗi điểm một bản ghi Record 10 s. Có thể đổi thanh trượt trong khi vẫn START.
5. Trong Raw Monitor, so frame 0x204 thực tế với frame đã tính. Cột DECODED cho biết giá trị app đã gửi.

### Kết quả cần ghi
- Bảng: RPM đặt, frame 0x204 tính, frame 0x204 ghi được, RPM kim chỉ, sai số tuyệt đối, sai số %.
- Các bản ghi frame của 5 điểm. Panel cộng dồn số frame của các bản ghi, cần ít nhất 1000 frame.$md$;
-- LAB-03 step_order 3: hint
UPDATE public.lab_steps SET hint = $md$7000 rpm cho raw 3500, tức 0x0DAC, frame là 00 00 00 0D AC 00 00 00. Ghi đúng giá trị đọc được trên màn hình bên phải.$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND step_order = 3 AND hint = $md$7000 rpm cho raw 3500, tức 0x0DAC, frame là 00 00 00 0D AC 00 00 00. Đọc kim theo vạch gần nhất, ghi cả phần ước lượng.$md$;
-- LAB-03 step_order 5: title
UPDATE public.lab_steps SET title = $md$Kiểm tra frame nhiệt độ nước – hàm truyền từng đoạn$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND step_order = 5 AND title = $md$Kiểm tra kim nhiệt độ nước – hàm truyền từng đoạn$md$;
-- LAB-03 step_order 5: instruction
UPDATE public.lab_steps SET instruction = $md$### Chuẩn đầu ra: CĐR1.9, CĐR1.10

### Các bước
1. Tính trước byte B0 của frame 0x156 cho 7 điểm: 60, 70, 80, 90, 100, 110, 120 °C, theo hàm từng đoạn ở mục 2.4.1.
2. Kéo thanh trượt COOLANT đến từng điểm trong lúc app vẫn đang phát, không bấm STOP.
3. Ở mỗi điểm, trong panel bước chọn **10s** rồi bấm **Record 10 s**; trong lúc ghi, đọc số nhiệt độ nước trên màn hình cụm đồng hồ và ghi vào bảng, kể cả khi số đó không đổi.
4. Đối chiếu byte B0 ghi được trong Raw Monitor với bảng đã tính, đánh dấu khớp hoặc không khớp cho từng điểm.
5. Nhận xét: frame app gửi có đúng hàm truyền không? Số nhiệt độ trên cụm đồng hồ có thay đổi theo frame không? Nếu frame đúng mà đồng hồ không đổi, nêu ít nhất hai giả thuyết và cách kiểm tra từng giả thuyết.

### Kết quả cần ghi
- Bảng: nhiệt độ đặt, B0 tính (hex), B0 ghi được, khớp hay không, số nhiệt độ trên cụm đồng hồ.
- Nhận xét và các giả thuyết của nhóm, dẫn số liệu ở 7 điểm.
- Các bản ghi frame của 7 điểm, tổng ít nhất 1400 frame.$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND step_order = 5 AND instruction = $md$### Chuẩn đầu ra: CĐR1.9, CĐR1.10

### Các bước
1. Tính trước byte B0 của frame 0x156 cho 7 điểm: 60, 70, 80, 90, 100, 110, 120 °C, theo hàm từng đoạn ở mục 2.4.1.
2. Kéo thanh trượt COOLANT đến từng điểm trong lúc app vẫn đang phát, không bấm STOP.
3. Ở mỗi điểm, chờ kim ổn định, trong panel bước chọn **10s** rồi bấm **Record 10 s** và ghi vị trí kim, tính bằng số vạch kể từ vạch C hoặc phần trăm thang từ C đến H.
4. Đối chiếu byte B0 ghi được trong Raw Monitor với bảng đã tính.
5. Vẽ vị trí kim theo B0 của 7 điểm rồi nhận xét: vị trí kim có thay đổi đều theo B0 không?

### Kết quả cần ghi
- Bảng: nhiệt độ đặt, B0 tính (hex), B0 ghi được, vị trí kim.
- Nhận xét của nhóm về quan hệ giữa vị trí kim và B0, dẫn số liệu ở 7 điểm.
- Các bản ghi frame của 7 điểm, tổng ít nhất 1400 frame.$md$;
-- LAB-03 step_order 5: hint
UPDATE public.lab_steps SET hint = $md$70 °C cho B0 = INT(81,67) + 40 = 121, tức 0x79. 100 °C cho B0 = INT(12,33) + 145 = 157, tức 0x9D. Từ 120 °C trở lên, B0 là 182, tức 0xB6. Gợi ý giả thuyết: sai CAN ID hoặc sai vị trí byte, hoặc cụm đồng hồ cần thêm một frame khác mới nhận nhiệt độ.$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND step_order = 5 AND hint = $md$70 °C cho B0 = INT(81,67) + 40 = 121, tức 0x79. 100 °C cho B0 = INT(12,33) + 145 = 157, tức 0x9D. Từ 120 °C trở lên, B0 là 182, tức 0xB6.$md$;
-- LAB-03 step_order 6: instruction
UPDATE public.lab_steps SET instruction = $md$### Chuẩn đầu ra: CĐR1.5, CĐR2.1

### Các bước
1. Trong GAUGE CONTROL bấm **STOP**: app ngừng phát và gửi một lần ba frame đưa các giá trị về 0 rpm, 0 km/h và 60 °C.
2. Nhóm tự chọn một giá trị RPM chưa đo, ví dụ 2500 rpm, rồi tự tính frame 0x204. Với 2500 rpm, raw là 1250, tức 0x04E2, frame là 00 00 00 04 E2 00 00 00.
3. Mở **Raw Monitor**, tab **SEND**. Trong khung **FRAME COMPOSER** nhập CAN ID (hex) là 204, Data là 8 byte vừa tính, Interval (ms) là 100, rồi bấm **REPEAT**.
4. Đọc vòng tua trên cụm đồng hồ, so với giá trị nhóm chọn.
5. Bấm **STOP** trong FRAME COMPOSER, quan sát đồng hồ vòng tua trong khoảng 5 s. Sau đó bấm **SEND ONCE** với cùng frame đó và quan sát tiếp.

### Kết quả cần ghi
- Chụp màn hình khung FRAME COMPOSER đang gửi lặp, thấy cả SEND LOG.
- Ghi giá trị chọn, frame tính, giá trị đồng hồ chỉ, nhận xét khi chỉ gửi một lần so với khi gửi lặp.$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND step_order = 6 AND instruction = $md$### Chuẩn đầu ra: CĐR1.5, CĐR2.1

### Các bước
1. Trong GAUGE CONTROL bấm **STOP**: app ngừng phát và gửi một lần ba frame đưa kim về 0 rpm, 0 km/h và 60 °C.
2. Nhóm tự chọn một giá trị RPM chưa đo, ví dụ 2500 rpm, rồi tự tính frame 0x204. Với 2500 rpm, raw là 1250, tức 0x04E2, frame là 00 00 00 04 E2 00 00 00.
3. Mở **Raw Monitor**, tab **SEND**. Trong khung **FRAME COMPOSER** nhập CAN ID (hex) là 204, Data là 8 byte vừa tính, Interval (ms) là 100, rồi bấm **REPEAT**.
4. Đọc kim RPM, so với giá trị nhóm chọn.
5. Bấm **STOP** trong FRAME COMPOSER, quan sát kim RPM trong khoảng 5 s. Sau đó bấm **SEND ONCE** với cùng frame đó và quan sát kim.

### Kết quả cần ghi
- Chụp màn hình khung FRAME COMPOSER đang gửi lặp, thấy cả SEND LOG.
- Ghi giá trị chọn, frame tính, kim chỉ, nhận xét khi chỉ gửi một lần so với khi gửi lặp.$md$;
-- LAB-03 step_order 6: hint
UPDATE public.lab_steps SET hint = $md$Vòng tua không lên thì kiểm tra ô CAN ID đã nhập 204 (ô này nhận số hex), Data đủ 8 byte, byte cao ở B3.$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND step_order = 6 AND hint = $md$Kim không lên thì kiểm tra ô CAN ID đã nhập 204 (ô này nhận số hex), Data đủ 8 byte, byte cao ở B3.$md$;
-- LAB-03 step_order 7: instruction
UPDATE public.lab_steps SET instruction = $md$### Chuẩn đầu ra: CĐR1.9, CĐR2.3, CĐR4.1, CĐR4.2, CĐR4.3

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
- 3 bảng số liệu và đồ thị nộp trong báo cáo giấy.$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND step_order = 7 AND instruction = $md$### Chuẩn đầu ra: CĐR1.9, CĐR2.3, CĐR4.1, CĐR4.2, CĐR4.3

### Các bước
1. Trong GAUGE CONTROL đặt lại một điểm bất kỳ, ví dụ 3000 rpm, 60 km/h, 90 °C, bấm **START**. Trong Raw Monitor bấm **CLEAR** rồi chờ khoảng 20 s.
2. Trong Raw Monitor, tab MONITOR, chọn bộ lọc **▲ REQUEST**, bấm **PAUSE** rồi bấm **EXPORT .CSV**. Khi thông báo Saved to Downloads hiện, bấm **Take screenshot**.
3. Bấm **RESUME**, rồi bấm **STOP** trong GAUGE CONTROL.
4. Mở tệp CSV trong thư mục Download của máy tính bảng hoặc chép sang máy tính. Lọc cột ADDRESS lần lượt theo 204, 202 và 156; đếm số dòng của mỗi ID trong 10 s liên tiếp theo TIMESTAMP_MS, rồi tính chu kỳ gửi trung bình bằng 10.000 / số dòng (ms). Phần đếm này có thể làm sau buổi. Số liệu hiệu chuẩn của các mục 3.5–3.7 vẫn lấy từ bảng đọc kim và các bản ghi Record.
5. Hoàn thiện 3 bảng RPM, tốc độ, nhiệt độ trên giấy hoặc Excel, vẽ đồ thị kim chỉ theo giá trị đặt; riêng kim nhiệt độ vẽ theo B0.
6. Với kim RPM và kim tốc độ, ghi sai số lớn nhất và vị trí xảy ra. Kim nhiệt độ không có thang số nên không tính sai số; ghi số điểm B0 ghi được khớp với B0 tính và nhận xét ở Bước 5 mục 3.7.
7. Kết luận cho từng kim: **đạt / cần hiệu chỉnh / hỏng**, kèm lý do.

### Kết quả cần ghi
- Chụp màn hình thông báo xuất CSV thành công.
- Số dòng trong 10 s và chu kỳ gửi của 0x204, 0x202, 0x156 tính từ tệp CSV.
- 3 bảng hiệu chuẩn và đồ thị nộp trong báo cáo giấy.$md$;
-- LAB-03 step_order 8: instruction
UPDATE public.lab_steps SET instruction = $md$### Chuẩn đầu ra: CĐR1.8, CĐR1.10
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
- Nộp lưu đồ trong báo cáo giấy.$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND step_order = 8 AND instruction = $md$### Chuẩn đầu ra: CĐR1.8, CĐR1.10
Trong bước này: vẽ lưu đồ chẩn đoán cho triệu chứng **"kim đồng hồ không chỉ hoặc chỉ sai"** chỉ dùng Raw Monitor và Active Test.

### Gợi ý các nút quyết định
1. Cụm đồng hồ có sáng không? Xét nguồn và việc đánh thức qua Active Test.
2. VCI có Online không? ▼ RESPONSE có frame mới từ bus không? Nếu không, xét cáp USB, Settings → CAN Bus Speed và giắc CAN.
3. Frame của kim, tức 0x204, 0x202 hoặc 0x156, có xuất hiện trong Raw Monitor ở ▲ REQUEST không?
4. Giá trị trong frame có đúng với giá trị đặt không? Tính ngược từ byte để kiểm tra.
5. Chu kỳ gửi có đều khoảng 100 ms không? Xem cột DELAY của các dòng cùng CAN ID.
6. Frame đúng mà kim vẫn sai thì nghi phía cụm đồng hồ: cơ cấu kim hoặc hiệu chuẩn.

### Trước khi rời bàn
- Bấm **STOP** trong GAUGE CONTROL và FRAME COMPOSER nếu còn đang gửi, rút cáp USB OTG, ngắt nguồn bench, dọn bàn theo 5S.

### Kết quả cần ghi
- Lưu đồ vẽ tay hoặc vẽ máy, có ký hiệu bắt đầu, quyết định, hành động và kết luận.
- Nộp lưu đồ trong báo cáo giấy.$md$;
-- LAB-03 pre_lab #1: question_text
UPDATE public.lab_questions SET question_text = $md$Đồng hồ vòng tua dùng công thức raw = RPM × 0,5. Muốn đồng hồ chỉ 3000 rpm thì giá trị raw là bao nhiêu?$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'pre_lab' AND question_order = 1 AND question_text = $md$Kim RPM dùng công thức raw = RPM × 0,5. Muốn kim chỉ 3000 rpm thì giá trị raw là bao nhiêu?$md$;
-- LAB-03 pre_lab #5: question_text
UPDATE public.lab_questions SET question_text = $md$Đặt tốc độ 100 km/h, đồng hồ chỉ 104 km/h. Sai số tương đối là:$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'pre_lab' AND question_order = 5 AND question_text = $md$Đặt tốc độ 100 km/h, kim chỉ 104 km/h. Sai số tương đối là:$md$;
-- LAB-03 pre_lab #6: question_text
UPDATE public.lab_questions SET question_text = $md$Với công thức raw = RPM × 0,5, khi raw tăng thêm 1 đơn vị thì đồng hồ vòng tua tăng bao nhiêu?$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'pre_lab' AND question_order = 6 AND question_text = $md$Với công thức raw = RPM × 0,5, khi raw tăng thêm 1 đơn vị thì kim RPM tăng bao nhiêu?$md$;
-- LAB-03 pre_lab #10: question_text
UPDATE public.lab_questions SET question_text = $md$Theo hàm truyền nhiệt độ nước mà app dùng, khi đặt nhiệt độ từ 120 °C trở lên, byte B0 của frame 0x156 là bao nhiêu?$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'pre_lab' AND question_order = 10 AND question_text = $md$Theo hàm truyền của kim nhiệt độ, khi đặt nhiệt độ từ 120 °C trở lên, byte B0 của frame 0x156 là bao nhiêu?$md$;
-- LAB-03 pre_lab #11: question_text
UPDATE public.lab_questions SET question_text = $md$Đặt RPM = 3000, đồng hồ chỉ 2900 rpm. Sai số tuyệt đối là bao nhiêu?$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'pre_lab' AND question_order = 11 AND question_text = $md$Đặt RPM = 3000, kim chỉ 2900 rpm. Sai số tuyệt đối là bao nhiêu?$md$;
-- LAB-03 pre_lab #11: hint
UPDATE public.lab_questions SET hint = $md$Sai số tuyệt đối = đồng hồ chỉ − giá trị đặt = 2900 − 3000 = −100 rpm.$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'pre_lab' AND question_order = 11 AND hint = $md$Sai số tuyệt đối = kim chỉ − giá trị đặt = 2900 − 3000 = −100 rpm.$md$;
-- LAB-03 pre_lab #12: options A  (đáp án B không đổi nội dung)
UPDATE public.lab_questions SET options = $md${"A": "Bấm START trong GAUGE CONTROL để thử đồng hồ", "B": "Kiểm tra nguồn 12 V đúng cực và dây không chạm chập", "C": "Đặt thanh trượt RPM ở 7000 rpm để thử dải đo", "D": "Mở FRAME COMPOSER và gửi thử frame 0x204"}$md$::jsonb
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'pre_lab' AND question_order = 12 AND correct_answer = 'B' AND options = $md${"A": "Bấm START trong GAUGE CONTROL để thử kim", "B": "Kiểm tra nguồn 12 V đúng cực và dây không chạm chập", "C": "Đặt thanh trượt RPM ở 7000 rpm để thử dải đo", "D": "Mở FRAME COMPOSER và gửi thử frame 0x204"}$md$::jsonb;
-- LAB-03 pre_lab #14: question_text
UPDATE public.lab_questions SET question_text = $md$Tính trước frame 0x204 để đồng hồ vòng tua chỉ 5000 rpm (raw = RPM × 0,5; B3 = byte cao, B4 = byte thấp):$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'pre_lab' AND question_order = 14 AND question_text = $md$Tính trước frame 0x204 để kim RPM chỉ 5000 rpm (raw = RPM × 0,5; B3 = byte cao, B4 = byte thấp):$md$;
-- LAB-03 pre_lab #16: question_text
UPDATE public.lab_questions SET question_text = $md$Đo đồng hồ vòng tua tại 5 điểm 1000, 2000, 3000, 5000, 7000 rpm, đồng hồ lệch cố định +50 rpm ở mọi điểm. Sai số tương đối lớn nhất ở điểm nào?$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'pre_lab' AND question_order = 16 AND question_text = $md$Đo kim RPM tại 5 điểm 1000, 2000, 3000, 5000, 7000 rpm, kim lệch cố định +50 rpm ở mọi điểm. Sai số tương đối lớn nhất ở điểm nào?$md$;
-- LAB-03 pre_lab #18: question_text
UPDATE public.lab_questions SET question_text = $md$Hàm truyền nhiệt độ nước mà app dùng khác hàm truyền vòng tua ở điểm nào?$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'pre_lab' AND question_order = 18 AND question_text = $md$Hàm truyền của kim nhiệt độ nước khác hàm truyền của kim RPM ở điểm nào?$md$;
-- LAB-03 pre_lab #19: hint
UPDATE public.lab_questions SET hint = $md$Người lái dựa vào đồng hồ để biết tốc độ, vòng tua, nhiệt độ động cơ.$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'pre_lab' AND question_order = 19 AND hint = $md$Người lái dựa vào kim để biết tốc độ, vòng tua, nhiệt độ động cơ.$md$;
-- LAB-03 pre_lab #20: question_text
UPDATE public.lab_questions SET question_text = $md$Ở bước kiểm tra đồng hồ vòng tua, bằng chứng (≥ 1000 frame) được tạo bằng cách nào?$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'pre_lab' AND question_order = 20 AND question_text = $md$Ở bước kiểm tra kim RPM, bằng chứng (≥ 1000 frame) được tạo bằng cách nào?$md$;
-- LAB-03 pre_lab #20: options D  (đáp án B không đổi nội dung)
UPDATE public.lab_questions SET options = $md${"A": "Bấm START trong GAUGE CONTROL, app tự tính là bằng chứng", "B": "Bấm Record N s trong panel bước trong lúc gauge đang gửi", "C": "Gửi frame 0x204 bằng FRAME COMPOSER 200 lần", "D": "Chụp ảnh đồng hồ ở 5 điểm đo"}$md$::jsonb
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'pre_lab' AND question_order = 20 AND correct_answer = 'B' AND options = $md${"A": "Bấm START trong GAUGE CONTROL, app tự tính là bằng chứng", "B": "Bấm Record N s trong panel bước trong lúc gauge đang gửi", "C": "Gửi frame 0x204 bằng FRAME COMPOSER 200 lần", "D": "Chụp ảnh kim đồng hồ ở 5 điểm đo"}$md$::jsonb;
-- LAB-03 post_lab #1: question_text
UPDATE public.lab_questions SET question_text = $md$Theo hàm truyền app dùng, đặt COOLANT 85 °C thì byte B0 của frame 0x156 là bao nhiêu? (60 < T ≤ 90: INT(T × 7/6) + 40)$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'post_lab' AND question_order = 1 AND question_text = $md$Muốn kim nhiệt độ chỉ 85 °C, byte B0 của frame 0x156 phải là bao nhiêu? (60 < T ≤ 90: INT(T × 7/6) + 40)$md$;
-- LAB-03 post_lab #2: question_text
UPDATE public.lab_questions SET question_text = $md$Raw Monitor ghi được frame 0x204: 00 00 00 0B B8 00 00 00. Đồng hồ vòng tua phải chỉ bao nhiêu?$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'post_lab' AND question_order = 2 AND question_text = $md$Raw Monitor ghi được frame 0x204: 00 00 00 0B B8 00 00 00. Kim RPM phải chỉ bao nhiêu?$md$;
-- LAB-03 post_lab #4: question_text
UPDATE public.lab_questions SET question_text = $md$Đồng hồ vòng tua không lên dù đã đặt thanh trượt 3000 rpm. Bước kiểm tra đầu tiên hợp lý nhất trên app là gì?$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'post_lab' AND question_order = 4 AND question_text = $md$Kim RPM không lên dù đã đặt thanh trượt 3000 rpm. Bước kiểm tra đầu tiên hợp lý nhất trên app là gì?$md$;
-- LAB-03 post_lab #5: options A,C  (đáp án D không đổi nội dung)
UPDATE public.lab_questions SET options = $md${"A": "Không gửi gì, đồng hồ giữ nguyên", "B": "Gửi lại chuỗi đánh thức cụm đồng hồ", "C": "Frame RPM 7000 để đồng hồ về vạch cuối", "D": "1 lần RPM = 0, tốc độ = 0, nhiệt độ = 60 °C"}$md$::jsonb
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'post_lab' AND question_order = 5 AND correct_answer = 'D' AND options = $md${"A": "Không gửi gì, kim giữ nguyên", "B": "Gửi lại chuỗi đánh thức cụm đồng hồ", "C": "Frame RPM 7000 để kim về vạch cuối", "D": "1 lần RPM = 0, tốc độ = 0, nhiệt độ = 60 °C"}$md$::jsonb;
-- LAB-03 post_lab #7: question_text
UPDATE public.lab_questions SET question_text = $md$Frame 0x204 ghi được: 00 00 00 07 D0 00 00 00. Đồng hồ vòng tua phải chỉ bao nhiêu?$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'post_lab' AND question_order = 7 AND question_text = $md$Frame 0x204 ghi được: 00 00 00 07 D0 00 00 00. Kim RPM phải chỉ bao nhiêu?$md$;
-- LAB-03 post_lab #11: question_text
UPDATE public.lab_questions SET question_text = $md$Đặt 3000 rpm, Raw Monitor ghi đúng 00 00 00 05 DC 00 00 00 đều mỗi 100 ms, nhưng đồng hồ chỉ 2500 rpm. Khoanh vùng lỗi:$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'post_lab' AND question_order = 11 AND question_text = $md$Đặt 3000 rpm, Raw Monitor ghi đúng 00 00 00 05 DC 00 00 00 đều mỗi 100 ms, nhưng kim chỉ 2500 rpm. Khoanh vùng lỗi:$md$;
-- LAB-03 post_lab #11: options B  (đáp án vẫn là B, NỘI DUNG PHƯƠNG ÁN ĐÚNG CÓ ĐỔI)
UPDATE public.lab_questions SET options = $md${"A": "Lỗi app tính sai hàm truyền", "B": "Nghi phía cụm đồng hồ (phần hiển thị, hiệu chuẩn)", "C": "Lỗi VCI không gửi được frame", "D": "Sai tốc độ CAN trên app"}$md$::jsonb
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'post_lab' AND question_order = 11 AND correct_answer = 'B' AND options = $md${"A": "Lỗi app tính sai hàm truyền", "B": "Nghi phía cụm đồng hồ (cơ cấu kim, hiệu chuẩn)", "C": "Lỗi VCI không gửi được frame", "D": "Sai tốc độ CAN trên app"}$md$::jsonb;
-- LAB-03 post_lab #11: hint
UPDATE public.lab_questions SET hint = $md$Frame đúng giá trị và đúng chu kỳ mà đồng hồ vẫn sai → lỗi nằm ở phía IPC.$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'post_lab' AND question_order = 11 AND hint = $md$Frame đúng giá trị và đúng chu kỳ mà kim vẫn sai → lỗi nằm ở phía IPC.$md$;
-- LAB-03 post_lab #13: question_text
UPDATE public.lab_questions SET question_text = $md$Nhóm nhập CAN ID = 516 trong FRAME COMPOSER (vì 0x204 = 516 thập phân), đồng hồ vòng tua không lên. Nguyên nhân?$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'post_lab' AND question_order = 13 AND question_text = $md$Nhóm nhập CAN ID = 516 trong FRAME COMPOSER (vì 0x204 = 516 thập phân), kim RPM không lên. Nguyên nhân?$md$;
-- LAB-03 post_lab #15: question_text
UPDATE public.lab_questions SET question_text = $md$Muốn đồng hồ chỉ 3000 rpm, nhóm gửi bằng FRAME COMPOSER: 00 00 00 DC 05 00 00 00. Lỗi trong frame này là gì?$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'post_lab' AND question_order = 15 AND question_text = $md$Muốn kim chỉ 3000 rpm, nhóm gửi bằng FRAME COMPOSER: 00 00 00 DC 05 00 00 00. Lỗi trong frame này là gì?$md$;
-- LAB-03 post_lab #19: options A  (đáp án C không đổi nội dung)
UPDATE public.lab_questions SET options = $md${"A": "Tính lại hàm truyền đồng hồ vòng tua", "B": "Gửi frame 0x204 bằng FRAME COMPOSER", "C": "Nguồn bench và kết nối USB / chuỗi đánh thức", "D": "Thay cơ cấu kim của cụm đồng hồ"}$md$::jsonb
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'post_lab' AND question_order = 19 AND correct_answer = 'C' AND options = $md${"A": "Tính lại hàm truyền kim RPM", "B": "Gửi frame 0x204 bằng FRAME COMPOSER", "C": "Nguồn bench và kết nối USB / chuỗi đánh thức", "D": "Thay cơ cấu kim của cụm đồng hồ"}$md$::jsonb;
-- LAB-03 post_lab #20: question_text
UPDATE public.lab_questions SET question_text = $md$Nhóm muốn đồng hồ vòng tua chỉ đúng 2501 rpm bằng FRAME COMPOSER. Kết luận nào đúng?$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'post_lab' AND question_order = 20 AND question_text = $md$Nhóm muốn kim RPM chỉ đúng 2501 rpm bằng FRAME COMPOSER. Kết luận nào đúng?$md$;
-- LAB-03 report #1: question_text
UPDATE public.lab_questions SET question_text = $md$Tóm tắt 3 bảng số liệu (RPM, tốc độ, nhiệt độ): với mỗi bảng, nêu số điểm đã đo và số điểm frame ghi được khớp với frame tính; với vòng tua và tốc độ, nêu thêm giá trị đặt và giá trị đồng hồ chỉ ở điểm lệch nhiều nhất. Bảng đầy đủ và đồ thị nộp trong báo cáo giấy. (CĐR01, CĐR04)$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'report' AND question_order = 1 AND question_text = $md$Tóm tắt 3 bảng hiệu chuẩn (RPM, tốc độ, nhiệt độ): với mỗi kim, nêu số điểm đã đo, số điểm frame ghi được khớp với frame tính, giá trị đặt và kim chỉ ở điểm lệch nhiều nhất. Bảng đầy đủ và đồ thị nộp trong báo cáo giấy. (CĐR01, CĐR04)$md$;
-- LAB-03 report #2: question_text
UPDATE public.lab_questions SET question_text = $md$Phân tích sai số: đồng hồ vòng tua và đồng hồ tốc độ, đồng hồ nào có sai số lớn nhất, ở dải nào? Đồng hồ tốc độ có đạt UN R39 ở cả 5 điểm không? Kết luận đạt / cần hiệu chỉnh / hỏng cho từng đồng hồ. (CĐR01, CĐR04)$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'report' AND question_order = 2 AND question_text = $md$Phân tích sai số: kim RPM và kim tốc độ, kim nào có sai số lớn nhất, ở dải nào? Đồng hồ tốc độ có đạt UN R39 ở cả 5 điểm không? Kết luận đạt / cần hiệu chỉnh / hỏng cho từng kim. (CĐR01, CĐR04)$md$;
-- LAB-03 report #3: question_text
UPDATE public.lab_questions SET question_text = $md$Nhiệt độ nước: ở 7 điểm 60–120 °C, B0 ghi được có khớp với B0 tính không? Số nhiệt độ trên cụm đồng hồ có thay đổi theo frame 0x156 không? Nếu frame đúng mà đồng hồ không đổi, nêu hai giả thuyết và cách kiểm tra từng giả thuyết. (CĐR01, CĐR04)$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'report' AND question_order = 3 AND question_text = $md$Kim nhiệt độ: từ vị trí kim nhóm ghi được ở 7 điểm 60–120 °C, vị trí kim có thay đổi đều theo B0 không? Nếu có đoạn lệch khỏi đường thẳng thì ở dải nào? Kết quả này ảnh hưởng gì khi dùng kim để đánh giá nhiệt độ động cơ? (CĐR01, CĐR04)$md$;
-- LAB-03 report #3: hint
UPDATE public.lab_questions SET hint = $md$Trả lời dựa trên số liệu nhóm đo, dẫn B0 và số đọc trên cụm đồng hồ ở các điểm.$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'report' AND question_order = 3 AND hint = $md$Trả lời dựa trên số liệu nhóm đo, dẫn vị trí kim và B0 ở các điểm.$md$;
-- LAB-03 report #4: question_text
UPDATE public.lab_questions SET question_text = $md$Lưu đồ kiểm tra "đồng hồ không chỉ hoặc chỉ sai" của nhóm: liệt kê các nút quyết định theo thứ tự, mỗi nút ghi thao tác trên app dùng để trả lời. Lưu đồ vẽ đầy đủ nộp trong báo cáo giấy. (CĐR01)$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'report' AND question_order = 4 AND question_text = $md$Lưu đồ kiểm tra "kim đồng hồ không chỉ hoặc chỉ sai" của nhóm: liệt kê các nút quyết định theo thứ tự, mỗi nút ghi thao tác trên app dùng để trả lời. Lưu đồ vẽ đầy đủ nộp trong báo cáo giấy. (CĐR01)$md$;
-- LAB-03 report #5: question_text
UPDATE public.lab_questions SET question_text = $md$Phân công trong nhóm (ai thao tác máy tính bảng, ai đọc đồng hồ, ai ghi số liệu) và 1 khó khăn nhóm gặp khi đo, cách đã xử lý. (CĐR03)$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'report' AND question_order = 5 AND question_text = $md$Phân công trong nhóm (ai thao tác máy tính bảng, ai đọc kim, ai ghi số liệu) và 1 khó khăn nhóm gặp khi đo, cách đã xử lý. (CĐR03)$md$;

-- ═══ LAB-04 ═══
-- LAB-04 pre_lab #23: options B  (đáp án A không đổi nội dung)
UPDATE public.lab_questions SET options = $md${"A": "Khâu máy tính bảng, USB hoặc VCI", "B": "Đồng hồ vòng tua trên IPC", "C": "Đèn báo ABS", "D": "Cần số"}$md$::jsonb
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'pre_lab' AND question_order = 23 AND correct_answer = 'A' AND options = $md${"A": "Khâu máy tính bảng, USB hoặc VCI", "B": "Kim RPM trên IPC", "C": "Đèn báo ABS", "D": "Cần số"}$md$::jsonb;
-- LAB-04 post_lab #1: options C  (đáp án B không đổi nội dung)
UPDATE public.lab_questions SET options = $md${"A": "Đèn báo trên IPC", "B": "Cáp USB OTG giữa máy tính bảng và VCI", "C": "Đồng hồ vòng tua", "D": "Vị trí cần số"}$md$::jsonb
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'post_lab' AND question_order = 1 AND correct_answer = 'B' AND options = $md${"A": "Đèn báo trên IPC", "B": "Cáp USB OTG giữa máy tính bảng và VCI", "C": "Tốc độ kim RPM", "D": "Vị trí cần số"}$md$::jsonb;
-- LAB-04 post_lab #15: question_text
UPDATE public.lab_questions SET question_text = $md$Để xác nhận sau khi sửa, nhóm đặt đồng hồ vòng tua 2000 rpm (0x204, raw = RPM × 0,5, B3 cao – B4 thấp). Frame đúng là?$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'post_lab' AND question_order = 15 AND question_text = $md$Để xác nhận sau khi sửa, nhóm đặt kim RPM 2000 rpm (0x204, raw = RPM × 0,5, B3 cao – B4 thấp). Frame đúng là?$md$;
-- LAB-04 post_lab #21: options A  (đáp án B không đổi nội dung)
UPDATE public.lab_questions SET options = $md${"A": "Đèn báo và đồng hồ vòng tua", "B": "Cấu hình tốc độ CAN và đường dây bus", "C": "Pin máy tính bảng và độ sáng màn hình", "D": "Cần số và nút điều hướng"}$md$::jsonb
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'post_lab' AND question_order = 21 AND correct_answer = 'B' AND options = $md${"A": "Đèn báo và kim RPM", "B": "Cấu hình tốc độ CAN và đường dây bus", "C": "Pin máy tính bảng và độ sáng màn hình", "D": "Cần số và nút điều hướng"}$md$::jsonb;
-- LAB-04 post_lab #28: question_text
UPDATE public.lab_questions SET question_text = $md$Đồng hồ vòng tua đứng yên dù đã bấm STOP trong GAUGE CONTROL. SEND LOG có 0x204 = 00 00 00 07 D0 00 00 00 đang lặp (raw = RPM × 0,5, B3 cao – B4 thấp). Đồng hồ đang chỉ khoảng bao nhiêu?$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'post_lab' AND question_order = 28 AND question_text = $md$Kim RPM đứng yên dù đã bấm STOP trong GAUGE CONTROL. SEND LOG có 0x204 = 00 00 00 07 D0 00 00 00 đang lặp (raw = RPM × 0,5, B3 cao – B4 thấp). Kim đang chỉ khoảng bao nhiêu?$md$;
-- LAB-04 post_lab #30: question_text
UPDATE public.lab_questions SET question_text = $md$Byte B0 của frame 0x156 là 0x9D. Với 90 °C < T < 120 °C, app tính B0 = (T − 90) × 37/30 + 145, lấy phần nguyên. Nhiệt độ đặt trên app là bao nhiêu?$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'post_lab' AND question_order = 30 AND question_text = $md$Byte B0 của frame 0x156 là 0x9D. Với 90 °C < T < 120 °C, app tính B0 = (T − 90) × 37/30 + 145, lấy phần nguyên. Kim nhiệt độ nước chỉ bao nhiêu?$md$;
-- LAB-04 post_lab #32: options B  (đáp án D không đổi nội dung)
UPDATE public.lab_questions SET options = $md${"A": "Tốc độ CAN trong Settings", "B": "Đồng hồ vòng tua và kim tốc độ trên IPC", "C": "Giắc CAN-H/CAN-L phía IPC", "D": "Đầu cáp OTG phía VCI (giắc USB của VCI)"}$md$::jsonb
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'post_lab' AND question_order = 32 AND correct_answer = 'D' AND options = $md${"A": "Tốc độ CAN trong Settings", "B": "Kim RPM và kim tốc độ trên IPC", "C": "Giắc CAN-H/CAN-L phía IPC", "D": "Đầu cáp OTG phía VCI (giắc USB của VCI)"}$md$::jsonb;
-- LAB-04 post_lab #37: options A  (đáp án B không đổi nội dung)
UPDATE public.lab_questions SET options = $md${"A": "Đồng hồ vòng tua có chỉ đúng giá trị không?", "B": "Raw Monitor có báo VCI Online không?", "C": "Đèn ABS có sáng khi bật không?", "D": "Tệp CSV có đủ cột SOURCE không?"}$md$::jsonb
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'post_lab' AND question_order = 37 AND correct_answer = 'B' AND options = $md${"A": "Kim RPM có chỉ đúng giá trị không?", "B": "Raw Monitor có báo VCI Online không?", "C": "Đèn ABS có sáng khi bật không?", "D": "Tệp CSV có đủ cột SOURCE không?"}$md$::jsonb;

-- ═══ Kiểm tra sau khi chạy: kết quả phải rỗng. Dòng nào hiện ra là dòng chưa khớp seed mới. ═══
SELECT 'LAB-03 labs.description' AS muc FROM public.labs WHERE code = 'LAB-03' AND description IS DISTINCT FROM $md$### Chuẩn đầu ra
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

Thời lượng tính cho một nhóm trên một bench. Mỗi nhóm dùng một bench; lớp có nhiều nhóm mà chỉ có một bench thì chia thành nhiều buổi.$md$
UNION ALL
SELECT 'LAB-03 step 1 title' AS muc FROM public.lab_steps WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND step_order = 1 AND title IS DISTINCT FROM $md$Lý thuyết nền – hàm truyền của đồng hồ$md$
UNION ALL
SELECT 'LAB-03 step 1 instruction' AS muc FROM public.lab_steps WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND step_order = 1 AND instruction IS DISTINCT FROM $md$### Chuẩn đầu ra: CĐR1.3, CĐR1.5, CĐR2.3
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
- Kiểm tra đồng hồ là một hạng mục trong bảo dưỡng định kỳ. Đồng hồ chỉ sai làm người lái đánh giá sai tình trạng xe.$md$
UNION ALL
SELECT 'LAB-03 step 2 instruction' AS muc FROM public.lab_steps WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND step_order = 2 AND instruction IS DISTINCT FROM $md$### Chuẩn đầu ra: CĐR2.1, CĐR3.1, CĐR5.1, CĐR5.2

### Các bước
1. Kiểm tra bench theo checklist an toàn: dây đỏ ở cọc +, dây đen ở cọc −, dây không chạm chập. Cấp nguồn bench, đọc điện áp trên màn hình nguồn.
2. Cắm cáp USB OTG vào VCI, bấm **Connect** cạnh ô trạng thái VCI trên thanh tiêu đề. Kiểm tra **Settings → CAN Bus Speed** là 500 kbps. Khi VCI đã kết nối, mở màn hình **Active Test**: app tự gửi chuỗi đánh thức cụm đồng hồ và báo "Cluster wake-up sent".
3. Bật rồi tắt nút **Driver door** ở đáy màn hình: app phát frame nền của 0x3B3 và màn hình cụm đồng hồ sáng lên. Nếu chưa sáng, thoát ra rồi mở lại Active Test và làm lại.
4. Bấm nút **GAUGE** để mở panel **GAUGE CONTROL**, để RPM và SPEED ở 0, COOLANT ở 60 °C, chưa bấm START.
5. Mở **Raw Monitor**, tab MONITOR, chọn bộ lọc **▲ REQUEST** để chỉ xem frame app gửi.
6. Phân công trong nhóm: một người thao tác máy tính bảng, một người đọc đồng hồ, một người ghi bảng số liệu.

### Kết quả cần ghi
- Bấm **Take screenshot** trong panel bước khi Raw Monitor đã hiện frame đánh thức.$md$
UNION ALL
SELECT 'LAB-03 step 3 title' AS muc FROM public.lab_steps WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND step_order = 3 AND title IS DISTINCT FROM $md$Kiểm tra đồng hồ vòng tua tại 5 điểm$md$
UNION ALL
SELECT 'LAB-03 step 3 instruction' AS muc FROM public.lab_steps WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND step_order = 3 AND instruction IS DISTINCT FROM $md$### Chuẩn đầu ra: CĐR1.3, CĐR1.5, CĐR1.9, CĐR2.1, CĐR2.3, CĐR3.2

### Các bước
1. Trên giấy, tính trước frame 0x204 cho 5 điểm: 1000, 2000, 3000, 5000, 7000 rpm. Ví dụ 2000 rpm cho raw 1000, tức 0x03E8, nên B3 là 03 và B4 là E8.
2. Trong GAUGE CONTROL, kéo thanh trượt RPM đến 1000 rồi bấm **START**.
3. Chờ đồng hồ ổn định. Trong panel bước chọn **10s** rồi bấm **Record 10 s**; trong lúc ghi, đọc vòng tua trên màn hình bên phải của cụm đồng hồ và ghi vào bảng.
4. Lặp lại cho 4 điểm còn lại, mỗi điểm một bản ghi Record 10 s. Có thể đổi thanh trượt trong khi vẫn START.
5. Trong Raw Monitor, so frame 0x204 thực tế với frame đã tính. Cột DECODED cho biết giá trị app đã gửi.

### Kết quả cần ghi
- Bảng: RPM đặt, frame 0x204 tính, frame 0x204 ghi được, RPM đồng hồ chỉ, sai số tuyệt đối, sai số %.
- Các bản ghi frame của 5 điểm. Panel cộng dồn số frame của các bản ghi, cần ít nhất 1000 frame.$md$
UNION ALL
SELECT 'LAB-03 step 3 hint' AS muc FROM public.lab_steps WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND step_order = 3 AND hint IS DISTINCT FROM $md$7000 rpm cho raw 3500, tức 0x0DAC, frame là 00 00 00 0D AC 00 00 00. Ghi đúng giá trị đọc được trên màn hình bên phải.$md$
UNION ALL
SELECT 'LAB-03 step 5 title' AS muc FROM public.lab_steps WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND step_order = 5 AND title IS DISTINCT FROM $md$Kiểm tra frame nhiệt độ nước – hàm truyền từng đoạn$md$
UNION ALL
SELECT 'LAB-03 step 5 instruction' AS muc FROM public.lab_steps WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND step_order = 5 AND instruction IS DISTINCT FROM $md$### Chuẩn đầu ra: CĐR1.9, CĐR1.10

### Các bước
1. Tính trước byte B0 của frame 0x156 cho 7 điểm: 60, 70, 80, 90, 100, 110, 120 °C, theo hàm từng đoạn ở mục 2.4.1.
2. Kéo thanh trượt COOLANT đến từng điểm trong lúc app vẫn đang phát, không bấm STOP.
3. Ở mỗi điểm, trong panel bước chọn **10s** rồi bấm **Record 10 s**; trong lúc ghi, đọc số nhiệt độ nước trên màn hình cụm đồng hồ và ghi vào bảng, kể cả khi số đó không đổi.
4. Đối chiếu byte B0 ghi được trong Raw Monitor với bảng đã tính, đánh dấu khớp hoặc không khớp cho từng điểm.
5. Nhận xét: frame app gửi có đúng hàm truyền không? Số nhiệt độ trên cụm đồng hồ có thay đổi theo frame không? Nếu frame đúng mà đồng hồ không đổi, nêu ít nhất hai giả thuyết và cách kiểm tra từng giả thuyết.

### Kết quả cần ghi
- Bảng: nhiệt độ đặt, B0 tính (hex), B0 ghi được, khớp hay không, số nhiệt độ trên cụm đồng hồ.
- Nhận xét và các giả thuyết của nhóm, dẫn số liệu ở 7 điểm.
- Các bản ghi frame của 7 điểm, tổng ít nhất 1400 frame.$md$
UNION ALL
SELECT 'LAB-03 step 5 hint' AS muc FROM public.lab_steps WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND step_order = 5 AND hint IS DISTINCT FROM $md$70 °C cho B0 = INT(81,67) + 40 = 121, tức 0x79. 100 °C cho B0 = INT(12,33) + 145 = 157, tức 0x9D. Từ 120 °C trở lên, B0 là 182, tức 0xB6. Gợi ý giả thuyết: sai CAN ID hoặc sai vị trí byte, hoặc cụm đồng hồ cần thêm một frame khác mới nhận nhiệt độ.$md$
UNION ALL
SELECT 'LAB-03 step 6 instruction' AS muc FROM public.lab_steps WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND step_order = 6 AND instruction IS DISTINCT FROM $md$### Chuẩn đầu ra: CĐR1.5, CĐR2.1

### Các bước
1. Trong GAUGE CONTROL bấm **STOP**: app ngừng phát và gửi một lần ba frame đưa các giá trị về 0 rpm, 0 km/h và 60 °C.
2. Nhóm tự chọn một giá trị RPM chưa đo, ví dụ 2500 rpm, rồi tự tính frame 0x204. Với 2500 rpm, raw là 1250, tức 0x04E2, frame là 00 00 00 04 E2 00 00 00.
3. Mở **Raw Monitor**, tab **SEND**. Trong khung **FRAME COMPOSER** nhập CAN ID (hex) là 204, Data là 8 byte vừa tính, Interval (ms) là 100, rồi bấm **REPEAT**.
4. Đọc vòng tua trên cụm đồng hồ, so với giá trị nhóm chọn.
5. Bấm **STOP** trong FRAME COMPOSER, quan sát đồng hồ vòng tua trong khoảng 5 s. Sau đó bấm **SEND ONCE** với cùng frame đó và quan sát tiếp.

### Kết quả cần ghi
- Chụp màn hình khung FRAME COMPOSER đang gửi lặp, thấy cả SEND LOG.
- Ghi giá trị chọn, frame tính, giá trị đồng hồ chỉ, nhận xét khi chỉ gửi một lần so với khi gửi lặp.$md$
UNION ALL
SELECT 'LAB-03 step 6 hint' AS muc FROM public.lab_steps WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND step_order = 6 AND hint IS DISTINCT FROM $md$Vòng tua không lên thì kiểm tra ô CAN ID đã nhập 204 (ô này nhận số hex), Data đủ 8 byte, byte cao ở B3.$md$
UNION ALL
SELECT 'LAB-03 step 7 instruction' AS muc FROM public.lab_steps WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND step_order = 7 AND instruction IS DISTINCT FROM $md$### Chuẩn đầu ra: CĐR1.9, CĐR2.3, CĐR4.1, CĐR4.2, CĐR4.3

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
- 3 bảng số liệu và đồ thị nộp trong báo cáo giấy.$md$
UNION ALL
SELECT 'LAB-03 step 8 instruction' AS muc FROM public.lab_steps WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND step_order = 8 AND instruction IS DISTINCT FROM $md$### Chuẩn đầu ra: CĐR1.8, CĐR1.10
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
- Nộp lưu đồ trong báo cáo giấy.$md$
UNION ALL
SELECT 'LAB-03 pre_lab 1 question_text' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'pre_lab' AND question_order = 1 AND question_text IS DISTINCT FROM $md$Đồng hồ vòng tua dùng công thức raw = RPM × 0,5. Muốn đồng hồ chỉ 3000 rpm thì giá trị raw là bao nhiêu?$md$
UNION ALL
SELECT 'LAB-03 pre_lab 5 question_text' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'pre_lab' AND question_order = 5 AND question_text IS DISTINCT FROM $md$Đặt tốc độ 100 km/h, đồng hồ chỉ 104 km/h. Sai số tương đối là:$md$
UNION ALL
SELECT 'LAB-03 pre_lab 6 question_text' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'pre_lab' AND question_order = 6 AND question_text IS DISTINCT FROM $md$Với công thức raw = RPM × 0,5, khi raw tăng thêm 1 đơn vị thì đồng hồ vòng tua tăng bao nhiêu?$md$
UNION ALL
SELECT 'LAB-03 pre_lab 10 question_text' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'pre_lab' AND question_order = 10 AND question_text IS DISTINCT FROM $md$Theo hàm truyền nhiệt độ nước mà app dùng, khi đặt nhiệt độ từ 120 °C trở lên, byte B0 của frame 0x156 là bao nhiêu?$md$
UNION ALL
SELECT 'LAB-03 pre_lab 11 question_text' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'pre_lab' AND question_order = 11 AND question_text IS DISTINCT FROM $md$Đặt RPM = 3000, đồng hồ chỉ 2900 rpm. Sai số tuyệt đối là bao nhiêu?$md$
UNION ALL
SELECT 'LAB-03 pre_lab 11 hint' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'pre_lab' AND question_order = 11 AND hint IS DISTINCT FROM $md$Sai số tuyệt đối = đồng hồ chỉ − giá trị đặt = 2900 − 3000 = −100 rpm.$md$
UNION ALL
SELECT 'LAB-03 pre_lab 12 options' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'pre_lab' AND question_order = 12 AND options IS DISTINCT FROM $md${"A": "Bấm START trong GAUGE CONTROL để thử đồng hồ", "B": "Kiểm tra nguồn 12 V đúng cực và dây không chạm chập", "C": "Đặt thanh trượt RPM ở 7000 rpm để thử dải đo", "D": "Mở FRAME COMPOSER và gửi thử frame 0x204"}$md$::jsonb
UNION ALL
SELECT 'LAB-03 pre_lab 14 question_text' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'pre_lab' AND question_order = 14 AND question_text IS DISTINCT FROM $md$Tính trước frame 0x204 để đồng hồ vòng tua chỉ 5000 rpm (raw = RPM × 0,5; B3 = byte cao, B4 = byte thấp):$md$
UNION ALL
SELECT 'LAB-03 pre_lab 16 question_text' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'pre_lab' AND question_order = 16 AND question_text IS DISTINCT FROM $md$Đo đồng hồ vòng tua tại 5 điểm 1000, 2000, 3000, 5000, 7000 rpm, đồng hồ lệch cố định +50 rpm ở mọi điểm. Sai số tương đối lớn nhất ở điểm nào?$md$
UNION ALL
SELECT 'LAB-03 pre_lab 18 question_text' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'pre_lab' AND question_order = 18 AND question_text IS DISTINCT FROM $md$Hàm truyền nhiệt độ nước mà app dùng khác hàm truyền vòng tua ở điểm nào?$md$
UNION ALL
SELECT 'LAB-03 pre_lab 19 hint' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'pre_lab' AND question_order = 19 AND hint IS DISTINCT FROM $md$Người lái dựa vào đồng hồ để biết tốc độ, vòng tua, nhiệt độ động cơ.$md$
UNION ALL
SELECT 'LAB-03 pre_lab 20 question_text' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'pre_lab' AND question_order = 20 AND question_text IS DISTINCT FROM $md$Ở bước kiểm tra đồng hồ vòng tua, bằng chứng (≥ 1000 frame) được tạo bằng cách nào?$md$
UNION ALL
SELECT 'LAB-03 pre_lab 20 options' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'pre_lab' AND question_order = 20 AND options IS DISTINCT FROM $md${"A": "Bấm START trong GAUGE CONTROL, app tự tính là bằng chứng", "B": "Bấm Record N s trong panel bước trong lúc gauge đang gửi", "C": "Gửi frame 0x204 bằng FRAME COMPOSER 200 lần", "D": "Chụp ảnh đồng hồ ở 5 điểm đo"}$md$::jsonb
UNION ALL
SELECT 'LAB-03 post_lab 1 question_text' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'post_lab' AND question_order = 1 AND question_text IS DISTINCT FROM $md$Theo hàm truyền app dùng, đặt COOLANT 85 °C thì byte B0 của frame 0x156 là bao nhiêu? (60 < T ≤ 90: INT(T × 7/6) + 40)$md$
UNION ALL
SELECT 'LAB-03 post_lab 2 question_text' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'post_lab' AND question_order = 2 AND question_text IS DISTINCT FROM $md$Raw Monitor ghi được frame 0x204: 00 00 00 0B B8 00 00 00. Đồng hồ vòng tua phải chỉ bao nhiêu?$md$
UNION ALL
SELECT 'LAB-03 post_lab 4 question_text' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'post_lab' AND question_order = 4 AND question_text IS DISTINCT FROM $md$Đồng hồ vòng tua không lên dù đã đặt thanh trượt 3000 rpm. Bước kiểm tra đầu tiên hợp lý nhất trên app là gì?$md$
UNION ALL
SELECT 'LAB-03 post_lab 5 options' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'post_lab' AND question_order = 5 AND options IS DISTINCT FROM $md${"A": "Không gửi gì, đồng hồ giữ nguyên", "B": "Gửi lại chuỗi đánh thức cụm đồng hồ", "C": "Frame RPM 7000 để đồng hồ về vạch cuối", "D": "1 lần RPM = 0, tốc độ = 0, nhiệt độ = 60 °C"}$md$::jsonb
UNION ALL
SELECT 'LAB-03 post_lab 7 question_text' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'post_lab' AND question_order = 7 AND question_text IS DISTINCT FROM $md$Frame 0x204 ghi được: 00 00 00 07 D0 00 00 00. Đồng hồ vòng tua phải chỉ bao nhiêu?$md$
UNION ALL
SELECT 'LAB-03 post_lab 11 question_text' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'post_lab' AND question_order = 11 AND question_text IS DISTINCT FROM $md$Đặt 3000 rpm, Raw Monitor ghi đúng 00 00 00 05 DC 00 00 00 đều mỗi 100 ms, nhưng đồng hồ chỉ 2500 rpm. Khoanh vùng lỗi:$md$
UNION ALL
SELECT 'LAB-03 post_lab 11 options' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'post_lab' AND question_order = 11 AND options IS DISTINCT FROM $md${"A": "Lỗi app tính sai hàm truyền", "B": "Nghi phía cụm đồng hồ (phần hiển thị, hiệu chuẩn)", "C": "Lỗi VCI không gửi được frame", "D": "Sai tốc độ CAN trên app"}$md$::jsonb
UNION ALL
SELECT 'LAB-03 post_lab 11 hint' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'post_lab' AND question_order = 11 AND hint IS DISTINCT FROM $md$Frame đúng giá trị và đúng chu kỳ mà đồng hồ vẫn sai → lỗi nằm ở phía IPC.$md$
UNION ALL
SELECT 'LAB-03 post_lab 13 question_text' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'post_lab' AND question_order = 13 AND question_text IS DISTINCT FROM $md$Nhóm nhập CAN ID = 516 trong FRAME COMPOSER (vì 0x204 = 516 thập phân), đồng hồ vòng tua không lên. Nguyên nhân?$md$
UNION ALL
SELECT 'LAB-03 post_lab 15 question_text' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'post_lab' AND question_order = 15 AND question_text IS DISTINCT FROM $md$Muốn đồng hồ chỉ 3000 rpm, nhóm gửi bằng FRAME COMPOSER: 00 00 00 DC 05 00 00 00. Lỗi trong frame này là gì?$md$
UNION ALL
SELECT 'LAB-03 post_lab 19 options' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'post_lab' AND question_order = 19 AND options IS DISTINCT FROM $md${"A": "Tính lại hàm truyền đồng hồ vòng tua", "B": "Gửi frame 0x204 bằng FRAME COMPOSER", "C": "Nguồn bench và kết nối USB / chuỗi đánh thức", "D": "Thay cơ cấu kim của cụm đồng hồ"}$md$::jsonb
UNION ALL
SELECT 'LAB-03 post_lab 20 question_text' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'post_lab' AND question_order = 20 AND question_text IS DISTINCT FROM $md$Nhóm muốn đồng hồ vòng tua chỉ đúng 2501 rpm bằng FRAME COMPOSER. Kết luận nào đúng?$md$
UNION ALL
SELECT 'LAB-03 report 1 question_text' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'report' AND question_order = 1 AND question_text IS DISTINCT FROM $md$Tóm tắt 3 bảng số liệu (RPM, tốc độ, nhiệt độ): với mỗi bảng, nêu số điểm đã đo và số điểm frame ghi được khớp với frame tính; với vòng tua và tốc độ, nêu thêm giá trị đặt và giá trị đồng hồ chỉ ở điểm lệch nhiều nhất. Bảng đầy đủ và đồ thị nộp trong báo cáo giấy. (CĐR01, CĐR04)$md$
UNION ALL
SELECT 'LAB-03 report 2 question_text' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'report' AND question_order = 2 AND question_text IS DISTINCT FROM $md$Phân tích sai số: đồng hồ vòng tua và đồng hồ tốc độ, đồng hồ nào có sai số lớn nhất, ở dải nào? Đồng hồ tốc độ có đạt UN R39 ở cả 5 điểm không? Kết luận đạt / cần hiệu chỉnh / hỏng cho từng đồng hồ. (CĐR01, CĐR04)$md$
UNION ALL
SELECT 'LAB-03 report 3 question_text' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'report' AND question_order = 3 AND question_text IS DISTINCT FROM $md$Nhiệt độ nước: ở 7 điểm 60–120 °C, B0 ghi được có khớp với B0 tính không? Số nhiệt độ trên cụm đồng hồ có thay đổi theo frame 0x156 không? Nếu frame đúng mà đồng hồ không đổi, nêu hai giả thuyết và cách kiểm tra từng giả thuyết. (CĐR01, CĐR04)$md$
UNION ALL
SELECT 'LAB-03 report 3 hint' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'report' AND question_order = 3 AND hint IS DISTINCT FROM $md$Trả lời dựa trên số liệu nhóm đo, dẫn B0 và số đọc trên cụm đồng hồ ở các điểm.$md$
UNION ALL
SELECT 'LAB-03 report 4 question_text' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'report' AND question_order = 4 AND question_text IS DISTINCT FROM $md$Lưu đồ kiểm tra "đồng hồ không chỉ hoặc chỉ sai" của nhóm: liệt kê các nút quyết định theo thứ tự, mỗi nút ghi thao tác trên app dùng để trả lời. Lưu đồ vẽ đầy đủ nộp trong báo cáo giấy. (CĐR01)$md$
UNION ALL
SELECT 'LAB-03 report 5 question_text' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'report' AND question_order = 5 AND question_text IS DISTINCT FROM $md$Phân công trong nhóm (ai thao tác máy tính bảng, ai đọc đồng hồ, ai ghi số liệu) và 1 khó khăn nhóm gặp khi đo, cách đã xử lý. (CĐR03)$md$
UNION ALL
SELECT 'LAB-04 pre_lab 23 options' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'pre_lab' AND question_order = 23 AND options IS DISTINCT FROM $md${"A": "Khâu máy tính bảng, USB hoặc VCI", "B": "Đồng hồ vòng tua trên IPC", "C": "Đèn báo ABS", "D": "Cần số"}$md$::jsonb
UNION ALL
SELECT 'LAB-04 post_lab 1 options' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'post_lab' AND question_order = 1 AND options IS DISTINCT FROM $md${"A": "Đèn báo trên IPC", "B": "Cáp USB OTG giữa máy tính bảng và VCI", "C": "Đồng hồ vòng tua", "D": "Vị trí cần số"}$md$::jsonb
UNION ALL
SELECT 'LAB-04 post_lab 15 question_text' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'post_lab' AND question_order = 15 AND question_text IS DISTINCT FROM $md$Để xác nhận sau khi sửa, nhóm đặt đồng hồ vòng tua 2000 rpm (0x204, raw = RPM × 0,5, B3 cao – B4 thấp). Frame đúng là?$md$
UNION ALL
SELECT 'LAB-04 post_lab 21 options' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'post_lab' AND question_order = 21 AND options IS DISTINCT FROM $md${"A": "Đèn báo và đồng hồ vòng tua", "B": "Cấu hình tốc độ CAN và đường dây bus", "C": "Pin máy tính bảng và độ sáng màn hình", "D": "Cần số và nút điều hướng"}$md$::jsonb
UNION ALL
SELECT 'LAB-04 post_lab 28 question_text' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'post_lab' AND question_order = 28 AND question_text IS DISTINCT FROM $md$Đồng hồ vòng tua đứng yên dù đã bấm STOP trong GAUGE CONTROL. SEND LOG có 0x204 = 00 00 00 07 D0 00 00 00 đang lặp (raw = RPM × 0,5, B3 cao – B4 thấp). Đồng hồ đang chỉ khoảng bao nhiêu?$md$
UNION ALL
SELECT 'LAB-04 post_lab 30 question_text' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'post_lab' AND question_order = 30 AND question_text IS DISTINCT FROM $md$Byte B0 của frame 0x156 là 0x9D. Với 90 °C < T < 120 °C, app tính B0 = (T − 90) × 37/30 + 145, lấy phần nguyên. Nhiệt độ đặt trên app là bao nhiêu?$md$
UNION ALL
SELECT 'LAB-04 post_lab 32 options' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'post_lab' AND question_order = 32 AND options IS DISTINCT FROM $md${"A": "Tốc độ CAN trong Settings", "B": "Đồng hồ vòng tua và kim tốc độ trên IPC", "C": "Giắc CAN-H/CAN-L phía IPC", "D": "Đầu cáp OTG phía VCI (giắc USB của VCI)"}$md$::jsonb
UNION ALL
SELECT 'LAB-04 post_lab 37 options' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'post_lab' AND question_order = 37 AND options IS DISTINCT FROM $md${"A": "Đồng hồ vòng tua có chỉ đúng giá trị không?", "B": "Raw Monitor có báo VCI Online không?", "C": "Đèn ABS có sáng khi bật không?", "D": "Tệp CSV có đủ cột SOURCE không?"}$md$::jsonb;

COMMIT;
