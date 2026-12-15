-- Khôi phục nguyên văn chuẩn đầu ra (CĐR) môn học và gán CĐR (cột lo) cho 240 câu trắc nghiệm — 2026-12-15.
-- Nguồn CĐR: "Hoat dong GV_SV - theo noi dung.pdf". Sinh từ sql/seed/lab_v3 (labNN.py, bank/labNN_bank.py).
-- Chỉ UPDATE, không xoá, không thêm dòng. Sao lưu trước khi chạy: _backup/2026-12-15_CDR-ngan-hang/.
BEGIN;

UPDATE public.labs SET description = $md$### Chuẩn đầu ra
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
Chuẩn bị bench 15' → Pre-quiz 15' → Lý thuyết 25' → Thực hành 1,5 h → Post-quiz 15' → Báo cáo nhóm 20'$md$, updated_at = now() WHERE code = 'LAB-01';
UPDATE public.lab_steps SET instruction = $md$### Chuẩn đầu ra: CĐR1.2, CĐR1.3, CĐR2.1, CĐR5.3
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
- **Chu kỳ frame**: phần lớn ECU phát frame **định kỳ (broadcast)**. Cột **DELAY** trong Raw Monitor là thời gian giữa 2 frame liên tiếp; DELAY đều khoảng 100 ms nghĩa là ~10 frame/s.
- **RATE**: tổng số frame/giây trên bus. **UNIQUE IDs**: số CAN ID khác nhau đang có.
- **Chiều truyền**: **▲ REQUEST** = frame app gửi xuống bus (TX); **▼ RESPONSE** = frame VCI nhận từ bus (RX).

### An toàn điện (CĐR05)
- Đọc điện áp trên màn hình nguồn bench và kiểm tra **cực tính** (dây đỏ ở cọc +, dây đen ở cọc −) **trước** khi cấp nguồn. Đảo cực có thể làm hỏng BCM/IPC ngay.
- Chỉ tháo/lắp giắc khi đã **ngắt nguồn**. Không để dây hở chạm khung kim loại.$md$
  WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND step_order = 1;
UPDATE public.lab_steps SET instruction = $md$### Chuẩn đầu ra: CĐR5.1, CĐR5.3
Trong bước này: xác nhận bench an toàn trước khi cấp điện.

### Các bước
1. Ngắt nguồn bench, chìa khóa ở **OFF**.
2. Kiểm tra dây nguồn: dây đỏ (+) và đen (−) đúng cực, không hở, không chạm khung.
3. Chìa khóa vẫn ở **OFF**, bật nguồn bench và đọc điện áp trên màn hình nguồn. Ghi giá trị đọc được.
4. Kiểm tra giắc CAN-H / CAN-L tại VCI cắm chắc, không lỏng.
5. Sắp xếp khu vực làm việc gọn gàng (5S): dụng cụ không dùng để ngoài bàn.

### Kết quả cần ghi
- Điện áp nguồn đọc được (V) và cực tính (đúng / sai).
- Chụp ảnh màn hình nguồn bench và chỗ đấu dây ở cọc nguồn để nộp ở phần báo cáo nhóm.$md$
  WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND step_order = 2;
UPDATE public.lab_steps SET instruction = $md$### Chuẩn đầu ra: CĐR2.1, CĐR2.2
Trong bước này: kết nối đúng chuỗi tablet → CP2102 → STM32 → MCP2515 → bus.

### Các bước
1. Cấp nguồn bench. Quan sát đèn trên STM32 và MCP2515.
2. Cắm cáp USB OTG từ tablet vào VCI. Cho phép app truy cập thiết bị USB nếu được hỏi.
3. Mở **Raw Monitor**. Kiểm tra thanh trạng thái hiện **USB CONNECTED / ONLINE**.
4. Kiểm tra tốc độ CAN đang là **500 kbps**.
5. Bấm **Chụp màn hình** trong panel lab.

### Kết quả cần ghi
- Trạng thái kết nối và tốc độ CAN.
- Mô tả đèn báo trên STM32 / MCP2515 khi có nguồn.$md$
  WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND step_order = 3;
UPDATE public.lab_steps SET instruction = $md$### Chuẩn đầu ra: CĐR1.5, CĐR1.6, CĐR1.10
Trong bước này: so sánh lưu lượng CAN khi chìa khóa OFF và ON — chỉ nghe, không gửi gì.

### Các bước
1. Trong Raw Monitor chọn filter **▼ RESPONSE**, bấm **CLEAR**.
2. Chìa khóa **OFF**: quan sát 30 giây. Ghi lại **FRAMES**, **RATE**, **UNIQUE IDs**.
3. Bấm **CLEAR**, xoay chìa khóa sang **ON**.
4. Trong panel lab bấm **Ghi N giây**, chọn **30 giây**.
5. Ghi lại FRAMES, RATE, UNIQUE IDs khi chìa ON.

### Kết quả cần ghi
- Bảng so sánh OFF / ON: số frame, RATE, UNIQUE IDs.
- Nhận xét: trạng thái chìa khóa ảnh hưởng thế nào đến lưu lượng bus?$md$
  WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND step_order = 4;
UPDATE public.lab_steps SET instruction = $md$### Chuẩn đầu ra: CĐR1.3, CĐR1.9 · Ch.3
Trong bước này: đọc thông số đặc trưng của các frame định kỳ do các ECU trên bench phát ra.

### Các bước
1. Giữ chìa ON, filter **▼ RESPONSE**.
2. Chọn **5 CAN ID** xuất hiện nhiều nhất.
3. Với mỗi ID, xem cột **DELAY** của nhiều frame liên tiếp, ghi chu kỳ trung bình (ms).
4. Ghi byte nào thay đổi theo thời gian, byte nào luôn cố định.
5. Chụp màn hình Raw Monitor có thanh thống kê.

### Kết quả cần ghi
- Bảng: CAN ID, chu kỳ (ms), số frame/giây, byte thay đổi.
- ID nào có chu kỳ nhanh nhất? Chậm nhất?$md$
  WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND step_order = 5;
UPDATE public.lab_steps SET instruction = $md$### Chuẩn đầu ra: CĐR2.1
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
- RATE khi chỉ xem ▲ REQUEST so với ▼ RESPONSE.$md$
  WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND step_order = 6;
UPDATE public.lab_steps SET instruction = $md$### Chuẩn đầu ra: CĐR2.1
Trong bước này: lưu dữ liệu đo để phân tích và làm báo cáo.

### Các bước
1. Trong Raw Monitor bấm **EXPORT .CSV**.
2. Chờ thông báo lưu/đồng bộ thành công. Ghi tên file.
3. Mở file CSV (tablet hoặc máy tính), kiểm tra có cột chiều truyền (**DIRECTION**) và nguồn (**SOURCE**).
4. Đếm số dòng của 1 CAN ID bạn đã chọn ở bước 5.
5. Chụp màn hình thông báo xuất file thành công.

### Kết quả cần ghi
- Tên file CSV, số dòng, các cột có trong file.$md$
  WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND step_order = 7;
UPDATE public.lab_steps SET instruction = $md$### Chuẩn đầu ra: CĐR5.1, CĐR5.3
Trong bước này: kết thúc an toàn, trả bench về trạng thái ban đầu.

### Các bước
1. Tắt mọi icon đang bật trong Active Test.
2. Chìa khóa về **OFF**, rút cáp USB OTG.
3. Ngắt nguồn bench.
4. Thu dọn dây, cáp về vị trí; vệ sinh bàn (5S).

### Kết quả cần ghi
- Checklist kết thúc đã đủ 4 mục.$md$
  WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND step_order = 8;
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0001';
UPDATE public.lab_questions SET lo = 'CĐR02' WHERE code = 'Q-0002';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0003';
UPDATE public.lab_questions SET lo = 'CĐR05' WHERE code = 'Q-0004';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0005';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0006';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0007';
UPDATE public.lab_questions SET lo = 'CĐR02' WHERE code = 'Q-0008';
UPDATE public.lab_questions SET lo = 'CĐR02' WHERE code = 'Q-0009';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0010';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0011';
UPDATE public.lab_questions SET lo = 'CĐR02' WHERE code = 'Q-0012';
UPDATE public.lab_questions SET lo = 'CĐR02' WHERE code = 'Q-0013';
UPDATE public.lab_questions SET lo = 'CĐR05' WHERE code = 'Q-0014';
UPDATE public.lab_questions SET lo = 'CĐR02' WHERE code = 'Q-0015';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0016';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0017';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0018';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0019';
UPDATE public.lab_questions SET lo = 'CĐR05' WHERE code = 'Q-0020';
UPDATE public.lab_questions SET lo = 'CĐR02' WHERE code = 'Q-0021';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0022';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0023';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0024';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0025';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0026';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0027';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0028';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0029';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0030';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0031';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0032';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0033';
UPDATE public.lab_questions SET lo = 'CĐR02' WHERE code = 'Q-0034';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0035';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0036';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0037';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0038';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0039';
UPDATE public.lab_questions SET lo = 'CĐR05' WHERE code = 'Q-0040';
UPDATE public.labs SET description = $md$### Chuẩn đầu ra
- **CĐR01** – Đo, kiểm tra được tín hiệu điện áp của các cảm biến/phần tử chấp hành và thông số vận hành của động cơ. Trong bài này: kiểm tra chức năng đèn báo trên cụm đồng hồ (IPC); đọc frame ON/OFF, giải mã byte/bit của đèn, cửa, cần số, nút điều hướng; đo chu kỳ nháy xi-nhan; kết luận tình trạng IPC. Ứng với CĐR1.2, CĐR1.4, CĐR1.5, CĐR1.9, CĐR1.10.
- **CĐR02** – Sử dụng an toàn, đúng kỹ thuật các dụng cụ/thiết bị đo. Trong bài này: dùng đúng Active Test, Raw Monitor và Frame Composer; nêu nguyên tắc an toàn khi gửi frame CAN. Ứng với CĐR2.1, CĐR2.2.
- **CĐR03** – Cải thiện khả năng làm việc nhóm. Trong bài này: làm việc theo nhóm 3 vai gồm thao tác, quan sát IPC, ghi bảng. Ứng với CĐR3.1, CĐR3.2.
- **CĐR04** – Viết được một bài báo cáo thí nghiệm hoàn chỉnh. Trong bài này: nộp báo cáo có số liệu và nhận xét. Ứng với CĐR4.1, CĐR4.3.
- **CĐR05** – Tuân thủ các quy định đặt ra khi thực hiện thí nghiệm. Trong bài này: tuân thủ nội quy phòng thí nghiệm và nguyên tắc an toàn khi gửi frame. Ứng với CĐR5.2, CĐR5.3.

### Thiết bị
- Bench Ford Ranger: IPC + BCM + cụm chìa khóa
- VCI STM32 + MCP2515, tablet chạy app BK Diagnostic (Active Test, Raw Monitor, Frame Composer)

### Thời lượng (3,5 giờ, kể cả chuẩn bị)
Chuẩn bị bench 15' → Pre-quiz 15' → Lý thuyết 20' → Thực hành 2 h → Post-quiz 15' → Báo cáo nhóm 25'$md$, updated_at = now() WHERE code = 'LAB-02';
UPDATE public.lab_steps SET instruction = $md$### Chuẩn đầu ra: CĐR1.2, CĐR1.9, CĐR2.1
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
- **Không gửi frame chưa hiểu ý nghĩa** lên xe thật. Bench chỉ dùng cho học tập.$md$
  WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND step_order = 1;
UPDATE public.lab_steps SET instruction = $md$### Chuẩn đầu ra: CĐR2.2, CĐR3.1, CĐR5.3
### Các bước
1. Kiểm tra bench theo checklist an toàn; phân vai: 1 người thao tác, 1 người quan sát IPC, 1 người ghi bảng.
2. Chìa khóa **ON**, cắm USB (app tự gửi chuỗi wake-up). Ghi lại các đèn sáng trong lúc bulb check.
3. Mở **Active Test**, bấm **Bật tắt taplo**; ghi trạng thái IPC trước và sau.
4. Mở **Raw Monitor**, filter **▲ REQUEST**, bấm **CLEAR**. Bật rồi tắt 1 nút cửa để app bắt đầu gửi 0x3B3.

### Kết quả cần ghi
- Danh sách đèn sáng khi bulb check.
- Chụp màn hình Raw Monitor có frame nền 0x3B3 (tất cả cửa đóng).$md$
  WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND step_order = 2;
UPDATE public.lab_steps SET instruction = $md$### Chuẩn đầu ra: CĐR1.5, CĐR1.10
### Các bước
1. Lần lượt bật rồi tắt: **Check Engine, ABS, ESP, Túi khí, Cảnh báo phanh, Áp suất lốp (TPMS)**. Mỗi lần chỉ bật **1 đèn**.
2. Xác nhận đèn sáng đúng vị trí trên IPC rồi tắt.
3. Với mỗi đèn, đọc frame ON và frame OFF trong Raw Monitor (▲ REQUEST); đánh dấu byte khác nhau, đổi sang nhị phân, tìm bit đổi.

### Kết quả cần ghi
- Bảng: tên đèn | CAN ID | frame ON | frame OFF | byte/bit đổi | sáng đúng | tắt đúng.
- Đèn nào dùng chung CAN ID?$md$
  WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND step_order = 3;
UPDATE public.lab_steps SET instruction = $md$### Chuẩn đầu ra: CĐR1.9, CĐR2.1
### Các bước
1. Bật **Check Engine** (0x421). Raw Monitor filter ▲ REQUEST, bấm **CLEAR**.
2. Trong panel lab bấm **Ghi N giây**, chọn **5 giây**.
3. Đọc cột **DELAY** của 0x421 ở 10 dòng liên tiếp; tính trung bình, giá trị nhỏ nhất, lớn nhất.
4. Tắt Check Engine; xác nhận 0x421 vẫn được gửi nhưng là frame OFF.

### Kết quả cần ghi
- Bảng 10 giá trị DELAY (ms), trung bình, sai lệch so với 10 ms danh định.
- Số frame 0x421 ghi được trong 5 giây, so với số lý thuyết (500).$md$
  WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND step_order = 4;
UPDATE public.lab_steps SET instruction = $md$### Chuẩn đầu ra: CĐR1.9, CĐR1.10
### Các bước
1. Tắt hết đèn. Bật **ESP**, rồi bật thêm **ABS**. Đọc 0x416, so với dự đoán 40 00 02 12 00 50 80 02. Tắt cả hai.
2. Lần lượt bật từng cửa (**tài, phụ, sau trái, sau phải**), mỗi lần 1 cửa; ghi B6, B7 của 0x3B3 so với frame nền.
3. Trên giấy **dự đoán** frame khi cửa tài + cửa phụ cùng mở, rồi khi cả 4 cửa cùng mở. Bật để kiểm chứng.
4. Tắt hết cửa, xác nhận 0x3B3 trở về frame nền.

### Kết quả cần ghi
- Bảng cửa: B6 (hex, nhị phân) | B7 (hex, nhị phân) | bit bật | hiển thị trên IPC.
- Frame dự đoán và frame đo được cho ESP+ABS, 2 cửa, 4 cửa; đúng/sai, giải thích.
- Bit nào xuất hiện ở mọi cửa? Nhóm đoán ý nghĩa của bit đó.$md$
  WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND step_order = 5;
UPDATE public.lab_steps SET instruction = $md$### Chuẩn đầu ra: CĐR1.9, CĐR2.3
### Các bước
1. Bật **xi-nhan trái**. Bấm **Ghi N giây**, chọn **10 giây**.
2. Trong Raw Monitor theo dõi 0x3B2: frame gửi dày (DELAY ≈ 10 ms) nhưng nội dung đổi qua lại giữa 2 giá trị.
3. **EXPORT .CSV**; từ cột thời gian, đo 5 lần thời điểm nội dung đổi → chu kỳ sáng, chu kỳ tắt.
4. Tắt xi-nhan trái; lặp nhanh với xi-nhan phải và hazard, ghi frame ON của từng loại.

### Kết quả cần ghi
- Bảng 5 lần đo chu kỳ đổi trạng thái (ms), trung bình, sai số so với 500 ms.
- Tần số nháy (Hz). Frame ON của trái, phải, hazard; byte nào khác nhau.$md$
  WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND step_order = 6;
UPDATE public.lab_steps SET instruction = $md$### Chuẩn đầu ra: CĐR1.9, CĐR1.10, CĐR2.1
### Các bước
1. Trên ảnh cụm đồng hồ, bấm lần lượt **P, R, N, D, S**. Ghi frame 0x171, đổi B1 sang nhị phân, tìm quy luật.
2. Bấm **DOWN, LEFT, RIGHT, OK** (chưa bấm UP). Ghi frame PRESS 0x081 của từng nút.
3. Từ quy luật bit, **dự đoán frame PRESS của UP**.
4. Mở **Frame Composer**: ID 081, Data = frame UP dự đoán, **GỬI 1 LẦN**; ngay sau đó gửi 1 lần frame RELEASE (00 00 00 00 00 00 00 00). Menu IPC có chuyển như khi bấm UP không?
5. Bấm UP trong Active Test, so frame app gửi với frame dự đoán.

### Kết quả cần ghi
- Bảng số: số | frame 0x171 | B1 (hex, nhị phân) | hiển thị. Chu kỳ gửi 0x171 đo ở DELAY.
- Bảng nút: nút | frame PRESS | bit bật. Frame UP dự đoán và kết quả kiểm chứng.$md$
  WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND step_order = 7;
UPDATE public.lab_steps SET instruction = $md$### Chuẩn đầu ra: CĐR1.10, CĐR5.3
### Các bước
1. Bật rồi tắt 1 nút cửa để app đang gửi frame nền 0x3B3 mỗi 10 ms.
2. **Frame Composer**: ID 3B3, Data = 44 88 C0 0C E6 00 00 11 (cửa tài mở), Interval 100 ms, bấm **LẶP LẠI**.
3. Quan sát cảnh báo cửa trên IPC: ổn định hay chập chờn? Trong Raw Monitor, 0x3B3 xen kẽ những nội dung nào?
4. Bấm **DỪNG**.

### Kết quả cần ghi
- Chụp màn hình Raw Monitor lúc hai nội dung 0x3B3 xen kẽ.
- Giải thích hiện tượng; liên hệ lỗi trên xe thật khi lắp thêm thiết bị gửi frame.$md$
  WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND step_order = 8;
UPDATE public.lab_steps SET instruction = $md$### Chuẩn đầu ra: CĐR4.1, CĐR5.1, CĐR5.3
### Các bước
1. Tắt mọi icon trong Active Test. Xác nhận IPC không còn đèn cảnh báo nào do app bật; chụp màn hình Active Test.
2. **EXPORT .CSV** dữ liệu Raw Monitor của buổi.
3. Chìa khóa OFF, rút USB, ngắt nguồn, dọn bàn (5S).

### Kết quả cần ghi
- Kết luận: các đèn và tín hiệu đã kiểm tra Đạt / Không đạt; tình trạng IPC.
- Nếu một đèn không sáng khi Active Test: lỗi nghi ở đâu?$md$
  WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND step_order = 9;
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0045';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0046';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0047';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0048';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0049';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0050';
UPDATE public.lab_questions SET lo = 'CĐR02' WHERE code = 'Q-0051';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0052';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0053';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0054';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0055';
UPDATE public.lab_questions SET lo = 'CĐR05' WHERE code = 'Q-0056';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0057';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0058';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0059';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0060';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0061';
UPDATE public.lab_questions SET lo = 'CĐR02' WHERE code = 'Q-0062';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0063';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0064';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0331';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0332';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0333';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0334';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0335';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0336';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0337';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0338';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0339';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0340';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0341';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0342';
UPDATE public.lab_questions SET lo = 'CĐR02' WHERE code = 'Q-0343';
UPDATE public.lab_questions SET lo = 'CĐR02' WHERE code = 'Q-0344';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0345';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0346';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0347';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0348';
UPDATE public.lab_questions SET lo = 'CĐR03' WHERE code = 'Q-0349';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0350';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0065';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0066';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0067';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0068';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0069';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0070';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0071';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0072';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0073';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0074';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0075';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0076';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0077';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0078';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0079';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0080';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0081';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0082';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0083';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0084';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0371';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0372';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0373';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0374';
UPDATE public.lab_questions SET lo = 'CĐR02' WHERE code = 'Q-0375';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0376';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0377';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0378';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0379';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0380';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0381';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0382';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0383';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0384';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0385';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0386';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0387';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0388';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0389';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0390';
UPDATE public.labs SET description = $md$### Chuẩn đầu ra
- **CĐR01** – Đo, kiểm tra được tín hiệu điện áp của các cảm biến/phần tử chấp hành và thông số vận hành của động cơ. Trong bài này: giải thích hàm truyền giá trị vật lý → giá trị thô (raw) → byte trong frame CAN của kim RPM, tốc độ, nhiệt độ nước; đánh giá đồng hồ tốc độ theo tiêu chuẩn sai số cho phép; vẽ lưu đồ kiểm tra khi kim đồng hồ chỉ sai hoặc không chỉ. Ứng với CĐR1.2, CĐR1.5, CĐR1.8, CĐR1.9, CĐR1.10.
- **CĐR02** – Sử dụng an toàn, đúng kỹ thuật các dụng cụ/thiết bị đo. Trong bài này: dùng đúng Gauge Control, Raw Monitor và Frame Composer; tính sai số tuyệt đối và tương đối của từng kim. Ứng với CĐR2.1, CĐR2.3.
- **CĐR04** – Viết được một bài báo cáo thí nghiệm hoàn chỉnh. Trong bài này: lập bảng hiệu chuẩn giá trị đặt ↔ kim chỉ ↔ frame ghi được, có sai số và nhận xét. Ứng với CĐR4.1, CĐR4.3.

### Thiết bị
- Bench IPC + BCM + cụm chìa khóa Ford Ranger, VCI (STM32 + MCP2515), tablet chạy app BK Diagnostic
- Màn hình **Active Test → Gauge Control** và **Raw Monitor**

### Thời lượng (4 giờ, kể cả chuẩn bị)
Chuẩn bị bench 15' → Pre-quiz 15' → Lý thuyết 20' → Thực hành 2,5 h → Post-quiz 15' → Báo cáo nhóm 25'$md$, updated_at = now() WHERE code = 'LAB-03';
UPDATE public.lab_steps SET instruction = $md$### Chuẩn đầu ra: CĐR1.2, CĐR1.9, CĐR2.3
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
- Kiểm tra đồng hồ là một hạng mục trong bảo dưỡng định kỳ: đồng hồ sai làm người lái đánh giá sai tình trạng xe$md$
  WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND step_order = 1;
UPDATE public.lab_steps SET instruction = $md$### Chuẩn đầu ra: CĐR1.8, CĐR1.10
Trong bước này: vẽ lưu đồ chẩn đoán cho triệu chứng **"kim đồng hồ không chỉ hoặc chỉ sai"** chỉ dùng Raw Monitor và Active Test.

### Gợi ý các nút quyết định
1. Cụm đồng hồ có sáng không (nguồn, chìa khóa, wake-up)?
2. Frame của kim (0x204 / 0x202 / 0x156) có xuất hiện trong Raw Monitor không?
3. Giá trị trong frame có đúng với giá trị đặt không (tính ngược từ byte)?
4. Chu kỳ gửi có đều khoảng 100 ms không (cột DELAY)?
5. Frame đúng mà kim vẫn sai → nghi ngờ phía cụm đồng hồ (cơ cấu kim, hiệu chuẩn)

### Kết quả cần ghi
- Lưu đồ vẽ tay hoặc vẽ máy, có ký hiệu bắt đầu / quyết định / hành động / kết luận
- Nộp ảnh lưu đồ ở phần báo cáo nhóm$md$
  WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND step_order = 8;
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0089';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0090';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0091';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0092';
UPDATE public.lab_questions SET lo = 'CĐR02' WHERE code = 'Q-0093';
UPDATE public.lab_questions SET lo = 'CĐR02' WHERE code = 'Q-0094';
UPDATE public.lab_questions SET lo = 'CĐR02' WHERE code = 'Q-0095';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0096';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0097';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0098';
UPDATE public.lab_questions SET lo = 'CĐR02' WHERE code = 'Q-0099';
UPDATE public.lab_questions SET lo = 'CĐR05' WHERE code = 'Q-0100';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0101';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0102';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0103';
UPDATE public.lab_questions SET lo = 'CĐR02' WHERE code = 'Q-0104';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0105';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0106';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0107';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0108';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0109';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0110';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0111';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0112';
UPDATE public.lab_questions SET lo = 'CĐR02' WHERE code = 'Q-0113';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0114';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0115';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0116';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0117';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0118';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0119';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0120';
UPDATE public.lab_questions SET lo = 'CĐR02' WHERE code = 'Q-0121';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0122';
UPDATE public.lab_questions SET lo = 'CĐR02' WHERE code = 'Q-0123';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0124';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0125';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0126';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0127';
UPDATE public.lab_questions SET lo = 'CĐR02' WHERE code = 'Q-0128';
UPDATE public.labs SET description = $md$### Chuẩn đầu ra
- **CĐR01** – Đo, kiểm tra được tín hiệu điện áp của các cảm biến/phần tử chấp hành và thông số vận hành của động cơ. Trong bài này: áp dụng quy trình chẩn đoán 5 bước; dùng số liệu Raw Monitor (FRAMES, RATE, UNIQUE IDs, ▲/▼) và Active Test để khoanh vùng lỗi trong chuỗi Tablet → USB → VCI → bus CAN → IPC; vẽ lưu đồ chẩn đoán. Ứng với CĐR1.5, CĐR1.8, CĐR1.9, CĐR1.10.
- **CĐR02** – Sử dụng an toàn, đúng kỹ thuật các dụng cụ/thiết bị đo. Trong bài này: kiểm tra điện áp trên màn hình nguồn bench và cực tính trước khi cấp nguồn; dùng đúng thiết bị chẩn đoán. Ứng với CĐR2.1, CĐR2.2.
- **CĐR03** – Cải thiện khả năng làm việc nhóm. Trong bài này: phân vai, phối hợp khi chẩn đoán lỗi chưa biết trước. Ứng với CĐR3.1, CĐR3.2.
- **CĐR04** – Viết được một bài báo cáo thí nghiệm hoàn chỉnh. Trong bài này: báo cáo có bảng số liệu từng lỗi, lưu đồ và nhận xét. Ứng với CĐR4.1, CĐR4.3.
- **CĐR05** – Tuân thủ các quy định đặt ra khi thực hiện thí nghiệm. Trong bài này: làm 5S và giữ an toàn điện 12 V trong suốt buổi. Ứng với CĐR5.1, CĐR5.3.

### Thiết bị
- Bench IPC + BCM + cụm chìa khóa Ford Ranger, VCI (STM32 + MCP2515), tablet có app BK Diagnostic
- Phiếu kiểm tra 5S, giấy A3 vẽ lưu đồ

### Thời lượng (4 giờ, kể cả chuẩn bị)
Chuẩn bị + 5S 15' → Pre-quiz 15' → Lý thuyết 15' → 3 lỗi mẫu có hướng dẫn 60' → 2 case bốc thăm 50' → Trả bench 10' → Post-quiz 15' → Báo cáo nhóm 30'$md$, updated_at = now() WHERE code = 'LAB-04';
UPDATE public.lab_steps SET instruction = $md$### Chuẩn đầu ra: CĐR1.8, CĐR5.1, CĐR5.3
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
- Đèn báo không tắt dù đã tắt icon → có nguồn khác đang gửi frame lặp (Frame Composer)$md$
  WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND step_order = 1;
UPDATE public.lab_steps SET instruction = $md$### Chuẩn đầu ra: CĐR2.2, CĐR5.1, CĐR5.3
### Các bước
1. Thực hiện 5S tại bench; kiểm tra bằng mắt giắc IPC, BCM, VCI và dây.
2. Đọc điện áp trên màn hình nguồn bench, xác nhận dây đỏ ở cọc (+), dây đen ở cọc (−), rồi cấp nguồn cho bench.
3. Kết nối tablet với VCI, mở Raw Monitor ở 500 kbps, filter **▼ RESPONSE**.
4. Ghi FRAMES, RATE, UNIQUE IDs; dùng **Ghi N giây** (30 giây) lưu baseline.
5. Active Test: bật rồi tắt 1 đèn báo, xác nhận IPC phản ứng; filter **▲ REQUEST** thấy frame app gửi.

### Kết quả cần ghi
- 3 lần đo điện áp (V), trung bình, cực tính.
- RATE (frame/s) và số UNIQUE IDs của baseline.$md$
  WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND step_order = 2;
UPDATE public.lab_steps SET instruction = $md$### Chuẩn đầu ra: CĐR1.5, CĐR1.10
### Các bước
1. GV đổi cấu hình tốc độ CAN trong app (nhóm không xem lúc GV thao tác).
2. **Xác nhận triệu chứng** trên Raw Monitor và Active Test.
3. **Thu thập dữ liệu**: FRAMES, RATE, UNIQUE IDs, so với baseline.
4. **Đưa giả thuyết** và **kiểm tra cô lập**: kiểm tra cấu hình tốc độ CAN.
5. **Sửa và xác nhận**: đặt lại 500 kbps, xác nhận số liệu trở về như baseline; chụp màn hình.

### Kết quả cần ghi
- Triệu chứng; số liệu lúc lỗi và sau khi sửa; nguyên nhân; thời gian chẩn đoán.$md$
  WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND step_order = 3;
UPDATE public.lab_steps SET instruction = $md$### Chuẩn đầu ra: CĐR1.5, CĐR1.10
### Các bước
1. GV tạo lỗi ở khâu kết nối (cáp USB OTG hoặc nguồn VCI).
2. **Xác nhận triệu chứng**: trạng thái kết nối trên app, Raw Monitor có cập nhật không.
3. **Thu thập dữ liệu**: thử gửi lệnh Active Test, ghi phản hồi của app.
4. **Kiểm tra cô lập** theo thứ tự: cáp OTG → giắc USB của VCI → đèn nguồn VCI.
5. **Sửa và xác nhận**: khôi phục kết nối, gửi lại một lệnh Active Test, chụp màn hình.

### Kết quả cần ghi
- Thông báo app khi lỗi; thứ tự điểm đã kiểm tra và kết quả từng điểm; thời gian chẩn đoán.$md$
  WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND step_order = 4;
UPDATE public.lab_steps SET instruction = $md$### Chuẩn đầu ra: CĐR1.5, CĐR1.10
### Các bước
1. GV đưa bench về trạng thái IPC chưa sẵn sàng (vd chìa khóa OFF hoặc chưa wake-up).
2. **Xác nhận triệu chứng**: bật một đèn báo trong Active Test, quan sát IPC.
3. **Thu thập dữ liệu**: ▲ REQUEST — lệnh có được gửi không? ▼ RESPONSE — có frame từ bus không?
4. **Kiểm tra cô lập**: chìa khóa, wake-up, nguồn IPC (tắt nguồn khi thao tác giắc).
5. **Sửa và xác nhận**: bật lại ít nhất 2 đèn báo, xác nhận IPC phản ứng đúng.

### Kết quả cần ghi
- Dữ liệu TX / RX lúc lỗi; nguyên nhân; các đèn dùng để xác nhận.$md$
  WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND step_order = 5;
UPDATE public.lab_steps SET instruction = $md$### Chuẩn đầu ra: CĐR1.8, CĐR3.1
### Các bước
1. Cả nhóm vẽ lưu đồ chẩn đoán chung cho 3 lỗi mẫu theo chuỗi Tablet → USB → VCI → bus → IPC.
2. Mỗi ô quyết định ghi rõ dữ liệu dùng để trả lời (Raw Monitor hay Active Test).
3. Chụp ảnh lưu đồ. Lưu đồ này dùng tiếp cho 2 case bốc thăm.$md$
  WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND step_order = 6;
UPDATE public.lab_steps SET instruction = $md$### Chuẩn đầu ra: CĐR1.10, CĐR3.1, CĐR5.3
Trong bước này: lỗi chỉ thuộc nhóm an toàn, phục hồi được: cấu hình app, kết nối USB/VCI, dây CAN tại khối nối VCI, nguồn IPC, chìa khóa/wake-up, frame lặp từ Frame Composer. Nhóm **không được** tháo điện trở đầu cuối, chập dây hay đảo cực.

### Các bước
1. Bốc thăm case, báo GV tạo lỗi.
2. Thực hiện đủ 5 bước chẩn đoán; tắt nguồn trước khi chạm dây, giắc.
3. Chụp màn hình Raw Monitor / Active Test sau khi sửa; bổ sung nhánh lưu đồ.

### Kết quả cần ghi
- Triệu chứng | số liệu so với baseline | giả thuyết | nguyên nhân thật | cách xác nhận | thời gian.$md$
  WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND step_order = 7;
UPDATE public.lab_steps SET instruction = $md$### Chuẩn đầu ra: CĐR1.10, CĐR3.2
### Các bước
1. Bốc thăm case thứ hai, báo GV tạo lỗi.
2. Thực hiện 5 bước chẩn đoán (kể cả SEND LOG nếu nghi Frame Composer).
3. **Sửa và xác nhận**: dùng Active Test bật rồi tắt ít nhất 2 đèn báo hoặc cần số.
4. Hoàn thiện lưu đồ.

### Kết quả cần ghi
- Như case A; thêm: dữ liệu nào giúp phân biệt case B với case A.$md$
  WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND step_order = 8;
UPDATE public.lab_steps SET instruction = $md$### Chuẩn đầu ra: CĐR4.1, CĐR4.3, CĐR5.1
### Các bước
1. Ghi lại một bản baseline 30 giây sau khi sửa xong, so RATE và UNIQUE IDs với đầu buổi.
2. **EXPORT .CSV** dữ liệu Raw Monitor; chụp ảnh lưu đồ hoàn chỉnh.
3. Tắt nguồn bench, rút USB, sắp xếp cáp, dụng cụ, vệ sinh bàn theo 5S.

### Kết quả cần ghi
- Bảng so sánh baseline đầu / cuối buổi và sai lệch (%).
- Xác nhận đã trả bench.$md$
  WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND step_order = 9;
UPDATE public.lab_questions SET lo = 'CĐR05' WHERE code = 'Q-0134';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0135';
UPDATE public.lab_questions SET lo = 'CĐR05' WHERE code = 'Q-0136';
UPDATE public.lab_questions SET lo = 'CĐR02' WHERE code = 'Q-0137';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0138';
UPDATE public.lab_questions SET lo = 'CĐR05' WHERE code = 'Q-0139';
UPDATE public.lab_questions SET lo = 'CĐR05' WHERE code = 'Q-0140';
UPDATE public.lab_questions SET lo = 'CĐR05' WHERE code = 'Q-0141';
UPDATE public.lab_questions SET lo = 'CĐR05' WHERE code = 'Q-0142';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0143';
UPDATE public.lab_questions SET lo = 'CĐR02' WHERE code = 'Q-0144';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0145';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0146';
UPDATE public.lab_questions SET lo = 'CĐR02' WHERE code = 'Q-0147';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0148';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0149';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0150';
UPDATE public.lab_questions SET lo = 'CĐR02' WHERE code = 'Q-0151';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0152';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0153';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0461';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0462';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0463';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0464';
UPDATE public.lab_questions SET lo = 'CĐR05' WHERE code = 'Q-0465';
UPDATE public.lab_questions SET lo = 'CĐR05' WHERE code = 'Q-0466';
UPDATE public.lab_questions SET lo = 'CĐR05' WHERE code = 'Q-0467';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0468';
UPDATE public.lab_questions SET lo = 'CĐR05' WHERE code = 'Q-0469';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0470';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0471';
UPDATE public.lab_questions SET lo = 'CĐR05' WHERE code = 'Q-0472';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0473';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0474';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0475';
UPDATE public.lab_questions SET lo = 'CĐR02' WHERE code = 'Q-0476';
UPDATE public.lab_questions SET lo = 'CĐR05' WHERE code = 'Q-0477';
-- Q-0478 (LAB-04 pre_lab #38): viết lại theo đúng CĐR môn học, giữ đáp án D
UPDATE public.lab_questions SET question_text = $md$Trong báo cáo nhóm, bảng số liệu baseline đầu buổi và cuối buổi có đơn vị, chú thích đầy đủ, kèm một đoạn nhận xét ngắn. Phần này thể hiện trực tiếp nhất chuẩn đầu ra nào?$md$, options = $md${"A": "CĐR05 – Tuân thủ các quy định đặt ra khi thực hiện thí nghiệm", "B": "CĐR02 – Sử dụng an toàn, đúng kỹ thuật các dụng cụ/thiết bị đo", "C": "CĐR03 – Cải thiện khả năng làm việc nhóm", "D": "CĐR04 – Viết được một bài báo cáo thí nghiệm hoàn chỉnh"}$md$::jsonb, hint = $md$CĐR04 gồm CĐR4.1 trình bày số liệu đo, số liệu tính toán với đầy đủ các chú thích và CĐR4.3 nhận xét kết quả đo dưới dạng một đoạn văn ngắn.$md$
  WHERE code = 'Q-0478' AND phase = 'pre_lab';
UPDATE public.lab_questions SET lo = 'CĐR04' WHERE code = 'Q-0478';
-- Q-0479 (LAB-04 pre_lab #39): viết lại theo đúng CĐR môn học, giữ đáp án B
UPDATE public.lab_questions SET question_text = $md$Nhóm xử lý số liệu Raw Monitor (FRAMES, RATE, UNIQUE IDs), so với baseline rồi nhận xét để khoanh vùng lỗi trong chuỗi Tablet → USB → VCI → bus → IPC. Hoạt động này thể hiện chủ yếu chuẩn đầu ra nào?$md$, options = $md${"A": "CĐR03 – Cải thiện khả năng làm việc nhóm", "B": "CĐR01 – Đo, kiểm tra được tín hiệu điện áp của các cảm biến/phần tử chấp hành và thông số vận hành của động cơ", "C": "CĐR05 – Tuân thủ các quy định đặt ra khi thực hiện thí nghiệm", "D": "CĐR02 – Sử dụng an toàn, đúng kỹ thuật các dụng cụ/thiết bị đo"}$md$::jsonb, hint = $md$Xử lý số liệu đo và nhận xét kết quả đo là CĐR1.9 và CĐR1.10, thuộc CĐR01. CĐR02 nói về việc dùng dụng cụ/thiết bị đo an toàn, đúng kỹ thuật.$md$
  WHERE code = 'Q-0479' AND phase = 'pre_lab';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0479';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0480';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0154';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0155';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0156';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0157';
UPDATE public.lab_questions SET lo = 'CĐR05' WHERE code = 'Q-0158';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0159';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0160';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0161';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0162';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0163';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0164';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0165';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0166';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0167';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0168';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0169';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0170';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0171';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0172';
UPDATE public.lab_questions SET lo = 'CĐR05' WHERE code = 'Q-0173';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0501';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0502';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0503';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0504';
-- Q-0505 (LAB-04 post_lab #25): viết lại theo đúng CĐR môn học, giữ đáp án A
UPDATE public.lab_questions SET question_text = $md$Hoạt động nào thể hiện rõ nhất CĐR03 – Cải thiện khả năng làm việc nhóm trong buổi?$md$
  WHERE code = 'Q-0505' AND phase = 'post_lab';
UPDATE public.lab_questions SET lo = 'CĐR03' WHERE code = 'Q-0505';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0506';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0507';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0508';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0509';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0510';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0511';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0512';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0513';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0514';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0515';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0516';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0517';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0518';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0519';
UPDATE public.lab_questions SET lo = 'CĐR01' WHERE code = 'Q-0520';

COMMIT;
