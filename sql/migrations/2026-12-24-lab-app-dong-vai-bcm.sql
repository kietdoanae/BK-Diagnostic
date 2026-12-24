-- 2026-12-24 – LAB-01..LAB-04: viết lại theo thực tế bench (ứng dụng phát khung 0x3B3 thay BCM, bỏ thao tác chìa khóa OFF/ON).
-- Sinh tự động bằng cách so seed cũ (Report/_backup/2026-12-24_tn_truoc_bo_chia_khoa/seed) với seed hiện tại (sql/seed/lab_v3).
--
-- Cách khớp dòng: mã bài (labs.code) + step_order, hoặc mã bài + phase + question_order.
-- Mỗi UPDATE có thêm điều kiện "giá trị hiện tại = giá trị seed cũ". Nếu dòng trên máy chủ đã bị sửa tay
-- thì UPDATE đó không đụng tới dòng nào, và câu SELECT kiểm tra ở cuối sẽ liệt kê ra.
-- Không đổi correct_answer, lo, points, evidence_type, required_count, số bước, số câu.
-- Tổng số câu lệnh UPDATE: 64.

BEGIN;

-- ═══ LAB-01 ═══
-- LAB-01 labs.description
UPDATE public.labs SET description = $md$### Chuẩn đầu ra
- **CĐR01** – Đo, kiểm tra được tín hiệu điện áp của các cảm biến/phần tử chấp hành và thông số vận hành của động cơ. Trong bài này: đo và giải thích tốc độ bus, chu kỳ frame, số CAN ID, chiều truyền của frame trước và sau khi đánh thức IPC; tính tải bus; làm đúng trình tự thí nghiệm. Ứng với CĐR1.3, 1.5, 1.6, 1.8, 1.9, 1.10.
- **CĐR02** – Sử dụng an toàn, đúng kỹ thuật các dụng cụ/thiết bị đo. Trong bài này: kết nối đúng chuỗi máy tính bảng – CP2102 – STM32 – MCP2515 – bus CAN; dùng đúng VCI và Raw Monitor; nhận biết sai lệch của chu kỳ đo so với chu kỳ danh định. Ứng với CĐR2.1, 2.2, 2.3.
- **CĐR03** – Cải thiện khả năng làm việc nhóm. Trong bài này: phân vai trong nhóm khi đo và ghi số liệu. Ứng với CĐR3.1, 3.2.
- **CĐR04** – Viết được một bài báo cáo thí nghiệm hoàn chỉnh. Trong bài này: trình bày bảng số liệu, biểu đồ và nhận xét trong báo cáo. Ứng với CĐR4.1, 4.2, 4.3.
- **CĐR05** – Tuân thủ các quy định đặt ra khi thực hiện thí nghiệm. Trong bài này: kiểm tra điện áp và cực tính nguồn 12 V trước khi cấp nguồn; thực hiện 5S khi kết thúc. Ứng với CĐR5.1, 5.3.

### Thiết bị
- Bench Ford Ranger: cụm đồng hồ (IPC) + BCM + cụm chìa khóa
- VCI: CP2102 + STM32F103 + MCP2515, máy tính bảng chạy app BK Diagnostic
- Nguồn bench 12 V có màn hình hiển thị điện áp
- Đồng hồ bấm giờ hoặc điện thoại

### Thời lượng (3 giờ, kể cả chuẩn bị)
Chuẩn bị bench, phân vai 15' → Kiểm tra đầu vào 15' → Ôn lý thuyết nền 25' → Thực hành 1,5 giờ → Câu hỏi báo cáo nhóm + kiểm tra cuối giờ 25' → Thu dọn, trả bench 10'.
Thời lượng tính cho một nhóm trên một bench. Mỗi nhóm cần một bench; lớp có nhiều nhóm mà chỉ có một bench thì chia thành nhiều buổi.$md$, updated_at = now()
WHERE code = 'LAB-01' AND description = $md$### Chuẩn đầu ra
- **CĐR01** – Đo, kiểm tra được tín hiệu điện áp của các cảm biến/phần tử chấp hành và thông số vận hành của động cơ. Trong bài này: đo và giải thích tốc độ bus, chu kỳ frame, số CAN ID, chiều truyền của frame khi chìa khóa OFF và ON; tính tải bus; làm đúng trình tự thí nghiệm. Ứng với CĐR1.3, 1.5, 1.6, 1.8, 1.9, 1.10.
- **CĐR02** – Sử dụng an toàn, đúng kỹ thuật các dụng cụ/thiết bị đo. Trong bài này: kết nối đúng chuỗi máy tính bảng – CP2102 – STM32 – MCP2515 – bus CAN; dùng đúng VCI và Raw Monitor; nhận biết sai lệch của chu kỳ đo so với chu kỳ danh định. Ứng với CĐR2.1, 2.2, 2.3.
- **CĐR03** – Cải thiện khả năng làm việc nhóm. Trong bài này: phân vai trong nhóm khi đo và ghi số liệu. Ứng với CĐR3.1, 3.2.
- **CĐR04** – Viết được một bài báo cáo thí nghiệm hoàn chỉnh. Trong bài này: trình bày bảng số liệu, biểu đồ và nhận xét trong báo cáo. Ứng với CĐR4.1, 4.2, 4.3.
- **CĐR05** – Tuân thủ các quy định đặt ra khi thực hiện thí nghiệm. Trong bài này: kiểm tra điện áp và cực tính nguồn 12 V trước khi cấp nguồn; thực hiện 5S khi kết thúc. Ứng với CĐR5.1, 5.3.

### Thiết bị
- Bench Ford Ranger: cụm đồng hồ (IPC) + BCM + cụm chìa khóa
- VCI: CP2102 + STM32F103 + MCP2515, máy tính bảng chạy app BK Diagnostic
- Nguồn bench 12 V có màn hình hiển thị điện áp
- Đồng hồ bấm giờ hoặc điện thoại

### Thời lượng (3 giờ, kể cả chuẩn bị)
Chuẩn bị bench, phân vai 15' → Kiểm tra đầu vào 15' → Ôn lý thuyết nền 25' → Thực hành 1,5 giờ → Câu hỏi báo cáo nhóm + kiểm tra cuối giờ 25' → Thu dọn, trả bench 10'.
Thời lượng tính cho một nhóm trên một bench. Mỗi nhóm cần một bench; lớp có nhiều nhóm mà chỉ có một bench thì chia thành nhiều buổi.$md$;
-- LAB-01 step_order 1: instruction
UPDATE public.lab_steps SET instruction = $md$### Chuẩn đầu ra: CĐR1.3, CĐR2.1, CĐR5.3
Trong bước này: nắm cấu trúc mạng CAN trên bench và cách thiết bị chẩn đoán "nghe" mạng trước khi thực hành.

### Mạng CAN trên bench
- Trên bench có hai nút CAN là cụm đồng hồ IPC và BCM, nối chung một bus hai dây **CAN-H** và **CAN-L**. Khi cắm VCI, VCI là nút thứ ba. Cụm chìa khóa nối dây vào hộp mô hình, không phải một nút CAN.
- Khi mới cấp nguồn, bus của bench im lặng. IPC chỉ thức dậy và phát frame sau khi nhận frame trạng thái khóa điện **0x3B3**. Trên xe, BCM phát frame này theo vị trí chìa khóa. Trên bench, app phát thay: mỗi lần mở màn hình Active Test khi VCI đã kết nối, app gửi một chuỗi frame đánh thức. Chuỗi này chỉ gửi một lần: nếu sau đó không còn frame 0x3B3, IPC phát thưa trong vài giây rồi ngủ lại. Muốn giữ IPC thức thì bật icon Cluster wake-up để app phát 0x3B3 mỗi 10 ms. Xoay chìa khóa trên bench không làm đổi lưu lượng bus.
- Bus có sẵn hai **điện trở đầu cuối 120 Ω**, một trong hộp mô hình và một trên module MCP2515. Hai điện trở mắc song song nên điện trở tương đương giữa CAN-H và CAN-L khoảng 60 Ω. Trong bài chỉ quan sát, không gắn thêm điện trở.
- Bus chạy ở tốc độ **500 kbps**, nên mỗi bit dài 1/500.000 s, tức **2 µs**. Bench dùng ID chuẩn **11 bit**, có giá trị từ 0x000 đến 0x7FF. Phần lớn frame trên bench có DLC bằng 8, tức mang **8 byte dữ liệu**.
- CAN truyền tín hiệu vi sai. Ở trạng thái lặn (recessive), CAN-H và CAN-L cùng khoảng **2,5 V**. Ở trạng thái trội (dominant), CAN-H lên khoảng **3,5 V** và CAN-L xuống khoảng **1,5 V**. Bộ thu chỉ xét hiệu điện áp giữa hai dây, nên nhiễu tác động đồng thời lên cả hai dây gần như bị triệt tiêu.
- Mọi nút trên bus phải chạy cùng tốc độ. Nút đặt sai tốc độ không đọc được frame nào, chỉ thấy lỗi, và còn phát error frame làm nhiễu các nút khác.
- Bench không có ECU động cơ, nên bài này chỉ dùng Raw Monitor và Active Test.

### Cấu trúc frame CAN 2.0A
- Một frame dữ liệu chuẩn gồm lần lượt: bit bắt đầu SOF; trường phân xử gồm 11 bit ID và bit RTR; trường điều khiển gồm bit IDE, bit dự trữ r0 và 4 bit DLC; trường dữ liệu từ 0 đến 8 byte; trường CRC 15 bit kèm 1 bit phân cách; trường ACK 2 bit; cuối cùng là 7 bit kết thúc EOF.
- Với 8 byte dữ liệu, frame dài 1 + 12 + 6 + 64 + 16 + 2 + 7 = 108 bit. Giữa hai frame còn có 3 bit nghỉ, nên mỗi frame chiếm 111 bit thời gian trên bus.
- Khi nhiều nút cùng phát, bus phân xử theo từng bit của ID. Bit trội 0 thắng bit lặn 1. Nút nào phát bit lặn mà đọc về bit trội sẽ dừng phát và chờ lượt sau. Vì vậy ID có giá trị nhỏ hơn được ưu tiên cao hơn, còn frame thắng vẫn truyền tiếp mà không bị hỏng.
- Sau 5 bit liên tiếp cùng mức, bộ phát chèn thêm một bit ngược mức để bộ thu giữ đồng bộ. Đó là bit nhồi. Quy tắc này áp dụng từ SOF đến hết 15 bit CRC; bit phân cách CRC, trường ACK và EOF không nhồi bit. Vì vậy frame 8 byte có thể dài thêm tối đa 24 bit.

### Chuỗi thiết bị chẩn đoán (VCI)
- Lệnh đi từ **máy tính bảng** chạy app BK Diagnostic qua cáp USB OTG tới **CP2102**. CP2102 chuyển USB sang UART 460800 bps để nối với vi điều khiển **STM32F103**. STM32 điều khiển **MCP2515** qua SPI. MCP2515 là bộ điều khiển CAN, cùng bộ thu phát **TJA1050** nối ra bus CAN của bench.
- VCI lấy nguồn từ máy tính bảng qua cáp USB OTG, không có nguồn riêng.
- Tốc độ CAN chọn trong **Settings → CAN Bus Speed**, mặc định 500 kbps. App chỉ gửi lệnh đặt tốc độ cho VCI lúc kết nối, nên sau khi đổi tốc độ phải bấm **Disconnect** rồi **Connect** thì VCI mới chạy tốc độ mới.

### Thông số đặc trưng cần đọc
- **Chu kỳ frame**: phần lớn ECU phát frame theo chu kỳ cố định, gọi là phát định kỳ (cyclic). Cột **DELAY** trong Raw Monitor là thời gian tính từ frame trước có cùng CAN ID và cùng chiều. Nếu DELAY của một ID luôn khoảng 100 ms thì ID đó phát khoảng 10 frame mỗi giây.
- **Chiều truyền**: bộ lọc **ALL** hiện mọi frame. Bộ lọc **▲ REQUEST** chỉ hiện frame app gửi đi, gọi là frame TX (transmit). App ghi frame vào danh sách ngay trước khi đẩy xuống VCI, nên frame có ở ▲ REQUEST chưa chứng tỏ frame đã lên bus. Bộ lọc **▼ RESPONSE** chỉ hiện frame VCI nhận từ bus, gọi là frame RX (receive).
- **FRAMES** là số frame đang hiện theo bộ lọc, đếm từ lần bấm **CLEAR** gần nhất.
- **RATE** là số frame mỗi giây của danh sách đang hiện, tính trung bình trong 2 s gần nhất. Khi chọn ALL, RATE gồm cả frame nhận từ bus lẫn frame app gửi. Khi bấm **PAUSE**, ô RATE chỉ hiện dấu gạch ngang.
- **UNIQUE IDs** là số CAN ID khác nhau trong danh sách đang hiện, cộng dồn từ lần CLEAR gần nhất.
- Raw Monitor chỉ giữ **50.000 frame gần nhất**. Nên bấm CLEAR trước mỗi lần đo để số liệu gọn.
- **Tải bus** là phần trăm thời gian bus bận truyền frame. Bỏ qua bit nhồi, tải bus (%) ≈ RATE × 111 / 500.000 × 100, với RATE đọc ở bộ lọc **ALL** để tính cả frame app gửi. Khi app không gửi gì, RATE của ALL bằng RATE của ▼ RESPONSE. Bit nhồi có thể làm frame 8 byte dài thêm tới 24 bit, tức khoảng 20 %, nên tải thật cao hơn con số tính được.

### An toàn điện và 5S
- Trước khi cấp điện cho bench, đọc điện áp trên màn hình nguồn và kiểm tra **cực tính**: dây đỏ ở cọc +, dây đen ở cọc −. Đảo cực có thể làm hỏng BCM hoặc IPC ngay.
- Chỉ tháo, lắp giắc nguồn và giắc CAN khi đã **ngắt nguồn** bench. Cáp USB OTG thì cắm, rút được khi bench đang có điện. Không để dây hở chạm khung kim loại.
- 5S gồm Sàng lọc, Sắp xếp, Sạch sẽ, Săn sóc và Sẵn sàng.$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND step_order = 1 AND instruction = $md$### Chuẩn đầu ra: CĐR1.3, CĐR2.1, CĐR5.3
Trong bước này: nắm cấu trúc mạng CAN trên bench và cách thiết bị chẩn đoán "nghe" mạng trước khi thực hành.

### Mạng CAN trên bench
- Trên bench có hai nút CAN là cụm đồng hồ IPC và BCM, nối chung một bus hai dây **CAN-H** và **CAN-L**. Khi cắm VCI, VCI là nút thứ ba. Cụm chìa khóa nối dây vào hộp mô hình, không phải một nút CAN.
- Bus có sẵn hai **điện trở đầu cuối 120 Ω**, một trong hộp mô hình và một trên module MCP2515. Hai điện trở mắc song song nên điện trở tương đương giữa CAN-H và CAN-L khoảng 60 Ω. Trong bài chỉ quan sát, không gắn thêm điện trở.
- Bus chạy ở tốc độ **500 kbps**, nên mỗi bit dài 1/500.000 s, tức **2 µs**. Bench dùng ID chuẩn **11 bit**, có giá trị từ 0x000 đến 0x7FF. Phần lớn frame trên bench có DLC bằng 8, tức mang **8 byte dữ liệu**.
- CAN truyền tín hiệu vi sai. Ở trạng thái lặn (recessive), CAN-H và CAN-L cùng khoảng **2,5 V**. Ở trạng thái trội (dominant), CAN-H lên khoảng **3,5 V** và CAN-L xuống khoảng **1,5 V**. Bộ thu chỉ xét hiệu điện áp giữa hai dây, nên nhiễu tác động đồng thời lên cả hai dây gần như bị triệt tiêu.
- Mọi nút trên bus phải chạy cùng tốc độ. Nút đặt sai tốc độ không đọc được frame nào, chỉ thấy lỗi, và còn phát error frame làm nhiễu các nút khác.
- Bench không có ECU động cơ, nên bài này chỉ dùng Raw Monitor và Active Test.

### Cấu trúc frame CAN 2.0A
- Một frame dữ liệu chuẩn gồm lần lượt: bit bắt đầu SOF; trường phân xử gồm 11 bit ID và bit RTR; trường điều khiển gồm bit IDE, bit dự trữ r0 và 4 bit DLC; trường dữ liệu từ 0 đến 8 byte; trường CRC 15 bit kèm 1 bit phân cách; trường ACK 2 bit; cuối cùng là 7 bit kết thúc EOF.
- Với 8 byte dữ liệu, frame dài 1 + 12 + 6 + 64 + 16 + 2 + 7 = 108 bit. Giữa hai frame còn có 3 bit nghỉ, nên mỗi frame chiếm 111 bit thời gian trên bus.
- Khi nhiều nút cùng phát, bus phân xử theo từng bit của ID. Bit trội 0 thắng bit lặn 1. Nút nào phát bit lặn mà đọc về bit trội sẽ dừng phát và chờ lượt sau. Vì vậy ID có giá trị nhỏ hơn được ưu tiên cao hơn, còn frame thắng vẫn truyền tiếp mà không bị hỏng.
- Sau 5 bit liên tiếp cùng mức, bộ phát chèn thêm một bit ngược mức để bộ thu giữ đồng bộ. Đó là bit nhồi. Quy tắc này áp dụng từ SOF đến hết 15 bit CRC; bit phân cách CRC, trường ACK và EOF không nhồi bit. Vì vậy frame 8 byte có thể dài thêm tối đa 24 bit.

### Chuỗi thiết bị chẩn đoán (VCI)
- Lệnh đi từ **máy tính bảng** chạy app BK Diagnostic qua cáp USB OTG tới **CP2102**. CP2102 chuyển USB sang UART 460800 bps để nối với vi điều khiển **STM32F103**. STM32 điều khiển **MCP2515** qua SPI. MCP2515 là bộ điều khiển CAN, cùng bộ thu phát **TJA1050** nối ra bus CAN của bench.
- VCI lấy nguồn từ máy tính bảng qua cáp USB OTG, không có nguồn riêng.
- Tốc độ CAN chọn trong **Settings → CAN Bus Speed**, mặc định 500 kbps. App chỉ gửi lệnh đặt tốc độ cho VCI lúc kết nối, nên sau khi đổi tốc độ phải bấm **Disconnect** rồi **Connect** thì VCI mới chạy tốc độ mới.

### Thông số đặc trưng cần đọc
- **Chu kỳ frame**: phần lớn ECU phát frame theo chu kỳ cố định, gọi là phát định kỳ (cyclic). Cột **DELAY** trong Raw Monitor là thời gian tính từ frame trước có cùng CAN ID và cùng chiều. Nếu DELAY của một ID luôn khoảng 100 ms thì ID đó phát khoảng 10 frame mỗi giây.
- **Chiều truyền**: bộ lọc **ALL** hiện mọi frame. Bộ lọc **▲ REQUEST** chỉ hiện frame app gửi đi, gọi là frame TX (transmit). App ghi frame vào danh sách ngay trước khi đẩy xuống VCI, nên frame có ở ▲ REQUEST chưa chứng tỏ frame đã lên bus. Bộ lọc **▼ RESPONSE** chỉ hiện frame VCI nhận từ bus, gọi là frame RX (receive).
- **FRAMES** là số frame đang hiện theo bộ lọc, đếm từ lần bấm **CLEAR** gần nhất.
- **RATE** là số frame mỗi giây của danh sách đang hiện, tính trung bình trong 2 s gần nhất. Khi chọn ALL, RATE gồm cả frame nhận từ bus lẫn frame app gửi. Khi bấm **PAUSE**, ô RATE chỉ hiện dấu gạch ngang.
- **UNIQUE IDs** là số CAN ID khác nhau trong danh sách đang hiện, cộng dồn từ lần CLEAR gần nhất.
- Raw Monitor chỉ giữ **50.000 frame gần nhất**. Nên bấm CLEAR trước mỗi lần đo để số liệu gọn.
- **Tải bus** là phần trăm thời gian bus bận truyền frame. Bỏ qua bit nhồi, tải bus (%) ≈ RATE × 111 / 500.000 × 100, với RATE đọc ở bộ lọc **ALL** để tính cả frame app gửi. Khi app không gửi gì, RATE của ALL bằng RATE của ▼ RESPONSE. Bit nhồi có thể làm frame 8 byte dài thêm tới 24 bit, tức khoảng 20 %, nên tải thật cao hơn con số tính được.

### An toàn điện và 5S
- Trước khi cấp điện cho bench, đọc điện áp trên màn hình nguồn và kiểm tra **cực tính**: dây đỏ ở cọc +, dây đen ở cọc −. Đảo cực có thể làm hỏng BCM hoặc IPC ngay.
- Chỉ tháo, lắp giắc nguồn và giắc CAN khi đã **ngắt nguồn** bench. Cáp USB OTG thì cắm, rút được khi bench đang có điện. Không để dây hở chạm khung kim loại.
- 5S gồm Sàng lọc, Sắp xếp, Sạch sẽ, Săn sóc và Sẵn sàng.$md$;
-- LAB-01 step_order 2: instruction
UPDATE public.lab_steps SET instruction = $md$### Chuẩn đầu ra: CĐR1.8, CĐR2.2, CĐR5.1, CĐR5.3
Trong bước này: xác nhận bench an toàn trước khi cấp điện.

### Các bước
1. Ngắt nguồn bench.
2. Kiểm tra dây nguồn: dây đỏ ở cọc +, dây đen ở cọc −, không hở, không chạm khung. Chụp chỗ đấu dây ở cọc nguồn bằng điện thoại để dán vào báo cáo.
3. Kiểm tra giắc CAN-H, CAN-L tại VCI và tại hộp mô hình cắm chắc, không lỏng. Quan sát jumper điện trở 120 Ω trên module MCP2515 đang cắm; điện trở còn lại nằm trong hộp mô hình, không cần mở hộp. Không gắn thêm điện trở.
4. Đọc điện áp không tải. Nếu bộ nguồn có nút bật/tắt ngõ ra riêng, bật bộ nguồn nhưng giữ ngõ ra ở OFF rồi đọc điện áp. Nếu không có nút này, rút giắc nguồn bench ra, bật bộ nguồn, đọc điện áp không tải rồi tắt bộ nguồn. Ghi giá trị đọc được và chụp màn hình nguồn bằng điện thoại trước khi tắt.
5. Sàng lọc theo 5S: trên bàn chỉ để dụng cụ dùng cho bài.

### Kết quả cần ghi
- Điện áp nguồn đọc được (V) và cực tính (đúng / sai).
- Tình trạng dây nguồn, giắc CAN và điện trở đầu cuối.
- Ảnh chụp màn hình nguồn và chỗ đấu dây ở cọc nguồn, chụp trước khi cấp điện.$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND step_order = 2 AND instruction = $md$### Chuẩn đầu ra: CĐR1.8, CĐR2.2, CĐR5.1, CĐR5.3
Trong bước này: xác nhận bench an toàn trước khi cấp điện.

### Các bước
1. Ngắt nguồn bench, chìa khóa ở **OFF**.
2. Kiểm tra dây nguồn: dây đỏ ở cọc +, dây đen ở cọc −, không hở, không chạm khung. Chụp chỗ đấu dây ở cọc nguồn bằng điện thoại để dán vào báo cáo.
3. Kiểm tra giắc CAN-H, CAN-L tại VCI và tại hộp mô hình cắm chắc, không lỏng. Quan sát jumper điện trở 120 Ω trên module MCP2515 đang cắm; điện trở còn lại nằm trong hộp mô hình, không cần mở hộp. Không gắn thêm điện trở.
4. Đọc điện áp không tải. Nếu bộ nguồn có nút bật/tắt ngõ ra riêng, bật bộ nguồn nhưng giữ ngõ ra ở OFF rồi đọc điện áp. Nếu không có nút này, rút giắc nguồn bench ra, bật bộ nguồn, đọc điện áp không tải rồi tắt bộ nguồn. Ghi giá trị đọc được và chụp màn hình nguồn bằng điện thoại trước khi tắt.
5. Sàng lọc theo 5S: trên bàn chỉ để dụng cụ dùng cho bài.

### Kết quả cần ghi
- Điện áp nguồn đọc được (V) và cực tính (đúng / sai).
- Tình trạng dây nguồn, giắc CAN và điện trở đầu cuối.
- Ảnh chụp màn hình nguồn và chỗ đấu dây ở cọc nguồn, chụp trước khi cấp điện.$md$;
-- LAB-01 step_order 4: title
UPDATE public.lab_steps SET title = $md$Nghe lưu lượng nền: trước và sau khi đánh thức IPC$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND step_order = 4 AND title = $md$Nghe lưu lượng nền: chìa khóa OFF và ON$md$;
-- LAB-01 step_order 4: instruction
UPDATE public.lab_steps SET instruction = $md$### Chuẩn đầu ra: CĐR1.5, CĐR1.6, CĐR1.10, CĐR3.1, CĐR3.2
Trong bước này: so sánh lưu lượng CAN trước và sau khi IPC được đánh thức. Sau khi đánh thức, app phát frame 0x3B3 để giữ IPC thức; số liệu đọc ở ▼ RESPONSE nên chỉ tính frame nhận từ bus.

### Các bước
1. Phân vai: một bạn thao tác máy tính bảng, một bạn quan sát IPC, một bạn bấm giờ và ghi số liệu.
2. Từ lúc cấp nguồn chưa mở Active Test nên IPC chưa được đánh thức. Trong Raw Monitor chọn bộ lọc **▼ RESPONSE**, bấm **CLEAR** và bắt đầu bấm giờ.
3. Trong 30 giây, đọc **RATE** 3 lần khi màn hình đang LIVE (khoảng giây 10, 20 và 28), lấy trung bình.
4. Tới giây 30 bấm **PAUSE**, đọc **FRAMES** và **UNIQUE IDs**. Đọc xong bấm **RESUME**.
5. Trên panel bấm **Open Active Test** để app gửi chuỗi đánh thức, rồi bấm bật icon **Cluster wake-up** và để nguyên trạng thái bật. Bấm **Open Raw Monitor** trên panel để trở lại Raw Monitor. Chờ khoảng 5 giây, bấm **CLEAR**, bấm giờ lại từ 0 rồi làm lại bước 3 và 4.
6. Trong panel bước chọn **30s** rồi bấm **Record 30 s**. Ghi số frame app báo khi ghi xong.

### Kết quả cần ghi
- Bảng so sánh trước / sau khi đánh thức IPC: FRAMES, RATE trung bình, UNIQUE IDs.
- Số frame của bản ghi Record 30 s sau khi đánh thức.
- Nhận xét: việc đánh thức IPC ảnh hưởng thế nào đến lưu lượng bus?$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND step_order = 4 AND instruction = $md$### Chuẩn đầu ra: CĐR1.5, CĐR1.6, CĐR1.10, CĐR3.1, CĐR3.2
Trong bước này: so sánh lưu lượng CAN khi chìa khóa OFF và ON. Chỉ nghe, không gửi gì.

### Các bước
1. Phân vai: một bạn xoay chìa khóa, một bạn thao tác máy tính bảng, một bạn bấm giờ và ghi số liệu.
2. Chìa khóa **OFF**. Trong Raw Monitor chọn bộ lọc **▼ RESPONSE**, bấm **CLEAR** và bắt đầu bấm giờ.
3. Trong 30 giây, đọc **RATE** 3 lần khi màn hình đang LIVE (khoảng giây 10, 20 và 28), lấy trung bình.
4. Tới giây 30 bấm **PAUSE**, đọc **FRAMES** và **UNIQUE IDs**. Đọc xong bấm **RESUME**.
5. Xoay chìa khóa sang **ON**, chờ khoảng 5 giây, bấm **CLEAR**, bấm giờ lại từ 0 rồi làm lại bước 3 và 4.
6. Giữ chìa khóa ON. Trong panel bước chọn **30s** rồi bấm **Record 30 s**. Ghi số frame app báo khi ghi xong.

### Kết quả cần ghi
- Bảng so sánh OFF / ON: FRAMES, RATE trung bình, UNIQUE IDs.
- Số frame của bản ghi Record 30 s khi chìa khóa ON.
- Nhận xét: trạng thái chìa khóa ảnh hưởng thế nào đến lưu lượng bus?$md$;
-- LAB-01 step_order 4: hint
UPDATE public.lab_steps SET hint = $md$RATE chỉ tính các frame đang hiện theo bộ lọc. Trước khi đánh thức, ▼ RESPONSE không có frame là đúng với bench. Đã bật Cluster wake-up mà bus vẫn im lặng thì kiểm tra CAN Bus Speed 500 kbps và giắc CAN; báo GV nếu vẫn không có frame.$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND step_order = 4 AND hint = $md$RATE chỉ tính các frame đang hiện theo bộ lọc. Nếu bus im lặng khi chìa khóa ON, kiểm tra CAN Bus Speed 500 kbps và giắc CAN; báo GV nếu vẫn không có frame.$md$;
-- LAB-01 step_order 5: instruction
UPDATE public.lab_steps SET instruction = $md$### Chuẩn đầu ra: CĐR1.3, CĐR1.9, CĐR4.1, CĐR4.2
Trong bước này: đọc thông số đặc trưng của các frame định kỳ do các ECU trên bench phát ra.

### Các bước
1. IPC đã được đánh thức và icon Cluster wake-up đang bật từ bước trước. Giữ bộ lọc **▼ RESPONSE**.
2. Bấm **PAUSE**, đếm số lần mỗi ID xuất hiện trong một màn hình, chọn **5 CAN ID** xuất hiện nhiều nhất. Nếu màn hình có ít hơn 5 ID thì lấy tất cả các ID thấy được.
3. Vẫn để PAUSE. Với mỗi ID, đọc cột **DELAY** ở 3 frame khác nhau, tính chu kỳ trung bình (ms) và số frame/s = 1000 / chu kỳ.
4. So các frame của cùng một ID trên màn hình, ghi byte nào thay đổi theo thời gian, byte nào luôn cố định.
5. Vẫn để PAUSE, bấm **Take screenshot** khi màn hình có thanh thống kê và các ID đã chọn. Chụp xong bấm **RESUME**.

### Kết quả cần ghi
- Bảng: CAN ID, chu kỳ (ms), số frame/giây, byte thay đổi.
- ID nào có chu kỳ nhanh nhất? Chậm nhất? Biểu đồ cột vẽ ở báo cáo.$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND step_order = 5 AND instruction = $md$### Chuẩn đầu ra: CĐR1.3, CĐR1.9, CĐR4.1, CĐR4.2
Trong bước này: đọc thông số đặc trưng của các frame định kỳ do các ECU trên bench phát ra.

### Các bước
1. Giữ chìa khóa ON, bộ lọc **▼ RESPONSE**.
2. Bấm **PAUSE**, đếm số lần mỗi ID xuất hiện trong một màn hình, chọn **5 CAN ID** xuất hiện nhiều nhất. Nếu màn hình có ít hơn 5 ID thì lấy tất cả các ID thấy được.
3. Vẫn để PAUSE. Với mỗi ID, đọc cột **DELAY** ở 3 frame khác nhau, tính chu kỳ trung bình (ms) và số frame/s = 1000 / chu kỳ.
4. So các frame của cùng một ID trên màn hình, ghi byte nào thay đổi theo thời gian, byte nào luôn cố định.
5. Vẫn để PAUSE, bấm **Take screenshot** khi màn hình có thanh thống kê và các ID đã chọn. Chụp xong bấm **RESUME**.

### Kết quả cần ghi
- Bảng: CAN ID, chu kỳ (ms), số frame/giây, byte thay đổi.
- ID nào có chu kỳ nhanh nhất? Chậm nhất? Biểu đồ cột vẽ ở báo cáo.$md$;
-- LAB-01 step_order 6: instruction
UPDATE public.lab_steps SET instruction = $md$### Chuẩn đầu ra: CĐR2.1, CĐR2.3
Trong bước này: phân biệt frame do app gửi (▲ REQUEST) và frame nhận từ bus (▼ RESPONSE).

### Các bước
1. Trên panel bấm **Open Active Test**. Icon **Cluster wake-up** (biểu tượng ON/OFF) đang bật từ bước trước: bấm tắt rồi bấm bật lại. Lệnh bật được lưu làm bằng chứng của bước.
2. Bấm **Open Raw Monitor**, chọn bộ lọc **▲ REQUEST**, bấm **CLEAR**.
3. Quan sát CAN ID **0x3B3** và ghi 8 byte dữ liệu. App gửi lặp frame này với chu kỳ danh định **10 ms**.
4. Bấm **PAUSE**, đọc DELAY của 3 frame 0x3B3, tính chu kỳ trung bình và sai lệch so với 10 ms (%). Bấm **RESUME**.
5. Đọc RATE ở **▲ REQUEST**, rồi chuyển sang **▼ RESPONSE** đọc RATE để so sánh.
6. Trở lại Active Test, bấm icon Cluster wake-up lần nữa để tắt. Về Raw Monitor, chọn ▲ REQUEST, ghi 8 byte của 0x3B3. Bấm **PAUSE** đọc DELAY của 3 frame 0x3B3, rồi bấm **RESUME** và đọc RATE.

### Lưu ý
- Tắt icon không làm app ngừng phát. App chuyển sang gửi frame OFF của 0x3B3, có B0 bằng 0x10 báo chìa khóa ở LOCK, vẫn lặp mỗi 10 ms. Vì vậy IPC có thể tối đi sau khi tắt icon; đó là bình thường. Các luồng phát vẫn chạy khi đổi qua lại giữa Active Test và Raw Monitor; chúng dừng khi rút cáp OTG hoặc vào màn hình OBD-II. Trong bài này không dùng OBD-II.
- Khi mở Active Test lúc VCI đã kết nối, app gửi một lần chuỗi frame đánh thức cụm đồng hồ (SOURCE = active_test). Vì vậy ở ▲ REQUEST có thể thấy thêm một số ID khác, mỗi ID chỉ một lần.

### Kết quả cần ghi
- Frame 0x3B3 app gửi khi bật và khi tắt icon (8 byte hex), chu kỳ đo được và sai lệch so với 10 ms.
- RATE ở ▲ REQUEST khi icon bật và khi icon tắt; RATE ở ▼ RESPONSE.$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND step_order = 6 AND instruction = $md$### Chuẩn đầu ra: CĐR2.1, CĐR2.3
Trong bước này: phân biệt frame do app gửi (▲ REQUEST) và frame nhận từ bus (▼ RESPONSE).

### Các bước
1. Trên panel bấm **Open Active Test**. Bấm icon **Cluster wake-up** (biểu tượng ON/OFF) để bật. Lệnh bật được lưu làm bằng chứng của bước.
2. Bấm **Open Raw Monitor**, chọn bộ lọc **▲ REQUEST**, bấm **CLEAR**.
3. Quan sát CAN ID **0x3B3** và ghi 8 byte dữ liệu. App gửi lặp frame này với chu kỳ danh định **10 ms**.
4. Bấm **PAUSE**, đọc DELAY của 3 frame 0x3B3, tính chu kỳ trung bình và sai lệch so với 10 ms (%). Bấm **RESUME**.
5. Đọc RATE ở **▲ REQUEST**, rồi chuyển sang **▼ RESPONSE** đọc RATE để so sánh.
6. Trở lại Active Test, bấm icon Cluster wake-up lần nữa để tắt. Về Raw Monitor, chọn ▲ REQUEST, ghi 8 byte của 0x3B3. Bấm **PAUSE** đọc DELAY của 3 frame 0x3B3, rồi bấm **RESUME** và đọc RATE.

### Lưu ý
- Tắt icon không làm app ngừng phát. App chuyển sang gửi frame OFF của 0x3B3, có B0 bằng 0x10 báo chìa khóa ở LOCK, vẫn lặp mỗi 10 ms. Vì vậy IPC có thể tối đi sau khi tắt icon; đó là bình thường. Các luồng phát vẫn chạy khi đổi qua lại giữa Active Test và Raw Monitor; chúng dừng khi rút cáp OTG hoặc vào màn hình OBD-II. Trong bài này không dùng OBD-II.
- Khi mở Active Test lúc VCI đã kết nối, app gửi một lần chuỗi frame đánh thức cụm đồng hồ (SOURCE = active_test). Vì vậy ở ▲ REQUEST có thể thấy thêm một số ID khác, mỗi ID chỉ một lần.

### Kết quả cần ghi
- Frame 0x3B3 app gửi khi bật và khi tắt icon (8 byte hex), chu kỳ đo được và sai lệch so với 10 ms.
- RATE ở ▲ REQUEST khi icon bật và khi icon tắt; RATE ở ▼ RESPONSE.$md$;
-- LAB-01 step_order 8: instruction
UPDATE public.lab_steps SET instruction = $md$### Chuẩn đầu ra: CĐR1.8, CĐR5.1, CĐR5.3
Trong bước này: kết thúc an toàn, trả bench về trạng thái ban đầu.

### Các bước
1. Tắt mọi icon đang bật trong Active Test. Nếu đã đổi CAN Bus Speed thì trả về 500 kbps.
2. Rút cáp USB OTG. Khi cáp đã rút, app không còn phát frame xuống bus.
3. Ngắt nguồn bench.
4. Thu dọn dây, cáp về vị trí; vệ sinh bàn (5S).

### Kết quả cần ghi
- Checklist kết thúc đã đủ 4 mục.$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND step_order = 8 AND instruction = $md$### Chuẩn đầu ra: CĐR1.8, CĐR5.1, CĐR5.3
Trong bước này: kết thúc an toàn, trả bench về trạng thái ban đầu.

### Các bước
1. Tắt mọi icon đang bật trong Active Test. Nếu đã đổi CAN Bus Speed thì trả về 500 kbps.
2. Chìa khóa về **OFF**, rút cáp USB OTG. Khi cáp đã rút, app không còn phát frame xuống bus.
3. Ngắt nguồn bench.
4. Thu dọn dây, cáp về vị trí; vệ sinh bàn (5S).

### Kết quả cần ghi
- Checklist kết thúc đã đủ 4 mục.$md$;
-- LAB-01 pre_lab #14: options A  (đáp án B không đổi nội dung)
UPDATE public.lab_questions SET options = $md${"A": "Khi bench đang có điện để thấy ngay kết quả", "B": "Sau khi đã ngắt nguồn bench", "C": "Khi đang chạy Record 30 s trên panel", "D": "Khi app đang gửi frame Active Test"}$md$::jsonb
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND phase = 'pre_lab' AND question_order = 14 AND correct_answer = 'B' AND options = $md${"A": "Khi chìa khóa ở ON để thấy ngay kết quả", "B": "Sau khi đã ngắt nguồn bench", "C": "Khi đang chạy Record 30 s trên panel", "D": "Khi app đang gửi frame Active Test"}$md$::jsonb;
-- LAB-01 pre_lab #19: options D  (đáp án A không đổi nội dung)
UPDATE public.lab_questions SET options = $md${"A": "Bench không có ECU động cơ nên không có ECU thật nào trả lời OBD-II", "B": "OBD chỉ chạy ở tốc độ CAN 125 kbps", "C": "VCI không có bộ điều khiển CAN", "D": "OBD chỉ dùng được khi IPC đang ngủ"}$md$::jsonb
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND phase = 'pre_lab' AND question_order = 19 AND correct_answer = 'A' AND options = $md${"A": "Bench không có ECU động cơ nên không có ECU thật nào trả lời OBD-II", "B": "OBD chỉ chạy ở tốc độ CAN 125 kbps", "C": "VCI không có bộ điều khiển CAN", "D": "OBD chỉ dùng được khi chìa khóa ở OFF"}$md$::jsonb;
-- LAB-01 post_lab #3: question_text
UPDATE public.lab_questions SET question_text = $md$Raw Monitor hiện VCI Online nhưng ▼ RESPONSE không có frame nào dù đã mở Active Test để đánh thức IPC. Cần kiểm tra gì trước?$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND phase = 'post_lab' AND question_order = 3 AND question_text = $md$Raw Monitor hiện VCI Online nhưng ▼ RESPONSE không có frame nào khi chìa khóa ON. Cần kiểm tra gì trước?$md$;
-- LAB-01 post_lab #4: question_text
UPDATE public.lab_questions SET question_text = $md$Trước khi mở Active Test, ▼ RESPONSE không có frame nào. Sau khi app gửi chuỗi đánh thức, bus có vài chục frame mỗi giây. Giải thích hợp lý nhất?$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND phase = 'post_lab' AND question_order = 4 AND question_text = $md$Khi chìa khóa OFF, số frame/s và UNIQUE IDs giảm rõ so với ON. Giải thích hợp lý nhất?$md$;
-- LAB-01 post_lab #4: options A,C  (đáp án vẫn là C, NỘI DUNG PHƯƠNG ÁN ĐÚNG CÓ ĐỔI)
UPDATE public.lab_questions SET options = $md${"A": "VCI chỉ nhận được frame sau khi mở Active Test", "B": "Bus đổi sang 125 kbps", "C": "IPC ở chế độ ngủ, chỉ phát frame sau khi nhận frame đánh thức", "D": "App tự xóa frame"}$md$::jsonb
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND phase = 'post_lab' AND question_order = 4 AND correct_answer = 'C' AND options = $md${"A": "VCI bị hỏng khi chìa khóa OFF", "B": "Bus đổi sang 125 kbps", "C": "Các ECU ngừng hoặc giảm phát frame khi không có nguồn ON/ở chế độ ngủ", "D": "App tự xóa frame"}$md$::jsonb;
-- LAB-01 post_lab #4: hint
UPDATE public.lab_questions SET hint = $md$ECU thân xe ngủ để tiết kiệm điện và thức dậy khi nhận frame trạng thái khóa điện; trên bench app phát thay frame này.$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND phase = 'post_lab' AND question_order = 4 AND hint = $md$ECU thân xe giảm giao tiếp hoặc ngủ khi chìa khóa OFF để tiết kiệm điện.$md$;
-- LAB-01 post_lab #6: question_text
UPDATE public.lab_questions SET question_text = $md$IPC đã được đánh thức, icon Cluster wake-up đang bật. Bấm Record 30 s, app báo đã ghi 8400 frame. Lưu lượng trung bình của bus xấp xỉ bao nhiêu?$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND phase = 'post_lab' AND question_order = 6 AND question_text = $md$Chìa khóa ON, chưa bật Active Test. Bấm Record 30 s, app báo đã ghi 8400 frame. Lưu lượng trung bình của bus xấp xỉ bao nhiêu?$md$;
-- LAB-01 post_lab #14: options D  (đáp án B không đổi nội dung)
UPDATE public.lab_questions SET options = $md${"A": "Đổi tốc độ CAN sang 125 kbps", "B": "Rút ra cắm lại cáp OTG, kiểm tra đầu cắm vì VCI lấy nguồn qua cáp này", "C": "Tháo giắc CAN-H khi bench đang có điện", "D": "Ngắt nguồn bench rồi bấm EXPORT .CSV"}$md$::jsonb
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND phase = 'post_lab' AND question_order = 14 AND correct_answer = 'B' AND options = $md${"A": "Đổi tốc độ CAN sang 125 kbps", "B": "Rút ra cắm lại cáp OTG, kiểm tra đầu cắm vì VCI lấy nguồn qua cáp này", "C": "Tháo giắc CAN-H khi bench đang có điện", "D": "Xoay chìa khóa về OFF rồi bấm EXPORT .CSV"}$md$::jsonb;
-- LAB-01 post_lab #16: options A  (đáp án vẫn là A, NỘI DUNG PHƯƠNG ÁN ĐÚNG CÓ ĐỔI)
UPDATE public.lab_questions SET options = $md${"A": "Phía IPC: nguồn IPC, giắc IPC", "B": "Cáp USB OTG giữa máy tính bảng và VCI", "C": "Tốc độ CAN đặt sai trong app", "D": "Chip CP2102 trong VCI bị hỏng"}$md$::jsonb
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND phase = 'post_lab' AND question_order = 16 AND correct_answer = 'A' AND options = $md${"A": "Phía IPC: nguồn IPC, chìa khóa, chuỗi đánh thức", "B": "Cáp USB OTG giữa máy tính bảng và VCI", "C": "Tốc độ CAN đặt sai trong app", "D": "Chip CP2102 trong VCI bị hỏng"}$md$::jsonb;
-- LAB-01 post_lab #17: question_text
UPDATE public.lab_questions SET question_text = $md$Bảng so sánh ghi UNIQUE IDs: trước khi đánh thức IPC = 0, sau khi đánh thức = 38. Kết luận nào đúng?$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND phase = 'post_lab' AND question_order = 17 AND question_text = $md$Bảng so sánh ghi UNIQUE IDs: chìa khóa OFF = 3, chìa khóa ON = 9. Kết luận nào đúng?$md$;
-- LAB-01 post_lab #17: options A,B,C,D  (đáp án vẫn là C, NỘI DUNG PHƯƠNG ÁN ĐÚNG CÓ ĐỔI)
UPDATE public.lab_questions SET options = $md${"A": "Bus đổi tốc độ sau khi đánh thức", "B": "VCI bỏ sót 38 ID lúc chưa đánh thức", "C": "Sau khi đánh thức có 38 CAN ID khác nhau xuất hiện trên bus", "D": "Mỗi ECU phát 38 frame mỗi giây sau khi đánh thức"}$md$::jsonb
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND phase = 'post_lab' AND question_order = 17 AND correct_answer = 'C' AND options = $md${"A": "Bus đổi tốc độ khi xoay chìa khóa", "B": "VCI bỏ sót 6 ID khi chìa khóa ở OFF", "C": "Khi chìa khóa ON có thêm ít nhất 6 CAN ID xuất hiện", "D": "Mỗi ECU phát thêm 6 frame khi chìa khóa ON"}$md$::jsonb;
-- LAB-01 post_lab #17: hint
UPDATE public.lab_questions SET hint = $md$UNIQUE IDs đếm số ID khác nhau, không đếm số frame. Lúc IPC còn ngủ bus im lặng nên bằng 0; sau khi đánh thức có 38 ID khác nhau.$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND phase = 'post_lab' AND question_order = 17 AND hint = $md$UNIQUE IDs đếm số ID khác nhau; tăng từ 3 lên 9 nghĩa là có thêm ít nhất 6 ID khi chìa khóa ON (nhiều hơn nếu có ID chỉ có lúc OFF).$md$;
-- LAB-01 post_lab #20: options A,D  (đáp án vẫn là A, NỘI DUNG PHƯƠNG ÁN ĐÚNG CÓ ĐỔI)
UPDATE public.lab_questions SET options = $md${"A": "Tắt icon Active Test → rút OTG → ngắt nguồn bench → 5S", "B": "Ngắt nguồn bench → tắt icon Active Test → rút OTG → 5S", "C": "Rút OTG → tháo giắc CAN → tắt icon Active Test → ngắt nguồn", "D": "5S → ngắt nguồn bench → tắt icon Active Test → rút OTG"}$md$::jsonb
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND phase = 'post_lab' AND question_order = 20 AND correct_answer = 'A' AND options = $md${"A": "Tắt icon Active Test → chìa khóa OFF, rút OTG → ngắt nguồn bench → 5S", "B": "Ngắt nguồn bench → tắt icon Active Test → rút OTG → 5S", "C": "Rút OTG → tháo giắc CAN → tắt icon Active Test → ngắt nguồn", "D": "5S → ngắt nguồn bench → tắt icon Active Test → chìa khóa OFF"}$md$::jsonb;
-- LAB-01 post_lab #20: hint
UPDATE public.lab_questions SET hint = $md$Tắt icon trước (app chuyển sang phát frame OFF), rút OTG để app thôi phát, ngắt nguồn, cuối cùng 5S.$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND phase = 'post_lab' AND question_order = 20 AND hint = $md$Tắt icon trước (app chuyển sang phát frame OFF), chìa khóa OFF và rút OTG để app thôi phát, ngắt nguồn, cuối cùng 5S.$md$;
-- LAB-01 report #1: question_text
UPDATE public.lab_questions SET question_text = $md$Bảng thông số mạng CAN quan sát được: so sánh trước / sau khi đánh thức IPC (FRAMES, RATE trung bình, UNIQUE IDs) và 5 CAN ID chính (chu kỳ ms, frame/s, byte thay đổi). Nhận xét kết quả. (CĐR01, CĐR04)$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND phase = 'report' AND question_order = 1 AND question_text = $md$Bảng thông số mạng CAN quan sát được: so sánh chìa khóa OFF / ON (FRAMES, RATE trung bình, UNIQUE IDs) và 5 CAN ID chính (chu kỳ ms, frame/s, byte thay đổi). Nhận xét kết quả. (CĐR01, CĐR04)$md$;
-- LAB-01 report #4: question_text
UPDATE public.lab_questions SET question_text = $md$Phân công công việc trong nhóm (ai thao tác máy tính bảng, ai quan sát IPC, ai bấm giờ và ghi số liệu) và cách nhóm đổi vai giữa các bước. (CĐR03)$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND phase = 'report' AND question_order = 4 AND question_text = $md$Phân công công việc trong nhóm (ai xoay chìa khóa, ai thao tác máy tính bảng, ai bấm giờ và ghi số liệu) và cách nhóm đổi vai giữa các bước. (CĐR03)$md$;

-- ═══ LAB-02 ═══
-- LAB-02 step_order 1: instruction
UPDATE public.lab_steps SET instruction = $md$### Chuẩn đầu ra: CĐR1.3, CĐR1.5, CĐR2.1
Trong bước này: hiểu cách Active Test điều khiển IPC và cách đọc trạng thái từ từng bit trong frame CAN.

### Đèn báo và bulb check
- Trên xe, các ECU như ECU động cơ, ABS, túi khí gửi trạng thái qua CAN. **IPC** đọc các frame này rồi bật hoặc tắt đèn báo tương ứng. Ký hiệu đèn báo trên cụm đồng hồ theo tiêu chuẩn ISO 2575.
- **Bulb check**: trên xe, khi bật chìa khóa ON, các đèn cảnh báo sáng vài giây rồi tắt. Đèn nào không sáng lúc này thì có thể đèn hoặc mạch hiển thị của nó đã hỏng. Khi đó lỗi thật của hệ thống đó sẽ không được báo cho người lái.
- Trên bench, IPC nhận trạng thái khóa điện qua frame 0x3B3 do app phát thay BCM, nên bulb check cũng do frame này kích hoạt: chuỗi đánh thức lúc mở Active Test làm IPC thức dậy, còn bulb check diễn ra khi app chuyển 0x3B3 sang frame nền lúc bấm một nút cửa. Xoay chìa khóa trên bench không tạo ra bulb check.
- Bench không có ECU ABS và ECU túi khí. IPC không nhận được frame của các ECU này, nên một số đèn cảnh báo có thể sáng liên tục sau bulb check. Nếu gặp, nhóm ghi lại đúng như quan sát.

### Active Test trên bench
- Bench không có ECU động cơ hay ABS thật, nên app **phát thay** các frame mà những ECU đó gửi định kỳ.
- Khi mở màn hình **Active Test** lúc VCI đã kết nối, app tự gửi một lần chuỗi frame đánh thức cụm đồng hồ. Muốn gửi lại thì thoát ra rồi mở lại Active Test.
- Bấm một icon thì app gửi **frame ON lặp mỗi 10 ms**. Bấm lại thì app vẫn gửi **frame OFF mỗi 10 ms** để giữ đèn tắt.
- Với xi nhan và hazard trên CAN 0x3B2, nội dung frame đổi luân phiên giữa frame ON và frame OFF mỗi **500 ms**, trong khi frame vẫn gửi mỗi 10 ms. Nhịp này ứng với 60 lần nháy mỗi phút, nằm ở biên dưới của khoảng 90 ± 30 lần/phút quy định cho đèn báo rẽ.
- Cần số trên CAN 0x171 được gửi lặp mỗi 100 ms. Nút điều hướng trên CAN 0x081 gửi một frame PRESS, sau 100 ms gửi frame RELEASE gồm toàn byte 00.
- Mọi frame Active Test, kể cả từng frame 0x171, đều hiện trong Raw Monitor ở bộ lọc **▲ REQUEST**.

### Đọc Raw Monitor
- Cột **DELAY** là thời gian tính từ frame trước có cùng CAN ID và cùng chiều. Với một luồng lặp, DELAY chính là chu kỳ gửi.
- FRAMES, RATE và UNIQUE IDs tính trên các frame đang hiển thị theo bộ lọc, kể từ lần **CLEAR** gần nhất. RATE là số frame mỗi giây, lấy trung bình trong 2 s gần nhất.
- **PAUSE** chỉ dừng màn hình để đọc, app vẫn gửi frame. **EXPORT .CSV** xuất danh sách đang hiển thị theo bộ lọc, tối đa 50.000 frame gần nhất, vào thư mục Download của máy tính bảng (thông báo ghi Saved to Downloads).
- Trong tệp CSV, cột SOURCE cho biết nguồn của frame: dòng do Active Test gửi có SOURCE là active_test, dòng gửi từ FRAME COMPOSER có SOURCE là manual.

### Bit-field
- Một byte có 8 bit, đánh số từ bit 0 đến bit 7. Mỗi bit có thể là một cờ bật/tắt. Ví dụ 0x21 viết ở dạng nhị phân là 0010 0001, nghĩa là bit 5 và bit 0 đang bật.
- Đèn Check Engine dùng CAN 0x421. Frame ON là 0C 4A 06 12 00 50 00 02, frame OFF là 00 4A 06 12 00 50 00 02. Chỉ **B0** thay đổi, cụ thể là bit 2 và bit 3.
- Tín hiệu cửa nằm trong CAN 0x3B3. Frame nền khi mọi cửa đóng là 44 88 C0 0C E6 00 00 00.
- Cần số dùng CAN 0x171, B0 luôn là 36. Vị trí số nằm ở **B1**: P là 00, R là 20, N là 40, D là 60, S là 80.
- Nút điều hướng dùng CAN 0x081. Mỗi nút ứng với một bit: bit 0 là DOWN, bit 1 là LEFT, bit 2 là RIGHT, bit 3 là UP, bit 4 là OK. Bit này được đặt ở **cả B0 và B2**.

### Frame gộp
- Nhiều tín hiệu cùng một CAN ID được gửi chung trong **một frame**. App lấy frame OFF của tín hiệu bật sớm nhất làm nền, rồi ghi đè các bit khác nhau giữa frame ON và frame OFF của từng tín hiệu đang bật. Với hai đèn ESP, ABS trên 0x416 và các nút cửa trên 0x3B3, kết quả giống phép OR từng byte. Với một số ID khác, ví dụ 0x3C3, kết quả có thể khác phép OR.
- Ví dụ 0x05 OR 0x0A = 0x0F: bit nào bật ở một trong hai byte thì bật ở kết quả.
- Icon **Cluster wake-up** và **Lights on** cũng gửi trên 0x3B3. Khi một trong hai icon này đang bật, frame cửa đọc được sẽ khác bảng trong bài.

### Ý nghĩa chẩn đoán và an toàn
- Active Test bật được đèn chứng tỏ IPC và đèn còn tốt. Khi đó lỗi trên xe nằm ở phía cảm biến, ECU gửi tín hiệu hoặc đường mạng.
- Frame gửi đúng mà đèn không sáng thì nghi IPC hoặc đèn.
- Active Test và FRAME COMPOSER cùng đi qua một VCI, nên hai nguồn này không tranh nhau phân xử mà xen kẽ nhau trên bus. Trên xe, BCM là nút gửi 0x3B3. Trên bench, các bản ghi ở ▼ RESPONSE không có 0x3B3, nên app là nguồn duy nhất của ID này. Nếu hai nút khác nhau, ví dụ VCI và BCM trên xe thật, bắt đầu gửi cùng một ID với dữ liệu khác nhau đúng cùng lúc, cả hai cùng thắng phân xử rồi gặp bit sai ở phần dữ liệu. Kết quả là lỗi bit và error frame trên bus.
- **Không gửi frame chưa hiểu ý nghĩa** lên xe thật. Bench chỉ dùng cho học tập.$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND step_order = 1 AND instruction = $md$### Chuẩn đầu ra: CĐR1.3, CĐR1.5, CĐR2.1
Trong bước này: hiểu cách Active Test điều khiển IPC và cách đọc trạng thái từ từng bit trong frame CAN.

### Đèn báo và bulb check
- Trên xe, các ECU như ECU động cơ, ABS, túi khí gửi trạng thái qua CAN. **IPC** đọc các frame này rồi bật hoặc tắt đèn báo tương ứng. Ký hiệu đèn báo trên cụm đồng hồ theo tiêu chuẩn ISO 2575.
- **Bulb check**: khi bật chìa khóa ON, các đèn cảnh báo sáng vài giây rồi tắt. Đèn nào không sáng lúc này thì có thể đèn hoặc mạch hiển thị của nó đã hỏng. Khi đó lỗi thật của hệ thống đó sẽ không được báo cho người lái.
- Bench không có ECU ABS và ECU túi khí. IPC không nhận được frame của các ECU này, nên một số đèn cảnh báo có thể sáng liên tục sau bulb check. Nếu gặp, nhóm ghi lại đúng như quan sát.

### Active Test trên bench
- Bench không có ECU động cơ hay ABS thật, nên app **phát thay** các frame mà những ECU đó gửi định kỳ.
- Khi mở màn hình **Active Test** lúc VCI đã kết nối, app tự gửi một lần chuỗi frame đánh thức cụm đồng hồ. Muốn gửi lại thì thoát ra rồi mở lại Active Test.
- Bấm một icon thì app gửi **frame ON lặp mỗi 10 ms**. Bấm lại thì app vẫn gửi **frame OFF mỗi 10 ms** để giữ đèn tắt.
- Với xi nhan và hazard trên CAN 0x3B2, nội dung frame đổi luân phiên giữa frame ON và frame OFF mỗi **500 ms**, trong khi frame vẫn gửi mỗi 10 ms. Nhịp này ứng với 60 lần nháy mỗi phút, nằm ở biên dưới của khoảng 90 ± 30 lần/phút quy định cho đèn báo rẽ.
- Cần số trên CAN 0x171 được gửi lặp mỗi 100 ms. Nút điều hướng trên CAN 0x081 gửi một frame PRESS, sau 100 ms gửi frame RELEASE gồm toàn byte 00.
- Mọi frame Active Test, kể cả từng frame 0x171, đều hiện trong Raw Monitor ở bộ lọc **▲ REQUEST**.

### Đọc Raw Monitor
- Cột **DELAY** là thời gian tính từ frame trước có cùng CAN ID và cùng chiều. Với một luồng lặp, DELAY chính là chu kỳ gửi.
- FRAMES, RATE và UNIQUE IDs tính trên các frame đang hiển thị theo bộ lọc, kể từ lần **CLEAR** gần nhất. RATE là số frame mỗi giây, lấy trung bình trong 2 s gần nhất.
- **PAUSE** chỉ dừng màn hình để đọc, app vẫn gửi frame. **EXPORT .CSV** xuất danh sách đang hiển thị theo bộ lọc, tối đa 50.000 frame gần nhất, vào thư mục Download của máy tính bảng (thông báo ghi Saved to Downloads).
- Trong tệp CSV, cột SOURCE cho biết nguồn của frame: dòng do Active Test gửi có SOURCE là active_test, dòng gửi từ FRAME COMPOSER có SOURCE là manual.

### Bit-field
- Một byte có 8 bit, đánh số từ bit 0 đến bit 7. Mỗi bit có thể là một cờ bật/tắt. Ví dụ 0x21 viết ở dạng nhị phân là 0010 0001, nghĩa là bit 5 và bit 0 đang bật.
- Đèn Check Engine dùng CAN 0x421. Frame ON là 0C 4A 06 12 00 50 00 02, frame OFF là 00 4A 06 12 00 50 00 02. Chỉ **B0** thay đổi, cụ thể là bit 2 và bit 3.
- Tín hiệu cửa nằm trong CAN 0x3B3. Frame nền khi mọi cửa đóng là 44 88 C0 0C E6 00 00 00.
- Cần số dùng CAN 0x171, B0 luôn là 36. Vị trí số nằm ở **B1**: P là 00, R là 20, N là 40, D là 60, S là 80.
- Nút điều hướng dùng CAN 0x081. Mỗi nút ứng với một bit: bit 0 là DOWN, bit 1 là LEFT, bit 2 là RIGHT, bit 3 là UP, bit 4 là OK. Bit này được đặt ở **cả B0 và B2**.

### Frame gộp
- Nhiều tín hiệu cùng một CAN ID được gửi chung trong **một frame**. App lấy frame OFF của tín hiệu bật sớm nhất làm nền, rồi ghi đè các bit khác nhau giữa frame ON và frame OFF của từng tín hiệu đang bật. Với hai đèn ESP, ABS trên 0x416 và các nút cửa trên 0x3B3, kết quả giống phép OR từng byte. Với một số ID khác, ví dụ 0x3C3, kết quả có thể khác phép OR.
- Ví dụ 0x05 OR 0x0A = 0x0F: bit nào bật ở một trong hai byte thì bật ở kết quả.
- Icon **Cluster wake-up** và **Lights on** cũng gửi trên 0x3B3. Khi một trong hai icon này đang bật, frame cửa đọc được sẽ khác bảng trong bài.

### Ý nghĩa chẩn đoán và an toàn
- Active Test bật được đèn chứng tỏ IPC và đèn còn tốt. Khi đó lỗi trên xe nằm ở phía cảm biến, ECU gửi tín hiệu hoặc đường mạng.
- Frame gửi đúng mà đèn không sáng thì nghi IPC hoặc đèn.
- Active Test và FRAME COMPOSER cùng đi qua một VCI, nên hai nguồn này không tranh nhau phân xử mà xen kẽ nhau trên bus. BCM trên bench cũng là một nút gửi 0x3B3; frame của BCM chỉ hiện ở bộ lọc ▼ RESPONSE. Khi hai nút khác nhau, ví dụ VCI và BCM, bắt đầu gửi cùng một ID với dữ liệu khác nhau đúng cùng lúc, cả hai cùng thắng phân xử rồi gặp bit sai ở phần dữ liệu. Kết quả là lỗi bit và error frame trên bus.
- **Không gửi frame chưa hiểu ý nghĩa** lên xe thật. Bench chỉ dùng cho học tập.$md$;
-- LAB-02 step_order 2: instruction
UPDATE public.lab_steps SET instruction = $md$### Chuẩn đầu ra: CĐR1.8, CĐR2.2, CĐR3.1, CĐR5.3
### Các bước
1. Kiểm tra bench theo checklist an toàn: dây đỏ ở cọc +, dây đen ở cọc −, giắc chắc. Cấp nguồn bench, đọc điện áp trên màn hình nguồn. Phân vai: một người thao tác, một người quan sát IPC, một người ghi bảng.
2. Cắm cáp USB OTG nối VCI, bấm **Connect** cạnh ô trạng thái VCI trên thanh tiêu đề, cho phép quyền USB nếu Android hỏi, kiểm tra **Settings → CAN Bus Speed** là 500 kbps. Người quan sát sẵn sàng bấm giờ và nhìn IPC.
3. Mở **Active Test**: app tự gửi chuỗi frame đánh thức cụm đồng hồ. Ghi trạng thái IPC lúc này: màn hình và những đèn đang sáng.
4. Bấm icon **Cluster wake-up** (biểu tượng nút nguồn ON/OFF) một lần, ghi trạng thái IPC. Bấm **lần nữa để tắt** icon này; icon phải trở lại mờ. Ghi trạng thái IPC sau khi tắt. Frame OFF của icon này là 10 88 00 00 E6 00 03 38, có B0 báo chìa khóa ở LOCK, nên IPC có thể tối đi; IPC sẽ nhận lại trạng thái ON ở Bước 6.
5. Mở **Raw Monitor**, chọn bộ lọc **▲ REQUEST**, bấm **CLEAR**.
6. Quay lại Active Test, bật rồi tắt nút **Driver door**. App chuyển 0x3B3 về frame nền 44 88 C0 0C E6 00 00 00, tức tất cả cửa đóng, và gửi frame này mỗi 10 ms. Đúng lúc bấm, IPC sáng toàn bộ đèn rồi tắt dần (bulb check): người quan sát bấm giờ thời gian sáng của từng đèn, ghi những đèn tự tắt và những đèn sáng liên tục.
7. Mở lại **Raw Monitor** ở bộ lọc ▲ REQUEST, xác nhận dòng 0x3B3 mới nhất là 44 88 C0 0C E6 00 00 00. Ghi B6, B7 của frame nền rồi bấm **Take screenshot**.

### Lưu ý
- Cluster wake-up và Lights on gửi chung CAN 0x3B3 với tín hiệu cửa. Giữ hai icon này ở trạng thái tắt trong các bước có giải mã cửa. Nếu lỡ bật Lights on mà tắt icon rồi đèn trên IPC vẫn sáng, bấm Cluster wake-up tắt rồi bật lại cho đèn tắt; sau đó tắt Cluster wake-up và bật, tắt lại một nút cửa.
- Mỗi lần mở lại màn hình Active Test khi VCI đang Online, app gửi lại chuỗi đánh thức một lần. Raw Monitor có thể hiện thêm vài dòng lẻ, ví dụ 0x3B3 = 40 88 00 12 E6 00 03 3A. Bỏ qua các dòng này.

### Kết quả cần ghi
- Danh sách đèn sáng khi bulb check và thời gian sáng của từng đèn; trạng thái IPC khi bật và sau khi tắt icon Cluster wake-up.
- B6, B7 của frame nền 0x3B3 và ảnh chụp Raw Monitor ở Bước 7.$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND step_order = 2 AND instruction = $md$### Chuẩn đầu ra: CĐR1.8, CĐR2.2, CĐR3.1, CĐR5.3
### Các bước
1. Kiểm tra bench theo checklist an toàn: dây đỏ ở cọc +, dây đen ở cọc −, giắc chắc. Cấp nguồn bench, đọc điện áp trên màn hình nguồn. Phân vai: một người thao tác, một người quan sát IPC, một người ghi bảng.
2. Bật chìa khóa **ON**. Đúng lúc xoay chìa, người quan sát nhìn IPC và bấm giờ thời gian sáng của từng đèn. Ghi những đèn sáng lên rồi tự tắt (bulb check) và những đèn sáng liên tục.
3. Cắm cáp USB OTG nối VCI, bấm **Connect** cạnh ô trạng thái VCI trên thanh tiêu đề, cho phép quyền USB nếu Android hỏi, kiểm tra **Settings → CAN Bus Speed** là 500 kbps. Khi VCI đã kết nối, mở **Active Test**: app tự gửi chuỗi frame đánh thức cụm đồng hồ.
4. Bấm icon **Cluster wake-up** (biểu tượng nút nguồn ON/OFF) một lần, ghi trạng thái IPC. Bấm **lần nữa để tắt** icon này; icon phải trở lại mờ. Ghi trạng thái IPC sau khi tắt. Frame OFF của icon này là 10 88 00 00 E6 00 03 38, có B0 báo chìa khóa ở LOCK, nên IPC có thể tối đi; IPC sẽ nhận lại trạng thái ON ở Bước 6.
5. Mở **Raw Monitor**, chọn bộ lọc **▲ REQUEST**, bấm **CLEAR**.
6. Quay lại Active Test, bật rồi tắt nút **Driver door**. App chuyển 0x3B3 về frame nền 44 88 C0 0C E6 00 00 00, tức tất cả cửa đóng, và gửi frame này mỗi 10 ms.
7. Mở lại **Raw Monitor** ở bộ lọc ▲ REQUEST, xác nhận dòng 0x3B3 mới nhất là 44 88 C0 0C E6 00 00 00. Ghi B6, B7 của frame nền rồi bấm **Take screenshot**.

### Lưu ý
- Cluster wake-up và Lights on gửi chung CAN 0x3B3 với tín hiệu cửa. Giữ hai icon này ở trạng thái tắt trong các bước có giải mã cửa. Nếu lỡ bật, tắt nó đi rồi bật, tắt lại một nút cửa.
- Mỗi lần mở lại màn hình Active Test khi VCI đang Online, app gửi lại chuỗi đánh thức một lần. Raw Monitor có thể hiện thêm vài dòng lẻ, ví dụ 0x3B3 = 40 88 00 12 E6 00 03 3A. Bỏ qua các dòng này.

### Kết quả cần ghi
- Danh sách đèn sáng khi bulb check và thời gian sáng của từng đèn; trạng thái IPC khi bật và sau khi tắt icon Cluster wake-up.
- B6, B7 của frame nền 0x3B3 và ảnh chụp Raw Monitor ở Bước 7.$md$;
-- LAB-02 step_order 2: hint
UPDATE public.lab_steps SET hint = $md$IPC không sáng: kiểm tra VCI Online và nguồn bench; thoát ra rồi mở lại Active Test để app gửi lại chuỗi đánh thức.$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND step_order = 2 AND hint = $md$IPC không sáng: kiểm tra VCI Online và chìa khóa ON; thoát ra rồi mở lại Active Test để app gửi lại chuỗi đánh thức.$md$;
-- LAB-02 step_order 9: instruction
UPDATE public.lab_steps SET instruction = $md$### Chuẩn đầu ra: CĐR4.1, CĐR4.3, CĐR5.1, CĐR5.2
### Các bước
1. Tắt mọi icon và nút cửa trong Active Test. Xác nhận IPC không còn đèn cảnh báo nào do app bật; bấm **Take screenshot** màn hình Active Test.
2. Kiểm tra các tệp CSV đã xuất ở bước đo chu kỳ, bước xi nhan và bước hai nguồn có trong thư mục Download của máy tính bảng (thông báo ghi Saved to Downloads). Không cần xuất thêm.
3. Rút cáp USB OTG, ngắt nguồn bench, dọn bàn theo 5S.

### Lưu ý
- Sau khi tắt icon, app vẫn gửi frame OFF mỗi 10 ms, và luồng cần số 0x171 vẫn chạy mỗi 100 ms. Các luồng phát vẫn chạy khi đổi qua lại giữa Active Test và Raw Monitor; chúng dừng khi rút cáp OTG hoặc vào màn hình OBD-II. Trong bài này không dùng OBD-II.

### Kết quả cần ghi
- Kết luận: các đèn và tín hiệu đã kiểm tra Đạt / Không đạt; tình trạng IPC.
- Nếu một đèn không sáng khi Active Test: lỗi nghi ở đâu?$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND step_order = 9 AND instruction = $md$### Chuẩn đầu ra: CĐR4.1, CĐR4.3, CĐR5.1, CĐR5.2
### Các bước
1. Tắt mọi icon và nút cửa trong Active Test. Xác nhận IPC không còn đèn cảnh báo nào do app bật; bấm **Take screenshot** màn hình Active Test.
2. Kiểm tra các tệp CSV đã xuất ở bước đo chu kỳ, bước xi nhan và bước hai nguồn có trong thư mục Download của máy tính bảng (thông báo ghi Saved to Downloads). Không cần xuất thêm.
3. Chìa khóa OFF, rút cáp USB OTG, ngắt nguồn bench, dọn bàn theo 5S.

### Lưu ý
- Sau khi tắt icon, app vẫn gửi frame OFF mỗi 10 ms, và luồng cần số 0x171 vẫn chạy mỗi 100 ms. Các luồng phát vẫn chạy khi đổi qua lại giữa Active Test và Raw Monitor; chúng dừng khi rút cáp OTG hoặc vào màn hình OBD-II. Trong bài này không dùng OBD-II.

### Kết quả cần ghi
- Kết luận: các đèn và tín hiệu đã kiểm tra Đạt / Không đạt; tình trạng IPC.
- Nếu một đèn không sáng khi Active Test: lỗi nghi ở đâu?$md$;
-- LAB-02 pre_lab #9: options D  (đáp án vẫn là D, NỘI DUNG PHƯƠNG ÁN ĐÚNG CÓ ĐỔI)
UPDATE public.lab_questions SET options = $md${"A": "Thay cụm đồng hồ mới", "B": "Tháo điện trở đầu cuối để đo lại", "C": "Bật đồng thời mọi icon Active Test", "D": "Kiểm tra trạng thái Online và nguồn bench, rồi thoát ra và mở lại Active Test"}$md$::jsonb
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND phase = 'pre_lab' AND question_order = 9 AND correct_answer = 'D' AND options = $md${"A": "Thay cụm đồng hồ mới", "B": "Tháo điện trở đầu cuối để đo lại", "C": "Bật đồng thời mọi icon Active Test", "D": "Kiểm tra trạng thái Online, chìa khóa ON, rồi thoát ra và mở lại Active Test"}$md$::jsonb;
-- LAB-02 pre_lab #9: hint
UPDATE public.lab_questions SET hint = $md$Mở lại Active Test khi VCI đang kết nối khiến app gửi lại chuỗi đánh thức; IPC chỉ sáng khi nhận được chuỗi này.$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND phase = 'pre_lab' AND question_order = 9 AND hint = $md$Mở lại Active Test khi VCI đang kết nối khiến app gửi lại chuỗi đánh thức; chìa khóa phải ở ON.$md$;
-- LAB-02 pre_lab #12: options A,B,C,D  (đáp án vẫn là B, NỘI DUNG PHƯƠNG ÁN ĐÚNG CÓ ĐỔI)
UPDATE public.lab_questions SET options = $md${"A": "Ngắt nguồn → rút USB → tắt icon → 5S", "B": "Tắt mọi icon → rút USB → ngắt nguồn → 5S", "C": "Rút USB → tắt icon → ngắt nguồn → 5S", "D": "Ngắt nguồn → tắt icon → rút USB → 5S"}$md$::jsonb
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND phase = 'pre_lab' AND question_order = 12 AND correct_answer = 'B' AND options = $md${"A": "Ngắt nguồn → rút USB → tắt icon → chìa khóa OFF → 5S", "B": "Tắt mọi icon → chìa khóa OFF → rút USB → ngắt nguồn → 5S", "C": "Rút USB → tắt icon → ngắt nguồn → chìa khóa OFF → 5S", "D": "Chìa khóa OFF → ngắt nguồn → tắt icon → rút USB → 5S"}$md$::jsonb;
-- LAB-02 pre_lab #12: hint
UPDATE public.lab_questions SET hint = $md$Tắt icon để IPC hết đèn do app bật, rồi rút USB, ngắt nguồn, dọn bàn.$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND phase = 'pre_lab' AND question_order = 12 AND hint = $md$Tắt icon để IPC hết đèn do app bật, rồi chìa khóa OFF, rút USB, ngắt nguồn, dọn bàn.$md$;
-- LAB-02 pre_lab #17: question_text
UPDATE public.lab_questions SET question_text = $md$Trên xe, khi bật chìa khóa ON, một đèn cảnh báo sáng trong bulb check nhưng vẫn sáng mãi sau đó. Điều này cho biết gì?$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND phase = 'pre_lab' AND question_order = 17 AND question_text = $md$Khi bật chìa khóa ON, một đèn cảnh báo sáng trong bulb check nhưng vẫn sáng mãi sau đó. Điều này cho biết gì?$md$;
-- LAB-02 pre_lab #38: options A,B,C,D  (đáp án vẫn là B, NỘI DUNG PHƯƠNG ÁN ĐÚNG CÓ ĐỔI)
UPDATE public.lab_questions SET options = $md${"A": "Cắm USB → mở FRAME COMPOSER → cấp nguồn bench → kiểm tra bench", "B": "Kiểm tra checklist an toàn → cấp nguồn bench → cắm USB OTG, bấm Connect → mở Active Test, chờ cụm đồng hồ sáng", "C": "Cấp nguồn bench → cắm USB → mở Raw Monitor → bật cửa", "D": "Mở Active Test → bật 4 cửa → cắm USB → cấp nguồn bench"}$md$::jsonb
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND phase = 'pre_lab' AND question_order = 38 AND correct_answer = 'B' AND options = $md${"A": "Cắm USB → mở FRAME COMPOSER → chìa khóa ON → kiểm tra bench", "B": "Kiểm tra checklist an toàn → chìa khóa ON → cắm USB OTG, bấm Connect → mở Active Test, chờ cụm đồng hồ sáng", "C": "Chìa khóa OFF → cắm USB → mở Raw Monitor → bật cửa", "D": "Mở Active Test → bật 4 cửa → cắm USB → chìa khóa ON"}$md$::jsonb;
-- LAB-02 pre_lab #38: hint
UPDATE public.lab_questions SET hint = $md$Kiểm tra an toàn trước, rồi cấp nguồn, kết nối VCI và mở Active Test để app gửi chuỗi đánh thức.$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND phase = 'pre_lab' AND question_order = 38 AND hint = $md$Kiểm tra an toàn trước, rồi bật chìa khóa, kết nối VCI và mở Active Test để app gửi chuỗi đánh thức.$md$;
-- LAB-02 post_lab #14: options A  (đáp án vẫn là A, NỘI DUNG PHƯƠNG ÁN ĐÚNG CÓ ĐỔI)
UPDATE public.lab_questions SET options = $md${"A": "IPC chưa được đánh thức hoặc mất nguồn 12 V", "B": "Bóng đèn Check Engine bị cháy", "C": "Byte B0 của frame ON bị sai", "D": "App gửi nhầm bit 2 thay vì bit 3"}$md$::jsonb
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND phase = 'post_lab' AND question_order = 14 AND correct_answer = 'A' AND options = $md${"A": "IPC chưa được đánh thức hoặc mất nguồn (chìa khóa, 12 V)", "B": "Bóng đèn Check Engine bị cháy", "C": "Byte B0 của frame ON bị sai", "D": "App gửi nhầm bit 2 thay vì bit 3"}$md$::jsonb;
-- LAB-02 post_lab #40: options A  (đáp án vẫn là A, NỘI DUNG PHƯƠNG ÁN ĐÚNG CÓ ĐỔI)
UPDATE public.lab_questions SET options = $md${"A": "Phía IPC: nguồn hoặc chưa được đánh thức", "B": "App giải mã sai bit cửa tài", "C": "Cửa tài cần thêm B6 = 01 thì IPC mới báo", "D": "IPC chỉ báo cửa mở khi tốc độ xe lớn hơn 0"}$md$::jsonb
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND phase = 'post_lab' AND question_order = 40 AND correct_answer = 'A' AND options = $md${"A": "Phía IPC: nguồn, chìa khóa hoặc chưa được đánh thức", "B": "App giải mã sai bit cửa tài", "C": "Cửa tài cần thêm B6 = 01 thì IPC mới báo", "D": "IPC chỉ báo cửa mở khi tốc độ xe lớn hơn 0"}$md$::jsonb;

-- ═══ LAB-03 ═══
-- LAB-03 step_order 2: instruction
UPDATE public.lab_steps SET instruction = $md$### Chuẩn đầu ra: CĐR2.1, CĐR3.1, CĐR5.1, CĐR5.2

### Các bước
1. Kiểm tra bench theo checklist an toàn: dây đỏ ở cọc +, dây đen ở cọc −, dây không chạm chập. Cấp nguồn bench, đọc điện áp trên màn hình nguồn.
2. Cắm cáp USB OTG vào VCI, bấm **Connect** cạnh ô trạng thái VCI trên thanh tiêu đề. Kiểm tra **Settings → CAN Bus Speed** là 500 kbps. Khi VCI đã kết nối, mở màn hình **Active Test**: app tự gửi chuỗi đánh thức cụm đồng hồ và báo "Cluster wake-up sent".
3. Bật rồi tắt nút **Driver door** ở đáy màn hình: app phát frame nền của 0x3B3 và màn hình cụm đồng hồ sáng lên. Nếu chưa sáng, thoát ra rồi mở lại Active Test và làm lại.
4. Bấm nút **GAUGE** để mở panel **GAUGE CONTROL**, để RPM và SPEED ở 0, COOLANT ở 60 °C, chưa bấm START.
5. Mở **Raw Monitor**, tab MONITOR, chọn bộ lọc **▲ REQUEST** để chỉ xem frame app gửi.
6. Phân công trong nhóm: một người thao tác máy tính bảng, một người đọc kim, một người ghi bảng số liệu.

### Kết quả cần ghi
- Bấm **Take screenshot** trong panel bước khi Raw Monitor đã hiện frame đánh thức.$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND step_order = 2 AND instruction = $md$### Chuẩn đầu ra: CĐR2.1, CĐR3.1, CĐR5.1, CĐR5.2

### Các bước
1. Kiểm tra bench theo checklist an toàn: dây đỏ ở cọc +, dây đen ở cọc −, dây không chạm chập. Cấp nguồn bench, đọc điện áp trên màn hình nguồn, rồi bật chìa khóa ON.
2. Cắm cáp USB OTG vào VCI, bấm **Connect** cạnh ô trạng thái VCI trên thanh tiêu đề. Kiểm tra **Settings → CAN Bus Speed** là 500 kbps. Khi VCI đã kết nối, mở màn hình **Active Test**: app tự gửi chuỗi đánh thức cụm đồng hồ và báo "Cluster wake-up sent".
3. Nếu cụm đồng hồ chưa sáng, thoát ra rồi mở lại Active Test để app gửi lại chuỗi đánh thức.
4. Bấm nút **GAUGE** để mở panel **GAUGE CONTROL**, để RPM và SPEED ở 0, COOLANT ở 60 °C, chưa bấm START.
5. Mở **Raw Monitor**, tab MONITOR, chọn bộ lọc **▲ REQUEST** để chỉ xem frame app gửi.
6. Phân công trong nhóm: một người thao tác máy tính bảng, một người đọc kim, một người ghi bảng số liệu.

### Kết quả cần ghi
- Bấm **Take screenshot** trong panel bước khi Raw Monitor đã hiện frame đánh thức.$md$;
-- LAB-03 step_order 2: hint
UPDATE public.lab_steps SET hint = $md$Cụm đồng hồ không sáng thì kiểm tra nguồn bench, cáp USB, VCI đã Connect, rồi mở lại Active Test và bật, tắt lại nút Driver door. Vẫn không được mới báo GV.$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND step_order = 2 AND hint = $md$Cụm đồng hồ không sáng thì kiểm tra chìa khóa ON, cáp USB, VCI đã Connect, rồi mở lại Active Test. Vẫn không được mới báo GV.$md$;
-- LAB-03 step_order 8: instruction
UPDATE public.lab_steps SET instruction = $md$### Chuẩn đầu ra: CĐR1.8, CĐR1.10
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
- Nộp lưu đồ trong báo cáo giấy.$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND step_order = 8 AND instruction = $md$### Chuẩn đầu ra: CĐR1.8, CĐR1.10
Trong bước này: vẽ lưu đồ chẩn đoán cho triệu chứng **"kim đồng hồ không chỉ hoặc chỉ sai"** chỉ dùng Raw Monitor và Active Test.

### Gợi ý các nút quyết định
1. Cụm đồng hồ có sáng không? Xét nguồn, chìa khóa và việc đánh thức qua Active Test.
2. VCI có Online không? ▼ RESPONSE có frame mới từ bus không? Nếu không, xét cáp USB, Settings → CAN Bus Speed và giắc CAN.
3. Frame của kim, tức 0x204, 0x202 hoặc 0x156, có xuất hiện trong Raw Monitor ở ▲ REQUEST không?
4. Giá trị trong frame có đúng với giá trị đặt không? Tính ngược từ byte để kiểm tra.
5. Chu kỳ gửi có đều khoảng 100 ms không? Xem cột DELAY của các dòng cùng CAN ID.
6. Frame đúng mà kim vẫn sai thì nghi phía cụm đồng hồ: cơ cấu kim hoặc hiệu chuẩn.

### Trước khi rời bàn
- Bấm **STOP** trong GAUGE CONTROL và FRAME COMPOSER nếu còn đang gửi, chìa khóa OFF, rút cáp USB OTG, ngắt nguồn bench, dọn bàn theo 5S.

### Kết quả cần ghi
- Lưu đồ vẽ tay hoặc vẽ máy, có ký hiệu bắt đầu, quyết định, hành động và kết luận.
- Nộp lưu đồ trong báo cáo giấy.$md$;
-- LAB-03 post_lab #19: options C  (đáp án vẫn là C, NỘI DUNG PHƯƠNG ÁN ĐÚNG CÓ ĐỔI)
UPDATE public.lab_questions SET options = $md${"A": "Tính lại hàm truyền kim RPM", "B": "Gửi frame 0x204 bằng FRAME COMPOSER", "C": "Nguồn bench và kết nối USB / chuỗi đánh thức", "D": "Thay cơ cấu kim của cụm đồng hồ"}$md$::jsonb
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'post_lab' AND question_order = 19 AND correct_answer = 'C' AND options = $md${"A": "Tính lại hàm truyền kim RPM", "B": "Gửi frame 0x204 bằng FRAME COMPOSER", "C": "Nguồn bench, chìa khóa ON và kết nối USB / chuỗi đánh thức", "D": "Thay cơ cấu kim của cụm đồng hồ"}$md$::jsonb;
-- LAB-03 post_lab #19: hint
UPDATE public.lab_questions SET hint = $md$Nút đầu tiên của lưu đồ: cụm đồng hồ có sáng không (nguồn, chuỗi đánh thức).$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'post_lab' AND question_order = 19 AND hint = $md$Nút đầu tiên của lưu đồ: cụm đồng hồ có sáng không (nguồn, chìa khóa, chuỗi đánh thức).$md$;

-- ═══ LAB-04 ═══
-- LAB-04 step_order 1: instruction
UPDATE public.lab_steps SET instruction = $md$### Chuẩn đầu ra: CĐR1.8, CĐR5.1, CĐR5.3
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
- Sau khi đã bật rồi tắt một icon, app vẫn phát frame OFF của icon đó mỗi 10 ms, nên RATE của ▲ REQUEST không về 0.$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND step_order = 1 AND instruction = $md$### Chuẩn đầu ra: CĐR1.8, CĐR5.1, CĐR5.3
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
- **VCI Online** nhưng ▼ RESPONSE không có frame mới: kiểm tra vị trí chìa khóa trước, sau đó mới tới tốc độ CAN và đường bus.
- VCI Online, ▼ RESPONSE vẫn có frame mới, có frame ở ▲ REQUEST nhưng IPC không phản ứng: lỗi nằm phía IPC, cần xem chìa khóa, chuỗi đánh thức và nguồn.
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
- App gửi chuỗi frame đánh thức cho IPC khi mở màn hình Active Test lúc VCI đang kết nối. Muốn gửi lại thì thoát ra rồi mở lại Active Test.
- Sau khi đã bật rồi tắt một icon, app vẫn phát frame OFF của icon đó mỗi 10 ms, nên RATE của ▲ REQUEST không về 0.$md$;
-- LAB-04 step_order 2: instruction
UPDATE public.lab_steps SET instruction = $md$### Chuẩn đầu ra: CĐR2.1, CĐR2.2, CĐR5.1, CĐR5.3
### Các bước
1. Thực hiện 5S tại bench; kiểm tra bằng mắt giắc IPC, BCM, VCI và dây.
2. Xác nhận dây đỏ ở cọc +, dây đen ở cọc − của nguồn bench, rồi cấp nguồn. Đọc điện áp trên màn hình nguồn.
3. Cắm cáp USB OTG, bấm **Connect**, mở Active Test: app gửi chuỗi đánh thức. Bật rồi tắt nút **Driver door** để màn hình IPC sáng.
4. Kiểm tra Settings → CAN Bus Speed là 500 kbps; nếu khác thì chọn lại 500 kbps rồi bấm Disconnect và Connect. Mở Raw Monitor, bấm **CLEAR**, chọn **▼ RESPONSE**. Sau khoảng 30 s ghi FRAMES, RATE, UNIQUE IDs rồi bấm **Record 30 s** trong panel để lưu baseline.
5. Active Test: bật rồi tắt 1 đèn báo, xác nhận IPC phản ứng; ở Raw Monitor chọn **▲ REQUEST** thấy frame app gửi.

### Kết quả cần ghi
- Điện áp đọc trên màn hình nguồn lúc đầu buổi (V) và cực tính.
- FRAMES, RATE (frame/s) và UNIQUE IDs của ▼ RESPONSE lúc ghi baseline.$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND step_order = 2 AND instruction = $md$### Chuẩn đầu ra: CĐR2.1, CĐR2.2, CĐR5.1, CĐR5.3
### Các bước
1. Thực hiện 5S tại bench; kiểm tra bằng mắt giắc IPC, BCM, VCI và dây.
2. Xác nhận dây đỏ ở cọc +, dây đen ở cọc − của nguồn bench, rồi cấp nguồn. Đọc điện áp trên màn hình nguồn, sau đó bật chìa khóa ON.
3. Cắm cáp USB OTG, bấm **Connect**, mở Active Test: app gửi chuỗi đánh thức và IPC sáng.
4. Kiểm tra Settings → CAN Bus Speed là 500 kbps; nếu khác thì chọn lại 500 kbps rồi bấm Disconnect và Connect. Mở Raw Monitor, bấm **CLEAR**, chọn **▼ RESPONSE**. Sau khoảng 30 s ghi FRAMES, RATE, UNIQUE IDs rồi bấm **Record 30 s** trong panel để lưu baseline.
5. Active Test: bật rồi tắt 1 đèn báo, xác nhận IPC phản ứng; ở Raw Monitor chọn **▲ REQUEST** thấy frame app gửi.

### Kết quả cần ghi
- Điện áp đọc trên màn hình nguồn lúc đầu buổi (V) và cực tính.
- FRAMES, RATE (frame/s) và UNIQUE IDs của ▼ RESPONSE lúc ghi baseline.$md$;
-- LAB-04 step_order 5: instruction
UPDATE public.lab_steps SET instruction = $md$### Chuẩn đầu ra: CĐR1.5, CĐR1.10
### Các bước
1. GV mở Active Test, bật rồi tắt icon **Cluster wake-up**. Từ lúc này app phát 0x3B3 với B0 = 0x10, tức báo khóa ở LOCK. Nhóm không xem lúc GV thao tác.
2. **Xác nhận triệu chứng**: bật một đèn cảnh báo trong Active Test, ví dụ ABS hoặc Check Engine, quan sát IPC. Chưa bấm icon Cluster wake-up, Lights on và các nút cửa.
3. **Thu thập dữ liệu**: bấm **CLEAR**; ▲ REQUEST có frame lệnh không? Chọn ▼ RESPONSE, sau khoảng 30 s ghi FRAMES, RATE, UNIQUE IDs và so với baseline.
4. **Kiểm tra cô lập**: ở ▲ REQUEST đọc frame 0x3B3 app đang phát và xem B0. B0 = 0x10 là app đang báo khóa ở LOCK. Không tháo giắc hay dây nguồn IPC.
5. **Sửa và xác nhận**: bật icon Cluster wake-up để app phát lại trạng thái ON; nếu màn hình IPC chưa sáng thì bật rồi tắt nút Driver door. Bật lại ít nhất 2 đèn báo; GV xác nhận bằng mắt IPC phản ứng đúng.

### Kết quả cần ghi
- Dữ liệu TX / RX lúc lỗi; nguyên nhân; các đèn dùng để xác nhận.$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND step_order = 5 AND instruction = $md$### Chuẩn đầu ra: CĐR1.5, CĐR1.10
### Các bước
1. GV xoay chìa khóa về OFF, không tắt nguồn bench.
2. **Xác nhận triệu chứng**: bật một đèn báo trong Active Test, quan sát IPC.
3. **Thu thập dữ liệu**: bấm **CLEAR**; ▲ REQUEST có frame lệnh không? Chọn ▼ RESPONSE, sau khoảng 30 s ghi FRAMES, RATE, UNIQUE IDs và so với baseline.
4. **Kiểm tra cô lập**: kiểm tra vị trí chìa khóa trước, rồi mới tới chuỗi đánh thức. Không tháo giắc hay dây nguồn IPC.
5. **Sửa và xác nhận**: bật chìa khóa ON; nếu IPC chưa sáng đủ thì thoát ra rồi mở lại Active Test để app gửi lại chuỗi đánh thức. Bật lại ít nhất 2 đèn báo; GV xác nhận bằng mắt IPC phản ứng đúng.

### Kết quả cần ghi
- Dữ liệu TX / RX lúc lỗi; nguyên nhân; các đèn dùng để xác nhận.$md$;
-- LAB-04 step_order 5: hint
UPDATE public.lab_steps SET hint = $md$Có frame ở ▲ REQUEST nhưng IPC không phản ứng thì khoanh vùng phía IPC: đọc B0 của 0x3B3 ở ▲ REQUEST, rồi tới chuỗi đánh thức.$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND step_order = 5 AND hint = $md$Có frame ở ▲ REQUEST nhưng IPC không phản ứng thì khoanh vùng phía IPC: chìa khóa, chuỗi đánh thức.$md$;
-- LAB-04 step_order 7: instruction
UPDATE public.lab_steps SET instruction = $md$### Chuẩn đầu ra: CĐR1.10, CĐR3.1, CĐR5.3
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
- Triệu chứng | số liệu so với baseline | giả thuyết | nguyên nhân thật | cách xác nhận | thời gian.$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND step_order = 7 AND instruction = $md$### Chuẩn đầu ra: CĐR1.10, CĐR3.1, CĐR5.3
### Lỗi GV có thể tạo
- Sai tốc độ CAN: Settings → CAN Bus Speed đặt 125 hoặc 250 kbps.
- Cáp USB OTG bị rút.
- Chìa khóa để OFF.
- Một frame được phát lặp bằng FRAME COMPOSER ở tab SEND của Raw Monitor.
- Giắc CAN bị rút tại khối nối VCI. GV rút khi đã tắt nguồn bench.

Bốc thăm trong cả 5 case. Nếu trúng lỗi đã làm ở phần lỗi mẫu, GV tạo lỗi theo cách khác lần trước, ví dụ đặt 125 kbps thay cho 250 kbps, hoặc rút cáp OTG ở đầu còn lại. Nhóm **không được** tháo điện trở đầu cuối, chập dây hay đảo cực.

### Các bước
1. Bốc thăm case, báo GV tạo lỗi.
2. Thực hiện đủ 5 bước chẩn đoán; tắt nguồn trước khi chạm dây, giắc.
3. Sau khi sửa, nếu IPC chưa sáng đủ thì thoát ra rồi mở lại Active Test để app gửi lại chuỗi đánh thức. Bấm Take screenshot ở Raw Monitor hoặc Active Test; bổ sung nhánh lưu đồ.

### Kết quả cần ghi
- Triệu chứng | số liệu so với baseline | giả thuyết | nguyên nhân thật | cách xác nhận | thời gian.$md$;
-- LAB-04 step_order 9: instruction
UPDATE public.lab_steps SET instruction = $md$### Chuẩn đầu ra: CĐR1.9, CĐR4.1, CĐR4.2, CĐR4.3, CĐR5.1
### Các bước
1. Kiểm tra bench đã hết lỗi: Settings → CAN Bus Speed là 500 kbps, FRAME COMPOSER không còn gửi lặp, giắc CAN tại khối nối VCI đã cắm chặt, 0x3B3 ở ▲ REQUEST không còn B0 = 0x10. Thiết lập tốc độ lưu theo tài khoản nên buổi sau vẫn giữ. Bật rồi tắt 1 đèn báo trong Active Test, xác nhận IPC phản ứng đúng.
2. Ở Raw Monitor bấm CLEAR, chọn ▼ RESPONSE. Sau khoảng 30 s ghi FRAMES, RATE, UNIQUE IDs rồi bấm **Record 30 s** để lưu bản ghi cuối buổi. Đọc điện áp trên màn hình nguồn.
3. So với baseline đầu buổi, tính chênh lệch (%).
4. Chọn ALL, bấm **PAUSE** rồi **EXPORT .CSV**. Tệp chứa danh sách đang hiển thị, tối đa 50.000 frame gần nhất, lưu trong thư mục Download của máy tính bảng (thông báo ghi Saved to Downloads). Bấm **RESUME**.
5. Rút cáp USB OTG, ngắt nguồn bench, rồi sắp xếp cáp, dụng cụ và vệ sinh bàn theo 5S.

### Kết quả cần ghi
- Bảng so sánh baseline đầu / cuối buổi (điện áp, FRAMES, RATE, UNIQUE IDs) và chênh lệch (%).
- Biểu đồ cột RATE của baseline và 3 lỗi mẫu, vẽ trong báo cáo.
- Xác nhận đã trả bench.$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND step_order = 9 AND instruction = $md$### Chuẩn đầu ra: CĐR1.9, CĐR4.1, CĐR4.2, CĐR4.3, CĐR5.1
### Các bước
1. Kiểm tra bench đã hết lỗi: Settings → CAN Bus Speed là 500 kbps, FRAME COMPOSER không còn gửi lặp, giắc CAN tại khối nối VCI đã cắm chặt, chìa khóa ON. Thiết lập tốc độ lưu theo tài khoản nên buổi sau vẫn giữ. Bật rồi tắt 1 đèn báo trong Active Test, xác nhận IPC phản ứng đúng.
2. Ở Raw Monitor bấm CLEAR, chọn ▼ RESPONSE. Sau khoảng 30 s ghi FRAMES, RATE, UNIQUE IDs rồi bấm **Record 30 s** để lưu bản ghi cuối buổi. Đọc điện áp trên màn hình nguồn.
3. So với baseline đầu buổi, tính chênh lệch (%).
4. Chọn ALL, bấm **PAUSE** rồi **EXPORT .CSV**. Tệp chứa danh sách đang hiển thị, tối đa 50.000 frame gần nhất, lưu trong thư mục Download của máy tính bảng (thông báo ghi Saved to Downloads). Bấm **RESUME**.
5. Chìa khóa OFF, rút cáp USB OTG, ngắt nguồn bench, rồi sắp xếp cáp, dụng cụ và vệ sinh bàn theo 5S.

### Kết quả cần ghi
- Bảng so sánh baseline đầu / cuối buổi (điện áp, FRAMES, RATE, UNIQUE IDs) và chênh lệch (%).
- Biểu đồ cột RATE của baseline và 3 lỗi mẫu, vẽ trong báo cáo.
- Xác nhận đã trả bench.$md$;
-- LAB-04 pre_lab #7: options C  (đáp án B không đổi nội dung)
UPDATE public.lab_questions SET options = $md${"A": "Phải thay linh kiện mới mới sửa được", "B": "An toàn và phục hồi được hoàn toàn", "C": "Chỉ xảy ra khi IPC đã được đánh thức", "D": "Luôn làm IPC ghi lại mã lỗi"}$md$::jsonb
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'pre_lab' AND question_order = 7 AND correct_answer = 'B' AND options = $md${"A": "Phải thay linh kiện mới mới sửa được", "B": "An toàn và phục hồi được hoàn toàn", "C": "Chỉ xảy ra khi chìa khóa ở ON", "D": "Luôn làm IPC ghi lại mã lỗi"}$md$::jsonb;
-- LAB-04 pre_lab #7: hint
UPDATE public.lab_questions SET hint = $md$Chỉ dùng lỗi cấu hình, kết nối USB, trạng thái khóa điện do app phát, frame lặp và giắc CAN rút khi đã tắt nguồn; không làm hỏng thiết bị.$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'pre_lab' AND question_order = 7 AND hint = $md$Chỉ dùng lỗi cấu hình, kết nối USB, chìa khóa, frame lặp và giắc CAN rút khi đã tắt nguồn; không làm hỏng thiết bị.$md$;
-- LAB-04 pre_lab #15: options C  (đáp án D không đổi nội dung)
UPDATE public.lab_questions SET options = $md${"A": "Vì app không hỗ trợ CAN 500 kbps", "B": "Vì VCI chỉ đọc được ID 29-bit", "C": "Vì mã lỗi chỉ đọc được khi IPC đang ngủ", "D": "Vì bench không có PCM, BCM không trả lời OBD"}$md$::jsonb
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'pre_lab' AND question_order = 15 AND correct_answer = 'D' AND options = $md${"A": "Vì app không hỗ trợ CAN 500 kbps", "B": "Vì VCI chỉ đọc được ID 29-bit", "C": "Vì mã lỗi chỉ đọc được khi chìa khóa OFF", "D": "Vì bench không có PCM, BCM không trả lời OBD"}$md$::jsonb;
-- LAB-04 pre_lab #35: question_text
UPDATE public.lab_questions SET question_text = $md$Bench đã có nguồn, VCI Online nhưng IPC vẫn chưa sáng đủ. Cách cho app gửi lại chuỗi đánh thức là gì?$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'pre_lab' AND question_order = 35 AND question_text = $md$Chìa khóa đã ON, VCI Online nhưng IPC vẫn chưa sáng đủ. Cách cho app gửi lại chuỗi đánh thức là gì?$md$;
-- LAB-04 post_lab #2: options C  (đáp án vẫn là C, NỘI DUNG PHƯƠNG ÁN ĐÚNG CÓ ĐỔI)
UPDATE public.lab_questions SET options = $md${"A": "Cáp USB bị rút", "B": "Máy tính bảng hết bộ nhớ", "C": "IPC chưa sẵn sàng (đang nhận trạng thái LOCK hoặc chưa được đánh thức)", "D": "Tệp CSV bị lỗi"}$md$::jsonb
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'post_lab' AND question_order = 2 AND correct_answer = 'C' AND options = $md${"A": "Cáp USB bị rút", "B": "Máy tính bảng hết bộ nhớ", "C": "IPC chưa sẵn sàng (chìa khóa OFF hoặc chưa được đánh thức)", "D": "Tệp CSV bị lỗi"}$md$::jsonb;
-- LAB-04 post_lab #5: options D  (đáp án C không đổi nội dung)
UPDATE public.lab_questions SET options = $md${"A": "Đổi CAN Bus Speed trong Settings", "B": "Rút cáp USB OTG", "C": "Đảo cực nguồn 12 V của IPC", "D": "Tắt icon Cluster wake-up"}$md$::jsonb
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'post_lab' AND question_order = 5 AND correct_answer = 'C' AND options = $md${"A": "Đổi CAN Bus Speed trong Settings", "B": "Rút cáp USB OTG", "C": "Đảo cực nguồn 12 V của IPC", "D": "Để chìa khóa ở OFF"}$md$::jsonb;
-- LAB-04 post_lab #6: options B  (đáp án C không đổi nội dung)
UPDATE public.lab_questions SET options = $md${"A": "Cáp USB OTG bị lỏng", "B": "Icon Cluster wake-up bị tắt", "C": "CAN Bus Speed bị đổi khác 500 kbps", "D": "Đèn báo trên IPC bị cháy"}$md$::jsonb
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'post_lab' AND question_order = 6 AND correct_answer = 'C' AND options = $md${"A": "Cáp USB OTG bị lỏng", "B": "Chìa khóa bị xoay về OFF", "C": "CAN Bus Speed bị đổi khác 500 kbps", "D": "Đèn báo trên IPC bị cháy"}$md$::jsonb;
-- LAB-04 post_lab #10: question_text
UPDATE public.lab_questions SET question_text = $md$Lỗi 3: ▲ REQUEST có frame lệnh, IPC không phản ứng, 0x3B3 ở ▲ REQUEST có B0 = 0x10. Cách sửa phù hợp?$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'post_lab' AND question_order = 10 AND question_text = $md$Lỗi 3: ▲ REQUEST có frame lệnh, IPC không phản ứng, kiểm tra thấy chìa khóa đang OFF. Cách sửa phù hợp?$md$;
-- LAB-04 post_lab #10: options A  (đáp án vẫn là A, NỘI DUNG PHƯƠNG ÁN ĐÚNG CÓ ĐỔI)
UPDATE public.lab_questions SET options = $md${"A": "Bật icon Cluster wake-up để app phát lại trạng thái ON; nếu màn hình IPC chưa sáng thì bật rồi tắt nút Driver door", "B": "Đổi tốc độ CAN sang 125 kbps rồi gửi lại lệnh", "C": "Thay cáp OTG mới rồi gửi lại lệnh", "D": "Xuất CSV rồi khởi động lại máy tính bảng"}$md$::jsonb
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'post_lab' AND question_order = 10 AND correct_answer = 'A' AND options = $md${"A": "Bật chìa khóa ON; nếu IPC chưa sáng đủ thì thoát ra rồi mở lại Active Test để app gửi lại chuỗi đánh thức", "B": "Đổi tốc độ CAN sang 125 kbps rồi gửi lại lệnh", "C": "Thay cáp OTG mới rồi gửi lại lệnh", "D": "Xuất CSV rồi khởi động lại máy tính bảng"}$md$::jsonb;
-- LAB-04 post_lab #10: hint
UPDATE public.lab_questions SET hint = $md$B0 = 0x10 là app đang báo khóa ở LOCK; bật Cluster wake-up để IPC nhận lại trạng thái ON.$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'post_lab' AND question_order = 10 AND hint = $md$IPC cần chìa khóa ON; app gửi chuỗi đánh thức khi mở Active Test lúc VCI đang kết nối.$md$;
-- LAB-04 post_lab #11: question_text
UPDATE public.lab_questions SET question_text = $md$IPC sáng, VCI Online, CAN Bus Speed đúng 500 kbps, nhưng ▼ RESPONSE không có frame và Active Test không tác dụng. Nên kiểm tra gì tiếp?$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'post_lab' AND question_order = 11 AND question_text = $md$Chìa khóa ON, IPC sáng, VCI Online, CAN Bus Speed đúng 500 kbps, nhưng ▼ RESPONSE không có frame và Active Test không tác dụng. Nên kiểm tra gì tiếp?$md$;
-- LAB-04 post_lab #11: hint
UPDATE public.lab_questions SET hint = $md$USB, tốc độ và trạng thái IPC đã loại trừ → khâu tiếp theo là đường bus CAN phía VCI.$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'post_lab' AND question_order = 11 AND hint = $md$USB, tốc độ và chìa khóa đã loại trừ → khâu tiếp theo là đường bus CAN phía VCI.$md$;
-- LAB-04 post_lab #20: options A,B,C,D  (đáp án vẫn là B, NỘI DUNG PHƯƠNG ÁN ĐÚNG CÓ ĐỔI)
UPDATE public.lab_questions SET options = $md${"A": "Xếp cáp, dụng cụ → rút cáp USB OTG → ngắt nguồn bench", "B": "Rút cáp USB OTG → ngắt nguồn bench → xếp cáp, dụng cụ", "C": "Ngắt nguồn bench → xếp cáp, dụng cụ → rút cáp USB OTG", "D": "Rút giắc CAN → ngắt nguồn bench → rút cáp USB OTG"}$md$::jsonb
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'post_lab' AND question_order = 20 AND correct_answer = 'B' AND options = $md${"A": "Rút cáp USB OTG → xếp cáp, dụng cụ → ngắt nguồn bench → chìa khóa OFF", "B": "Chìa khóa OFF → rút cáp USB OTG → ngắt nguồn bench → xếp cáp, dụng cụ", "C": "Ngắt nguồn bench → rút cáp USB OTG → chìa khóa OFF → xếp cáp, dụng cụ", "D": "Rút giắc CAN → ngắt nguồn bench → rút cáp USB OTG → chìa khóa OFF"}$md$::jsonb;
-- LAB-04 post_lab #20: hint
UPDATE public.lab_questions SET hint = $md$Theo bước trả bench của bài: rút cáp USB OTG, ngắt nguồn bench, rồi xếp cáp, dụng cụ theo 5S.$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'post_lab' AND question_order = 20 AND hint = $md$Theo bước trả bench của bài: chìa khóa OFF, rút cáp USB OTG, ngắt nguồn bench, rồi xếp cáp, dụng cụ theo 5S.$md$;
-- LAB-04 post_lab #31: question_text
UPDATE public.lab_questions SET question_text = $md$VCI Online nhưng ▼ RESPONSE trống dù đã mở Active Test để đánh thức IPC. Bước cô lập nào nên làm trước?$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'post_lab' AND question_order = 31 AND question_text = $md$VCI Online nhưng ▼ RESPONSE trống khi chìa khóa ON. Bước cô lập nào nên làm trước?$md$;

-- ═══ Kiểm tra sau khi chạy: kết quả phải rỗng. Dòng nào hiện ra là dòng chưa khớp seed mới. ═══
SELECT 'LAB-01 labs.description' AS muc FROM public.labs WHERE code = 'LAB-01' AND description IS DISTINCT FROM $md$### Chuẩn đầu ra
- **CĐR01** – Đo, kiểm tra được tín hiệu điện áp của các cảm biến/phần tử chấp hành và thông số vận hành của động cơ. Trong bài này: đo và giải thích tốc độ bus, chu kỳ frame, số CAN ID, chiều truyền của frame trước và sau khi đánh thức IPC; tính tải bus; làm đúng trình tự thí nghiệm. Ứng với CĐR1.3, 1.5, 1.6, 1.8, 1.9, 1.10.
- **CĐR02** – Sử dụng an toàn, đúng kỹ thuật các dụng cụ/thiết bị đo. Trong bài này: kết nối đúng chuỗi máy tính bảng – CP2102 – STM32 – MCP2515 – bus CAN; dùng đúng VCI và Raw Monitor; nhận biết sai lệch của chu kỳ đo so với chu kỳ danh định. Ứng với CĐR2.1, 2.2, 2.3.
- **CĐR03** – Cải thiện khả năng làm việc nhóm. Trong bài này: phân vai trong nhóm khi đo và ghi số liệu. Ứng với CĐR3.1, 3.2.
- **CĐR04** – Viết được một bài báo cáo thí nghiệm hoàn chỉnh. Trong bài này: trình bày bảng số liệu, biểu đồ và nhận xét trong báo cáo. Ứng với CĐR4.1, 4.2, 4.3.
- **CĐR05** – Tuân thủ các quy định đặt ra khi thực hiện thí nghiệm. Trong bài này: kiểm tra điện áp và cực tính nguồn 12 V trước khi cấp nguồn; thực hiện 5S khi kết thúc. Ứng với CĐR5.1, 5.3.

### Thiết bị
- Bench Ford Ranger: cụm đồng hồ (IPC) + BCM + cụm chìa khóa
- VCI: CP2102 + STM32F103 + MCP2515, máy tính bảng chạy app BK Diagnostic
- Nguồn bench 12 V có màn hình hiển thị điện áp
- Đồng hồ bấm giờ hoặc điện thoại

### Thời lượng (3 giờ, kể cả chuẩn bị)
Chuẩn bị bench, phân vai 15' → Kiểm tra đầu vào 15' → Ôn lý thuyết nền 25' → Thực hành 1,5 giờ → Câu hỏi báo cáo nhóm + kiểm tra cuối giờ 25' → Thu dọn, trả bench 10'.
Thời lượng tính cho một nhóm trên một bench. Mỗi nhóm cần một bench; lớp có nhiều nhóm mà chỉ có một bench thì chia thành nhiều buổi.$md$
UNION ALL
SELECT 'LAB-01 step 1 instruction' AS muc FROM public.lab_steps WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND step_order = 1 AND instruction IS DISTINCT FROM $md$### Chuẩn đầu ra: CĐR1.3, CĐR2.1, CĐR5.3
Trong bước này: nắm cấu trúc mạng CAN trên bench và cách thiết bị chẩn đoán "nghe" mạng trước khi thực hành.

### Mạng CAN trên bench
- Trên bench có hai nút CAN là cụm đồng hồ IPC và BCM, nối chung một bus hai dây **CAN-H** và **CAN-L**. Khi cắm VCI, VCI là nút thứ ba. Cụm chìa khóa nối dây vào hộp mô hình, không phải một nút CAN.
- Khi mới cấp nguồn, bus của bench im lặng. IPC chỉ thức dậy và phát frame sau khi nhận frame trạng thái khóa điện **0x3B3**. Trên xe, BCM phát frame này theo vị trí chìa khóa. Trên bench, app phát thay: mỗi lần mở màn hình Active Test khi VCI đã kết nối, app gửi một chuỗi frame đánh thức. Chuỗi này chỉ gửi một lần: nếu sau đó không còn frame 0x3B3, IPC phát thưa trong vài giây rồi ngủ lại. Muốn giữ IPC thức thì bật icon Cluster wake-up để app phát 0x3B3 mỗi 10 ms. Xoay chìa khóa trên bench không làm đổi lưu lượng bus.
- Bus có sẵn hai **điện trở đầu cuối 120 Ω**, một trong hộp mô hình và một trên module MCP2515. Hai điện trở mắc song song nên điện trở tương đương giữa CAN-H và CAN-L khoảng 60 Ω. Trong bài chỉ quan sát, không gắn thêm điện trở.
- Bus chạy ở tốc độ **500 kbps**, nên mỗi bit dài 1/500.000 s, tức **2 µs**. Bench dùng ID chuẩn **11 bit**, có giá trị từ 0x000 đến 0x7FF. Phần lớn frame trên bench có DLC bằng 8, tức mang **8 byte dữ liệu**.
- CAN truyền tín hiệu vi sai. Ở trạng thái lặn (recessive), CAN-H và CAN-L cùng khoảng **2,5 V**. Ở trạng thái trội (dominant), CAN-H lên khoảng **3,5 V** và CAN-L xuống khoảng **1,5 V**. Bộ thu chỉ xét hiệu điện áp giữa hai dây, nên nhiễu tác động đồng thời lên cả hai dây gần như bị triệt tiêu.
- Mọi nút trên bus phải chạy cùng tốc độ. Nút đặt sai tốc độ không đọc được frame nào, chỉ thấy lỗi, và còn phát error frame làm nhiễu các nút khác.
- Bench không có ECU động cơ, nên bài này chỉ dùng Raw Monitor và Active Test.

### Cấu trúc frame CAN 2.0A
- Một frame dữ liệu chuẩn gồm lần lượt: bit bắt đầu SOF; trường phân xử gồm 11 bit ID và bit RTR; trường điều khiển gồm bit IDE, bit dự trữ r0 và 4 bit DLC; trường dữ liệu từ 0 đến 8 byte; trường CRC 15 bit kèm 1 bit phân cách; trường ACK 2 bit; cuối cùng là 7 bit kết thúc EOF.
- Với 8 byte dữ liệu, frame dài 1 + 12 + 6 + 64 + 16 + 2 + 7 = 108 bit. Giữa hai frame còn có 3 bit nghỉ, nên mỗi frame chiếm 111 bit thời gian trên bus.
- Khi nhiều nút cùng phát, bus phân xử theo từng bit của ID. Bit trội 0 thắng bit lặn 1. Nút nào phát bit lặn mà đọc về bit trội sẽ dừng phát và chờ lượt sau. Vì vậy ID có giá trị nhỏ hơn được ưu tiên cao hơn, còn frame thắng vẫn truyền tiếp mà không bị hỏng.
- Sau 5 bit liên tiếp cùng mức, bộ phát chèn thêm một bit ngược mức để bộ thu giữ đồng bộ. Đó là bit nhồi. Quy tắc này áp dụng từ SOF đến hết 15 bit CRC; bit phân cách CRC, trường ACK và EOF không nhồi bit. Vì vậy frame 8 byte có thể dài thêm tối đa 24 bit.

### Chuỗi thiết bị chẩn đoán (VCI)
- Lệnh đi từ **máy tính bảng** chạy app BK Diagnostic qua cáp USB OTG tới **CP2102**. CP2102 chuyển USB sang UART 460800 bps để nối với vi điều khiển **STM32F103**. STM32 điều khiển **MCP2515** qua SPI. MCP2515 là bộ điều khiển CAN, cùng bộ thu phát **TJA1050** nối ra bus CAN của bench.
- VCI lấy nguồn từ máy tính bảng qua cáp USB OTG, không có nguồn riêng.
- Tốc độ CAN chọn trong **Settings → CAN Bus Speed**, mặc định 500 kbps. App chỉ gửi lệnh đặt tốc độ cho VCI lúc kết nối, nên sau khi đổi tốc độ phải bấm **Disconnect** rồi **Connect** thì VCI mới chạy tốc độ mới.

### Thông số đặc trưng cần đọc
- **Chu kỳ frame**: phần lớn ECU phát frame theo chu kỳ cố định, gọi là phát định kỳ (cyclic). Cột **DELAY** trong Raw Monitor là thời gian tính từ frame trước có cùng CAN ID và cùng chiều. Nếu DELAY của một ID luôn khoảng 100 ms thì ID đó phát khoảng 10 frame mỗi giây.
- **Chiều truyền**: bộ lọc **ALL** hiện mọi frame. Bộ lọc **▲ REQUEST** chỉ hiện frame app gửi đi, gọi là frame TX (transmit). App ghi frame vào danh sách ngay trước khi đẩy xuống VCI, nên frame có ở ▲ REQUEST chưa chứng tỏ frame đã lên bus. Bộ lọc **▼ RESPONSE** chỉ hiện frame VCI nhận từ bus, gọi là frame RX (receive).
- **FRAMES** là số frame đang hiện theo bộ lọc, đếm từ lần bấm **CLEAR** gần nhất.
- **RATE** là số frame mỗi giây của danh sách đang hiện, tính trung bình trong 2 s gần nhất. Khi chọn ALL, RATE gồm cả frame nhận từ bus lẫn frame app gửi. Khi bấm **PAUSE**, ô RATE chỉ hiện dấu gạch ngang.
- **UNIQUE IDs** là số CAN ID khác nhau trong danh sách đang hiện, cộng dồn từ lần CLEAR gần nhất.
- Raw Monitor chỉ giữ **50.000 frame gần nhất**. Nên bấm CLEAR trước mỗi lần đo để số liệu gọn.
- **Tải bus** là phần trăm thời gian bus bận truyền frame. Bỏ qua bit nhồi, tải bus (%) ≈ RATE × 111 / 500.000 × 100, với RATE đọc ở bộ lọc **ALL** để tính cả frame app gửi. Khi app không gửi gì, RATE của ALL bằng RATE của ▼ RESPONSE. Bit nhồi có thể làm frame 8 byte dài thêm tới 24 bit, tức khoảng 20 %, nên tải thật cao hơn con số tính được.

### An toàn điện và 5S
- Trước khi cấp điện cho bench, đọc điện áp trên màn hình nguồn và kiểm tra **cực tính**: dây đỏ ở cọc +, dây đen ở cọc −. Đảo cực có thể làm hỏng BCM hoặc IPC ngay.
- Chỉ tháo, lắp giắc nguồn và giắc CAN khi đã **ngắt nguồn** bench. Cáp USB OTG thì cắm, rút được khi bench đang có điện. Không để dây hở chạm khung kim loại.
- 5S gồm Sàng lọc, Sắp xếp, Sạch sẽ, Săn sóc và Sẵn sàng.$md$
UNION ALL
SELECT 'LAB-01 step 2 instruction' AS muc FROM public.lab_steps WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND step_order = 2 AND instruction IS DISTINCT FROM $md$### Chuẩn đầu ra: CĐR1.8, CĐR2.2, CĐR5.1, CĐR5.3
Trong bước này: xác nhận bench an toàn trước khi cấp điện.

### Các bước
1. Ngắt nguồn bench.
2. Kiểm tra dây nguồn: dây đỏ ở cọc +, dây đen ở cọc −, không hở, không chạm khung. Chụp chỗ đấu dây ở cọc nguồn bằng điện thoại để dán vào báo cáo.
3. Kiểm tra giắc CAN-H, CAN-L tại VCI và tại hộp mô hình cắm chắc, không lỏng. Quan sát jumper điện trở 120 Ω trên module MCP2515 đang cắm; điện trở còn lại nằm trong hộp mô hình, không cần mở hộp. Không gắn thêm điện trở.
4. Đọc điện áp không tải. Nếu bộ nguồn có nút bật/tắt ngõ ra riêng, bật bộ nguồn nhưng giữ ngõ ra ở OFF rồi đọc điện áp. Nếu không có nút này, rút giắc nguồn bench ra, bật bộ nguồn, đọc điện áp không tải rồi tắt bộ nguồn. Ghi giá trị đọc được và chụp màn hình nguồn bằng điện thoại trước khi tắt.
5. Sàng lọc theo 5S: trên bàn chỉ để dụng cụ dùng cho bài.

### Kết quả cần ghi
- Điện áp nguồn đọc được (V) và cực tính (đúng / sai).
- Tình trạng dây nguồn, giắc CAN và điện trở đầu cuối.
- Ảnh chụp màn hình nguồn và chỗ đấu dây ở cọc nguồn, chụp trước khi cấp điện.$md$
UNION ALL
SELECT 'LAB-01 step 4 title' AS muc FROM public.lab_steps WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND step_order = 4 AND title IS DISTINCT FROM $md$Nghe lưu lượng nền: trước và sau khi đánh thức IPC$md$
UNION ALL
SELECT 'LAB-01 step 4 instruction' AS muc FROM public.lab_steps WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND step_order = 4 AND instruction IS DISTINCT FROM $md$### Chuẩn đầu ra: CĐR1.5, CĐR1.6, CĐR1.10, CĐR3.1, CĐR3.2
Trong bước này: so sánh lưu lượng CAN trước và sau khi IPC được đánh thức. Sau khi đánh thức, app phát frame 0x3B3 để giữ IPC thức; số liệu đọc ở ▼ RESPONSE nên chỉ tính frame nhận từ bus.

### Các bước
1. Phân vai: một bạn thao tác máy tính bảng, một bạn quan sát IPC, một bạn bấm giờ và ghi số liệu.
2. Từ lúc cấp nguồn chưa mở Active Test nên IPC chưa được đánh thức. Trong Raw Monitor chọn bộ lọc **▼ RESPONSE**, bấm **CLEAR** và bắt đầu bấm giờ.
3. Trong 30 giây, đọc **RATE** 3 lần khi màn hình đang LIVE (khoảng giây 10, 20 và 28), lấy trung bình.
4. Tới giây 30 bấm **PAUSE**, đọc **FRAMES** và **UNIQUE IDs**. Đọc xong bấm **RESUME**.
5. Trên panel bấm **Open Active Test** để app gửi chuỗi đánh thức, rồi bấm bật icon **Cluster wake-up** và để nguyên trạng thái bật. Bấm **Open Raw Monitor** trên panel để trở lại Raw Monitor. Chờ khoảng 5 giây, bấm **CLEAR**, bấm giờ lại từ 0 rồi làm lại bước 3 và 4.
6. Trong panel bước chọn **30s** rồi bấm **Record 30 s**. Ghi số frame app báo khi ghi xong.

### Kết quả cần ghi
- Bảng so sánh trước / sau khi đánh thức IPC: FRAMES, RATE trung bình, UNIQUE IDs.
- Số frame của bản ghi Record 30 s sau khi đánh thức.
- Nhận xét: việc đánh thức IPC ảnh hưởng thế nào đến lưu lượng bus?$md$
UNION ALL
SELECT 'LAB-01 step 4 hint' AS muc FROM public.lab_steps WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND step_order = 4 AND hint IS DISTINCT FROM $md$RATE chỉ tính các frame đang hiện theo bộ lọc. Trước khi đánh thức, ▼ RESPONSE không có frame là đúng với bench. Đã bật Cluster wake-up mà bus vẫn im lặng thì kiểm tra CAN Bus Speed 500 kbps và giắc CAN; báo GV nếu vẫn không có frame.$md$
UNION ALL
SELECT 'LAB-01 step 5 instruction' AS muc FROM public.lab_steps WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND step_order = 5 AND instruction IS DISTINCT FROM $md$### Chuẩn đầu ra: CĐR1.3, CĐR1.9, CĐR4.1, CĐR4.2
Trong bước này: đọc thông số đặc trưng của các frame định kỳ do các ECU trên bench phát ra.

### Các bước
1. IPC đã được đánh thức và icon Cluster wake-up đang bật từ bước trước. Giữ bộ lọc **▼ RESPONSE**.
2. Bấm **PAUSE**, đếm số lần mỗi ID xuất hiện trong một màn hình, chọn **5 CAN ID** xuất hiện nhiều nhất. Nếu màn hình có ít hơn 5 ID thì lấy tất cả các ID thấy được.
3. Vẫn để PAUSE. Với mỗi ID, đọc cột **DELAY** ở 3 frame khác nhau, tính chu kỳ trung bình (ms) và số frame/s = 1000 / chu kỳ.
4. So các frame của cùng một ID trên màn hình, ghi byte nào thay đổi theo thời gian, byte nào luôn cố định.
5. Vẫn để PAUSE, bấm **Take screenshot** khi màn hình có thanh thống kê và các ID đã chọn. Chụp xong bấm **RESUME**.

### Kết quả cần ghi
- Bảng: CAN ID, chu kỳ (ms), số frame/giây, byte thay đổi.
- ID nào có chu kỳ nhanh nhất? Chậm nhất? Biểu đồ cột vẽ ở báo cáo.$md$
UNION ALL
SELECT 'LAB-01 step 6 instruction' AS muc FROM public.lab_steps WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND step_order = 6 AND instruction IS DISTINCT FROM $md$### Chuẩn đầu ra: CĐR2.1, CĐR2.3
Trong bước này: phân biệt frame do app gửi (▲ REQUEST) và frame nhận từ bus (▼ RESPONSE).

### Các bước
1. Trên panel bấm **Open Active Test**. Icon **Cluster wake-up** (biểu tượng ON/OFF) đang bật từ bước trước: bấm tắt rồi bấm bật lại. Lệnh bật được lưu làm bằng chứng của bước.
2. Bấm **Open Raw Monitor**, chọn bộ lọc **▲ REQUEST**, bấm **CLEAR**.
3. Quan sát CAN ID **0x3B3** và ghi 8 byte dữ liệu. App gửi lặp frame này với chu kỳ danh định **10 ms**.
4. Bấm **PAUSE**, đọc DELAY của 3 frame 0x3B3, tính chu kỳ trung bình và sai lệch so với 10 ms (%). Bấm **RESUME**.
5. Đọc RATE ở **▲ REQUEST**, rồi chuyển sang **▼ RESPONSE** đọc RATE để so sánh.
6. Trở lại Active Test, bấm icon Cluster wake-up lần nữa để tắt. Về Raw Monitor, chọn ▲ REQUEST, ghi 8 byte của 0x3B3. Bấm **PAUSE** đọc DELAY của 3 frame 0x3B3, rồi bấm **RESUME** và đọc RATE.

### Lưu ý
- Tắt icon không làm app ngừng phát. App chuyển sang gửi frame OFF của 0x3B3, có B0 bằng 0x10 báo chìa khóa ở LOCK, vẫn lặp mỗi 10 ms. Vì vậy IPC có thể tối đi sau khi tắt icon; đó là bình thường. Các luồng phát vẫn chạy khi đổi qua lại giữa Active Test và Raw Monitor; chúng dừng khi rút cáp OTG hoặc vào màn hình OBD-II. Trong bài này không dùng OBD-II.
- Khi mở Active Test lúc VCI đã kết nối, app gửi một lần chuỗi frame đánh thức cụm đồng hồ (SOURCE = active_test). Vì vậy ở ▲ REQUEST có thể thấy thêm một số ID khác, mỗi ID chỉ một lần.

### Kết quả cần ghi
- Frame 0x3B3 app gửi khi bật và khi tắt icon (8 byte hex), chu kỳ đo được và sai lệch so với 10 ms.
- RATE ở ▲ REQUEST khi icon bật và khi icon tắt; RATE ở ▼ RESPONSE.$md$
UNION ALL
SELECT 'LAB-01 step 8 instruction' AS muc FROM public.lab_steps WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND step_order = 8 AND instruction IS DISTINCT FROM $md$### Chuẩn đầu ra: CĐR1.8, CĐR5.1, CĐR5.3
Trong bước này: kết thúc an toàn, trả bench về trạng thái ban đầu.

### Các bước
1. Tắt mọi icon đang bật trong Active Test. Nếu đã đổi CAN Bus Speed thì trả về 500 kbps.
2. Rút cáp USB OTG. Khi cáp đã rút, app không còn phát frame xuống bus.
3. Ngắt nguồn bench.
4. Thu dọn dây, cáp về vị trí; vệ sinh bàn (5S).

### Kết quả cần ghi
- Checklist kết thúc đã đủ 4 mục.$md$
UNION ALL
SELECT 'LAB-01 pre_lab 14 options' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND phase = 'pre_lab' AND question_order = 14 AND options IS DISTINCT FROM $md${"A": "Khi bench đang có điện để thấy ngay kết quả", "B": "Sau khi đã ngắt nguồn bench", "C": "Khi đang chạy Record 30 s trên panel", "D": "Khi app đang gửi frame Active Test"}$md$::jsonb
UNION ALL
SELECT 'LAB-01 pre_lab 19 options' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND phase = 'pre_lab' AND question_order = 19 AND options IS DISTINCT FROM $md${"A": "Bench không có ECU động cơ nên không có ECU thật nào trả lời OBD-II", "B": "OBD chỉ chạy ở tốc độ CAN 125 kbps", "C": "VCI không có bộ điều khiển CAN", "D": "OBD chỉ dùng được khi IPC đang ngủ"}$md$::jsonb
UNION ALL
SELECT 'LAB-01 post_lab 3 question_text' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND phase = 'post_lab' AND question_order = 3 AND question_text IS DISTINCT FROM $md$Raw Monitor hiện VCI Online nhưng ▼ RESPONSE không có frame nào dù đã mở Active Test để đánh thức IPC. Cần kiểm tra gì trước?$md$
UNION ALL
SELECT 'LAB-01 post_lab 4 question_text' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND phase = 'post_lab' AND question_order = 4 AND question_text IS DISTINCT FROM $md$Trước khi mở Active Test, ▼ RESPONSE không có frame nào. Sau khi app gửi chuỗi đánh thức, bus có vài chục frame mỗi giây. Giải thích hợp lý nhất?$md$
UNION ALL
SELECT 'LAB-01 post_lab 4 options' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND phase = 'post_lab' AND question_order = 4 AND options IS DISTINCT FROM $md${"A": "VCI chỉ nhận được frame sau khi mở Active Test", "B": "Bus đổi sang 125 kbps", "C": "IPC ở chế độ ngủ, chỉ phát frame sau khi nhận frame đánh thức", "D": "App tự xóa frame"}$md$::jsonb
UNION ALL
SELECT 'LAB-01 post_lab 4 hint' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND phase = 'post_lab' AND question_order = 4 AND hint IS DISTINCT FROM $md$ECU thân xe ngủ để tiết kiệm điện và thức dậy khi nhận frame trạng thái khóa điện; trên bench app phát thay frame này.$md$
UNION ALL
SELECT 'LAB-01 post_lab 6 question_text' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND phase = 'post_lab' AND question_order = 6 AND question_text IS DISTINCT FROM $md$IPC đã được đánh thức, icon Cluster wake-up đang bật. Bấm Record 30 s, app báo đã ghi 8400 frame. Lưu lượng trung bình của bus xấp xỉ bao nhiêu?$md$
UNION ALL
SELECT 'LAB-01 post_lab 14 options' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND phase = 'post_lab' AND question_order = 14 AND options IS DISTINCT FROM $md${"A": "Đổi tốc độ CAN sang 125 kbps", "B": "Rút ra cắm lại cáp OTG, kiểm tra đầu cắm vì VCI lấy nguồn qua cáp này", "C": "Tháo giắc CAN-H khi bench đang có điện", "D": "Ngắt nguồn bench rồi bấm EXPORT .CSV"}$md$::jsonb
UNION ALL
SELECT 'LAB-01 post_lab 16 options' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND phase = 'post_lab' AND question_order = 16 AND options IS DISTINCT FROM $md${"A": "Phía IPC: nguồn IPC, giắc IPC", "B": "Cáp USB OTG giữa máy tính bảng và VCI", "C": "Tốc độ CAN đặt sai trong app", "D": "Chip CP2102 trong VCI bị hỏng"}$md$::jsonb
UNION ALL
SELECT 'LAB-01 post_lab 17 question_text' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND phase = 'post_lab' AND question_order = 17 AND question_text IS DISTINCT FROM $md$Bảng so sánh ghi UNIQUE IDs: trước khi đánh thức IPC = 0, sau khi đánh thức = 38. Kết luận nào đúng?$md$
UNION ALL
SELECT 'LAB-01 post_lab 17 options' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND phase = 'post_lab' AND question_order = 17 AND options IS DISTINCT FROM $md${"A": "Bus đổi tốc độ sau khi đánh thức", "B": "VCI bỏ sót 38 ID lúc chưa đánh thức", "C": "Sau khi đánh thức có 38 CAN ID khác nhau xuất hiện trên bus", "D": "Mỗi ECU phát 38 frame mỗi giây sau khi đánh thức"}$md$::jsonb
UNION ALL
SELECT 'LAB-01 post_lab 17 hint' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND phase = 'post_lab' AND question_order = 17 AND hint IS DISTINCT FROM $md$UNIQUE IDs đếm số ID khác nhau, không đếm số frame. Lúc IPC còn ngủ bus im lặng nên bằng 0; sau khi đánh thức có 38 ID khác nhau.$md$
UNION ALL
SELECT 'LAB-01 post_lab 20 options' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND phase = 'post_lab' AND question_order = 20 AND options IS DISTINCT FROM $md${"A": "Tắt icon Active Test → rút OTG → ngắt nguồn bench → 5S", "B": "Ngắt nguồn bench → tắt icon Active Test → rút OTG → 5S", "C": "Rút OTG → tháo giắc CAN → tắt icon Active Test → ngắt nguồn", "D": "5S → ngắt nguồn bench → tắt icon Active Test → rút OTG"}$md$::jsonb
UNION ALL
SELECT 'LAB-01 post_lab 20 hint' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND phase = 'post_lab' AND question_order = 20 AND hint IS DISTINCT FROM $md$Tắt icon trước (app chuyển sang phát frame OFF), rút OTG để app thôi phát, ngắt nguồn, cuối cùng 5S.$md$
UNION ALL
SELECT 'LAB-01 report 1 question_text' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND phase = 'report' AND question_order = 1 AND question_text IS DISTINCT FROM $md$Bảng thông số mạng CAN quan sát được: so sánh trước / sau khi đánh thức IPC (FRAMES, RATE trung bình, UNIQUE IDs) và 5 CAN ID chính (chu kỳ ms, frame/s, byte thay đổi). Nhận xét kết quả. (CĐR01, CĐR04)$md$
UNION ALL
SELECT 'LAB-01 report 4 question_text' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND phase = 'report' AND question_order = 4 AND question_text IS DISTINCT FROM $md$Phân công công việc trong nhóm (ai thao tác máy tính bảng, ai quan sát IPC, ai bấm giờ và ghi số liệu) và cách nhóm đổi vai giữa các bước. (CĐR03)$md$
UNION ALL
SELECT 'LAB-02 step 1 instruction' AS muc FROM public.lab_steps WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND step_order = 1 AND instruction IS DISTINCT FROM $md$### Chuẩn đầu ra: CĐR1.3, CĐR1.5, CĐR2.1
Trong bước này: hiểu cách Active Test điều khiển IPC và cách đọc trạng thái từ từng bit trong frame CAN.

### Đèn báo và bulb check
- Trên xe, các ECU như ECU động cơ, ABS, túi khí gửi trạng thái qua CAN. **IPC** đọc các frame này rồi bật hoặc tắt đèn báo tương ứng. Ký hiệu đèn báo trên cụm đồng hồ theo tiêu chuẩn ISO 2575.
- **Bulb check**: trên xe, khi bật chìa khóa ON, các đèn cảnh báo sáng vài giây rồi tắt. Đèn nào không sáng lúc này thì có thể đèn hoặc mạch hiển thị của nó đã hỏng. Khi đó lỗi thật của hệ thống đó sẽ không được báo cho người lái.
- Trên bench, IPC nhận trạng thái khóa điện qua frame 0x3B3 do app phát thay BCM, nên bulb check cũng do frame này kích hoạt: chuỗi đánh thức lúc mở Active Test làm IPC thức dậy, còn bulb check diễn ra khi app chuyển 0x3B3 sang frame nền lúc bấm một nút cửa. Xoay chìa khóa trên bench không tạo ra bulb check.
- Bench không có ECU ABS và ECU túi khí. IPC không nhận được frame của các ECU này, nên một số đèn cảnh báo có thể sáng liên tục sau bulb check. Nếu gặp, nhóm ghi lại đúng như quan sát.

### Active Test trên bench
- Bench không có ECU động cơ hay ABS thật, nên app **phát thay** các frame mà những ECU đó gửi định kỳ.
- Khi mở màn hình **Active Test** lúc VCI đã kết nối, app tự gửi một lần chuỗi frame đánh thức cụm đồng hồ. Muốn gửi lại thì thoát ra rồi mở lại Active Test.
- Bấm một icon thì app gửi **frame ON lặp mỗi 10 ms**. Bấm lại thì app vẫn gửi **frame OFF mỗi 10 ms** để giữ đèn tắt.
- Với xi nhan và hazard trên CAN 0x3B2, nội dung frame đổi luân phiên giữa frame ON và frame OFF mỗi **500 ms**, trong khi frame vẫn gửi mỗi 10 ms. Nhịp này ứng với 60 lần nháy mỗi phút, nằm ở biên dưới của khoảng 90 ± 30 lần/phút quy định cho đèn báo rẽ.
- Cần số trên CAN 0x171 được gửi lặp mỗi 100 ms. Nút điều hướng trên CAN 0x081 gửi một frame PRESS, sau 100 ms gửi frame RELEASE gồm toàn byte 00.
- Mọi frame Active Test, kể cả từng frame 0x171, đều hiện trong Raw Monitor ở bộ lọc **▲ REQUEST**.

### Đọc Raw Monitor
- Cột **DELAY** là thời gian tính từ frame trước có cùng CAN ID và cùng chiều. Với một luồng lặp, DELAY chính là chu kỳ gửi.
- FRAMES, RATE và UNIQUE IDs tính trên các frame đang hiển thị theo bộ lọc, kể từ lần **CLEAR** gần nhất. RATE là số frame mỗi giây, lấy trung bình trong 2 s gần nhất.
- **PAUSE** chỉ dừng màn hình để đọc, app vẫn gửi frame. **EXPORT .CSV** xuất danh sách đang hiển thị theo bộ lọc, tối đa 50.000 frame gần nhất, vào thư mục Download của máy tính bảng (thông báo ghi Saved to Downloads).
- Trong tệp CSV, cột SOURCE cho biết nguồn của frame: dòng do Active Test gửi có SOURCE là active_test, dòng gửi từ FRAME COMPOSER có SOURCE là manual.

### Bit-field
- Một byte có 8 bit, đánh số từ bit 0 đến bit 7. Mỗi bit có thể là một cờ bật/tắt. Ví dụ 0x21 viết ở dạng nhị phân là 0010 0001, nghĩa là bit 5 và bit 0 đang bật.
- Đèn Check Engine dùng CAN 0x421. Frame ON là 0C 4A 06 12 00 50 00 02, frame OFF là 00 4A 06 12 00 50 00 02. Chỉ **B0** thay đổi, cụ thể là bit 2 và bit 3.
- Tín hiệu cửa nằm trong CAN 0x3B3. Frame nền khi mọi cửa đóng là 44 88 C0 0C E6 00 00 00.
- Cần số dùng CAN 0x171, B0 luôn là 36. Vị trí số nằm ở **B1**: P là 00, R là 20, N là 40, D là 60, S là 80.
- Nút điều hướng dùng CAN 0x081. Mỗi nút ứng với một bit: bit 0 là DOWN, bit 1 là LEFT, bit 2 là RIGHT, bit 3 là UP, bit 4 là OK. Bit này được đặt ở **cả B0 và B2**.

### Frame gộp
- Nhiều tín hiệu cùng một CAN ID được gửi chung trong **một frame**. App lấy frame OFF của tín hiệu bật sớm nhất làm nền, rồi ghi đè các bit khác nhau giữa frame ON và frame OFF của từng tín hiệu đang bật. Với hai đèn ESP, ABS trên 0x416 và các nút cửa trên 0x3B3, kết quả giống phép OR từng byte. Với một số ID khác, ví dụ 0x3C3, kết quả có thể khác phép OR.
- Ví dụ 0x05 OR 0x0A = 0x0F: bit nào bật ở một trong hai byte thì bật ở kết quả.
- Icon **Cluster wake-up** và **Lights on** cũng gửi trên 0x3B3. Khi một trong hai icon này đang bật, frame cửa đọc được sẽ khác bảng trong bài.

### Ý nghĩa chẩn đoán và an toàn
- Active Test bật được đèn chứng tỏ IPC và đèn còn tốt. Khi đó lỗi trên xe nằm ở phía cảm biến, ECU gửi tín hiệu hoặc đường mạng.
- Frame gửi đúng mà đèn không sáng thì nghi IPC hoặc đèn.
- Active Test và FRAME COMPOSER cùng đi qua một VCI, nên hai nguồn này không tranh nhau phân xử mà xen kẽ nhau trên bus. Trên xe, BCM là nút gửi 0x3B3. Trên bench, các bản ghi ở ▼ RESPONSE không có 0x3B3, nên app là nguồn duy nhất của ID này. Nếu hai nút khác nhau, ví dụ VCI và BCM trên xe thật, bắt đầu gửi cùng một ID với dữ liệu khác nhau đúng cùng lúc, cả hai cùng thắng phân xử rồi gặp bit sai ở phần dữ liệu. Kết quả là lỗi bit và error frame trên bus.
- **Không gửi frame chưa hiểu ý nghĩa** lên xe thật. Bench chỉ dùng cho học tập.$md$
UNION ALL
SELECT 'LAB-02 step 2 instruction' AS muc FROM public.lab_steps WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND step_order = 2 AND instruction IS DISTINCT FROM $md$### Chuẩn đầu ra: CĐR1.8, CĐR2.2, CĐR3.1, CĐR5.3
### Các bước
1. Kiểm tra bench theo checklist an toàn: dây đỏ ở cọc +, dây đen ở cọc −, giắc chắc. Cấp nguồn bench, đọc điện áp trên màn hình nguồn. Phân vai: một người thao tác, một người quan sát IPC, một người ghi bảng.
2. Cắm cáp USB OTG nối VCI, bấm **Connect** cạnh ô trạng thái VCI trên thanh tiêu đề, cho phép quyền USB nếu Android hỏi, kiểm tra **Settings → CAN Bus Speed** là 500 kbps. Người quan sát sẵn sàng bấm giờ và nhìn IPC.
3. Mở **Active Test**: app tự gửi chuỗi frame đánh thức cụm đồng hồ. Ghi trạng thái IPC lúc này: màn hình và những đèn đang sáng.
4. Bấm icon **Cluster wake-up** (biểu tượng nút nguồn ON/OFF) một lần, ghi trạng thái IPC. Bấm **lần nữa để tắt** icon này; icon phải trở lại mờ. Ghi trạng thái IPC sau khi tắt. Frame OFF của icon này là 10 88 00 00 E6 00 03 38, có B0 báo chìa khóa ở LOCK, nên IPC có thể tối đi; IPC sẽ nhận lại trạng thái ON ở Bước 6.
5. Mở **Raw Monitor**, chọn bộ lọc **▲ REQUEST**, bấm **CLEAR**.
6. Quay lại Active Test, bật rồi tắt nút **Driver door**. App chuyển 0x3B3 về frame nền 44 88 C0 0C E6 00 00 00, tức tất cả cửa đóng, và gửi frame này mỗi 10 ms. Đúng lúc bấm, IPC sáng toàn bộ đèn rồi tắt dần (bulb check): người quan sát bấm giờ thời gian sáng của từng đèn, ghi những đèn tự tắt và những đèn sáng liên tục.
7. Mở lại **Raw Monitor** ở bộ lọc ▲ REQUEST, xác nhận dòng 0x3B3 mới nhất là 44 88 C0 0C E6 00 00 00. Ghi B6, B7 của frame nền rồi bấm **Take screenshot**.

### Lưu ý
- Cluster wake-up và Lights on gửi chung CAN 0x3B3 với tín hiệu cửa. Giữ hai icon này ở trạng thái tắt trong các bước có giải mã cửa. Nếu lỡ bật Lights on mà tắt icon rồi đèn trên IPC vẫn sáng, bấm Cluster wake-up tắt rồi bật lại cho đèn tắt; sau đó tắt Cluster wake-up và bật, tắt lại một nút cửa.
- Mỗi lần mở lại màn hình Active Test khi VCI đang Online, app gửi lại chuỗi đánh thức một lần. Raw Monitor có thể hiện thêm vài dòng lẻ, ví dụ 0x3B3 = 40 88 00 12 E6 00 03 3A. Bỏ qua các dòng này.

### Kết quả cần ghi
- Danh sách đèn sáng khi bulb check và thời gian sáng của từng đèn; trạng thái IPC khi bật và sau khi tắt icon Cluster wake-up.
- B6, B7 của frame nền 0x3B3 và ảnh chụp Raw Monitor ở Bước 7.$md$
UNION ALL
SELECT 'LAB-02 step 2 hint' AS muc FROM public.lab_steps WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND step_order = 2 AND hint IS DISTINCT FROM $md$IPC không sáng: kiểm tra VCI Online và nguồn bench; thoát ra rồi mở lại Active Test để app gửi lại chuỗi đánh thức.$md$
UNION ALL
SELECT 'LAB-02 step 9 instruction' AS muc FROM public.lab_steps WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND step_order = 9 AND instruction IS DISTINCT FROM $md$### Chuẩn đầu ra: CĐR4.1, CĐR4.3, CĐR5.1, CĐR5.2
### Các bước
1. Tắt mọi icon và nút cửa trong Active Test. Xác nhận IPC không còn đèn cảnh báo nào do app bật; bấm **Take screenshot** màn hình Active Test.
2. Kiểm tra các tệp CSV đã xuất ở bước đo chu kỳ, bước xi nhan và bước hai nguồn có trong thư mục Download của máy tính bảng (thông báo ghi Saved to Downloads). Không cần xuất thêm.
3. Rút cáp USB OTG, ngắt nguồn bench, dọn bàn theo 5S.

### Lưu ý
- Sau khi tắt icon, app vẫn gửi frame OFF mỗi 10 ms, và luồng cần số 0x171 vẫn chạy mỗi 100 ms. Các luồng phát vẫn chạy khi đổi qua lại giữa Active Test và Raw Monitor; chúng dừng khi rút cáp OTG hoặc vào màn hình OBD-II. Trong bài này không dùng OBD-II.

### Kết quả cần ghi
- Kết luận: các đèn và tín hiệu đã kiểm tra Đạt / Không đạt; tình trạng IPC.
- Nếu một đèn không sáng khi Active Test: lỗi nghi ở đâu?$md$
UNION ALL
SELECT 'LAB-02 pre_lab 9 options' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND phase = 'pre_lab' AND question_order = 9 AND options IS DISTINCT FROM $md${"A": "Thay cụm đồng hồ mới", "B": "Tháo điện trở đầu cuối để đo lại", "C": "Bật đồng thời mọi icon Active Test", "D": "Kiểm tra trạng thái Online và nguồn bench, rồi thoát ra và mở lại Active Test"}$md$::jsonb
UNION ALL
SELECT 'LAB-02 pre_lab 9 hint' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND phase = 'pre_lab' AND question_order = 9 AND hint IS DISTINCT FROM $md$Mở lại Active Test khi VCI đang kết nối khiến app gửi lại chuỗi đánh thức; IPC chỉ sáng khi nhận được chuỗi này.$md$
UNION ALL
SELECT 'LAB-02 pre_lab 12 options' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND phase = 'pre_lab' AND question_order = 12 AND options IS DISTINCT FROM $md${"A": "Ngắt nguồn → rút USB → tắt icon → 5S", "B": "Tắt mọi icon → rút USB → ngắt nguồn → 5S", "C": "Rút USB → tắt icon → ngắt nguồn → 5S", "D": "Ngắt nguồn → tắt icon → rút USB → 5S"}$md$::jsonb
UNION ALL
SELECT 'LAB-02 pre_lab 12 hint' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND phase = 'pre_lab' AND question_order = 12 AND hint IS DISTINCT FROM $md$Tắt icon để IPC hết đèn do app bật, rồi rút USB, ngắt nguồn, dọn bàn.$md$
UNION ALL
SELECT 'LAB-02 pre_lab 17 question_text' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND phase = 'pre_lab' AND question_order = 17 AND question_text IS DISTINCT FROM $md$Trên xe, khi bật chìa khóa ON, một đèn cảnh báo sáng trong bulb check nhưng vẫn sáng mãi sau đó. Điều này cho biết gì?$md$
UNION ALL
SELECT 'LAB-02 pre_lab 38 options' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND phase = 'pre_lab' AND question_order = 38 AND options IS DISTINCT FROM $md${"A": "Cắm USB → mở FRAME COMPOSER → cấp nguồn bench → kiểm tra bench", "B": "Kiểm tra checklist an toàn → cấp nguồn bench → cắm USB OTG, bấm Connect → mở Active Test, chờ cụm đồng hồ sáng", "C": "Cấp nguồn bench → cắm USB → mở Raw Monitor → bật cửa", "D": "Mở Active Test → bật 4 cửa → cắm USB → cấp nguồn bench"}$md$::jsonb
UNION ALL
SELECT 'LAB-02 pre_lab 38 hint' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND phase = 'pre_lab' AND question_order = 38 AND hint IS DISTINCT FROM $md$Kiểm tra an toàn trước, rồi cấp nguồn, kết nối VCI và mở Active Test để app gửi chuỗi đánh thức.$md$
UNION ALL
SELECT 'LAB-02 post_lab 14 options' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND phase = 'post_lab' AND question_order = 14 AND options IS DISTINCT FROM $md${"A": "IPC chưa được đánh thức hoặc mất nguồn 12 V", "B": "Bóng đèn Check Engine bị cháy", "C": "Byte B0 của frame ON bị sai", "D": "App gửi nhầm bit 2 thay vì bit 3"}$md$::jsonb
UNION ALL
SELECT 'LAB-02 post_lab 40 options' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND phase = 'post_lab' AND question_order = 40 AND options IS DISTINCT FROM $md${"A": "Phía IPC: nguồn hoặc chưa được đánh thức", "B": "App giải mã sai bit cửa tài", "C": "Cửa tài cần thêm B6 = 01 thì IPC mới báo", "D": "IPC chỉ báo cửa mở khi tốc độ xe lớn hơn 0"}$md$::jsonb
UNION ALL
SELECT 'LAB-03 step 2 instruction' AS muc FROM public.lab_steps WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND step_order = 2 AND instruction IS DISTINCT FROM $md$### Chuẩn đầu ra: CĐR2.1, CĐR3.1, CĐR5.1, CĐR5.2

### Các bước
1. Kiểm tra bench theo checklist an toàn: dây đỏ ở cọc +, dây đen ở cọc −, dây không chạm chập. Cấp nguồn bench, đọc điện áp trên màn hình nguồn.
2. Cắm cáp USB OTG vào VCI, bấm **Connect** cạnh ô trạng thái VCI trên thanh tiêu đề. Kiểm tra **Settings → CAN Bus Speed** là 500 kbps. Khi VCI đã kết nối, mở màn hình **Active Test**: app tự gửi chuỗi đánh thức cụm đồng hồ và báo "Cluster wake-up sent".
3. Bật rồi tắt nút **Driver door** ở đáy màn hình: app phát frame nền của 0x3B3 và màn hình cụm đồng hồ sáng lên. Nếu chưa sáng, thoát ra rồi mở lại Active Test và làm lại.
4. Bấm nút **GAUGE** để mở panel **GAUGE CONTROL**, để RPM và SPEED ở 0, COOLANT ở 60 °C, chưa bấm START.
5. Mở **Raw Monitor**, tab MONITOR, chọn bộ lọc **▲ REQUEST** để chỉ xem frame app gửi.
6. Phân công trong nhóm: một người thao tác máy tính bảng, một người đọc kim, một người ghi bảng số liệu.

### Kết quả cần ghi
- Bấm **Take screenshot** trong panel bước khi Raw Monitor đã hiện frame đánh thức.$md$
UNION ALL
SELECT 'LAB-03 step 2 hint' AS muc FROM public.lab_steps WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND step_order = 2 AND hint IS DISTINCT FROM $md$Cụm đồng hồ không sáng thì kiểm tra nguồn bench, cáp USB, VCI đã Connect, rồi mở lại Active Test và bật, tắt lại nút Driver door. Vẫn không được mới báo GV.$md$
UNION ALL
SELECT 'LAB-03 step 8 instruction' AS muc FROM public.lab_steps WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND step_order = 8 AND instruction IS DISTINCT FROM $md$### Chuẩn đầu ra: CĐR1.8, CĐR1.10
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
- Nộp lưu đồ trong báo cáo giấy.$md$
UNION ALL
SELECT 'LAB-03 post_lab 19 options' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'post_lab' AND question_order = 19 AND options IS DISTINCT FROM $md${"A": "Tính lại hàm truyền kim RPM", "B": "Gửi frame 0x204 bằng FRAME COMPOSER", "C": "Nguồn bench và kết nối USB / chuỗi đánh thức", "D": "Thay cơ cấu kim của cụm đồng hồ"}$md$::jsonb
UNION ALL
SELECT 'LAB-03 post_lab 19 hint' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'post_lab' AND question_order = 19 AND hint IS DISTINCT FROM $md$Nút đầu tiên của lưu đồ: cụm đồng hồ có sáng không (nguồn, chuỗi đánh thức).$md$
UNION ALL
SELECT 'LAB-04 step 1 instruction' AS muc FROM public.lab_steps WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND step_order = 1 AND instruction IS DISTINCT FROM $md$### Chuẩn đầu ra: CĐR1.8, CĐR5.1, CĐR5.3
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
- Sau khi đã bật rồi tắt một icon, app vẫn phát frame OFF của icon đó mỗi 10 ms, nên RATE của ▲ REQUEST không về 0.$md$
UNION ALL
SELECT 'LAB-04 step 2 instruction' AS muc FROM public.lab_steps WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND step_order = 2 AND instruction IS DISTINCT FROM $md$### Chuẩn đầu ra: CĐR2.1, CĐR2.2, CĐR5.1, CĐR5.3
### Các bước
1. Thực hiện 5S tại bench; kiểm tra bằng mắt giắc IPC, BCM, VCI và dây.
2. Xác nhận dây đỏ ở cọc +, dây đen ở cọc − của nguồn bench, rồi cấp nguồn. Đọc điện áp trên màn hình nguồn.
3. Cắm cáp USB OTG, bấm **Connect**, mở Active Test: app gửi chuỗi đánh thức. Bật rồi tắt nút **Driver door** để màn hình IPC sáng.
4. Kiểm tra Settings → CAN Bus Speed là 500 kbps; nếu khác thì chọn lại 500 kbps rồi bấm Disconnect và Connect. Mở Raw Monitor, bấm **CLEAR**, chọn **▼ RESPONSE**. Sau khoảng 30 s ghi FRAMES, RATE, UNIQUE IDs rồi bấm **Record 30 s** trong panel để lưu baseline.
5. Active Test: bật rồi tắt 1 đèn báo, xác nhận IPC phản ứng; ở Raw Monitor chọn **▲ REQUEST** thấy frame app gửi.

### Kết quả cần ghi
- Điện áp đọc trên màn hình nguồn lúc đầu buổi (V) và cực tính.
- FRAMES, RATE (frame/s) và UNIQUE IDs của ▼ RESPONSE lúc ghi baseline.$md$
UNION ALL
SELECT 'LAB-04 step 5 instruction' AS muc FROM public.lab_steps WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND step_order = 5 AND instruction IS DISTINCT FROM $md$### Chuẩn đầu ra: CĐR1.5, CĐR1.10
### Các bước
1. GV mở Active Test, bật rồi tắt icon **Cluster wake-up**. Từ lúc này app phát 0x3B3 với B0 = 0x10, tức báo khóa ở LOCK. Nhóm không xem lúc GV thao tác.
2. **Xác nhận triệu chứng**: bật một đèn cảnh báo trong Active Test, ví dụ ABS hoặc Check Engine, quan sát IPC. Chưa bấm icon Cluster wake-up, Lights on và các nút cửa.
3. **Thu thập dữ liệu**: bấm **CLEAR**; ▲ REQUEST có frame lệnh không? Chọn ▼ RESPONSE, sau khoảng 30 s ghi FRAMES, RATE, UNIQUE IDs và so với baseline.
4. **Kiểm tra cô lập**: ở ▲ REQUEST đọc frame 0x3B3 app đang phát và xem B0. B0 = 0x10 là app đang báo khóa ở LOCK. Không tháo giắc hay dây nguồn IPC.
5. **Sửa và xác nhận**: bật icon Cluster wake-up để app phát lại trạng thái ON; nếu màn hình IPC chưa sáng thì bật rồi tắt nút Driver door. Bật lại ít nhất 2 đèn báo; GV xác nhận bằng mắt IPC phản ứng đúng.

### Kết quả cần ghi
- Dữ liệu TX / RX lúc lỗi; nguyên nhân; các đèn dùng để xác nhận.$md$
UNION ALL
SELECT 'LAB-04 step 5 hint' AS muc FROM public.lab_steps WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND step_order = 5 AND hint IS DISTINCT FROM $md$Có frame ở ▲ REQUEST nhưng IPC không phản ứng thì khoanh vùng phía IPC: đọc B0 của 0x3B3 ở ▲ REQUEST, rồi tới chuỗi đánh thức.$md$
UNION ALL
SELECT 'LAB-04 step 7 instruction' AS muc FROM public.lab_steps WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND step_order = 7 AND instruction IS DISTINCT FROM $md$### Chuẩn đầu ra: CĐR1.10, CĐR3.1, CĐR5.3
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
- Triệu chứng | số liệu so với baseline | giả thuyết | nguyên nhân thật | cách xác nhận | thời gian.$md$
UNION ALL
SELECT 'LAB-04 step 9 instruction' AS muc FROM public.lab_steps WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND step_order = 9 AND instruction IS DISTINCT FROM $md$### Chuẩn đầu ra: CĐR1.9, CĐR4.1, CĐR4.2, CĐR4.3, CĐR5.1
### Các bước
1. Kiểm tra bench đã hết lỗi: Settings → CAN Bus Speed là 500 kbps, FRAME COMPOSER không còn gửi lặp, giắc CAN tại khối nối VCI đã cắm chặt, 0x3B3 ở ▲ REQUEST không còn B0 = 0x10. Thiết lập tốc độ lưu theo tài khoản nên buổi sau vẫn giữ. Bật rồi tắt 1 đèn báo trong Active Test, xác nhận IPC phản ứng đúng.
2. Ở Raw Monitor bấm CLEAR, chọn ▼ RESPONSE. Sau khoảng 30 s ghi FRAMES, RATE, UNIQUE IDs rồi bấm **Record 30 s** để lưu bản ghi cuối buổi. Đọc điện áp trên màn hình nguồn.
3. So với baseline đầu buổi, tính chênh lệch (%).
4. Chọn ALL, bấm **PAUSE** rồi **EXPORT .CSV**. Tệp chứa danh sách đang hiển thị, tối đa 50.000 frame gần nhất, lưu trong thư mục Download của máy tính bảng (thông báo ghi Saved to Downloads). Bấm **RESUME**.
5. Rút cáp USB OTG, ngắt nguồn bench, rồi sắp xếp cáp, dụng cụ và vệ sinh bàn theo 5S.

### Kết quả cần ghi
- Bảng so sánh baseline đầu / cuối buổi (điện áp, FRAMES, RATE, UNIQUE IDs) và chênh lệch (%).
- Biểu đồ cột RATE của baseline và 3 lỗi mẫu, vẽ trong báo cáo.
- Xác nhận đã trả bench.$md$
UNION ALL
SELECT 'LAB-04 pre_lab 7 options' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'pre_lab' AND question_order = 7 AND options IS DISTINCT FROM $md${"A": "Phải thay linh kiện mới mới sửa được", "B": "An toàn và phục hồi được hoàn toàn", "C": "Chỉ xảy ra khi IPC đã được đánh thức", "D": "Luôn làm IPC ghi lại mã lỗi"}$md$::jsonb
UNION ALL
SELECT 'LAB-04 pre_lab 7 hint' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'pre_lab' AND question_order = 7 AND hint IS DISTINCT FROM $md$Chỉ dùng lỗi cấu hình, kết nối USB, trạng thái khóa điện do app phát, frame lặp và giắc CAN rút khi đã tắt nguồn; không làm hỏng thiết bị.$md$
UNION ALL
SELECT 'LAB-04 pre_lab 15 options' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'pre_lab' AND question_order = 15 AND options IS DISTINCT FROM $md${"A": "Vì app không hỗ trợ CAN 500 kbps", "B": "Vì VCI chỉ đọc được ID 29-bit", "C": "Vì mã lỗi chỉ đọc được khi IPC đang ngủ", "D": "Vì bench không có PCM, BCM không trả lời OBD"}$md$::jsonb
UNION ALL
SELECT 'LAB-04 pre_lab 35 question_text' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'pre_lab' AND question_order = 35 AND question_text IS DISTINCT FROM $md$Bench đã có nguồn, VCI Online nhưng IPC vẫn chưa sáng đủ. Cách cho app gửi lại chuỗi đánh thức là gì?$md$
UNION ALL
SELECT 'LAB-04 post_lab 2 options' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'post_lab' AND question_order = 2 AND options IS DISTINCT FROM $md${"A": "Cáp USB bị rút", "B": "Máy tính bảng hết bộ nhớ", "C": "IPC chưa sẵn sàng (đang nhận trạng thái LOCK hoặc chưa được đánh thức)", "D": "Tệp CSV bị lỗi"}$md$::jsonb
UNION ALL
SELECT 'LAB-04 post_lab 5 options' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'post_lab' AND question_order = 5 AND options IS DISTINCT FROM $md${"A": "Đổi CAN Bus Speed trong Settings", "B": "Rút cáp USB OTG", "C": "Đảo cực nguồn 12 V của IPC", "D": "Tắt icon Cluster wake-up"}$md$::jsonb
UNION ALL
SELECT 'LAB-04 post_lab 6 options' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'post_lab' AND question_order = 6 AND options IS DISTINCT FROM $md${"A": "Cáp USB OTG bị lỏng", "B": "Icon Cluster wake-up bị tắt", "C": "CAN Bus Speed bị đổi khác 500 kbps", "D": "Đèn báo trên IPC bị cháy"}$md$::jsonb
UNION ALL
SELECT 'LAB-04 post_lab 10 question_text' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'post_lab' AND question_order = 10 AND question_text IS DISTINCT FROM $md$Lỗi 3: ▲ REQUEST có frame lệnh, IPC không phản ứng, 0x3B3 ở ▲ REQUEST có B0 = 0x10. Cách sửa phù hợp?$md$
UNION ALL
SELECT 'LAB-04 post_lab 10 options' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'post_lab' AND question_order = 10 AND options IS DISTINCT FROM $md${"A": "Bật icon Cluster wake-up để app phát lại trạng thái ON; nếu màn hình IPC chưa sáng thì bật rồi tắt nút Driver door", "B": "Đổi tốc độ CAN sang 125 kbps rồi gửi lại lệnh", "C": "Thay cáp OTG mới rồi gửi lại lệnh", "D": "Xuất CSV rồi khởi động lại máy tính bảng"}$md$::jsonb
UNION ALL
SELECT 'LAB-04 post_lab 10 hint' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'post_lab' AND question_order = 10 AND hint IS DISTINCT FROM $md$B0 = 0x10 là app đang báo khóa ở LOCK; bật Cluster wake-up để IPC nhận lại trạng thái ON.$md$
UNION ALL
SELECT 'LAB-04 post_lab 11 question_text' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'post_lab' AND question_order = 11 AND question_text IS DISTINCT FROM $md$IPC sáng, VCI Online, CAN Bus Speed đúng 500 kbps, nhưng ▼ RESPONSE không có frame và Active Test không tác dụng. Nên kiểm tra gì tiếp?$md$
UNION ALL
SELECT 'LAB-04 post_lab 11 hint' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'post_lab' AND question_order = 11 AND hint IS DISTINCT FROM $md$USB, tốc độ và trạng thái IPC đã loại trừ → khâu tiếp theo là đường bus CAN phía VCI.$md$
UNION ALL
SELECT 'LAB-04 post_lab 20 options' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'post_lab' AND question_order = 20 AND options IS DISTINCT FROM $md${"A": "Xếp cáp, dụng cụ → rút cáp USB OTG → ngắt nguồn bench", "B": "Rút cáp USB OTG → ngắt nguồn bench → xếp cáp, dụng cụ", "C": "Ngắt nguồn bench → xếp cáp, dụng cụ → rút cáp USB OTG", "D": "Rút giắc CAN → ngắt nguồn bench → rút cáp USB OTG"}$md$::jsonb
UNION ALL
SELECT 'LAB-04 post_lab 20 hint' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'post_lab' AND question_order = 20 AND hint IS DISTINCT FROM $md$Theo bước trả bench của bài: rút cáp USB OTG, ngắt nguồn bench, rồi xếp cáp, dụng cụ theo 5S.$md$
UNION ALL
SELECT 'LAB-04 post_lab 31 question_text' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'post_lab' AND question_order = 31 AND question_text IS DISTINCT FROM $md$VCI Online nhưng ▼ RESPONSE trống dù đã mở Active Test để đánh thức IPC. Bước cô lập nào nên làm trước?$md$;

COMMIT;
