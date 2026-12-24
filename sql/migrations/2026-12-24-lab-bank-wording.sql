-- 2026-12-24 – Đồng bộ câu chữ của 4 bài thí nghiệm (LAB-01..LAB-04) với seed/bank sau đợt rà soát 33 điểm.
-- Sinh tự động bằng cách so seed cũ (Report/_backup/2026-12-24_tn_33loi/seed) với seed hiện tại (sql/seed/lab_v3).
-- ĐÃ CHẠY trên cơ sở dữ liệu ngày 2026-12-24 (123 câu lệnh, câu SELECT kiểm tra trả về 0 dòng).
--
-- Cách khớp dòng: mã bài (labs.code) + step_order, hoặc mã bài + phase + question_order.
-- Mỗi UPDATE có thêm điều kiện "giá trị hiện tại = giá trị seed cũ". Nếu dòng trên máy chủ đã bị sửa tay
-- hoặc bị xáo thứ tự thì UPDATE đó không đụng tới dòng nào, và câu SELECT kiểm tra ở cuối sẽ liệt kê ra.
-- Không đổi correct_answer, lo, points, evidence_type, required_count, số bước, số câu.
-- Chỉ một câu đổi NỘI DUNG của phương án đúng: LAB-04 post_lab câu 20 (trình tự kết thúc buổi; chữ cái đáp án vẫn là B,
-- cả 4 phương án viết lại theo đúng trình tự ở mục 3 của tài liệu: chìa khóa OFF → rút cáp USB OTG → ngắt nguồn bench → xếp cáp).
-- Chín câu khác có phương án đúng đổi chữ nhưng không đổi nghĩa (chìa → chìa khóa, xi-nhan → xi nhan, chip → nút, 22000 → 22.000,
-- Filter → Bộ lọc, "Cảnh báo chống trơn trượt" → Traction control): LAB-01 post 17, 20; LAB-02 pre 11, 16, 37; LAB-02 post 36;
-- LAB-03 pre 17; LAB-04 pre 24; LAB-04 post 10. Các UPDATE còn lại chỉ đổi câu chữ ở đề, phương án nhiễu, gợi ý hoặc nội dung bước.
-- Tổng số câu lệnh UPDATE: 123.

BEGIN;

-- ═══ LAB-01 ═══
-- LAB-01 labs.description
UPDATE public.labs SET description = $md$### Chuẩn đầu ra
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
Thời lượng tính cho một nhóm trên một bench. Mỗi nhóm cần một bench; lớp có nhiều nhóm mà chỉ có một bench thì chia thành nhiều buổi.$md$, updated_at = now()
WHERE code = 'LAB-01' AND description = $md$### Chuẩn đầu ra
- **CĐR01** – Đo, kiểm tra được tín hiệu điện áp của các cảm biến/phần tử chấp hành và thông số vận hành của động cơ. Trong bài này: đo và giải thích tốc độ bus, chu kỳ frame, số CAN ID, chiều truyền của frame khi chìa khóa OFF và ON; tính tải bus; làm đúng trình tự thí nghiệm. Ứng với CĐR1.3, CĐR1.5, CĐR1.6, CĐR1.8, CĐR1.9, CĐR1.10.
- **CĐR02** – Sử dụng an toàn, đúng kỹ thuật các dụng cụ/thiết bị đo. Trong bài này: kết nối đúng chuỗi máy tính bảng – CP2102 – STM32 – MCP2515 – bus CAN; dùng đúng VCI và Raw Monitor; nhận biết sai lệch của chu kỳ đo so với chu kỳ danh định. Ứng với CĐR2.1, CĐR2.2, CĐR2.3.
- **CĐR03** – Cải thiện khả năng làm việc nhóm. Trong bài này: phân vai trong nhóm khi đo và ghi số liệu. Ứng với CĐR3.1, CĐR3.2.
- **CĐR04** – Viết được một bài báo cáo thí nghiệm hoàn chỉnh. Trong bài này: trình bày bảng số liệu, biểu đồ và nhận xét trong báo cáo. Ứng với CĐR4.1, CĐR4.2, CĐR4.3.
- **CĐR05** – Tuân thủ các quy định đặt ra khi thực hiện thí nghiệm. Trong bài này: kiểm tra điện áp và cực tính nguồn 12 V trước khi cấp nguồn; thực hiện 5S khi kết thúc. Ứng với CĐR5.1, CĐR5.3.

### Thiết bị
- Bench Ford Ranger: cụm đồng hồ (IPC) + BCM + cụm chìa khóa
- VCI: CP2102 + STM32F103 + MCP2515, máy tính bảng chạy app BK Diagnostic
- Nguồn bench 12 V có màn hình hiển thị điện áp
- Đồng hồ bấm giờ hoặc điện thoại

### Thời lượng (3 giờ, kể cả chuẩn bị)
Chuẩn bị bench, phân vai 15' → Kiểm tra đầu vào 15' → Ôn lý thuyết nền 25' → Thực hành 1,5 giờ → Câu hỏi báo cáo nhóm + kiểm tra cuối giờ 25' → Thu dọn, trả bench 10'.
Thời lượng tính cho một nhóm trên một bench. Mỗi nhóm cần một bench; lớp có nhiều nhóm mà chỉ có một bench thì chia thành nhiều buổi.$md$;
-- LAB-01 step_order 4: instruction
UPDATE public.lab_steps SET instruction = $md$### Chuẩn đầu ra: CĐR1.5, CĐR1.6, CĐR1.10, CĐR3.1, CĐR3.2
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
- Nhận xét: trạng thái chìa khóa ảnh hưởng thế nào đến lưu lượng bus?$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND step_order = 4 AND instruction = $md$### Chuẩn đầu ra: CĐR1.5, CĐR1.6, CĐR1.10, CĐR3.1, CĐR3.2
Trong bước này: so sánh lưu lượng CAN khi chìa khóa OFF và ON. Chỉ nghe, không gửi gì.

### Các bước
1. Phân vai: một bạn xoay chìa khóa, một bạn thao tác máy tính bảng, một bạn bấm giờ và ghi số liệu.
2. Chìa khóa **OFF**. Trong Raw Monitor chọn bộ lọc **▼ RESPONSE**, bấm **CLEAR** và bắt đầu bấm giờ.
3. Trong 30 giây, đọc **RATE** 3 lần khi màn hình đang LIVE (khoảng giây 10, 20 và 28), lấy trung bình.
4. Tới giây 30 bấm **PAUSE**, đọc **FRAMES** và **UNIQUE IDs**. Đọc xong bấm **RESUME**.
5. Xoay chìa khóa sang **ON**, chờ khoảng 5 giây, bấm **CLEAR**, bấm giờ lại từ 0 rồi làm lại bước 3 và 4.
6. Giữ chìa ON. Trên panel chọn **30s** rồi bấm **Record 30 s**. Ghi số frame app báo khi ghi xong.

### Kết quả cần ghi
- Bảng so sánh OFF / ON: FRAMES, RATE trung bình, UNIQUE IDs.
- Số frame của bản ghi Record 30 s khi chìa ON.
- Nhận xét: trạng thái chìa khóa ảnh hưởng thế nào đến lưu lượng bus?$md$;
-- LAB-01 step_order 4: hint
UPDATE public.lab_steps SET hint = $md$RATE chỉ tính các frame đang hiện theo bộ lọc. Nếu bus im lặng khi chìa khóa ON, kiểm tra CAN Bus Speed 500 kbps và giắc CAN; báo GV nếu vẫn không có frame.$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND step_order = 4 AND hint = $md$RATE chỉ tính các frame đang hiện theo bộ lọc. Nếu bus im lặng khi chìa ON, kiểm tra CAN Bus Speed 500 kbps và giắc CAN; báo GV nếu vẫn không có frame.$md$;
-- LAB-01 step_order 5: instruction
UPDATE public.lab_steps SET instruction = $md$### Chuẩn đầu ra: CĐR1.3, CĐR1.9, CĐR4.1, CĐR4.2
Trong bước này: đọc thông số đặc trưng của các frame định kỳ do các ECU trên bench phát ra.

### Các bước
1. Giữ chìa khóa ON, bộ lọc **▼ RESPONSE**.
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
1. Giữ chìa ON, bộ lọc **▼ RESPONSE**.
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
- Tắt icon không làm app ngừng phát. App chuyển sang gửi frame OFF của 0x3B3, có B0 bằng 0x10 báo khóa ở LOCK, vẫn lặp mỗi 10 ms. Vì vậy IPC có thể tối đi sau khi tắt icon; đó là bình thường. Các luồng phát chỉ dừng khi rút cáp OTG hoặc khi vào màn hình OBD-II; trong bài này không dùng OBD-II.
- Khi mở Active Test lúc VCI đã kết nối, app gửi một lần chuỗi frame đánh thức cụm đồng hồ (SOURCE = active_test). Vì vậy ở ▲ REQUEST có thể thấy thêm một số ID khác, mỗi ID chỉ một lần.

### Kết quả cần ghi
- Frame 0x3B3 app gửi khi bật và khi tắt icon (8 byte hex), chu kỳ đo được và sai lệch so với 10 ms.
- RATE ở ▲ REQUEST khi icon bật và khi icon tắt; RATE ở ▼ RESPONSE.$md$;
-- LAB-01 step_order 7: instruction
UPDATE public.lab_steps SET instruction = $md$### Chuẩn đầu ra: CĐR1.9, CĐR1.10, CĐR4.1, CĐR4.3
Trong bước này: lưu dữ liệu đo để phân tích và làm báo cáo.

### Các bước
1. Trong Raw Monitor chọn bộ lọc **ALL**, bấm **CLEAR**. Lúc này app vẫn phát frame OFF của 0x3B3 nên danh sách có cả TX lẫn RX.
2. Chờ khoảng 30 giây rồi bấm **PAUSE**.
3. Bấm **EXPORT .CSV**. Thông báo có tên tệp chỉ hiện vài giây: bấm **Take screenshot** ngay và ghi tên tệp. Xong bấm **RESUME**.
4. Mở tệp CSV trong thư mục Download của máy tính bảng (thông báo ghi Saved to Downloads) hoặc chép sang máy tính. Kiểm tra tệp có cột chiều truyền **DIRECTION** và cột nguồn **SOURCE**.
5. Thời gian ghi = (TIMESTAMP_MS dòng cuối − TIMESTAMP_MS dòng đầu) / 1000. Đếm số dòng TX, số dòng RX và số dòng của CAN ID đã chọn ở bước Xác định chu kỳ và danh sách ID (mục 3.7).

### Kết quả cần ghi
- Tên tệp, tổng số dòng, số dòng TX / RX, thời gian ghi, số dòng của CAN ID đã chọn.$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND step_order = 7 AND instruction = $md$### Chuẩn đầu ra: CĐR1.9, CĐR1.10, CĐR4.1, CĐR4.3
Trong bước này: lưu dữ liệu đo để phân tích và làm báo cáo.

### Các bước
1. Trong Raw Monitor chọn bộ lọc **ALL**, bấm **CLEAR**. Lúc này app vẫn phát frame OFF của 0x3B3 nên danh sách có cả TX lẫn RX.
2. Chờ khoảng 30 giây rồi bấm **PAUSE**.
3. Bấm **EXPORT .CSV**. Thông báo có tên file chỉ hiện vài giây: bấm **Take screenshot** ngay và ghi tên file. Xong bấm **RESUME**.
4. Mở file CSV trong thư mục Download của máy tính bảng (thông báo ghi Saved to Downloads) hoặc chép sang máy tính. Kiểm tra file có cột chiều truyền **DIRECTION** và cột nguồn **SOURCE**.
5. Thời gian ghi = (TIMESTAMP_MS dòng cuối − TIMESTAMP_MS dòng đầu) / 1000. Đếm số dòng TX, số dòng RX và số dòng của CAN ID đã chọn ở bước Xác định chu kỳ và danh sách ID (mục 3.7).

### Kết quả cần ghi
- Tên file, tổng số dòng, số dòng TX / RX, thời gian ghi, số dòng của CAN ID đã chọn.$md$;
-- LAB-01 step_order 8: instruction
UPDATE public.lab_steps SET instruction = $md$### Chuẩn đầu ra: CĐR1.8, CĐR5.1, CĐR5.3
Trong bước này: kết thúc an toàn, trả bench về trạng thái ban đầu.

### Các bước
1. Tắt mọi icon đang bật trong Active Test. Nếu đã đổi CAN Bus Speed thì trả về 500 kbps.
2. Chìa khóa về **OFF**, rút cáp USB OTG. Khi cáp đã rút, app không còn phát frame xuống bus.
3. Ngắt nguồn bench.
4. Thu dọn dây, cáp về vị trí; vệ sinh bàn (5S).

### Kết quả cần ghi
- Checklist kết thúc đã đủ 4 mục.$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND step_order = 8 AND instruction = $md$### Chuẩn đầu ra: CĐR1.8, CĐR5.1, CĐR5.3
Trong bước này: kết thúc an toàn, trả bench về trạng thái ban đầu.

### Các bước
1. Tắt mọi icon đang bật trong Active Test. Nếu đã đổi CAN Bus Speed thì trả về 500 kbps.
2. Chìa khóa về **OFF**, rút cáp USB OTG. Lúc này app mới thôi phát frame xuống bus.
3. Ngắt nguồn bench.
4. Thu dọn dây, cáp về vị trí; vệ sinh bàn (5S).

### Kết quả cần ghi
- Checklist kết thúc đã đủ 4 mục.$md$;
-- LAB-01 pre_lab #1: options D  (đáp án C không đổi nội dung)
UPDATE public.lab_questions SET options = $md${"A": "125 kbps", "B": "250 kbps", "C": "500 kbps", "D": "1000 kbps"}$md$::jsonb
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND phase = 'pre_lab' AND question_order = 1 AND correct_answer = 'C' AND options = $md${"A": "125 kbps", "B": "250 kbps", "C": "500 kbps", "D": "1 Mbps"}$md$::jsonb;
-- LAB-01 post_lab #3: question_text
UPDATE public.lab_questions SET question_text = $md$Raw Monitor hiện VCI Online nhưng ▼ RESPONSE không có frame nào khi chìa khóa ON. Cần kiểm tra gì trước?$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND phase = 'post_lab' AND question_order = 3 AND question_text = $md$Raw Monitor hiện VCI Online nhưng ▼ RESPONSE không có frame nào khi chìa ON. Cần kiểm tra gì trước?$md$;
-- LAB-01 post_lab #4: options A  (đáp án C không đổi nội dung)
UPDATE public.lab_questions SET options = $md${"A": "VCI bị hỏng khi chìa khóa OFF", "B": "Bus đổi sang 125 kbps", "C": "Các ECU ngừng hoặc giảm phát frame khi không có nguồn ON/ở chế độ ngủ", "D": "App tự xóa frame"}$md$::jsonb
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND phase = 'post_lab' AND question_order = 4 AND correct_answer = 'C' AND options = $md${"A": "VCI bị hỏng khi chìa OFF", "B": "Bus đổi sang 125 kbps", "C": "Các ECU ngừng hoặc giảm phát frame khi không có nguồn ON/ở chế độ ngủ", "D": "App tự xóa frame"}$md$::jsonb;
-- LAB-01 post_lab #4: hint
UPDATE public.lab_questions SET hint = $md$ECU thân xe giảm giao tiếp hoặc ngủ khi chìa khóa OFF để tiết kiệm điện.$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND phase = 'post_lab' AND question_order = 4 AND hint = $md$ECU thân xe giảm giao tiếp hoặc ngủ khi chìa OFF để tiết kiệm điện.$md$;
-- LAB-01 post_lab #5: question_text
UPDATE public.lab_questions SET question_text = $md$Trong tệp CSV xuất từ Raw Monitor, cột nào giúp tách frame app gửi khỏi frame nhận từ bus?$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND phase = 'post_lab' AND question_order = 5 AND question_text = $md$Trong file CSV xuất từ Raw Monitor, cột nào giúp tách frame app gửi khỏi frame nhận từ bus?$md$;
-- LAB-01 post_lab #6: question_text
UPDATE public.lab_questions SET question_text = $md$Chìa khóa ON, chưa bật Active Test. Bấm Record 30 s, app báo đã ghi 8400 frame. Lưu lượng trung bình của bus xấp xỉ bao nhiêu?$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND phase = 'post_lab' AND question_order = 6 AND question_text = $md$Chìa ON, chưa bật Active Test. Bấm Record 30 s, app báo đã ghi 8400 frame. Lưu lượng trung bình của bus xấp xỉ bao nhiêu?$md$;
-- LAB-01 post_lab #13: question_text
UPDATE public.lab_questions SET question_text = $md$Nhóm để bộ lọc ở ▼ RESPONSE rồi bấm EXPORT .CSV. Tệp CSV thu được có gì?$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND phase = 'post_lab' AND question_order = 13 AND question_text = $md$Nhóm để bộ lọc ở ▼ RESPONSE rồi bấm EXPORT .CSV. File CSV thu được có gì?$md$;
-- LAB-01 post_lab #16: question_text
UPDATE public.lab_questions SET question_text = $md$▲ REQUEST có 0x3B3 lặp đều 10 ms, ▼ RESPONSE vẫn có frame, nhưng IPC không sáng khi bật icon Cluster wake-up. Nên khoanh vùng ở đâu?$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND phase = 'post_lab' AND question_order = 16 AND question_text = $md$▲ REQUEST có 0x3B3 lặp đều 10 ms, ▼ RESPONSE vẫn có frame, nhưng IPC không sáng khi bật Bật tắt taplo. Nên khoanh vùng ở đâu?$md$;
-- LAB-01 post_lab #17: question_text
UPDATE public.lab_questions SET question_text = $md$Bảng so sánh ghi UNIQUE IDs: chìa khóa OFF = 3, chìa khóa ON = 9. Kết luận nào đúng?$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND phase = 'post_lab' AND question_order = 17 AND question_text = $md$Bảng so sánh ghi UNIQUE IDs: chìa OFF = 3, chìa ON = 9. Kết luận nào đúng?$md$;
-- LAB-01 post_lab #17: options B,C,D  (đáp án vẫn là C, NỘI DUNG PHƯƠNG ÁN ĐÚNG CÓ ĐỔI)
UPDATE public.lab_questions SET options = $md${"A": "Bus đổi tốc độ khi xoay chìa khóa", "B": "VCI bỏ sót 6 ID khi chìa khóa ở OFF", "C": "Khi chìa khóa ON có thêm ít nhất 6 CAN ID xuất hiện", "D": "Mỗi ECU phát thêm 6 frame khi chìa khóa ON"}$md$::jsonb
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND phase = 'post_lab' AND question_order = 17 AND correct_answer = 'C' AND options = $md${"A": "Bus đổi tốc độ khi xoay chìa khóa", "B": "VCI bỏ sót 6 ID khi chìa ở OFF", "C": "Khi chìa ON có thêm ít nhất 6 CAN ID xuất hiện", "D": "Mỗi ECU phát thêm 6 frame khi chìa ON"}$md$::jsonb;
-- LAB-01 post_lab #17: hint
UPDATE public.lab_questions SET hint = $md$UNIQUE IDs đếm số ID khác nhau; tăng từ 3 lên 9 nghĩa là có thêm ít nhất 6 ID khi chìa khóa ON (nhiều hơn nếu có ID chỉ có lúc OFF).$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND phase = 'post_lab' AND question_order = 17 AND hint = $md$UNIQUE IDs đếm số ID khác nhau; tăng từ 3 lên 9 nghĩa là có thêm ít nhất 6 ID khi chìa ON (nhiều hơn nếu có ID chỉ có lúc OFF).$md$;
-- LAB-01 post_lab #19: question_text
UPDATE public.lab_questions SET question_text = $md$Bản ghi 30 giây có một ID chu kỳ 100 ms. Lọc ID này trong tệp CSV, số dòng xấp xỉ bao nhiêu?$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND phase = 'post_lab' AND question_order = 19 AND question_text = $md$Bản ghi 30 giây có một ID chu kỳ 100 ms. Lọc ID này trong file CSV, số dòng xấp xỉ bao nhiêu?$md$;
-- LAB-01 post_lab #20: options A,D  (đáp án vẫn là A, NỘI DUNG PHƯƠNG ÁN ĐÚNG CÓ ĐỔI)
UPDATE public.lab_questions SET options = $md${"A": "Tắt icon Active Test → chìa khóa OFF, rút OTG → ngắt nguồn bench → 5S", "B": "Ngắt nguồn bench → tắt icon Active Test → rút OTG → 5S", "C": "Rút OTG → tháo giắc CAN → tắt icon Active Test → ngắt nguồn", "D": "5S → ngắt nguồn bench → tắt icon Active Test → chìa khóa OFF"}$md$::jsonb
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND phase = 'post_lab' AND question_order = 20 AND correct_answer = 'A' AND options = $md${"A": "Tắt icon Active Test → chìa OFF, rút OTG → ngắt nguồn bench → 5S", "B": "Ngắt nguồn bench → tắt icon Active Test → rút OTG → 5S", "C": "Rút OTG → tháo giắc CAN → tắt icon Active Test → ngắt nguồn", "D": "5S → ngắt nguồn bench → tắt icon Active Test → chìa OFF"}$md$::jsonb;
-- LAB-01 post_lab #20: hint
UPDATE public.lab_questions SET hint = $md$Tắt icon trước (app chuyển sang phát frame OFF), chìa khóa OFF và rút OTG để app thôi phát, ngắt nguồn, cuối cùng 5S.$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND phase = 'post_lab' AND question_order = 20 AND hint = $md$Tắt icon trước (app chuyển sang phát frame OFF), chìa OFF và rút OTG để app thôi phát, ngắt nguồn, cuối cùng 5S.$md$;
-- LAB-01 report #1: question_text
UPDATE public.lab_questions SET question_text = $md$Bảng thông số mạng CAN quan sát được: so sánh chìa khóa OFF / ON (FRAMES, RATE trung bình, UNIQUE IDs) và 5 CAN ID chính (chu kỳ ms, frame/s, byte thay đổi). Nhận xét kết quả. (CĐR01, CĐR04)$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND phase = 'report' AND question_order = 1 AND question_text = $md$Bảng thông số mạng CAN quan sát được: so sánh chìa OFF / ON (FRAMES, RATE trung bình, UNIQUE IDs) và 5 CAN ID chính (chu kỳ ms, frame/s, byte thay đổi). Nhận xét kết quả. (CĐR01, CĐR04)$md$;

-- ═══ LAB-02 ═══
-- LAB-02 labs.title
UPDATE public.labs SET title = $md$Đèn báo và tín hiệu thân xe trên cụm đồng hồ$md$, updated_at = now()
WHERE code = 'LAB-02' AND title = $md$Đèn báo và tín hiệu thân xe trên cụm đồng hồ — kiểm tra bằng Active Test$md$;
-- LAB-02 labs.description
UPDATE public.labs SET description = $md$### Chuẩn đầu ra
- **CĐR01** – Đo, kiểm tra được tín hiệu điện áp của các cảm biến/phần tử chấp hành và thông số vận hành của động cơ. Trong bài này: kiểm tra chức năng đèn báo trên cụm đồng hồ (IPC); đọc frame ON/OFF, giải mã byte/bit của đèn, cửa, cần số, nút điều hướng; đo chu kỳ gửi và chu kỳ nháy xi nhan; kết luận tình trạng IPC. Ứng với CĐR1.3, 1.5, 1.8, 1.9, 1.10.
- **CĐR02** – Sử dụng an toàn, đúng kỹ thuật các dụng cụ/thiết bị đo. Trong bài này: dùng đúng Active Test, Raw Monitor và FRAME COMPOSER; nêu nguyên tắc an toàn khi gửi frame CAN; chỉ ra nguồn sai số khi đo chu kỳ. Ứng với CĐR2.1, 2.2, 2.3.
- **CĐR03** – Cải thiện khả năng làm việc nhóm. Trong bài này: làm việc theo nhóm 3 vai gồm thao tác, quan sát IPC, ghi bảng. Ứng với CĐR3.1, 3.2.
- **CĐR04** – Viết được một bài báo cáo thí nghiệm hoàn chỉnh. Trong bài này: nộp báo cáo có bảng số liệu, đồ thị DELAY và nhận xét. Ứng với CĐR4.1, 4.2, 4.3.
- **CĐR05** – Tuân thủ các quy định đặt ra khi thực hiện thí nghiệm. Trong bài này: tuân thủ nội quy phòng thí nghiệm, nguyên tắc an toàn khi gửi frame và trả bench về trạng thái chuẩn. Ứng với CĐR5.1, 5.2, 5.3.

### Thiết bị
- Bench Ford Ranger: IPC + BCM + cụm chìa khóa
- VCI STM32 + MCP2515 (lấy nguồn qua cáp USB OTG), máy tính bảng chạy app BK Diagnostic (Active Test, Raw Monitor, FRAME COMPOSER)

### Thời lượng (3,5 giờ, kể cả chuẩn bị)
Chuẩn bị bench, phân vai 15' → Kiểm tra đầu vào 15' → Ôn lý thuyết nền 20' → Thực hành theo các bước 2 h → Câu hỏi báo cáo nhóm + kiểm tra cuối giờ 30' → Thu dọn, trả bench 10' (tổng 210').
Thời lượng tính cho một nhóm 4–5 SV trên một bench. Lớp có nhiều nhóm mà chỉ có một bench thì chia thành nhiều buổi.$md$, updated_at = now()
WHERE code = 'LAB-02' AND description = $md$### Chuẩn đầu ra
- **CĐR01** – Đo, kiểm tra được tín hiệu điện áp của các cảm biến/phần tử chấp hành và thông số vận hành của động cơ. Trong bài này: kiểm tra chức năng đèn báo trên cụm đồng hồ (IPC); đọc frame ON/OFF, giải mã byte/bit của đèn, cửa, cần số, nút điều hướng; đo chu kỳ gửi và chu kỳ nháy xi-nhan; kết luận tình trạng IPC. Ứng với CĐR1.3, CĐR1.5, CĐR1.8, CĐR1.9, CĐR1.10.
- **CĐR02** – Sử dụng an toàn, đúng kỹ thuật các dụng cụ/thiết bị đo. Trong bài này: dùng đúng Active Test, Raw Monitor và FRAME COMPOSER; nêu nguyên tắc an toàn khi gửi frame CAN; chỉ ra nguồn sai số khi đo chu kỳ. Ứng với CĐR2.1, CĐR2.2, CĐR2.3.
- **CĐR03** – Cải thiện khả năng làm việc nhóm. Trong bài này: làm việc theo nhóm 3 vai gồm thao tác, quan sát IPC, ghi bảng. Ứng với CĐR3.1, CĐR3.2.
- **CĐR04** – Viết được một bài báo cáo thí nghiệm hoàn chỉnh. Trong bài này: nộp báo cáo có bảng số liệu, đồ thị DELAY và nhận xét. Ứng với CĐR4.1, CĐR4.2, CĐR4.3.
- **CĐR05** – Tuân thủ các quy định đặt ra khi thực hiện thí nghiệm. Trong bài này: tuân thủ nội quy phòng thí nghiệm, nguyên tắc an toàn khi gửi frame và trả bench về trạng thái chuẩn. Ứng với CĐR5.1, CĐR5.2, CĐR5.3.

### Thiết bị
- Bench Ford Ranger: IPC + BCM + cụm chìa khóa
- VCI STM32 + MCP2515 (lấy nguồn qua cáp USB OTG), máy tính bảng chạy app BK Diagnostic (Active Test, Raw Monitor, FRAME COMPOSER)

### Thời lượng (3,5 giờ, kể cả chuẩn bị)
Chuẩn bị bench, phân vai 15' → Kiểm tra đầu vào 15' → Ôn lý thuyết nền 20' → Thực hành theo các bước 2 h → Câu hỏi báo cáo nhóm + kiểm tra cuối giờ 30' → Thu dọn, trả bench 10' (tổng 210').
Thời lượng tính cho một nhóm 4–5 SV trên một bench. Lớp có nhiều nhóm mà chỉ có một bench thì chia thành nhiều buổi.$md$;
-- LAB-02 step_order 1: title
UPDATE public.lab_steps SET title = $md$Lý thuyết nền – Active Test, bit-field và frame gộp$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND step_order = 1 AND title = $md$Lý thuyết nền — Active Test, bit-field và frame gộp$md$;
-- LAB-02 step_order 1: instruction
UPDATE public.lab_steps SET instruction = $md$### Chuẩn đầu ra: CĐR1.3, CĐR1.5, CĐR2.1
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
- **Không gửi frame chưa hiểu ý nghĩa** lên xe thật. Bench chỉ dùng cho học tập.$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND step_order = 1 AND instruction = $md$### Chuẩn đầu ra: CĐR1.3, CĐR1.5, CĐR2.1
Trong bước này: hiểu cách Active Test điều khiển IPC và cách đọc trạng thái từ từng bit trong frame CAN.

### Đèn báo và bulb check
- Trên xe, các ECU như ECU động cơ, ABS, túi khí gửi trạng thái qua CAN. **IPC** đọc các frame này rồi bật hoặc tắt đèn báo tương ứng. Ký hiệu đèn báo trên cụm đồng hồ theo tiêu chuẩn ISO 2575.
- **Bulb check**: khi bật khóa ON, các đèn cảnh báo sáng vài giây rồi tắt. Đèn nào không sáng lúc này thì có thể đèn hoặc mạch hiển thị của nó đã hỏng. Khi đó lỗi thật của hệ thống đó sẽ không được báo cho người lái.
- Bench không có ECU ABS và ECU túi khí. IPC không nhận được frame của các ECU này, nên một số đèn cảnh báo có thể sáng liên tục sau bulb check. Nếu gặp, nhóm ghi lại đúng như quan sát.

### Active Test trên bench
- Bench không có ECU động cơ hay ABS thật, nên app **phát thay** các frame mà những ECU đó gửi định kỳ.
- Khi mở màn hình **Active Test** lúc VCI đã kết nối, app tự gửi một lần chuỗi frame đánh thức cụm đồng hồ. Muốn gửi lại thì thoát ra rồi mở lại Active Test.
- Bấm một icon thì app gửi **frame ON lặp mỗi 10 ms**. Bấm lại thì app vẫn gửi **frame OFF mỗi 10 ms** để giữ đèn tắt.
- Với xi-nhan và hazard trên CAN 0x3B2, nội dung frame đổi luân phiên giữa frame ON và frame OFF mỗi **500 ms**, trong khi frame vẫn gửi mỗi 10 ms. Nhịp này ứng với 60 lần nháy mỗi phút, nằm ở biên dưới của khoảng 90 ± 30 lần/phút quy định cho đèn báo rẽ.
- Cần số trên CAN 0x171 được gửi lặp mỗi 100 ms. Nút điều hướng trên CAN 0x081 gửi một frame PRESS, sau 100 ms gửi frame RELEASE gồm toàn byte 00.
- Mọi frame Active Test, kể cả từng frame 0x171, đều hiện trong Raw Monitor ở bộ lọc **▲ REQUEST**.

### Đọc Raw Monitor
- Cột **DELAY** là thời gian tính từ frame trước có cùng CAN ID và cùng chiều. Với một luồng lặp, DELAY chính là chu kỳ gửi.
- FRAMES, RATE và UNIQUE IDs tính trên các frame đang hiển thị theo bộ lọc, kể từ lần **CLEAR** gần nhất. RATE là số frame mỗi giây, lấy trung bình trong 2 s gần nhất.
- **PAUSE** chỉ dừng màn hình để đọc, app vẫn gửi frame. **EXPORT .CSV** xuất danh sách đang hiển thị theo bộ lọc, tối đa 50.000 frame gần nhất, vào thư mục Download của máy tính bảng (thông báo ghi Saved to Downloads).
- Trong file CSV, cột SOURCE cho biết nguồn của frame: dòng do Active Test gửi có SOURCE là active_test, dòng gửi từ FRAME COMPOSER có SOURCE là manual.

### Bit-field
- Một byte có 8 bit, đánh số từ bit 0 đến bit 7. Mỗi bit có thể là một cờ bật/tắt. Ví dụ 0x21 viết ở dạng nhị phân là 0010 0001, nghĩa là bit 5 và bit 0 đang bật.
- Đèn Check Engine dùng CAN 0x421. Frame ON là 0C 4A 06 12 00 50 00 02, frame OFF là 00 4A 06 12 00 50 00 02. Chỉ **B0** thay đổi, cụ thể là bit 2 và bit 3.
- Tín hiệu cửa nằm trong CAN 0x3B3. Frame nền khi mọi cửa đóng là 44 88 C0 0C E6 00 00 00.
- Cần số dùng CAN 0x171, B0 luôn là 36. Vị trí số nằm ở **B1**: P là 00, R là 20, N là 40, D là 60, S là 80.
- Nút điều hướng dùng CAN 0x081. Mỗi nút ứng với một bit: bit 0 là DOWN, bit 1 là LEFT, bit 2 là RIGHT, bit 3 là UP, bit 4 là OK. Bit này được đặt ở **cả B0 và B2**.

### Frame gộp
- Nhiều tín hiệu cùng một CAN ID được gửi chung trong **một frame**. App lấy frame OFF của tín hiệu bật sớm nhất làm nền, rồi ghi đè các bit khác nhau giữa frame ON và frame OFF của từng tín hiệu đang bật. Với hai đèn ESP, ABS trên 0x416 và các chip cửa trên 0x3B3, kết quả giống phép OR từng byte. Với một số ID khác, ví dụ 0x3C3, kết quả có thể khác phép OR.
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
- B6, B7 của frame nền 0x3B3 và ảnh chụp Raw Monitor ở Bước 7.$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND step_order = 2 AND instruction = $md$### Chuẩn đầu ra: CĐR1.8, CĐR2.2, CĐR3.1, CĐR5.3
### Các bước
1. Kiểm tra bench theo checklist an toàn: dây đỏ ở cọc +, dây đen ở cọc −, giắc chắc. Cấp nguồn bench, đọc điện áp trên màn hình nguồn. Phân vai: một người thao tác, một người quan sát IPC, một người ghi bảng.
2. Bật chìa khóa **ON**. Đúng lúc xoay chìa, người quan sát nhìn IPC và bấm giờ thời gian sáng của từng đèn. Ghi những đèn sáng lên rồi tự tắt (bulb check) và những đèn sáng liên tục.
3. Cắm cáp USB OTG nối VCI, bấm **Connect** cạnh ô trạng thái VCI trên thanh tiêu đề, cho phép quyền USB nếu Android hỏi, kiểm tra **Settings → CAN Bus Speed** là 500 kbps. Khi VCI đã kết nối, mở **Active Test**: app tự gửi chuỗi frame đánh thức cụm đồng hồ.
4. Bấm icon **Cluster wake-up** (biểu tượng nút nguồn ON/OFF) một lần, ghi trạng thái IPC. Bấm **lần nữa để tắt** icon này; icon phải trở lại mờ. Ghi trạng thái IPC sau khi tắt. Frame OFF của icon này là 10 88 00 00 E6 00 03 38, có B0 báo khóa ở LOCK, nên IPC có thể tối đi; IPC sẽ nhận lại trạng thái ON ở Bước 6.
5. Mở **Raw Monitor**, chọn bộ lọc **▲ REQUEST**, bấm **CLEAR**.
6. Quay lại Active Test, bật rồi tắt chip **Driver door**. App chuyển 0x3B3 về frame nền 44 88 C0 0C E6 00 00 00, tức tất cả cửa đóng, và gửi frame này mỗi 10 ms.
7. Mở lại **Raw Monitor** ở bộ lọc ▲ REQUEST, xác nhận dòng 0x3B3 mới nhất là 44 88 C0 0C E6 00 00 00. Ghi B6, B7 của frame nền rồi bấm **Take screenshot**.

### Lưu ý
- Cluster wake-up và Lights on gửi chung CAN 0x3B3 với tín hiệu cửa. Giữ hai icon này ở trạng thái tắt trong các bước có giải mã cửa. Nếu lỡ bật, tắt nó đi rồi bật, tắt lại một chip cửa.
- Mỗi lần mở lại màn hình Active Test khi VCI đang Online, app gửi lại chuỗi đánh thức một lần. Raw Monitor có thể hiện thêm vài dòng lẻ, ví dụ 0x3B3 = 40 88 00 12 E6 00 03 3A. Bỏ qua các dòng này.

### Kết quả cần ghi
- Danh sách đèn sáng khi bulb check và thời gian sáng của từng đèn; trạng thái IPC khi bật và sau khi tắt icon Cluster wake-up.
- B6, B7 của frame nền 0x3B3 và ảnh chụp Raw Monitor ở Bước 7.$md$;
-- LAB-02 step_order 3: hint
UPDATE public.lab_steps SET hint = $md$Bằng chứng chỉ đếm số lần BẬT icon, cần ít nhất 10 lần. Bật lần lượt đủ 10 đèn, mỗi đèn ít nhất một lần. Frame của đèn sương mù, xi nhan và cửa lấy từ cấu hình app; nếu IPC không phản ứng thì ghi đúng hiện tượng quan sát được và báo GV, chưa kết luận IPC hỏng.$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND step_order = 3 AND hint = $md$Bằng chứng chỉ đếm số lần BẬT icon, cần ít nhất 10 lần. Bật lần lượt đủ 10 đèn, mỗi đèn ít nhất một lần.$md$;
-- LAB-02 step_order 4: instruction
UPDATE public.lab_steps SET instruction = $md$### Chuẩn đầu ra: CĐR1.9, CĐR2.3, CĐR4.2
### Các bước
1. Bật **Check Engine** (0x421). Raw Monitor chọn bộ lọc ▲ REQUEST, bấm **CLEAR**.
2. Trong panel bước chọn **5s** rồi bấm **Record 5 s**. Chờ panel báo đã ghi xong.
3. Bấm **PAUSE** trên Raw Monitor. Đọc cột **DELAY** của 0x421 ở 10 dòng liên tiếp; tính trung bình, giá trị nhỏ nhất, lớn nhất.
4. Khi màn hình còn đang PAUSE, bấm **EXPORT .CSV**. Trong tệp, đếm số dòng 0x421 trong 5 s liên tiếp (lọc cột ADDRESS, xem cột TIMESTAMP_MS). Có thể đếm sau buổi trên máy tính.
5. Bấm **RESUME**. Tắt Check Engine; xác nhận 0x421 vẫn được gửi nhưng là frame OFF.

### Kết quả cần ghi
- Bảng 10 giá trị DELAY (ms), trung bình, sai lệch so với 10 ms danh định; đồ thị DELAY theo lần đo.
- Số dòng 0x421 trong 5 s đếm trong CSV, so với số lý thuyết (500). Con số panel báo sau khi Record là tổng mọi CAN ID, cả TX lẫn RX, nên không dùng con số đó.$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND step_order = 4 AND instruction = $md$### Chuẩn đầu ra: CĐR1.9, CĐR2.3, CĐR4.2
### Các bước
1. Bật **Check Engine** (0x421). Raw Monitor chọn bộ lọc ▲ REQUEST, bấm **CLEAR**.
2. Trong panel bước chọn **5s** rồi bấm **Record 5 s**. Chờ panel báo đã ghi xong.
3. Bấm **PAUSE** trên Raw Monitor. Đọc cột **DELAY** của 0x421 ở 10 dòng liên tiếp; tính trung bình, giá trị nhỏ nhất, lớn nhất.
4. Khi màn hình còn đang PAUSE, bấm **EXPORT .CSV**. Trong file, đếm số dòng 0x421 trong 5 s liên tiếp (lọc cột ADDRESS, xem cột TIMESTAMP_MS). Có thể đếm sau buổi trên máy tính.
5. Bấm **RESUME**. Tắt Check Engine; xác nhận 0x421 vẫn được gửi nhưng là frame OFF.

### Kết quả cần ghi
- Bảng 10 giá trị DELAY (ms), trung bình, sai lệch so với 10 ms danh định; đồ thị DELAY theo lần đo.
- Số dòng 0x421 trong 5 s đếm trong CSV, so với số lý thuyết (500). Con số panel báo sau khi Record là tổng mọi CAN ID, cả TX lẫn RX, nên không dùng con số đó.$md$;
-- LAB-02 step_order 5: instruction
UPDATE public.lab_steps SET instruction = $md$### Chuẩn đầu ra: CĐR1.9, CĐR1.10
### Các bước
1. Kiểm tra icon **Cluster wake-up** và **Lights on** đang tắt (mờ), vì hai icon này dùng chung 0x3B3 với tín hiệu cửa.
2. Tắt hết đèn. Từ frame ON của ESP và ABS đã ghi ở bước kiểm tra 10 đèn, dự đoán trên giấy frame 0x416 khi bật cả hai. Bật **ESP**, rồi bật thêm **ABS**, đọc 0x416 và so với dự đoán. Tắt cả hai.
3. Lần lượt bật từng nút cửa (**Driver door, Passenger door, Rear left door, Rear right door**), mỗi lần 1 cửa; ghi B6, B7 của 0x3B3 so với frame nền.
4. Trên giấy **dự đoán** frame khi Driver door và Passenger door cùng mở, rồi khi cả 4 cửa cùng mở. Bật để kiểm chứng.
5. Tắt hết cửa, xác nhận 0x3B3 trở về frame nền 44 88 C0 0C E6 00 00 00.

### Kết quả cần ghi
- Bảng cửa: B6 (hex, nhị phân) | B7 (hex, nhị phân) | bit bật | hiển thị trên IPC.
- Frame dự đoán và frame đo được cho ESP+ABS, 2 cửa, 4 cửa; đúng/sai, giải thích.
- Bit nào xuất hiện ở mọi cửa? Nhóm đoán ý nghĩa của bit đó.$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND step_order = 5 AND instruction = $md$### Chuẩn đầu ra: CĐR1.9, CĐR1.10
### Các bước
1. Kiểm tra icon **Cluster wake-up** và **Lights on** đang tắt (mờ), vì hai icon này dùng chung 0x3B3 với tín hiệu cửa.
2. Tắt hết đèn. Từ frame ON của ESP và ABS đã ghi ở bước kiểm tra 10 đèn, dự đoán trên giấy frame 0x416 khi bật cả hai. Bật **ESP**, rồi bật thêm **ABS**, đọc 0x416 và so với dự đoán. Tắt cả hai.
3. Lần lượt bật từng chip cửa (**Driver door, Passenger door, Rear left door, Rear right door**), mỗi lần 1 cửa; ghi B6, B7 của 0x3B3 so với frame nền.
4. Trên giấy **dự đoán** frame khi Driver door và Passenger door cùng mở, rồi khi cả 4 cửa cùng mở. Bật để kiểm chứng.
5. Tắt hết cửa, xác nhận 0x3B3 trở về frame nền 44 88 C0 0C E6 00 00 00.

### Kết quả cần ghi
- Bảng cửa: B6 (hex, nhị phân) | B7 (hex, nhị phân) | bit bật | hiển thị trên IPC.
- Frame dự đoán và frame đo được cho ESP+ABS, 2 cửa, 4 cửa; đúng/sai, giải thích.
- Bit nào xuất hiện ở mọi cửa? Nhóm đoán ý nghĩa của bit đó.$md$;
-- LAB-02 step_order 6: title
UPDATE public.lab_steps SET title = $md$Xi nhan và hazard: đo chu kỳ nháy$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND step_order = 6 AND title = $md$Xi-nhan và hazard: đo chu kỳ nháy$md$;
-- LAB-02 step_order 6: instruction
UPDATE public.lab_steps SET instruction = $md$### Chuẩn đầu ra: CĐR1.9, CĐR2.3
### Các bước
1. Raw Monitor chọn bộ lọc ▲ REQUEST, bấm **CLEAR**. Bật **Left turn signal**. Trong panel bước chọn **10s** rồi bấm **Record 10 s**.
2. Trong Raw Monitor theo dõi 0x3B2: frame gửi dày (DELAY ≈ 10 ms) nhưng nội dung đổi qua lại giữa 2 giá trị.
3. Ghi xong thì bấm ngay **PAUSE** rồi **EXPORT .CSV**. Từ cột TIMESTAMP_MS, lấy 5 khoảng thời gian liên tiếp giữa hai lần nội dung 0x3B2 đổi; mỗi khoảng là một lần sáng hoặc một lần tắt. Phần tính trong CSV có thể làm sau buổi.
4. Bấm **RESUME**, tắt xi nhan trái. Bật lần lượt **Right turn signal** và **Hazard lights**, mỗi loại ghi nội dung 0x3B2 lúc đèn sáng rồi tắt. Không cần đo thời gian cho hai loại này.

### Lưu ý
- Bộ đệm Raw Monitor chỉ giữ 50.000 frame gần nhất. Các luồng frame OFF của những đèn đã dùng vẫn chạy, nên bộ đệm có thể chỉ còn khoảng một phút gần nhất. Phải xuất CSV ngay sau khi ghi.

### Kết quả cần ghi
- Bảng 5 khoảng đổi trạng thái của xi nhan trái (ms), trung bình, sai số so với 500 ms.
- Tần số nháy, tính bằng 60.000 / (2 × Δt TB) lần/phút với Δt TB tính bằng ms. Nội dung 0x3B2 lúc đèn sáng của trái, phải, hazard; byte nào khác nhau.$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND step_order = 6 AND instruction = $md$### Chuẩn đầu ra: CĐR1.9, CĐR2.3
### Các bước
1. Raw Monitor chọn bộ lọc ▲ REQUEST, bấm **CLEAR**. Bật **Left turn signal**. Trong panel chọn **10s** rồi bấm **Record 10 s**.
2. Trong Raw Monitor theo dõi 0x3B2: frame gửi dày (DELAY ≈ 10 ms) nhưng nội dung đổi qua lại giữa 2 giá trị.
3. Ghi xong thì bấm ngay **PAUSE** rồi **EXPORT .CSV**. Từ cột TIMESTAMP_MS, lấy 5 khoảng thời gian liên tiếp giữa hai lần nội dung 0x3B2 đổi; mỗi khoảng là một lần sáng hoặc một lần tắt. Phần tính trong CSV có thể làm sau buổi.
4. Bấm **RESUME**, tắt xi-nhan trái. Bật lần lượt **Right turn signal** và **Hazard lights**, mỗi loại ghi nội dung 0x3B2 lúc đèn sáng rồi tắt. Không cần đo thời gian cho hai loại này.

### Lưu ý
- Bộ đệm Raw Monitor chỉ giữ 50.000 frame gần nhất. Các luồng frame OFF của những đèn đã dùng vẫn chạy, nên bộ đệm có thể chỉ còn khoảng một phút gần nhất. Phải xuất CSV ngay sau khi ghi.

### Kết quả cần ghi
- Bảng 5 khoảng đổi trạng thái của xi-nhan trái (ms), trung bình, sai số so với 500 ms.
- Tần số nháy, tính bằng 60.000 / (2 × Δt TB) lần/phút với Δt TB tính bằng ms. Nội dung 0x3B2 lúc đèn sáng của trái, phải, hazard; byte nào khác nhau.$md$;
-- LAB-02 step_order 7: instruction
UPDATE public.lab_steps SET instruction = $md$### Chuẩn đầu ra: CĐR1.9, CĐR1.10, CĐR2.1
### Các bước
1. Chạm lần lượt vào **P, R, N, D, S** trên dải chữ PRNDS ở giữa, phía dưới ảnh cụm đồng hồ. Vùng chạm không có viền nên chạm đúng vào chữ. Ghi frame 0x171, đổi B1 sang nhị phân, tìm quy luật.
2. Để cần số ở D. Bấm **PAUSE** trên Raw Monitor, đọc cột **DELAY** của 5 dòng 0x171 liên tiếp để có chu kỳ gửi, rồi bấm **RESUME**.
3. Bấm **DOWN, LEFT, RIGHT, OK** (chưa bấm UP). Các phím này nằm ở phần bên trái ảnh cụm đồng hồ, vùng chạm cũng không có viền. Ghi frame PRESS 0x081 của từng nút và DELAY của dòng RELEASE ngay sau đó.
4. Từ quy luật bit, **dự đoán frame PRESS của UP**.
5. Mở tab **SEND** của Raw Monitor. Trong khung **FRAME COMPOSER** nhập CAN ID (hex) là 081, Data là frame UP dự đoán, rồi bấm **SEND ONCE**; ngay sau đó gửi 1 lần frame RELEASE (00 00 00 00 00 00 00 00). Menu IPC có chuyển như khi bấm UP không?
6. Bấm UP trong Active Test, so frame app gửi với frame dự đoán.

### Lưu ý
- Luồng 0x171 chạy liên tục mỗi 100 ms. Tắt các icon đèn không dừng được luồng này. Các luồng phát vẫn chạy khi đổi qua lại giữa Active Test và Raw Monitor; chúng dừng khi rút cáp OTG hoặc vào màn hình OBD-II. Trong bài này không dùng OBD-II.

### Kết quả cần ghi
- Bảng số: số | frame 0x171 | B1 (hex, nhị phân) | hiển thị. Chu kỳ gửi 0x171 đọc ở cột DELAY.
- Bảng nút: nút | frame PRESS | bit bật. Khoảng PRESS → RELEASE. Frame UP dự đoán và kết quả kiểm chứng.$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND step_order = 7 AND instruction = $md$### Chuẩn đầu ra: CĐR1.9, CĐR1.10, CĐR2.1
### Các bước
1. Chạm lần lượt vào **P, R, N, D, S** trên dải chữ PRNDS ở giữa, phía dưới ảnh cụm đồng hồ. Vùng chạm không có viền nên chạm đúng vào chữ. Ghi frame 0x171, đổi B1 sang nhị phân, tìm quy luật.
2. Để cần số ở D. Bấm **PAUSE** trên Raw Monitor, đọc cột **DELAY** của 5 dòng 0x171 liên tiếp để có chu kỳ gửi, rồi bấm **RESUME**.
3. Bấm **DOWN, LEFT, RIGHT, OK** (chưa bấm UP). Các phím này nằm ở phần bên trái ảnh cụm đồng hồ, vùng chạm cũng không có viền. Ghi frame PRESS 0x081 của từng nút và DELAY của dòng RELEASE ngay sau đó.
4. Từ quy luật bit, **dự đoán frame PRESS của UP**.
5. Mở tab **SEND** của Raw Monitor, khung **FRAME COMPOSER**: ID 081, Data = frame UP dự đoán, bấm **SEND ONCE**; ngay sau đó gửi 1 lần frame RELEASE (00 00 00 00 00 00 00 00). Menu IPC có chuyển như khi bấm UP không?
6. Bấm UP trong Active Test, so frame app gửi với frame dự đoán.

### Lưu ý
- Luồng 0x171 chạy liên tục mỗi 100 ms. Tắt các icon đèn không dừng được luồng này. Các luồng phát chỉ dừng khi rút cáp OTG hoặc khi vào màn hình OBD-II; trong bài này không dùng OBD-II.

### Kết quả cần ghi
- Bảng số: số | frame 0x171 | B1 (hex, nhị phân) | hiển thị. Chu kỳ gửi 0x171 đọc ở cột DELAY.
- Bảng nút: nút | frame PRESS | bit bật. Khoảng PRESS → RELEASE. Frame UP dự đoán và kết quả kiểm chứng.$md$;
-- LAB-02 step_order 8: instruction
UPDATE public.lab_steps SET instruction = $md$### Chuẩn đầu ra: CĐR1.10, CĐR2.2, CĐR5.3
### Các bước
1. Kiểm tra icon Cluster wake-up và Lights on đang tắt. Bật rồi tắt nút **Driver door** để app đang gửi frame nền 0x3B3 mỗi 10 ms.
2. Raw Monitor chọn bộ lọc ▲ REQUEST, bấm **CLEAR**.
3. Mở tab **SEND**. Trong khung **FRAME COMPOSER** nhập CAN ID (hex) là 3B3, Data là 44 88 C0 0C E6 00 00 11 (cửa tài mở), Interval (ms) là 100, rồi bấm **REPEAT**.
4. Quan sát cảnh báo cửa trên IPC: ổn định hay chập chờn? Ở tab MONITOR, 0x3B3 xen kẽ những nội dung nào? Chuyển nhanh sang bộ lọc ▼ RESPONSE xem BCM có gửi 0x3B3 không, ghi nội dung nếu có, rồi quay lại ▲ REQUEST.
5. Để hai nguồn cùng chạy ít nhất 10 s. Ở tab MONITOR bấm **PAUSE**, bấm **Take screenshot** khi thấy hai nội dung 0x3B3 xen kẽ, rồi bấm **EXPORT .CSV**.
6. Quay lại khung FRAME COMPOSER, bấm **STOP**. Ở tab MONITOR bấm **RESUME**.
7. Trong tệp CSV, lọc ADDRESS là 3B3 rồi tách hai nguồn theo cột SOURCE: dòng của Active Test có SOURCE là active_test, dòng của FRAME COMPOSER có SOURCE là manual. Đếm số dòng của mỗi nguồn trong 10 s liên tiếp theo TIMESTAMP_MS. Chu kỳ của mỗi nguồn = 10.000 / số dòng của nguồn đó trong 10 s (ms). Phần đếm này có thể làm sau buổi.

### Kết quả cần ghi
- Ảnh chụp màn hình Raw Monitor lúc hai nội dung 0x3B3 xen kẽ.
- Từ tệp CSV: số dòng 0x3B3 của mỗi nguồn trong 10 s liên tiếp, chu kỳ suy ra và tỷ lệ phần trăm.
- Giải thích hiện tượng; liên hệ lỗi trên xe thật khi lắp thêm thiết bị gửi frame.$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND step_order = 8 AND instruction = $md$### Chuẩn đầu ra: CĐR1.10, CĐR2.2, CĐR5.3
### Các bước
1. Kiểm tra icon Cluster wake-up và Lights on đang tắt. Bật rồi tắt chip **Driver door** để app đang gửi frame nền 0x3B3 mỗi 10 ms.
2. Raw Monitor chọn bộ lọc ▲ REQUEST, bấm **CLEAR**.
3. Mở tab **SEND**, khung **FRAME COMPOSER**: ID 3B3, Data = 44 88 C0 0C E6 00 00 11 (cửa tài mở), Interval (ms) = 100, bấm **REPEAT**.
4. Quan sát cảnh báo cửa trên IPC: ổn định hay chập chờn? Ở tab MONITOR, 0x3B3 xen kẽ những nội dung nào? Chuyển nhanh sang bộ lọc ▼ RESPONSE xem BCM có gửi 0x3B3 không, ghi nội dung nếu có, rồi quay lại ▲ REQUEST.
5. Để hai nguồn cùng chạy ít nhất 10 s. Ở tab MONITOR bấm **PAUSE**, bấm **Take screenshot** khi thấy hai nội dung 0x3B3 xen kẽ, rồi bấm **EXPORT .CSV**.
6. Quay lại khung FRAME COMPOSER, bấm **STOP**. Ở tab MONITOR bấm **RESUME**.
7. Trong file CSV, lọc ADDRESS là 3B3 rồi tách hai nguồn theo cột SOURCE: dòng của Active Test có SOURCE là active_test, dòng của FRAME COMPOSER có SOURCE là manual. Đếm số dòng của mỗi nguồn trong 10 s liên tiếp theo TIMESTAMP_MS. Chu kỳ của mỗi nguồn = 10.000 / số dòng của nguồn đó trong 10 s (ms). Phần đếm này có thể làm sau buổi.

### Kết quả cần ghi
- Ảnh chụp màn hình Raw Monitor lúc hai nội dung 0x3B3 xen kẽ.
- Từ file CSV: số dòng 0x3B3 của mỗi nguồn trong 10 s liên tiếp, chu kỳ suy ra và tỷ lệ phần trăm.
- Giải thích hiện tượng; liên hệ lỗi trên xe thật khi lắp thêm thiết bị gửi frame.$md$;
-- LAB-02 step_order 9: instruction
UPDATE public.lab_steps SET instruction = $md$### Chuẩn đầu ra: CĐR4.1, CĐR4.3, CĐR5.1, CĐR5.2
### Các bước
1. Tắt mọi icon và nút cửa trong Active Test. Xác nhận IPC không còn đèn cảnh báo nào do app bật; bấm **Take screenshot** màn hình Active Test.
2. Kiểm tra các tệp CSV đã xuất ở bước đo chu kỳ, bước xi nhan và bước hai nguồn có trong thư mục Download của máy tính bảng (thông báo ghi Saved to Downloads). Không cần xuất thêm.
3. Chìa khóa OFF, rút cáp USB OTG, ngắt nguồn bench, dọn bàn theo 5S.

### Lưu ý
- Sau khi tắt icon, app vẫn gửi frame OFF mỗi 10 ms, và luồng cần số 0x171 vẫn chạy mỗi 100 ms. Các luồng phát vẫn chạy khi đổi qua lại giữa Active Test và Raw Monitor; chúng dừng khi rút cáp OTG hoặc vào màn hình OBD-II. Trong bài này không dùng OBD-II.

### Kết quả cần ghi
- Kết luận: các đèn và tín hiệu đã kiểm tra Đạt / Không đạt; tình trạng IPC.
- Nếu một đèn không sáng khi Active Test: lỗi nghi ở đâu?$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND step_order = 9 AND instruction = $md$### Chuẩn đầu ra: CĐR4.1, CĐR4.3, CĐR5.1, CĐR5.2
### Các bước
1. Tắt mọi icon và chip cửa trong Active Test. Xác nhận IPC không còn đèn cảnh báo nào do app bật; bấm **Take screenshot** màn hình Active Test.
2. Kiểm tra các file CSV đã xuất ở bước đo chu kỳ, bước xi-nhan và bước hai nguồn có trong thư mục Download của máy tính bảng (thông báo ghi Saved to Downloads). Không cần xuất thêm.
3. Chìa khóa OFF, rút cáp USB OTG, ngắt nguồn bench, dọn bàn theo 5S.

### Lưu ý
- Sau khi tắt icon, app vẫn gửi frame OFF mỗi 10 ms, và luồng cần số 0x171 vẫn chạy mỗi 100 ms. Các luồng phát chỉ dừng khi rút cáp OTG hoặc khi vào màn hình OBD-II; trong bài này không dùng OBD-II.

### Kết quả cần ghi
- Kết luận: các đèn và tín hiệu đã kiểm tra Đạt / Không đạt; tình trạng IPC.
- Nếu một đèn không sáng khi Active Test: lỗi nghi ở đâu?$md$;
-- LAB-02 pre_lab #3: question_text
UPDATE public.lab_questions SET question_text = $md$Bulb check khi bật chìa khóa ON có mục đích gì trong bảo dưỡng?$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND phase = 'pre_lab' AND question_order = 3 AND question_text = $md$Bulb check khi bật khóa ON có mục đích gì trong bảo dưỡng?$md$;
-- LAB-02 pre_lab #11: question_text
UPDATE public.lab_questions SET question_text = $md$Khi xi nhan đang bật trong Active Test, điều gì thay đổi theo nhịp 500 ms?$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND phase = 'pre_lab' AND question_order = 11 AND question_text = $md$Khi xi-nhan đang bật trong Active Test, điều gì thay đổi theo nhịp 500 ms?$md$;
-- LAB-02 pre_lab #11: options A,C  (đáp án vẫn là C, NỘI DUNG PHƯƠNG ÁN ĐÚNG CÓ ĐỔI)
UPDATE public.lab_questions SET options = $md${"A": "CAN ID của frame xi nhan", "B": "Chu kỳ gửi frame, từ 10 ms lên 500 ms", "C": "Nội dung bit xi nhan, luân phiên sáng và tắt", "D": "Tốc độ bus, luân phiên 500 kbps và 125 kbps"}$md$::jsonb
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND phase = 'pre_lab' AND question_order = 11 AND correct_answer = 'C' AND options = $md${"A": "CAN ID của frame xi-nhan", "B": "Chu kỳ gửi frame, từ 10 ms lên 500 ms", "C": "Nội dung bit xi-nhan, luân phiên sáng và tắt", "D": "Tốc độ bus, luân phiên 500 kbps và 125 kbps"}$md$::jsonb;
-- LAB-02 pre_lab #16: options B,C  (đáp án vẫn là C, NỘI DUNG PHƯƠNG ÁN ĐÚNG CÓ ĐỔI)
UPDATE public.lab_questions SET options = $md${"A": "Check Engine, Túi khí, Áp suất lốp", "B": "Xi nhan trái, Xi nhan phải, Hazard", "C": "ESP, ABS, Traction control", "D": "Cảnh báo phanh, Đèn pha, Sương mù"}$md$::jsonb
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND phase = 'pre_lab' AND question_order = 16 AND correct_answer = 'C' AND options = $md${"A": "Check Engine, Túi khí, Áp suất lốp", "B": "Xi-nhan trái, Xi-nhan phải, Hazard", "C": "ESP, ABS, Cảnh báo chống trơn trượt", "D": "Cảnh báo phanh, Đèn pha, Sương mù"}$md$::jsonb;
-- LAB-02 pre_lab #16: hint
UPDATE public.lab_questions SET hint = $md$0x416 chứa ESP (B5), ABS (B6) và Traction control (B5).$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND phase = 'pre_lab' AND question_order = 16 AND hint = $md$0x416 chứa ESP (B5), ABS (B6) và Cảnh báo chống trơn trượt (B5).$md$;
-- LAB-02 pre_lab #17: question_text
UPDATE public.lab_questions SET question_text = $md$Khi bật chìa khóa ON, một đèn cảnh báo sáng trong bulb check nhưng vẫn sáng mãi sau đó. Điều này cho biết gì?$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND phase = 'pre_lab' AND question_order = 17 AND question_text = $md$Khi bật khóa ON, một đèn cảnh báo sáng trong bulb check nhưng vẫn sáng mãi sau đó. Điều này cho biết gì?$md$;
-- LAB-02 pre_lab #25: question_text
UPDATE public.lab_questions SET question_text = $md$Trên 0x416, Đèn báo ESP ghi B5 = 0x50, Traction control ghi B5 = 0xE3 (OFF của cả hai là 0x00). Bật cả hai, B5 của frame gộp bằng bao nhiêu?$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND phase = 'pre_lab' AND question_order = 25 AND question_text = $md$Trên 0x416, Đèn báo ESP ghi B5 = 0x50, Cảnh báo chống trơn trượt ghi B5 = 0xE3 (OFF của cả hai là 0x00). Bật cả hai, B5 của frame gộp bằng bao nhiêu?$md$;
-- LAB-02 pre_lab #34: question_text
UPDATE public.lab_questions SET question_text = $md$Icon Cluster wake-up và icon Lights on cũng gửi trên CAN 0x3B3. Vì sao phải để hai icon này tắt khi giải mã tín hiệu cửa?$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND phase = 'pre_lab' AND question_order = 34 AND question_text = $md$Icon Bật tắt taplo và icon Đèn ban ngày cũng gửi trên CAN 0x3B3. Vì sao phải để hai icon này tắt khi giải mã tín hiệu cửa?$md$;
-- LAB-02 pre_lab #34: options D  (đáp án B không đổi nội dung)
UPDATE public.lab_questions SET options = $md${"A": "Vì hai icon này làm VCI đổi tốc độ CAN", "B": "Vì chúng làm frame 0x3B3 khác frame nền cửa 44 88 C0 0C E6 00 00 00, byte đọc được không còn khớp bảng cửa", "C": "Vì IPC sẽ tắt hẳn khi hai icon cùng bật", "D": "Vì app khóa các nút cửa khi Cluster wake-up đang bật"}$md$::jsonb
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND phase = 'pre_lab' AND question_order = 34 AND correct_answer = 'B' AND options = $md${"A": "Vì hai icon này làm VCI đổi tốc độ CAN", "B": "Vì chúng làm frame 0x3B3 khác frame nền cửa 44 88 C0 0C E6 00 00 00, byte đọc được không còn khớp bảng cửa", "C": "Vì IPC sẽ tắt hẳn khi hai icon cùng bật", "D": "Vì app khóa các chip cửa khi taplo đang bật"}$md$::jsonb;
-- LAB-02 pre_lab #34: hint
UPDATE public.lab_questions SET hint = $md$Ví dụ Cluster wake-up đang bật rồi bật nút Driver door: app gửi 40 88 00 12 E6 00 03 3B thay vì 44 88 C0 0C E6 00 00 11.$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND phase = 'pre_lab' AND question_order = 34 AND hint = $md$Ví dụ taplo đang bật rồi bật chip Driver door: app gửi 40 88 00 12 E6 00 03 3B thay vì 44 88 C0 0C E6 00 00 11.$md$;
-- LAB-02 pre_lab #37: options B,D  (đáp án vẫn là D, NỘI DUNG PHƯƠNG ÁN ĐÚNG CÓ ĐỔI)
UPDATE public.lab_questions SET options = $md${"A": "Đổi tốc độ CAN của app sang 125 kbps", "B": "Bấm Cluster wake-up để bật lại icon này", "C": "Gửi lặp frame 0x3B3 tùy ý bằng FRAME COMPOSER", "D": "Bật rồi tắt 1 nút cửa để app đặt frame nền cửa cho 0x3B3"}$md$::jsonb
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND phase = 'pre_lab' AND question_order = 37 AND correct_answer = 'D' AND options = $md${"A": "Đổi tốc độ CAN của app sang 125 kbps", "B": "Bấm Bật tắt taplo để bật lại icon này", "C": "Gửi lặp frame 0x3B3 tùy ý bằng FRAME COMPOSER", "D": "Bật rồi tắt 1 chip cửa để app đặt frame nền cửa cho 0x3B3"}$md$::jsonb;
-- LAB-02 pre_lab #37: hint
UPDATE public.lab_questions SET hint = $md$Bật/tắt 1 nút cửa để app đặt frame nền cửa 44 88 C0 0C E6 00 00 00 cho 0x3B3. Bật lại Cluster wake-up thì frame còn lệch hơn.$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND phase = 'pre_lab' AND question_order = 37 AND hint = $md$Bật/tắt 1 chip cửa để app đặt frame nền cửa 44 88 C0 0C E6 00 00 00 cho 0x3B3. Bật lại taplo thì frame còn lệch hơn.$md$;
-- LAB-02 pre_lab #38: hint
UPDATE public.lab_questions SET hint = $md$Kiểm tra an toàn trước, rồi bật chìa khóa, kết nối VCI và mở Active Test để app gửi chuỗi đánh thức.$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND phase = 'pre_lab' AND question_order = 38 AND hint = $md$Kiểm tra an toàn trước, rồi bật khóa, kết nối VCI và mở Active Test để app gửi chuỗi đánh thức.$md$;
-- LAB-02 pre_lab #40: question_text
UPDATE public.lab_questions SET question_text = $md$Raw Monitor đang chọn bộ lọc ▲ REQUEST, nhóm bấm EXPORT .CSV. Tệp CSV chứa những frame nào?$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND phase = 'pre_lab' AND question_order = 40 AND question_text = $md$Raw Monitor đang chọn bộ lọc ▲ REQUEST, nhóm bấm EXPORT .CSV. File CSV chứa những frame nào?$md$;
-- LAB-02 post_lab #3: question_text
UPDATE public.lab_questions SET question_text = $md$Xi nhan trái đang bật. Chu kỳ nháy quan sát được là bao nhiêu?$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND phase = 'post_lab' AND question_order = 3 AND question_text = $md$Xi-nhan trái đang bật. Chu kỳ nháy quan sát được là bao nhiêu?$md$;
-- LAB-02 post_lab #9: question_text
UPDATE public.lab_questions SET question_text = $md$Traction control ghi B5 = 0xE3 trên 0x416 (OFF là 0x00). Có bao nhiêu bit bằng 1 trong byte này?$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND phase = 'post_lab' AND question_order = 9 AND question_text = $md$Cảnh báo chống trơn trượt ghi B5 = 0xE3 trên 0x416 (OFF là 0x00). Có bao nhiêu bit bằng 1 trong byte này?$md$;
-- LAB-02 post_lab #12: question_text
UPDATE public.lab_questions SET question_text = $md$Chỉ bật Xi nhan trái. Trong Raw Monitor, frame 0x3B2 đổi luân phiên giữa hai nội dung nào?$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND phase = 'post_lab' AND question_order = 12 AND question_text = $md$Chỉ bật Xi-nhan trái. Trong Raw Monitor, frame 0x3B2 đổi luân phiên giữa hai nội dung nào?$md$;
-- LAB-02 post_lab #12: hint
UPDATE public.lab_questions SET hint = $md$Xi nhan trái: nửa sáng gửi frame ON 44 88 C0 0C 10 50 40 C0, nửa tắt gửi frame OFF toàn 00.$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND phase = 'post_lab' AND question_order = 12 AND hint = $md$Xi-nhan trái: nửa sáng gửi frame ON 44 88 C0 0C 10 50 40 C0, nửa tắt gửi frame OFF toàn 00.$md$;
-- LAB-02 post_lab #13: question_text
UPDATE public.lab_questions SET question_text = $md$Xi nhan nháy với nửa chu kỳ sáng 500 ms, frame gửi mỗi 10 ms. Trong một nửa chu kỳ sáng có khoảng bao nhiêu frame mang bit xi nhan?$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND phase = 'post_lab' AND question_order = 13 AND question_text = $md$Xi-nhan nháy với nửa chu kỳ sáng 500 ms, frame gửi mỗi 10 ms. Trong một nửa chu kỳ sáng có khoảng bao nhiêu frame mang bit xi-nhan?$md$;
-- LAB-02 post_lab #18: question_text
UPDATE public.lab_questions SET question_text = $md$Xi nhan trái đang nháy. Cột DELAY của 0x3B2 trong Raw Monitor hiển thị khoảng bao nhiêu?$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND phase = 'post_lab' AND question_order = 18 AND question_text = $md$Xi-nhan trái đang nháy. Cột DELAY của 0x3B2 trong Raw Monitor hiển thị khoảng bao nhiêu?$md$;
-- LAB-02 post_lab #22: question_text
UPDATE public.lab_questions SET question_text = $md$Xi nhan trái bật: app gửi 0x3B2 mỗi 10 ms. Trong bản ghi 10 giây, có khoảng bao nhiêu frame 0x3B2 chiều ▲ REQUEST?$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND phase = 'post_lab' AND question_order = 22 AND question_text = $md$Xi-nhan trái bật: app gửi 0x3B2 mỗi 10 ms. Trong bản ghi 10 giây, có khoảng bao nhiêu frame 0x3B2 chiều ▲ REQUEST?$md$;
-- LAB-02 post_lab #23: question_text
UPDATE public.lab_questions SET question_text = $md$Bấm nút Hill descent trong Active Test, app gửi 0x416 = 40 00 02 12 00 E3 80 02. Biết Traction control ON có B5 = E3, ABS ON có B6 = 80. Frame này là:$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND phase = 'post_lab' AND question_order = 23 AND question_text = $md$Bấm chip Hill descent trong Active Test, app gửi 0x416 = 40 00 02 12 00 E3 80 02. Biết Cảnh báo chống trơn trượt ON có B5 = E3, ABS ON có B6 = 80. Frame này là:$md$;
-- LAB-02 post_lab #23: hint
UPDATE public.lab_questions SET hint = $md$B5 từ Traction control, B6 từ ABS, các byte còn lại là frame nền 0x416.$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND phase = 'post_lab' AND question_order = 23 AND hint = $md$B5 từ Cảnh báo chống trơn trượt, B6 từ ABS, các byte còn lại là frame nền 0x416.$md$;
-- LAB-02 post_lab #35: options D  (đáp án B không đổi nội dung)
UPDATE public.lab_questions SET options = $md${"A": "Chung 0x416 với ABS, byte B6", "B": "Chung 0x3C3 với Cảnh báo phanh, byte B0", "C": "Chung 0x3C3 với Cảnh báo phanh, byte B2", "D": "Chung 0x3B2 với xi nhan trái, byte B0"}$md$::jsonb
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND phase = 'post_lab' AND question_order = 35 AND correct_answer = 'B' AND options = $md${"A": "Chung 0x416 với ABS, byte B6", "B": "Chung 0x3C3 với Cảnh báo phanh, byte B0", "C": "Chung 0x3C3 với Cảnh báo phanh, byte B2", "D": "Chung 0x3B2 với xi-nhan trái, byte B0"}$md$::jsonb;
-- LAB-02 post_lab #36: question_text
UPDATE public.lab_questions SET question_text = $md$Frame ON trên 0x3B2: xi nhan trái 44 88 C0 0C 10 50 40 C0, xi nhan phải 44 88 C0 0C 18 50 00 00, hazard 00 00 00 00 18 00 40 00. Nhận xét nào đúng về hazard?$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND phase = 'post_lab' AND question_order = 36 AND question_text = $md$Frame ON trên 0x3B2: xi-nhan trái 44 88 C0 0C 10 50 40 C0, xi-nhan phải 44 88 C0 0C 18 50 00 00, hazard 00 00 00 00 18 00 40 00. Nhận xét nào đúng về hazard?$md$;
-- LAB-02 post_lab #36: options A,C,D  (đáp án vẫn là D, NỘI DUNG PHƯƠNG ÁN ĐÚNG CÓ ĐỔI)
UPDATE public.lab_questions SET options = $md${"A": "Hazard giống hệt frame xi nhan trái", "B": "Hazard dùng một CAN ID khác 0x3B2", "C": "Hazard chỉ khác xi nhan phải ở B7", "D": "Hazard có B4 = 18 giống xi nhan phải và B6 = 40 giống xi nhan trái"}$md$::jsonb
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND phase = 'post_lab' AND question_order = 36 AND correct_answer = 'D' AND options = $md${"A": "Hazard giống hệt frame xi-nhan trái", "B": "Hazard dùng một CAN ID khác 0x3B2", "C": "Hazard chỉ khác xi-nhan phải ở B7", "D": "Hazard có B4 = 18 giống xi-nhan phải và B6 = 40 giống xi-nhan trái"}$md$::jsonb;
-- LAB-02 report #3: question_text
UPDATE public.lab_questions SET question_text = $md$Số liệu đo thời gian: chu kỳ gửi 0x421 (10 giá trị DELAY), chu kỳ nháy xi nhan trái (5 lần đo), chu kỳ gửi 0x171 (đọc ở cột DELAY). Tính trung bình, sai số so với giá trị danh định và giải thích nguyên nhân sai lệch. (CĐR01, CĐR02)$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND phase = 'report' AND question_order = 3 AND question_text = $md$Số liệu đo thời gian: chu kỳ gửi 0x421 (10 giá trị DELAY), chu kỳ nháy xi-nhan trái (5 lần đo), chu kỳ gửi 0x171 (đọc ở cột DELAY). Tính trung bình, sai số so với giá trị danh định và giải thích nguyên nhân sai lệch. (CĐR01, CĐR02)$md$;

-- ═══ LAB-03 ═══
-- LAB-03 labs.title
UPDATE public.labs SET title = $md$Kiểm tra và hiệu chuẩn đồng hồ vòng tua, tốc độ, nhiệt độ$md$, updated_at = now()
WHERE code = 'LAB-03' AND title = $md$Kiểm tra & hiệu chuẩn đồng hồ RPM / tốc độ / nhiệt độ$md$;
-- LAB-03 labs.description
UPDATE public.labs SET description = $md$### Chuẩn đầu ra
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

Thời lượng tính cho một nhóm trên một bench. Mỗi nhóm dùng một bench; lớp có nhiều nhóm mà chỉ có một bench thì chia thành nhiều buổi.$md$, updated_at = now()
WHERE code = 'LAB-03' AND description = $md$### Chuẩn đầu ra
- **CĐR01** – Đo, kiểm tra được tín hiệu điện áp của các cảm biến/phần tử chấp hành và thông số vận hành của động cơ. Trong bài này: giải thích hàm truyền giá trị vật lý → giá trị thô (raw) → byte trong frame CAN của kim RPM, tốc độ, nhiệt độ nước; lập bảng hiệu chuẩn, tính sai số và đánh giá đồng hồ tốc độ theo UN ECE R39; vẽ lưu đồ kiểm tra khi kim đồng hồ chỉ sai hoặc không chỉ. Ứng với CĐR1.3, CĐR1.5, CĐR1.8, CĐR1.9, CĐR1.10.
- **CĐR02** – Sử dụng an toàn, đúng kỹ thuật các dụng cụ/thiết bị đo. Trong bài này: dùng đúng GAUGE CONTROL, Raw Monitor và FRAME COMPOSER; nêu được các nguồn sai số khi đọc kim. Ứng với CĐR2.1, CĐR2.3.
- **CĐR03** – Cải thiện khả năng làm việc nhóm. Trong bài này: phân vai trong nhóm khi chỉnh kim, đọc kim và ghi số liệu. Ứng với CĐR3.1, CĐR3.2.
- **CĐR04** – Viết được một bài báo cáo thí nghiệm hoàn chỉnh. Trong bài này: lập bảng hiệu chuẩn giá trị đặt ↔ kim chỉ ↔ frame ghi được, vẽ đồ thị, có sai số và nhận xét. Ứng với CĐR4.1, CĐR4.2, CĐR4.3.
- **CĐR05** – Tuân thủ các quy định đặt ra khi thực hiện thí nghiệm. Trong bài này: tuân thủ nội quy phòng thí nghiệm, trả bench về trạng thái chuẩn. Ứng với CĐR5.1, CĐR5.2.

### Thiết bị
- Bench IPC + BCM + cụm chìa khóa Ford Ranger, VCI (STM32 + MCP2515) lấy nguồn qua USB OTG, máy tính bảng chạy app BK Diagnostic
- Màn hình **Active Test** (panel **GAUGE CONTROL**) và **Raw Monitor** (tab MONITOR và tab SEND)

### Thời lượng (4 giờ, kể cả chuẩn bị)
Chuẩn bị bench, phân vai 15' → Kiểm tra đầu vào 15' → Ôn lý thuyết nền 20' → Thực hành 2,5 h → Câu hỏi báo cáo nhóm + kiểm tra cuối giờ 35' → Thu dọn, trả bench 5' (tổng 240')

Thời lượng tính cho một nhóm trên một bench. Mỗi nhóm dùng một bench; lớp có nhiều nhóm mà chỉ có một bench thì chia thành nhiều buổi.$md$;
-- LAB-03 step_order 1: title
UPDATE public.lab_steps SET title = $md$Lý thuyết nền – hàm truyền của kim đồng hồ$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND step_order = 1 AND title = $md$Lý thuyết nền — hàm truyền của kim đồng hồ$md$;
-- LAB-03 step_order 1: instruction
UPDATE public.lab_steps SET instruction = $md$### Chuẩn đầu ra: CĐR1.3, CĐR1.5, CĐR2.3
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
- Theo UN ECE R39, tốc độ hiển thị không được nhỏ hơn tốc độ thật và phải thỏa 0 ≤ Vchỉ − Vthật ≤ 0,1 × Vthật + 4 km/h. Vì vậy đồng hồ tốc độ thường được chỉnh để chỉ cao hơn tốc độ thật một chút.
- Trên bench, tốc độ thật là giá trị đặt trong frame 0x202. Bất đẳng thức của R39 dùng ở đây để luyện cách đánh giá và kết luận, không thay cho phép thử R39 trên xe, vốn kiểm tra cả cảm biến, lốp và đồng hồ.
- Kiểm tra đồng hồ là một hạng mục trong bảo dưỡng định kỳ. Đồng hồ chỉ sai làm người lái đánh giá sai tình trạng xe.$md$;
-- LAB-03 step_order 3: instruction
UPDATE public.lab_steps SET instruction = $md$### Chuẩn đầu ra: CĐR1.3, CĐR1.5, CĐR1.9, CĐR2.1, CĐR2.3, CĐR3.2

### Các bước
1. Trên giấy, tính trước frame 0x204 cho 5 điểm: 1000, 2000, 3000, 5000, 7000 rpm. Ví dụ 2000 rpm cho raw 1000, tức 0x03E8, nên B3 là 03 và B4 là E8.
2. Trong GAUGE CONTROL, kéo thanh trượt RPM đến 1000 rồi bấm **START**.
3. Chờ kim ổn định. Trong panel bước chọn **10s** rồi bấm **Record 10 s**; trong lúc ghi, đọc kim RPM và ghi vào bảng.
4. Lặp lại cho 4 điểm còn lại, mỗi điểm một bản ghi Record 10 s. Có thể đổi thanh trượt trong khi vẫn START.
5. Trong Raw Monitor, so frame 0x204 thực tế với frame đã tính. Cột DECODED cho biết giá trị app đã gửi.

### Kết quả cần ghi
- Bảng: RPM đặt, frame 0x204 tính, frame 0x204 ghi được, RPM kim chỉ, sai số tuyệt đối, sai số %.
- Các bản ghi frame của 5 điểm. Panel cộng dồn số frame của các bản ghi, cần ít nhất 1000 frame.$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND step_order = 3 AND instruction = $md$### Chuẩn đầu ra: CĐR1.3, CĐR1.5, CĐR1.9, CĐR2.1, CĐR2.3, CĐR3.2

### Các bước
1. Trên giấy, tính trước frame 0x204 cho 5 điểm: 1000, 2000, 3000, 5000, 7000 rpm. Ví dụ 2000 rpm cho raw 1000, tức 0x03E8, nên B3 là 03 và B4 là E8.
2. Trong GAUGE CONTROL, kéo thanh trượt RPM đến 1000 rồi bấm **START**.
3. Chờ kim ổn định. Trong panel bước chọn chip **10s** rồi bấm **Record 10 s**; trong lúc ghi, đọc kim RPM và ghi vào bảng.
4. Lặp lại cho 4 điểm còn lại, mỗi điểm một bản ghi Record 10 s. Có thể đổi thanh trượt trong khi vẫn START.
5. Trong Raw Monitor, so frame 0x204 thực tế với frame đã tính. Cột DECODED cho biết giá trị app đã gửi.

### Kết quả cần ghi
- Bảng: RPM đặt, frame 0x204 tính, frame 0x204 ghi được, RPM kim chỉ, sai số tuyệt đối, sai số %.
- Các bản ghi frame của 5 điểm. Panel cộng dồn số frame của các bản ghi, cần ít nhất 1000 frame.$md$;
-- LAB-03 step_order 4: instruction
UPDATE public.lab_steps SET instruction = $md$### Chuẩn đầu ra: CĐR1.9, CĐR1.10

### Các bước
1. Tính trước frame 0x202 cho 5 điểm: 20, 40, 60, 100, 120 km/h. Ví dụ 40 km/h cho raw 4000, tức 0x0FA0, nên B6 là 0F và B7 là A0.
2. Kéo thanh trượt SPEED đến từng điểm trong lúc app vẫn đang phát, không bấm STOP.
3. Ở mỗi điểm, chờ kim ổn định, trong panel bước chọn **10s** rồi bấm **Record 10 s** và đọc kim tốc độ.
4. Kiểm tra trong Raw Monitor: khi app đang phát, B4 luôn là F0, giá trị nằm ở B6 và B7.

### Kết quả cần ghi
- Bảng giống bước RPM, thêm cột **đạt / không đạt** theo UN R39: tốc độ hiển thị không nhỏ hơn tốc độ đặt và không lớn hơn 1,1 × tốc độ đặt + 4 km/h.
- Các bản ghi frame của 5 điểm, tổng ít nhất 1000 frame.$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND step_order = 4 AND instruction = $md$### Chuẩn đầu ra: CĐR1.9, CĐR1.10

### Các bước
1. Tính trước frame 0x202 cho 5 điểm: 20, 40, 60, 100, 120 km/h. Ví dụ 40 km/h cho raw 4000, tức 0x0FA0, nên B6 là 0F và B7 là A0.
2. Kéo thanh trượt SPEED đến từng điểm trong lúc app vẫn đang phát, không bấm STOP.
3. Ở mỗi điểm, chờ kim ổn định, chọn chip **10s** rồi bấm **Record 10 s** và đọc kim tốc độ.
4. Kiểm tra trong Raw Monitor: khi app đang phát, B4 luôn là F0, giá trị nằm ở B6 và B7.

### Kết quả cần ghi
- Bảng giống bước RPM, thêm cột **đạt / không đạt** theo UN ECE R39: tốc độ hiển thị không nhỏ hơn tốc độ đặt và không lớn hơn 1,1 × tốc độ đặt + 4 km/h.
- Các bản ghi frame của 5 điểm, tổng ít nhất 1000 frame.$md$;
-- LAB-03 step_order 5: title
UPDATE public.lab_steps SET title = $md$Kiểm tra kim nhiệt độ nước – hàm truyền từng đoạn$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND step_order = 5 AND title = $md$Kiểm tra kim nhiệt độ nước — hàm truyền từng đoạn$md$;
-- LAB-03 step_order 5: instruction
UPDATE public.lab_steps SET instruction = $md$### Chuẩn đầu ra: CĐR1.9, CĐR1.10

### Các bước
1. Tính trước byte B0 của frame 0x156 cho 7 điểm: 60, 70, 80, 90, 100, 110, 120 °C, theo hàm từng đoạn ở mục 2.4.1.
2. Kéo thanh trượt COOLANT đến từng điểm trong lúc app vẫn đang phát, không bấm STOP.
3. Ở mỗi điểm, chờ kim ổn định, trong panel bước chọn **10s** rồi bấm **Record 10 s** và ghi vị trí kim, tính bằng số vạch kể từ vạch C hoặc phần trăm thang từ C đến H.
4. Đối chiếu byte B0 ghi được trong Raw Monitor với bảng đã tính.
5. Vẽ vị trí kim theo B0 của 7 điểm rồi nhận xét: vị trí kim có thay đổi đều theo B0 không?

### Kết quả cần ghi
- Bảng: nhiệt độ đặt, B0 tính (hex), B0 ghi được, vị trí kim.
- Nhận xét của nhóm về quan hệ giữa vị trí kim và B0, dẫn số liệu ở 7 điểm.
- Các bản ghi frame của 7 điểm, tổng ít nhất 1400 frame.$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND step_order = 5 AND instruction = $md$### Chuẩn đầu ra: CĐR1.9, CĐR1.10

### Các bước
1. Tính trước byte B0 của frame 0x156 cho 7 điểm: 60, 70, 80, 90, 100, 110, 120 °C, theo hàm từng đoạn ở mục 2.4.1.
2. Kéo thanh trượt COOLANT đến từng điểm trong lúc app vẫn đang phát, không bấm STOP.
3. Ở mỗi điểm, chờ kim ổn định, chọn chip **10s** rồi bấm **Record 10 s** và ghi vị trí kim, tính bằng số vạch kể từ vạch C hoặc phần trăm thang từ C đến H.
4. Đối chiếu byte B0 ghi được trong Raw Monitor với bảng đã tính.
5. Vẽ vị trí kim theo B0 của 7 điểm rồi nhận xét: vị trí kim có thay đổi đều theo B0 không?

### Kết quả cần ghi
- Bảng: nhiệt độ đặt, B0 tính (hex), B0 ghi được, vị trí kim.
- Nhận xét của nhóm về quan hệ giữa vị trí kim và B0, dẫn số liệu ở 7 điểm.
- Các bản ghi frame của 7 điểm, tổng ít nhất 1400 frame.$md$;
-- LAB-03 step_order 7: instruction
UPDATE public.lab_steps SET instruction = $md$### Chuẩn đầu ra: CĐR1.9, CĐR2.3, CĐR4.1, CĐR4.2, CĐR4.3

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
- 3 bảng hiệu chuẩn và đồ thị nộp trong báo cáo giấy.$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND step_order = 7 AND instruction = $md$### Chuẩn đầu ra: CĐR1.9, CĐR2.3, CĐR4.1, CĐR4.2, CĐR4.3

### Các bước
1. Trong GAUGE CONTROL đặt lại một điểm bất kỳ, ví dụ 3000 rpm, 60 km/h, 90 °C, bấm **START**. Trong Raw Monitor bấm **CLEAR** rồi chờ khoảng 20 s.
2. Trong Raw Monitor, tab MONITOR, chọn bộ lọc **▲ REQUEST**, bấm **PAUSE** rồi bấm **EXPORT .CSV**. Khi thông báo Saved to Downloads hiện, bấm **Take screenshot**.
3. Bấm **RESUME**, rồi bấm **STOP** trong GAUGE CONTROL.
4. Mở file CSV trong thư mục Download của máy tính bảng hoặc chép sang máy tính. Lọc cột ADDRESS lần lượt theo 204, 202 và 156; đếm số dòng của mỗi ID trong 10 s liên tiếp theo TIMESTAMP_MS, rồi tính chu kỳ gửi trung bình bằng 10.000 / số dòng (ms). Phần đếm này có thể làm sau buổi. Số liệu hiệu chuẩn của các mục 3.5–3.7 vẫn lấy từ bảng đọc kim và các bản ghi Record.
5. Hoàn thiện 3 bảng RPM, tốc độ, nhiệt độ trên giấy hoặc Excel, vẽ đồ thị kim chỉ theo giá trị đặt; riêng kim nhiệt độ vẽ theo B0.
6. Với kim RPM và kim tốc độ, ghi sai số lớn nhất và vị trí xảy ra. Kim nhiệt độ không có thang số nên không tính sai số; ghi số điểm B0 ghi được khớp với B0 tính và nhận xét ở Bước 5 mục 3.7.
7. Kết luận cho từng kim: **đạt / cần hiệu chỉnh / hỏng**, kèm lý do.

### Kết quả cần ghi
- Chụp màn hình thông báo xuất CSV thành công.
- Số dòng trong 10 s và chu kỳ gửi của 0x204, 0x202, 0x156 tính từ file CSV.
- 3 bảng hiệu chuẩn và đồ thị nộp trong báo cáo giấy.$md$;
-- LAB-03 step_order 8: instruction
UPDATE public.lab_steps SET instruction = $md$### Chuẩn đầu ra: CĐR1.8, CĐR1.10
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

### Kết quả cần ghi
- Lưu đồ vẽ tay hoặc vẽ máy, có ký hiệu bắt đầu, quyết định, hành động và kết luận.
- Nộp lưu đồ trong báo cáo giấy.$md$;
-- LAB-03 pre_lab #12: options C,D  (đáp án B không đổi nội dung)
UPDATE public.lab_questions SET options = $md${"A": "Bấm START trong GAUGE CONTROL để thử kim", "B": "Kiểm tra nguồn 12 V đúng cực và dây không chạm chập", "C": "Đặt thanh trượt RPM ở 7000 rpm để thử dải đo", "D": "Mở FRAME COMPOSER và gửi thử frame 0x204"}$md$::jsonb
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'pre_lab' AND question_order = 12 AND correct_answer = 'B' AND options = $md${"A": "Bấm START trong GAUGE CONTROL để thử kim", "B": "Kiểm tra nguồn 12 V đúng cực và dây không chạm chập", "C": "Đặt slider RPM ở 7000 rpm để thử dải đo", "D": "Mở Frame Composer và gửi thử frame 0x204"}$md$::jsonb;
-- LAB-03 pre_lab #15: question_text
UPDATE public.lab_questions SET question_text = $md$Xe chạy thật 100 km/h, đồng hồ hiển thị 98 km/h. Theo UN R39, kết luận nào đúng?$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'pre_lab' AND question_order = 15 AND question_text = $md$Xe chạy thật 100 km/h, đồng hồ hiển thị 98 km/h. Theo UN ECE R39, kết luận nào đúng?$md$;
-- LAB-03 pre_lab #17: options D  (đáp án vẫn là D, NỘI DUNG PHƯƠNG ÁN ĐÚNG CÓ ĐỔI)
UPDATE public.lab_questions SET options = $md${"A": "Vì bus CAN 500 kbps chỉ cho phép dữ liệu 2 byte", "B": "Vì B4 đã bị chiếm bởi giá trị F0", "C": "Vì cần 1 byte cho phần nguyên, 1 byte cho dấu", "D": "Vì raw lên tới 22.000 ở 220 km/h, vượt 255"}$md$::jsonb
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'pre_lab' AND question_order = 17 AND correct_answer = 'D' AND options = $md${"A": "Vì bus CAN 500 kbps chỉ cho phép dữ liệu 2 byte", "B": "Vì B4 đã bị chiếm bởi giá trị F0", "C": "Vì cần 1 byte cho phần nguyên, 1 byte cho dấu", "D": "Vì raw lên tới 22000 ở 220 km/h, vượt 255"}$md$::jsonb;
-- LAB-03 pre_lab #17: hint
UPDATE public.lab_questions SET hint = $md$1 byte tối đa 255; 220 × 100 = 22.000 cần 2 byte (tối đa 65.535).$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'pre_lab' AND question_order = 17 AND hint = $md$1 byte tối đa 255; 220 × 100 = 22000 cần 2 byte (tối đa 65535).$md$;
-- LAB-03 pre_lab #20: options C  (đáp án B không đổi nội dung)
UPDATE public.lab_questions SET options = $md${"A": "Bấm START trong GAUGE CONTROL, app tự tính là bằng chứng", "B": "Bấm Record N s trong panel bước trong lúc gauge đang gửi", "C": "Gửi frame 0x204 bằng FRAME COMPOSER 200 lần", "D": "Chụp ảnh kim đồng hồ ở 5 điểm đo"}$md$::jsonb
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'pre_lab' AND question_order = 20 AND correct_answer = 'B' AND options = $md${"A": "Bấm START trong GAUGE CONTROL, app tự tính là bằng chứng", "B": "Bấm Record N s trong panel bước trong lúc gauge đang gửi", "C": "Gửi frame 0x204 bằng Frame Composer 200 lần", "D": "Chụp ảnh kim đồng hồ ở 5 điểm đo"}$md$::jsonb;
-- LAB-03 post_lab #3: question_text
UPDATE public.lab_questions SET question_text = $md$Theo UN R39, khi xe chạy thật 50 km/h, đồng hồ tốc độ được phép hiển thị trong khoảng nào?$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'post_lab' AND question_order = 3 AND question_text = $md$Theo UN ECE R39, khi xe chạy thật 50 km/h, đồng hồ tốc độ được phép hiển thị trong khoảng nào?$md$;
-- LAB-03 post_lab #6: options D  (đáp án B không đổi nội dung)
UPDATE public.lab_questions SET options = $md${"A": "8 km/h", "B": "80 km/h", "C": "800 km/h", "D": "16.000 rpm"}$md$::jsonb
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'post_lab' AND question_order = 6 AND correct_answer = 'B' AND options = $md${"A": "8 km/h", "B": "80 km/h", "C": "800 km/h", "D": "16000 rpm"}$md$::jsonb;
-- LAB-03 post_lab #8: question_text
UPDATE public.lab_questions SET question_text = $md$Frame 0x156 ghi được có B0 = 0x85. Giá trị nhiệt độ đặt trên thanh trượt là bao nhiêu?$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'post_lab' AND question_order = 8 AND question_text = $md$Frame 0x156 ghi được có B0 = 0x85. Giá trị nhiệt độ đặt trên slider là bao nhiêu?$md$;
-- LAB-03 post_lab #10: question_text
UPDATE public.lab_questions SET question_text = $md$Đặt tốc độ 120 km/h, kim tốc độ chỉ 134 km/h. Theo UN R39, điểm đo này:$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'post_lab' AND question_order = 10 AND question_text = $md$Đặt tốc độ 120 km/h, kim tốc độ chỉ 134 km/h. Theo UN ECE R39, điểm đo này:$md$;
-- LAB-03 post_lab #12: question_text
UPDATE public.lab_questions SET question_text = $md$Nhóm chọn 4500 rpm để kiểm chứng bằng FRAME COMPOSER. Ô Data phải nhập gì?$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'post_lab' AND question_order = 12 AND question_text = $md$Nhóm chọn 4500 rpm để kiểm chứng bằng Frame Composer. Ô Data phải nhập gì?$md$;
-- LAB-03 post_lab #13: question_text
UPDATE public.lab_questions SET question_text = $md$Nhóm nhập CAN ID = 516 trong FRAME COMPOSER (vì 0x204 = 516 thập phân), kim RPM không lên. Nguyên nhân?$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'post_lab' AND question_order = 13 AND question_text = $md$Nhóm nhập CAN ID = 516 trong Frame Composer (vì 0x204 = 516 thập phân), kim RPM không lên. Nguyên nhân?$md$;
-- LAB-03 post_lab #15: question_text
UPDATE public.lab_questions SET question_text = $md$Muốn kim chỉ 3000 rpm, nhóm gửi bằng FRAME COMPOSER: 00 00 00 DC 05 00 00 00. Lỗi trong frame này là gì?$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'post_lab' AND question_order = 15 AND question_text = $md$Muốn kim chỉ 3000 rpm, nhóm gửi bằng Frame Composer: 00 00 00 DC 05 00 00 00. Lỗi trong frame này là gì?$md$;
-- LAB-03 post_lab #15: hint
UPDATE public.lab_questions SET hint = $md$Đúng là B3 = 05 (byte cao), B4 = DC (byte thấp); 0xDC05 = 56.325 vượt dải.$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'post_lab' AND question_order = 15 AND hint = $md$Đúng là B3 = 05 (byte cao), B4 = DC (byte thấp); 0xDC05 = 56325 vượt dải.$md$;
-- LAB-03 post_lab #18: question_text
UPDATE public.lab_questions SET question_text = $md$Đặt tốc độ 40 km/h, kim chỉ 49 km/h. Theo UN R39, kết luận nào đúng?$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'post_lab' AND question_order = 18 AND question_text = $md$Đặt tốc độ 40 km/h, kim chỉ 49 km/h. Theo UN ECE R39, kết luận nào đúng?$md$;
-- LAB-03 post_lab #19: options B  (đáp án C không đổi nội dung)
UPDATE public.lab_questions SET options = $md${"A": "Tính lại hàm truyền kim RPM", "B": "Gửi frame 0x204 bằng FRAME COMPOSER", "C": "Nguồn bench, chìa khóa ON và kết nối USB / chuỗi đánh thức", "D": "Thay cơ cấu kim của cụm đồng hồ"}$md$::jsonb
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'post_lab' AND question_order = 19 AND correct_answer = 'C' AND options = $md${"A": "Tính lại hàm truyền kim RPM", "B": "Gửi frame 0x204 bằng Frame Composer", "C": "Nguồn bench, chìa khóa ON và kết nối USB / chuỗi đánh thức", "D": "Thay cơ cấu kim của cụm đồng hồ"}$md$::jsonb;
-- LAB-03 post_lab #20: question_text
UPDATE public.lab_questions SET question_text = $md$Nhóm muốn kim RPM chỉ đúng 2501 rpm bằng FRAME COMPOSER. Kết luận nào đúng?$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'post_lab' AND question_order = 20 AND question_text = $md$Nhóm muốn kim RPM chỉ đúng 2501 rpm bằng Frame Composer. Kết luận nào đúng?$md$;
-- LAB-03 report #2: question_text
UPDATE public.lab_questions SET question_text = $md$Phân tích sai số: kim RPM và kim tốc độ, kim nào có sai số lớn nhất, ở dải nào? Đồng hồ tốc độ có đạt UN R39 ở cả 5 điểm không? Kết luận đạt / cần hiệu chỉnh / hỏng cho từng kim. (CĐR01, CĐR04)$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'report' AND question_order = 2 AND question_text = $md$Phân tích sai số: kim RPM và kim tốc độ, kim nào có sai số lớn nhất, ở dải nào? Đồng hồ tốc độ có đạt UN ECE R39 ở cả 5 điểm không? Kết luận đạt / cần hiệu chỉnh / hỏng cho từng kim. (CĐR01, CĐR04)$md$;

-- ═══ LAB-04 ═══
-- LAB-04 labs.description
UPDATE public.labs SET description = $md$### Chuẩn đầu ra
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
Chuẩn bị bench, 5S, phân vai 10' → Quiz đầu buổi 15' → Lý thuyết 15' → An toàn và ghi baseline 15' → 3 lỗi mẫu + lưu đồ 75' → 2 case bốc thăm 60' → So baseline, trả bench 15' → Báo cáo nhóm + quiz cuối buổi 35'$md$, updated_at = now()
WHERE code = 'LAB-04' AND description = $md$### Chuẩn đầu ra
- **CĐR01** – Đo, kiểm tra được tín hiệu điện áp của các cảm biến/phần tử chấp hành và thông số vận hành của động cơ. Trong bài này: áp dụng quy trình chẩn đoán 5 bước; dùng số liệu Raw Monitor (FRAMES, RATE, UNIQUE IDs, ▲/▼) và Active Test để khoanh vùng lỗi trong chuỗi máy tính bảng → USB → VCI → bus CAN → IPC; vẽ lưu đồ chẩn đoán; tính chênh lệch so với baseline. Ứng với CĐR1.5, CĐR1.8, CĐR1.9, CĐR1.10.
- **CĐR02** – Sử dụng an toàn, đúng kỹ thuật các dụng cụ/thiết bị đo. Trong bài này: đọc điện áp trên màn hình nguồn bench và kiểm tra cực tính trước khi cấp nguồn; dùng đúng chức năng của thiết bị chẩn đoán. Ứng với CĐR2.1, CĐR2.2.
- **CĐR03** – Cải thiện khả năng làm việc nhóm. Trong bài này: phân vai, phối hợp khi chẩn đoán lỗi chưa biết trước. Ứng với CĐR3.1, CĐR3.2.
- **CĐR04** – Viết được một bài báo cáo thí nghiệm hoàn chỉnh. Trong bài này: báo cáo có bảng số liệu từng lỗi, biểu đồ cột RATE, lưu đồ và nhận xét. Ứng với CĐR4.1, CĐR4.2, CĐR4.3.
- **CĐR05** – Tuân thủ các quy định đặt ra khi thực hiện thí nghiệm. Trong bài này: làm 5S và giữ an toàn điện 12 V trong suốt buổi. Ứng với CĐR5.1, CĐR5.3.

### Thiết bị
- Bench IPC + BCM + cụm chìa khóa Ford Ranger, nguồn 12 V DC có màn hình
- VCI (STM32 + MCP2515), cáp USB OTG, máy tính bảng có app BK Diagnostic
- Phiếu kiểm tra 5S, giấy A3 vẽ lưu đồ

### Thời lượng (4 giờ, kể cả chuẩn bị)
Chuẩn bị bench, 5S, phân vai 10' → Quiz đầu buổi 15' → Lý thuyết 15' → An toàn và ghi baseline 15' → 3 lỗi mẫu + lưu đồ 75' → 2 case bốc thăm 60' → So baseline, trả bench 15' → Báo cáo nhóm + quiz cuối buổi 35'$md$;
-- LAB-04 step_order 1: title
UPDATE public.lab_steps SET title = $md$Lý thuyết nền – An toàn xưởng và quy trình chẩn đoán$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND step_order = 1 AND title = $md$Lý thuyết nền — An toàn xưởng và quy trình chẩn đoán$md$;
-- LAB-04 step_order 3: title
UPDATE public.lab_steps SET title = $md$Lỗi mẫu 1 – Sai tốc độ CAN (GV tạo)$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND step_order = 3 AND title = $md$Lỗi mẫu 1 — Sai tốc độ CAN (GV tạo)$md$;
-- LAB-04 step_order 4: title
UPDATE public.lab_steps SET title = $md$Lỗi mẫu 2 – Mất kết nối máy tính bảng với VCI (GV tạo)$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND step_order = 4 AND title = $md$Lỗi mẫu 2 — Mất kết nối máy tính bảng với VCI (GV tạo)$md$;
-- LAB-04 step_order 4: instruction
UPDATE public.lab_steps SET instruction = $md$### Chuẩn đầu ra: CĐR1.5, CĐR1.10
### Các bước
1. GV rút cáp USB OTG ở phía máy tính bảng hoặc phía VCI.
2. **Xác nhận triệu chứng**: ô trạng thái VCI trên Raw Monitor là Online hay Offline, danh sách frame có cập nhật không.
3. **Thu thập dữ liệu**: thử gửi lệnh Active Test, ghi phản hồi của app. Nếu Raw Monitor không cập nhật, ghi dấu – cho FRAMES, RATE, UNIQUE IDs.
4. **Kiểm tra cô lập** theo thứ tự: cáp OTG phía máy tính bảng, rồi giắc USB của VCI, cuối cùng thử cáp OTG khác.
5. **Sửa và xác nhận**: cắm lại cáp, cho phép truy cập USB nếu Android hỏi, bấm Connect, mở lại Active Test, gửi một lệnh rồi bấm Take screenshot.

### Kết quả cần ghi
- Thông báo của app khi lỗi; thứ tự điểm đã kiểm tra và kết quả từng điểm; thời gian chẩn đoán.$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND step_order = 4 AND instruction = $md$### Chuẩn đầu ra: CĐR1.5, CĐR1.10
### Các bước
1. GV rút cáp USB OTG ở phía máy tính bảng hoặc phía VCI.
2. **Xác nhận triệu chứng**: chip VCI trên Raw Monitor là Online hay Offline, danh sách frame có cập nhật không.
3. **Thu thập dữ liệu**: thử gửi lệnh Active Test, ghi phản hồi của app. Nếu Raw Monitor không cập nhật, ghi dấu – cho FRAMES, RATE, UNIQUE IDs.
4. **Kiểm tra cô lập** theo thứ tự: cáp OTG phía máy tính bảng, rồi giắc USB của VCI, cuối cùng thử cáp OTG khác.
5. **Sửa và xác nhận**: cắm lại cáp, cho phép truy cập USB nếu Android hỏi, bấm Connect, mở lại Active Test, gửi một lệnh rồi bấm Take screenshot.

### Kết quả cần ghi
- Thông báo của app khi lỗi; thứ tự điểm đã kiểm tra và kết quả từng điểm; thời gian chẩn đoán.$md$;
-- LAB-04 step_order 5: title
UPDATE public.lab_steps SET title = $md$Lỗi mẫu 3 – IPC không phản ứng với lệnh (GV tạo)$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND step_order = 5 AND title = $md$Lỗi mẫu 3 — IPC không phản ứng với lệnh (GV tạo)$md$;
-- LAB-04 step_order 5: instruction
UPDATE public.lab_steps SET instruction = $md$### Chuẩn đầu ra: CĐR1.5, CĐR1.10
### Các bước
1. GV xoay chìa khóa về OFF, không tắt nguồn bench.
2. **Xác nhận triệu chứng**: bật một đèn báo trong Active Test, quan sát IPC.
3. **Thu thập dữ liệu**: bấm **CLEAR**; ▲ REQUEST có frame lệnh không? Chọn ▼ RESPONSE, sau khoảng 30 s ghi FRAMES, RATE, UNIQUE IDs và so với baseline.
4. **Kiểm tra cô lập**: kiểm tra vị trí chìa khóa trước, rồi mới tới chuỗi đánh thức. Không tháo giắc hay dây nguồn IPC.
5. **Sửa và xác nhận**: bật chìa khóa ON; nếu IPC chưa sáng đủ thì thoát ra rồi mở lại Active Test để app gửi lại chuỗi đánh thức. Bật lại ít nhất 2 đèn báo; GV xác nhận bằng mắt IPC phản ứng đúng.

### Kết quả cần ghi
- Dữ liệu TX / RX lúc lỗi; nguyên nhân; các đèn dùng để xác nhận.$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND step_order = 5 AND instruction = $md$### Chuẩn đầu ra: CĐR1.5, CĐR1.10
### Các bước
1. GV xoay chìa khóa về OFF, không tắt nguồn bench.
2. **Xác nhận triệu chứng**: bật một đèn báo trong Active Test, quan sát IPC.
3. **Thu thập dữ liệu**: bấm **CLEAR**; ▲ REQUEST có frame lệnh không? Chọn ▼ RESPONSE, sau khoảng 30 s ghi FRAMES, RATE, UNIQUE IDs và so với baseline.
4. **Kiểm tra cô lập**: kiểm tra vị trí chìa khóa trước, rồi mới tới chuỗi đánh thức. Không tháo giắc hay dây nguồn IPC.
5. **Sửa và xác nhận**: bật chìa ON; nếu IPC chưa sáng đủ thì thoát ra rồi mở lại Active Test để app gửi lại chuỗi đánh thức. Bật lại ít nhất 2 đèn báo; GV xác nhận bằng mắt IPC phản ứng đúng.

### Kết quả cần ghi
- Dữ liệu TX / RX lúc lỗi; nguyên nhân; các đèn dùng để xác nhận.$md$;
-- LAB-04 step_order 7: title
UPDATE public.lab_steps SET title = $md$Case bốc thăm A – lỗi chưa biết trước$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND step_order = 7 AND title = $md$Case bốc thăm A — lỗi chưa biết trước$md$;
-- LAB-04 step_order 8: title
UPDATE public.lab_steps SET title = $md$Case bốc thăm B – xác nhận bằng Active Test$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND step_order = 8 AND title = $md$Case bốc thăm B — xác nhận bằng Active Test$md$;
-- LAB-04 step_order 9: instruction
UPDATE public.lab_steps SET instruction = $md$### Chuẩn đầu ra: CĐR1.9, CĐR4.1, CĐR4.2, CĐR4.3, CĐR5.1
### Các bước
1. Kiểm tra bench đã hết lỗi: Settings → CAN Bus Speed là 500 kbps, FRAME COMPOSER không còn gửi lặp, giắc CAN tại khối nối VCI đã cắm chặt, chìa khóa ON. Thiết lập tốc độ lưu theo tài khoản nên buổi sau vẫn giữ. Bật rồi tắt 1 đèn báo trong Active Test, xác nhận IPC phản ứng đúng.
2. Ở Raw Monitor bấm CLEAR, chọn ▼ RESPONSE. Sau khoảng 30 s ghi FRAMES, RATE, UNIQUE IDs rồi bấm **Record 30 s** để lưu bản ghi cuối buổi. Đọc điện áp trên màn hình nguồn.
3. So với baseline đầu buổi, tính chênh lệch (%).
4. Chọn ALL, bấm **PAUSE** rồi **EXPORT .CSV**. Tệp chứa danh sách đang hiển thị, tối đa 50.000 frame gần nhất, lưu trong thư mục Download của máy tính bảng (thông báo ghi Saved to Downloads). Bấm **RESUME**.
5. Chìa khóa OFF, rút cáp USB OTG, ngắt nguồn bench, rồi sắp xếp cáp, dụng cụ và vệ sinh bàn theo 5S.

### Kết quả cần ghi
- Bảng so sánh baseline đầu / cuối buổi (điện áp, FRAMES, RATE, UNIQUE IDs) và chênh lệch (%).
- Biểu đồ cột RATE của baseline và 3 lỗi mẫu, vẽ trong báo cáo.
- Xác nhận đã trả bench.$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND step_order = 9 AND instruction = $md$### Chuẩn đầu ra: CĐR1.9, CĐR4.1, CĐR4.2, CĐR4.3, CĐR5.1
### Các bước
1. Kiểm tra bench đã hết lỗi: Settings → CAN Bus Speed là 500 kbps, FRAME COMPOSER không còn gửi lặp, giắc CAN tại khối nối VCI đã cắm chặt, chìa khóa ON. Thiết lập tốc độ lưu theo tài khoản nên buổi sau vẫn giữ. Bật rồi tắt 1 đèn báo trong Active Test, xác nhận IPC phản ứng đúng.
2. Ở Raw Monitor bấm CLEAR, chọn ▼ RESPONSE. Sau khoảng 30 s ghi FRAMES, RATE, UNIQUE IDs rồi bấm **Record 30 s** để lưu bản ghi cuối buổi. Đọc điện áp trên màn hình nguồn.
3. So với baseline đầu buổi, tính chênh lệch (%).
4. Chọn ALL, bấm **PAUSE** rồi **EXPORT .CSV**. File chứa danh sách đang hiển thị, tối đa 50.000 frame gần nhất, lưu trong thư mục Download của máy tính bảng (thông báo ghi Saved to Downloads). Bấm **RESUME**.
5. Chìa khóa OFF, rút cáp USB OTG, ngắt nguồn bench, rồi sắp xếp cáp, dụng cụ và vệ sinh bàn theo 5S.

### Kết quả cần ghi
- Bảng so sánh baseline đầu / cuối buổi (điện áp, FRAMES, RATE, UNIQUE IDs) và chênh lệch (%).
- Biểu đồ cột RATE của baseline và 3 lỗi mẫu, vẽ trong báo cáo.
- Xác nhận đã trả bench.$md$;
-- LAB-04 pre_lab #1: options B,C  (đáp án A không đổi nội dung)
UPDATE public.lab_questions SET options = $md${"A": "Tắt nguồn bench", "B": "Tăng tốc độ CAN lên 1000 kbps", "C": "Xóa log Raw Monitor", "D": "Bật tất cả đèn báo bằng Active Test"}$md$::jsonb
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'pre_lab' AND question_order = 1 AND correct_answer = 'A' AND options = $md${"A": "Tắt nguồn bench", "B": "Tăng tốc độ CAN lên 1 Mbps", "C": "Xoá log Raw Monitor", "D": "Bật tất cả đèn báo bằng Active Test"}$md$::jsonb;
-- LAB-04 pre_lab #6: question_text
UPDATE public.lab_questions SET question_text = $md$Cuối buổi, đưa bench về trạng thái chuẩn (rút USB, ngắt nguồn, xếp cáp đúng chỗ) thuộc chữ S nào trong 5S?$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'pre_lab' AND question_order = 6 AND question_text = $md$Cuối buổi, đưa bench về trạng thái chuẩn (tắt nguồn, rút USB, xếp cáp đúng chỗ) thuộc chữ S nào trong 5S?$md$;
-- LAB-04 pre_lab #15: options C  (đáp án D không đổi nội dung)
UPDATE public.lab_questions SET options = $md${"A": "Vì app không hỗ trợ CAN 500 kbps", "B": "Vì VCI chỉ đọc được ID 29-bit", "C": "Vì mã lỗi chỉ đọc được khi chìa khóa OFF", "D": "Vì bench không có PCM, BCM không trả lời OBD"}$md$::jsonb
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'pre_lab' AND question_order = 15 AND correct_answer = 'D' AND options = $md${"A": "Vì app không hỗ trợ CAN 500 kbps", "B": "Vì VCI chỉ đọc được ID 29-bit", "C": "Vì mã lỗi chỉ đọc được khi chìa OFF", "D": "Vì bench không có PCM, BCM không trả lời OBD"}$md$::jsonb;
-- LAB-04 pre_lab #19: hint
UPDATE public.lab_questions SET hint = $md$Vd: "Có frame ở ▼ RESPONSE?" – trả lời bằng Raw Monitor.$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'pre_lab' AND question_order = 19 AND hint = $md$Vd: "Có frame ở ▼ RESPONSE?" — trả lời bằng Raw Monitor.$md$;
-- LAB-04 pre_lab #24: options B,D  (đáp án vẫn là D, NỘI DUNG PHƯƠNG ÁN ĐÚNG CÓ ĐỔI)
UPDATE public.lab_questions SET options = $md${"A": "Số UNIQUE IDs của bộ lọc ▼ RESPONSE", "B": "Tên tệp CSV", "C": "Độ sáng màn hình máy tính bảng", "D": "Bộ lọc ▲ REQUEST và SEND LOG ở tab SEND, xem có frame nào đang được gửi lặp"}$md$::jsonb
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'pre_lab' AND question_order = 24 AND correct_answer = 'D' AND options = $md${"A": "Số UNIQUE IDs của bộ lọc ▼ RESPONSE", "B": "Tên file CSV", "C": "Độ sáng màn hình máy tính bảng", "D": "Filter ▲ REQUEST và SEND LOG ở tab SEND, xem có frame nào đang được gửi lặp"}$md$::jsonb;
-- LAB-04 pre_lab #29: options C  (đáp án A không đổi nội dung)
UPDATE public.lab_questions SET options = $md${"A": "Xem giá trị CAN Bus Speed trong Settings", "B": "Đếm số đèn đang sáng trên IPC", "C": "Bấm EXPORT .CSV và mở tệp", "D": "Đổi bộ lọc sang ALL"}$md$::jsonb
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'pre_lab' AND question_order = 29 AND correct_answer = 'A' AND options = $md${"A": "Xem giá trị CAN Bus Speed trong Settings", "B": "Đếm số đèn đang sáng trên IPC", "C": "Bấm EXPORT .CSV và mở file", "D": "Đổi bộ lọc sang ALL"}$md$::jsonb;
-- LAB-04 pre_lab #39: question_text
UPDATE public.lab_questions SET question_text = $md$Bấm EXPORT .CSV khi đang chọn bộ lọc ▼ RESPONSE thì tệp CSV chứa gì?$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'pre_lab' AND question_order = 39 AND question_text = $md$Bấm EXPORT .CSV khi đang chọn bộ lọc ▼ RESPONSE thì file CSV chứa gì?$md$;
-- LAB-04 pre_lab #40: options C  (đáp án A không đổi nội dung)
UPDATE public.lab_questions SET options = $md${"A": "Dùng Active Test bật rồi tắt ít nhất 2 đèn báo hoặc cần số", "B": "Chỉ chụp màn hình trạng thái kết nối VCI", "C": "Chỉ xuất tệp CSV của Raw Monitor", "D": "Hỏi nhóm bên cạnh xem IPC có sáng không"}$md$::jsonb
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'pre_lab' AND question_order = 40 AND correct_answer = 'A' AND options = $md${"A": "Dùng Active Test bật rồi tắt ít nhất 2 đèn báo hoặc cần số", "B": "Chỉ chụp màn hình trạng thái kết nối VCI", "C": "Chỉ xuất file CSV của Raw Monitor", "D": "Hỏi nhóm bên cạnh xem IPC có sáng không"}$md$::jsonb;
-- LAB-04 post_lab #2: options D  (đáp án C không đổi nội dung)
UPDATE public.lab_questions SET options = $md${"A": "Cáp USB bị rút", "B": "Máy tính bảng hết bộ nhớ", "C": "IPC chưa sẵn sàng (chìa khóa OFF hoặc chưa được đánh thức)", "D": "Tệp CSV bị lỗi"}$md$::jsonb
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'post_lab' AND question_order = 2 AND correct_answer = 'C' AND options = $md${"A": "Cáp USB bị rút", "B": "Máy tính bảng hết bộ nhớ", "C": "IPC chưa sẵn sàng (chìa khóa OFF hoặc chưa được đánh thức)", "D": "File CSV bị lỗi"}$md$::jsonb;
-- LAB-04 post_lab #3: options B  (đáp án D không đổi nội dung)
UPDATE public.lab_questions SET options = $md${"A": "Để tăng tốc độ bus", "B": "Để xóa lỗi trong IPC", "C": "Để mở khóa Active Test", "D": "Có mốc so sánh số liệu khi xuất hiện lỗi"}$md$::jsonb
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'post_lab' AND question_order = 3 AND correct_answer = 'D' AND options = $md${"A": "Để tăng tốc độ bus", "B": "Để xoá lỗi trong IPC", "C": "Để mở khóa Active Test", "D": "Có mốc so sánh số liệu khi xuất hiện lỗi"}$md$::jsonb;
-- LAB-04 post_lab #5: hint
UPDATE public.lab_questions SET hint = $md$Đảo cực, chập dây có thể làm hỏng ECU – không bao giờ dùng để tạo lỗi.$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'post_lab' AND question_order = 5 AND hint = $md$Đảo cực, chập dây có thể làm hỏng ECU — không bao giờ dùng để tạo lỗi.$md$;
-- LAB-04 post_lab #10: options A  (đáp án vẫn là A, NỘI DUNG PHƯƠNG ÁN ĐÚNG CÓ ĐỔI)
UPDATE public.lab_questions SET options = $md${"A": "Bật chìa khóa ON; nếu IPC chưa sáng đủ thì thoát ra rồi mở lại Active Test để app gửi lại chuỗi đánh thức", "B": "Đổi tốc độ CAN sang 125 kbps rồi gửi lại lệnh", "C": "Thay cáp OTG mới rồi gửi lại lệnh", "D": "Xuất CSV rồi khởi động lại máy tính bảng"}$md$::jsonb
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'post_lab' AND question_order = 10 AND correct_answer = 'A' AND options = $md${"A": "Bật chìa ON; nếu IPC chưa sáng đủ thì thoát ra rồi mở lại Active Test để app gửi lại chuỗi đánh thức", "B": "Đổi tốc độ CAN sang 125 kbps rồi gửi lại lệnh", "C": "Thay cáp OTG mới rồi gửi lại lệnh", "D": "Xuất CSV rồi khởi động lại máy tính bảng"}$md$::jsonb;
-- LAB-04 post_lab #10: hint
UPDATE public.lab_questions SET hint = $md$IPC cần chìa khóa ON; app gửi chuỗi đánh thức khi mở Active Test lúc VCI đang kết nối.$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'post_lab' AND question_order = 10 AND hint = $md$IPC cần chìa ON; app gửi chuỗi đánh thức khi mở Active Test lúc VCI đang kết nối.$md$;
-- LAB-04 post_lab #20: options A,B,C,D  (đáp án vẫn là B, NỘI DUNG PHƯƠNG ÁN ĐÚNG CÓ ĐỔI)
UPDATE public.lab_questions SET options = $md${"A": "Rút cáp USB OTG → xếp cáp, dụng cụ → ngắt nguồn bench → chìa khóa OFF", "B": "Chìa khóa OFF → rút cáp USB OTG → ngắt nguồn bench → xếp cáp, dụng cụ", "C": "Ngắt nguồn bench → rút cáp USB OTG → chìa khóa OFF → xếp cáp, dụng cụ", "D": "Rút giắc CAN → ngắt nguồn bench → rút cáp USB OTG → chìa khóa OFF"}$md$::jsonb
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'post_lab' AND question_order = 20 AND correct_answer = 'B' AND options = $md${"A": "Rút USB → xếp cáp → tắt nguồn bench", "B": "Tắt nguồn bench → rút USB → xếp cáp, dụng cụ", "C": "Xếp cáp → rút USB → tắt nguồn bench", "D": "Rút giắc CAN → tắt nguồn → rút USB"}$md$::jsonb;
-- LAB-04 post_lab #20: hint
UPDATE public.lab_questions SET hint = $md$Theo bước trả bench của bài: chìa khóa OFF, rút cáp USB OTG, ngắt nguồn bench, rồi xếp cáp, dụng cụ theo 5S.$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'post_lab' AND question_order = 20 AND hint = $md$Luôn tắt nguồn trước, sau đó rút USB và sắp xếp theo 5S.$md$;
-- LAB-04 post_lab #31: question_text
UPDATE public.lab_questions SET question_text = $md$VCI Online nhưng ▼ RESPONSE trống khi chìa khóa ON. Bước cô lập nào nên làm trước?$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'post_lab' AND question_order = 31 AND question_text = $md$VCI Online nhưng ▼ RESPONSE trống khi chìa ON. Bước cô lập nào nên làm trước?$md$;
-- LAB-04 post_lab #34: options B  (đáp án C không đổi nội dung)
UPDATE public.lab_questions SET options = $md${"A": "App tự tăng tốc độ gửi khi đèn sáng", "B": "Bus đã chuyển sang 1000 kbps", "C": "Có thêm một nguồn gửi 0x421 với chu kỳ khoảng 100 ms", "D": "IPC đang trả lời lại từng frame 0x421"}$md$::jsonb
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'post_lab' AND question_order = 34 AND correct_answer = 'C' AND options = $md${"A": "App tự tăng tốc độ gửi khi đèn sáng", "B": "Bus đã chuyển sang 1 Mbps", "C": "Có thêm một nguồn gửi 0x421 với chu kỳ khoảng 100 ms", "D": "IPC đang trả lời lại từng frame 0x421"}$md$::jsonb;
-- LAB-04 post_lab #37: options D  (đáp án B không đổi nội dung)
UPDATE public.lab_questions SET options = $md${"A": "Kim RPM có chỉ đúng giá trị không?", "B": "Raw Monitor có báo VCI Online không?", "C": "Đèn ABS có sáng khi bật không?", "D": "Tệp CSV có đủ cột SOURCE không?"}$md$::jsonb
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'post_lab' AND question_order = 37 AND correct_answer = 'B' AND options = $md${"A": "Kim RPM có chỉ đúng giá trị không?", "B": "Raw Monitor có báo VCI Online không?", "C": "Đèn ABS có sáng khi bật không?", "D": "File CSV có đủ cột SOURCE không?"}$md$::jsonb;
-- LAB-04 post_lab #40: options C  (đáp án A không đổi nội dung)
UPDATE public.lab_questions SET options = $md${"A": "▼ RESPONSE có frame mới từ bus không?", "B": "Màn hình máy tính bảng có đủ sáng không?", "C": "Tệp CSV đã xuất chưa?", "D": "Cần số đang ở vị trí nào?"}$md$::jsonb
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'post_lab' AND question_order = 40 AND correct_answer = 'A' AND options = $md${"A": "▼ RESPONSE có frame mới từ bus không?", "B": "Màn hình máy tính bảng có đủ sáng không?", "C": "File CSV đã xuất chưa?", "D": "Cần số đang ở vị trí nào?"}$md$::jsonb;
-- LAB-04 report #1: question_text
UPDATE public.lab_questions SET question_text = $md$Mô tả lưu đồ chẩn đoán của nhóm cho chuỗi máy tính bảng → USB → VCI → bus → IPC (3 lỗi mẫu + 2 case): liệt kê các ô quyết định theo thứ tự, mỗi ô ghi câu hỏi Có/Không và dữ liệu dùng để trả lời. Lưu đồ vẽ tay nộp kèm báo cáo giấy. (CĐR01)$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'report' AND question_order = 1 AND question_text = $md$Mô tả lưu đồ chẩn đoán của nhóm cho chuỗi máy tính bảng → USB → VCI → bus → IPC (3 lỗi mẫu + 2 case): liệt kê các ô quyết định theo thứ tự, mỗi ô ghi câu hỏi Có/Không và dữ liệu dùng để trả lời. Lưu đồ vẽ tay nộp kèm báo cáo giấy.$md$;
-- LAB-04 report #2: question_text
UPDATE public.lab_questions SET question_text = $md$Bảng tổng hợp 5 lỗi (3 mẫu + 2 case): Triệu chứng | Số liệu Raw Monitor / Active Test (FRAMES, RATE, UNIQUE IDs) | Giả thuyết | Nguyên nhân thật | Cách xác nhận | Thời gian chẩn đoán. (CĐR01, CĐR04)$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'report' AND question_order = 2 AND question_text = $md$Bảng tổng hợp 5 lỗi (3 mẫu + 2 case): Triệu chứng | Số liệu Raw Monitor / Active Test (FRAMES, RATE, UNIQUE IDs) | Giả thuyết | Nguyên nhân thật | Cách xác nhận | Thời gian chẩn đoán.$md$;
-- LAB-04 report #3: question_text
UPDATE public.lab_questions SET question_text = $md$Số liệu an toàn và baseline: điện áp đọc trên màn hình nguồn đầu buổi và cuối buổi (V); FRAMES, RATE và UNIQUE IDs của ▼ RESPONSE đầu buổi và cuối buổi, chênh lệch (%). Bench đã trở về trạng thái bình thường chưa? Nhận xét. (CĐR04, CĐR05)$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'report' AND question_order = 3 AND question_text = $md$Số liệu an toàn và baseline: điện áp đọc trên màn hình nguồn đầu buổi và cuối buổi (V); FRAMES, RATE và UNIQUE IDs của ▼ RESPONSE đầu buổi và cuối buổi, chênh lệch (%). Bench đã trở về trạng thái bình thường chưa? Nhận xét.$md$;
-- LAB-04 report #4: question_text
UPDATE public.lab_questions SET question_text = $md$Tự đánh giá theo CĐR01–CĐR05: mỗi CĐR nêu một minh chứng nhóm làm được trong buổi; nêu tình huống suýt mất an toàn nếu có. (CĐR01–CĐR05)$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'report' AND question_order = 4 AND question_text = $md$Tự đánh giá theo CĐR01 – CĐR05: mỗi CĐR nêu một minh chứng nhóm làm được trong buổi; nêu tình huống suýt mất an toàn nếu có.$md$;
-- LAB-04 report #5: question_text
UPDATE public.lab_questions SET question_text = $md$Phân công vai trò trong nhóm (thao tác, ghi số liệu, vẽ lưu đồ) và nhận xét cách phối hợp khi chẩn đoán case chưa biết trước. (CĐR03)$md$
WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'report' AND question_order = 5 AND question_text = $md$Phân công vai trò trong nhóm (thao tác, ghi số liệu, vẽ lưu đồ) và nhận xét cách phối hợp khi chẩn đoán case chưa biết trước.$md$;

-- ═══ Kiểm tra sau khi chạy: kết quả phải rỗng. Dòng nào hiện ra là dòng chưa khớp seed mới. ═══
SELECT 'LAB-01 labs.description' AS muc FROM public.labs WHERE code = 'LAB-01' AND description IS DISTINCT FROM $md$### Chuẩn đầu ra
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
Thời lượng tính cho một nhóm trên một bench. Mỗi nhóm cần một bench; lớp có nhiều nhóm mà chỉ có một bench thì chia thành nhiều buổi.$md$
UNION ALL
SELECT 'LAB-01 step 4 instruction' AS muc FROM public.lab_steps WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND step_order = 4 AND instruction IS DISTINCT FROM $md$### Chuẩn đầu ra: CĐR1.5, CĐR1.6, CĐR1.10, CĐR3.1, CĐR3.2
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
- Nhận xét: trạng thái chìa khóa ảnh hưởng thế nào đến lưu lượng bus?$md$
UNION ALL
SELECT 'LAB-01 step 4 hint' AS muc FROM public.lab_steps WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND step_order = 4 AND hint IS DISTINCT FROM $md$RATE chỉ tính các frame đang hiện theo bộ lọc. Nếu bus im lặng khi chìa khóa ON, kiểm tra CAN Bus Speed 500 kbps và giắc CAN; báo GV nếu vẫn không có frame.$md$
UNION ALL
SELECT 'LAB-01 step 5 instruction' AS muc FROM public.lab_steps WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND step_order = 5 AND instruction IS DISTINCT FROM $md$### Chuẩn đầu ra: CĐR1.3, CĐR1.9, CĐR4.1, CĐR4.2
Trong bước này: đọc thông số đặc trưng của các frame định kỳ do các ECU trên bench phát ra.

### Các bước
1. Giữ chìa khóa ON, bộ lọc **▼ RESPONSE**.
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
- RATE ở ▲ REQUEST khi icon bật và khi icon tắt; RATE ở ▼ RESPONSE.$md$
UNION ALL
SELECT 'LAB-01 step 7 instruction' AS muc FROM public.lab_steps WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND step_order = 7 AND instruction IS DISTINCT FROM $md$### Chuẩn đầu ra: CĐR1.9, CĐR1.10, CĐR4.1, CĐR4.3
Trong bước này: lưu dữ liệu đo để phân tích và làm báo cáo.

### Các bước
1. Trong Raw Monitor chọn bộ lọc **ALL**, bấm **CLEAR**. Lúc này app vẫn phát frame OFF của 0x3B3 nên danh sách có cả TX lẫn RX.
2. Chờ khoảng 30 giây rồi bấm **PAUSE**.
3. Bấm **EXPORT .CSV**. Thông báo có tên tệp chỉ hiện vài giây: bấm **Take screenshot** ngay và ghi tên tệp. Xong bấm **RESUME**.
4. Mở tệp CSV trong thư mục Download của máy tính bảng (thông báo ghi Saved to Downloads) hoặc chép sang máy tính. Kiểm tra tệp có cột chiều truyền **DIRECTION** và cột nguồn **SOURCE**.
5. Thời gian ghi = (TIMESTAMP_MS dòng cuối − TIMESTAMP_MS dòng đầu) / 1000. Đếm số dòng TX, số dòng RX và số dòng của CAN ID đã chọn ở bước Xác định chu kỳ và danh sách ID (mục 3.7).

### Kết quả cần ghi
- Tên tệp, tổng số dòng, số dòng TX / RX, thời gian ghi, số dòng của CAN ID đã chọn.$md$
UNION ALL
SELECT 'LAB-01 step 8 instruction' AS muc FROM public.lab_steps WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND step_order = 8 AND instruction IS DISTINCT FROM $md$### Chuẩn đầu ra: CĐR1.8, CĐR5.1, CĐR5.3
Trong bước này: kết thúc an toàn, trả bench về trạng thái ban đầu.

### Các bước
1. Tắt mọi icon đang bật trong Active Test. Nếu đã đổi CAN Bus Speed thì trả về 500 kbps.
2. Chìa khóa về **OFF**, rút cáp USB OTG. Khi cáp đã rút, app không còn phát frame xuống bus.
3. Ngắt nguồn bench.
4. Thu dọn dây, cáp về vị trí; vệ sinh bàn (5S).

### Kết quả cần ghi
- Checklist kết thúc đã đủ 4 mục.$md$
UNION ALL
SELECT 'LAB-01 pre_lab 1 options' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND phase = 'pre_lab' AND question_order = 1 AND options IS DISTINCT FROM $md${"A": "125 kbps", "B": "250 kbps", "C": "500 kbps", "D": "1000 kbps"}$md$::jsonb
UNION ALL
SELECT 'LAB-01 post_lab 3 question_text' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND phase = 'post_lab' AND question_order = 3 AND question_text IS DISTINCT FROM $md$Raw Monitor hiện VCI Online nhưng ▼ RESPONSE không có frame nào khi chìa khóa ON. Cần kiểm tra gì trước?$md$
UNION ALL
SELECT 'LAB-01 post_lab 4 options' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND phase = 'post_lab' AND question_order = 4 AND options IS DISTINCT FROM $md${"A": "VCI bị hỏng khi chìa khóa OFF", "B": "Bus đổi sang 125 kbps", "C": "Các ECU ngừng hoặc giảm phát frame khi không có nguồn ON/ở chế độ ngủ", "D": "App tự xóa frame"}$md$::jsonb
UNION ALL
SELECT 'LAB-01 post_lab 4 hint' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND phase = 'post_lab' AND question_order = 4 AND hint IS DISTINCT FROM $md$ECU thân xe giảm giao tiếp hoặc ngủ khi chìa khóa OFF để tiết kiệm điện.$md$
UNION ALL
SELECT 'LAB-01 post_lab 5 question_text' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND phase = 'post_lab' AND question_order = 5 AND question_text IS DISTINCT FROM $md$Trong tệp CSV xuất từ Raw Monitor, cột nào giúp tách frame app gửi khỏi frame nhận từ bus?$md$
UNION ALL
SELECT 'LAB-01 post_lab 6 question_text' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND phase = 'post_lab' AND question_order = 6 AND question_text IS DISTINCT FROM $md$Chìa khóa ON, chưa bật Active Test. Bấm Record 30 s, app báo đã ghi 8400 frame. Lưu lượng trung bình của bus xấp xỉ bao nhiêu?$md$
UNION ALL
SELECT 'LAB-01 post_lab 13 question_text' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND phase = 'post_lab' AND question_order = 13 AND question_text IS DISTINCT FROM $md$Nhóm để bộ lọc ở ▼ RESPONSE rồi bấm EXPORT .CSV. Tệp CSV thu được có gì?$md$
UNION ALL
SELECT 'LAB-01 post_lab 16 question_text' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND phase = 'post_lab' AND question_order = 16 AND question_text IS DISTINCT FROM $md$▲ REQUEST có 0x3B3 lặp đều 10 ms, ▼ RESPONSE vẫn có frame, nhưng IPC không sáng khi bật icon Cluster wake-up. Nên khoanh vùng ở đâu?$md$
UNION ALL
SELECT 'LAB-01 post_lab 17 question_text' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND phase = 'post_lab' AND question_order = 17 AND question_text IS DISTINCT FROM $md$Bảng so sánh ghi UNIQUE IDs: chìa khóa OFF = 3, chìa khóa ON = 9. Kết luận nào đúng?$md$
UNION ALL
SELECT 'LAB-01 post_lab 17 options' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND phase = 'post_lab' AND question_order = 17 AND options IS DISTINCT FROM $md${"A": "Bus đổi tốc độ khi xoay chìa khóa", "B": "VCI bỏ sót 6 ID khi chìa khóa ở OFF", "C": "Khi chìa khóa ON có thêm ít nhất 6 CAN ID xuất hiện", "D": "Mỗi ECU phát thêm 6 frame khi chìa khóa ON"}$md$::jsonb
UNION ALL
SELECT 'LAB-01 post_lab 17 hint' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND phase = 'post_lab' AND question_order = 17 AND hint IS DISTINCT FROM $md$UNIQUE IDs đếm số ID khác nhau; tăng từ 3 lên 9 nghĩa là có thêm ít nhất 6 ID khi chìa khóa ON (nhiều hơn nếu có ID chỉ có lúc OFF).$md$
UNION ALL
SELECT 'LAB-01 post_lab 19 question_text' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND phase = 'post_lab' AND question_order = 19 AND question_text IS DISTINCT FROM $md$Bản ghi 30 giây có một ID chu kỳ 100 ms. Lọc ID này trong tệp CSV, số dòng xấp xỉ bao nhiêu?$md$
UNION ALL
SELECT 'LAB-01 post_lab 20 options' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND phase = 'post_lab' AND question_order = 20 AND options IS DISTINCT FROM $md${"A": "Tắt icon Active Test → chìa khóa OFF, rút OTG → ngắt nguồn bench → 5S", "B": "Ngắt nguồn bench → tắt icon Active Test → rút OTG → 5S", "C": "Rút OTG → tháo giắc CAN → tắt icon Active Test → ngắt nguồn", "D": "5S → ngắt nguồn bench → tắt icon Active Test → chìa khóa OFF"}$md$::jsonb
UNION ALL
SELECT 'LAB-01 post_lab 20 hint' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND phase = 'post_lab' AND question_order = 20 AND hint IS DISTINCT FROM $md$Tắt icon trước (app chuyển sang phát frame OFF), chìa khóa OFF và rút OTG để app thôi phát, ngắt nguồn, cuối cùng 5S.$md$
UNION ALL
SELECT 'LAB-01 report 1 question_text' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-01') AND phase = 'report' AND question_order = 1 AND question_text IS DISTINCT FROM $md$Bảng thông số mạng CAN quan sát được: so sánh chìa khóa OFF / ON (FRAMES, RATE trung bình, UNIQUE IDs) và 5 CAN ID chính (chu kỳ ms, frame/s, byte thay đổi). Nhận xét kết quả. (CĐR01, CĐR04)$md$
UNION ALL
SELECT 'LAB-02 labs.title' AS muc FROM public.labs WHERE code = 'LAB-02' AND title IS DISTINCT FROM $md$Đèn báo và tín hiệu thân xe trên cụm đồng hồ$md$
UNION ALL
SELECT 'LAB-02 labs.description' AS muc FROM public.labs WHERE code = 'LAB-02' AND description IS DISTINCT FROM $md$### Chuẩn đầu ra
- **CĐR01** – Đo, kiểm tra được tín hiệu điện áp của các cảm biến/phần tử chấp hành và thông số vận hành của động cơ. Trong bài này: kiểm tra chức năng đèn báo trên cụm đồng hồ (IPC); đọc frame ON/OFF, giải mã byte/bit của đèn, cửa, cần số, nút điều hướng; đo chu kỳ gửi và chu kỳ nháy xi nhan; kết luận tình trạng IPC. Ứng với CĐR1.3, 1.5, 1.8, 1.9, 1.10.
- **CĐR02** – Sử dụng an toàn, đúng kỹ thuật các dụng cụ/thiết bị đo. Trong bài này: dùng đúng Active Test, Raw Monitor và FRAME COMPOSER; nêu nguyên tắc an toàn khi gửi frame CAN; chỉ ra nguồn sai số khi đo chu kỳ. Ứng với CĐR2.1, 2.2, 2.3.
- **CĐR03** – Cải thiện khả năng làm việc nhóm. Trong bài này: làm việc theo nhóm 3 vai gồm thao tác, quan sát IPC, ghi bảng. Ứng với CĐR3.1, 3.2.
- **CĐR04** – Viết được một bài báo cáo thí nghiệm hoàn chỉnh. Trong bài này: nộp báo cáo có bảng số liệu, đồ thị DELAY và nhận xét. Ứng với CĐR4.1, 4.2, 4.3.
- **CĐR05** – Tuân thủ các quy định đặt ra khi thực hiện thí nghiệm. Trong bài này: tuân thủ nội quy phòng thí nghiệm, nguyên tắc an toàn khi gửi frame và trả bench về trạng thái chuẩn. Ứng với CĐR5.1, 5.2, 5.3.

### Thiết bị
- Bench Ford Ranger: IPC + BCM + cụm chìa khóa
- VCI STM32 + MCP2515 (lấy nguồn qua cáp USB OTG), máy tính bảng chạy app BK Diagnostic (Active Test, Raw Monitor, FRAME COMPOSER)

### Thời lượng (3,5 giờ, kể cả chuẩn bị)
Chuẩn bị bench, phân vai 15' → Kiểm tra đầu vào 15' → Ôn lý thuyết nền 20' → Thực hành theo các bước 2 h → Câu hỏi báo cáo nhóm + kiểm tra cuối giờ 30' → Thu dọn, trả bench 10' (tổng 210').
Thời lượng tính cho một nhóm 4–5 SV trên một bench. Lớp có nhiều nhóm mà chỉ có một bench thì chia thành nhiều buổi.$md$
UNION ALL
SELECT 'LAB-02 step 1 title' AS muc FROM public.lab_steps WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND step_order = 1 AND title IS DISTINCT FROM $md$Lý thuyết nền – Active Test, bit-field và frame gộp$md$
UNION ALL
SELECT 'LAB-02 step 1 instruction' AS muc FROM public.lab_steps WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND step_order = 1 AND instruction IS DISTINCT FROM $md$### Chuẩn đầu ra: CĐR1.3, CĐR1.5, CĐR2.1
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
- **Không gửi frame chưa hiểu ý nghĩa** lên xe thật. Bench chỉ dùng cho học tập.$md$
UNION ALL
SELECT 'LAB-02 step 2 instruction' AS muc FROM public.lab_steps WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND step_order = 2 AND instruction IS DISTINCT FROM $md$### Chuẩn đầu ra: CĐR1.8, CĐR2.2, CĐR3.1, CĐR5.3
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
- B6, B7 của frame nền 0x3B3 và ảnh chụp Raw Monitor ở Bước 7.$md$
UNION ALL
SELECT 'LAB-02 step 3 hint' AS muc FROM public.lab_steps WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND step_order = 3 AND hint IS DISTINCT FROM $md$Bằng chứng chỉ đếm số lần BẬT icon, cần ít nhất 10 lần. Bật lần lượt đủ 10 đèn, mỗi đèn ít nhất một lần. Frame của đèn sương mù, xi nhan và cửa lấy từ cấu hình app; nếu IPC không phản ứng thì ghi đúng hiện tượng quan sát được và báo GV, chưa kết luận IPC hỏng.$md$
UNION ALL
SELECT 'LAB-02 step 4 instruction' AS muc FROM public.lab_steps WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND step_order = 4 AND instruction IS DISTINCT FROM $md$### Chuẩn đầu ra: CĐR1.9, CĐR2.3, CĐR4.2
### Các bước
1. Bật **Check Engine** (0x421). Raw Monitor chọn bộ lọc ▲ REQUEST, bấm **CLEAR**.
2. Trong panel bước chọn **5s** rồi bấm **Record 5 s**. Chờ panel báo đã ghi xong.
3. Bấm **PAUSE** trên Raw Monitor. Đọc cột **DELAY** của 0x421 ở 10 dòng liên tiếp; tính trung bình, giá trị nhỏ nhất, lớn nhất.
4. Khi màn hình còn đang PAUSE, bấm **EXPORT .CSV**. Trong tệp, đếm số dòng 0x421 trong 5 s liên tiếp (lọc cột ADDRESS, xem cột TIMESTAMP_MS). Có thể đếm sau buổi trên máy tính.
5. Bấm **RESUME**. Tắt Check Engine; xác nhận 0x421 vẫn được gửi nhưng là frame OFF.

### Kết quả cần ghi
- Bảng 10 giá trị DELAY (ms), trung bình, sai lệch so với 10 ms danh định; đồ thị DELAY theo lần đo.
- Số dòng 0x421 trong 5 s đếm trong CSV, so với số lý thuyết (500). Con số panel báo sau khi Record là tổng mọi CAN ID, cả TX lẫn RX, nên không dùng con số đó.$md$
UNION ALL
SELECT 'LAB-02 step 5 instruction' AS muc FROM public.lab_steps WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND step_order = 5 AND instruction IS DISTINCT FROM $md$### Chuẩn đầu ra: CĐR1.9, CĐR1.10
### Các bước
1. Kiểm tra icon **Cluster wake-up** và **Lights on** đang tắt (mờ), vì hai icon này dùng chung 0x3B3 với tín hiệu cửa.
2. Tắt hết đèn. Từ frame ON của ESP và ABS đã ghi ở bước kiểm tra 10 đèn, dự đoán trên giấy frame 0x416 khi bật cả hai. Bật **ESP**, rồi bật thêm **ABS**, đọc 0x416 và so với dự đoán. Tắt cả hai.
3. Lần lượt bật từng nút cửa (**Driver door, Passenger door, Rear left door, Rear right door**), mỗi lần 1 cửa; ghi B6, B7 của 0x3B3 so với frame nền.
4. Trên giấy **dự đoán** frame khi Driver door và Passenger door cùng mở, rồi khi cả 4 cửa cùng mở. Bật để kiểm chứng.
5. Tắt hết cửa, xác nhận 0x3B3 trở về frame nền 44 88 C0 0C E6 00 00 00.

### Kết quả cần ghi
- Bảng cửa: B6 (hex, nhị phân) | B7 (hex, nhị phân) | bit bật | hiển thị trên IPC.
- Frame dự đoán và frame đo được cho ESP+ABS, 2 cửa, 4 cửa; đúng/sai, giải thích.
- Bit nào xuất hiện ở mọi cửa? Nhóm đoán ý nghĩa của bit đó.$md$
UNION ALL
SELECT 'LAB-02 step 6 title' AS muc FROM public.lab_steps WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND step_order = 6 AND title IS DISTINCT FROM $md$Xi nhan và hazard: đo chu kỳ nháy$md$
UNION ALL
SELECT 'LAB-02 step 6 instruction' AS muc FROM public.lab_steps WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND step_order = 6 AND instruction IS DISTINCT FROM $md$### Chuẩn đầu ra: CĐR1.9, CĐR2.3
### Các bước
1. Raw Monitor chọn bộ lọc ▲ REQUEST, bấm **CLEAR**. Bật **Left turn signal**. Trong panel bước chọn **10s** rồi bấm **Record 10 s**.
2. Trong Raw Monitor theo dõi 0x3B2: frame gửi dày (DELAY ≈ 10 ms) nhưng nội dung đổi qua lại giữa 2 giá trị.
3. Ghi xong thì bấm ngay **PAUSE** rồi **EXPORT .CSV**. Từ cột TIMESTAMP_MS, lấy 5 khoảng thời gian liên tiếp giữa hai lần nội dung 0x3B2 đổi; mỗi khoảng là một lần sáng hoặc một lần tắt. Phần tính trong CSV có thể làm sau buổi.
4. Bấm **RESUME**, tắt xi nhan trái. Bật lần lượt **Right turn signal** và **Hazard lights**, mỗi loại ghi nội dung 0x3B2 lúc đèn sáng rồi tắt. Không cần đo thời gian cho hai loại này.

### Lưu ý
- Bộ đệm Raw Monitor chỉ giữ 50.000 frame gần nhất. Các luồng frame OFF của những đèn đã dùng vẫn chạy, nên bộ đệm có thể chỉ còn khoảng một phút gần nhất. Phải xuất CSV ngay sau khi ghi.

### Kết quả cần ghi
- Bảng 5 khoảng đổi trạng thái của xi nhan trái (ms), trung bình, sai số so với 500 ms.
- Tần số nháy, tính bằng 60.000 / (2 × Δt TB) lần/phút với Δt TB tính bằng ms. Nội dung 0x3B2 lúc đèn sáng của trái, phải, hazard; byte nào khác nhau.$md$
UNION ALL
SELECT 'LAB-02 step 7 instruction' AS muc FROM public.lab_steps WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND step_order = 7 AND instruction IS DISTINCT FROM $md$### Chuẩn đầu ra: CĐR1.9, CĐR1.10, CĐR2.1
### Các bước
1. Chạm lần lượt vào **P, R, N, D, S** trên dải chữ PRNDS ở giữa, phía dưới ảnh cụm đồng hồ. Vùng chạm không có viền nên chạm đúng vào chữ. Ghi frame 0x171, đổi B1 sang nhị phân, tìm quy luật.
2. Để cần số ở D. Bấm **PAUSE** trên Raw Monitor, đọc cột **DELAY** của 5 dòng 0x171 liên tiếp để có chu kỳ gửi, rồi bấm **RESUME**.
3. Bấm **DOWN, LEFT, RIGHT, OK** (chưa bấm UP). Các phím này nằm ở phần bên trái ảnh cụm đồng hồ, vùng chạm cũng không có viền. Ghi frame PRESS 0x081 của từng nút và DELAY của dòng RELEASE ngay sau đó.
4. Từ quy luật bit, **dự đoán frame PRESS của UP**.
5. Mở tab **SEND** của Raw Monitor. Trong khung **FRAME COMPOSER** nhập CAN ID (hex) là 081, Data là frame UP dự đoán, rồi bấm **SEND ONCE**; ngay sau đó gửi 1 lần frame RELEASE (00 00 00 00 00 00 00 00). Menu IPC có chuyển như khi bấm UP không?
6. Bấm UP trong Active Test, so frame app gửi với frame dự đoán.

### Lưu ý
- Luồng 0x171 chạy liên tục mỗi 100 ms. Tắt các icon đèn không dừng được luồng này. Các luồng phát vẫn chạy khi đổi qua lại giữa Active Test và Raw Monitor; chúng dừng khi rút cáp OTG hoặc vào màn hình OBD-II. Trong bài này không dùng OBD-II.

### Kết quả cần ghi
- Bảng số: số | frame 0x171 | B1 (hex, nhị phân) | hiển thị. Chu kỳ gửi 0x171 đọc ở cột DELAY.
- Bảng nút: nút | frame PRESS | bit bật. Khoảng PRESS → RELEASE. Frame UP dự đoán và kết quả kiểm chứng.$md$
UNION ALL
SELECT 'LAB-02 step 8 instruction' AS muc FROM public.lab_steps WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND step_order = 8 AND instruction IS DISTINCT FROM $md$### Chuẩn đầu ra: CĐR1.10, CĐR2.2, CĐR5.3
### Các bước
1. Kiểm tra icon Cluster wake-up và Lights on đang tắt. Bật rồi tắt nút **Driver door** để app đang gửi frame nền 0x3B3 mỗi 10 ms.
2. Raw Monitor chọn bộ lọc ▲ REQUEST, bấm **CLEAR**.
3. Mở tab **SEND**. Trong khung **FRAME COMPOSER** nhập CAN ID (hex) là 3B3, Data là 44 88 C0 0C E6 00 00 11 (cửa tài mở), Interval (ms) là 100, rồi bấm **REPEAT**.
4. Quan sát cảnh báo cửa trên IPC: ổn định hay chập chờn? Ở tab MONITOR, 0x3B3 xen kẽ những nội dung nào? Chuyển nhanh sang bộ lọc ▼ RESPONSE xem BCM có gửi 0x3B3 không, ghi nội dung nếu có, rồi quay lại ▲ REQUEST.
5. Để hai nguồn cùng chạy ít nhất 10 s. Ở tab MONITOR bấm **PAUSE**, bấm **Take screenshot** khi thấy hai nội dung 0x3B3 xen kẽ, rồi bấm **EXPORT .CSV**.
6. Quay lại khung FRAME COMPOSER, bấm **STOP**. Ở tab MONITOR bấm **RESUME**.
7. Trong tệp CSV, lọc ADDRESS là 3B3 rồi tách hai nguồn theo cột SOURCE: dòng của Active Test có SOURCE là active_test, dòng của FRAME COMPOSER có SOURCE là manual. Đếm số dòng của mỗi nguồn trong 10 s liên tiếp theo TIMESTAMP_MS. Chu kỳ của mỗi nguồn = 10.000 / số dòng của nguồn đó trong 10 s (ms). Phần đếm này có thể làm sau buổi.

### Kết quả cần ghi
- Ảnh chụp màn hình Raw Monitor lúc hai nội dung 0x3B3 xen kẽ.
- Từ tệp CSV: số dòng 0x3B3 của mỗi nguồn trong 10 s liên tiếp, chu kỳ suy ra và tỷ lệ phần trăm.
- Giải thích hiện tượng; liên hệ lỗi trên xe thật khi lắp thêm thiết bị gửi frame.$md$
UNION ALL
SELECT 'LAB-02 step 9 instruction' AS muc FROM public.lab_steps WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND step_order = 9 AND instruction IS DISTINCT FROM $md$### Chuẩn đầu ra: CĐR4.1, CĐR4.3, CĐR5.1, CĐR5.2
### Các bước
1. Tắt mọi icon và nút cửa trong Active Test. Xác nhận IPC không còn đèn cảnh báo nào do app bật; bấm **Take screenshot** màn hình Active Test.
2. Kiểm tra các tệp CSV đã xuất ở bước đo chu kỳ, bước xi nhan và bước hai nguồn có trong thư mục Download của máy tính bảng (thông báo ghi Saved to Downloads). Không cần xuất thêm.
3. Chìa khóa OFF, rút cáp USB OTG, ngắt nguồn bench, dọn bàn theo 5S.

### Lưu ý
- Sau khi tắt icon, app vẫn gửi frame OFF mỗi 10 ms, và luồng cần số 0x171 vẫn chạy mỗi 100 ms. Các luồng phát vẫn chạy khi đổi qua lại giữa Active Test và Raw Monitor; chúng dừng khi rút cáp OTG hoặc vào màn hình OBD-II. Trong bài này không dùng OBD-II.

### Kết quả cần ghi
- Kết luận: các đèn và tín hiệu đã kiểm tra Đạt / Không đạt; tình trạng IPC.
- Nếu một đèn không sáng khi Active Test: lỗi nghi ở đâu?$md$
UNION ALL
SELECT 'LAB-02 pre_lab 3 question_text' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND phase = 'pre_lab' AND question_order = 3 AND question_text IS DISTINCT FROM $md$Bulb check khi bật chìa khóa ON có mục đích gì trong bảo dưỡng?$md$
UNION ALL
SELECT 'LAB-02 pre_lab 11 question_text' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND phase = 'pre_lab' AND question_order = 11 AND question_text IS DISTINCT FROM $md$Khi xi nhan đang bật trong Active Test, điều gì thay đổi theo nhịp 500 ms?$md$
UNION ALL
SELECT 'LAB-02 pre_lab 11 options' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND phase = 'pre_lab' AND question_order = 11 AND options IS DISTINCT FROM $md${"A": "CAN ID của frame xi nhan", "B": "Chu kỳ gửi frame, từ 10 ms lên 500 ms", "C": "Nội dung bit xi nhan, luân phiên sáng và tắt", "D": "Tốc độ bus, luân phiên 500 kbps và 125 kbps"}$md$::jsonb
UNION ALL
SELECT 'LAB-02 pre_lab 16 options' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND phase = 'pre_lab' AND question_order = 16 AND options IS DISTINCT FROM $md${"A": "Check Engine, Túi khí, Áp suất lốp", "B": "Xi nhan trái, Xi nhan phải, Hazard", "C": "ESP, ABS, Traction control", "D": "Cảnh báo phanh, Đèn pha, Sương mù"}$md$::jsonb
UNION ALL
SELECT 'LAB-02 pre_lab 16 hint' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND phase = 'pre_lab' AND question_order = 16 AND hint IS DISTINCT FROM $md$0x416 chứa ESP (B5), ABS (B6) và Traction control (B5).$md$
UNION ALL
SELECT 'LAB-02 pre_lab 17 question_text' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND phase = 'pre_lab' AND question_order = 17 AND question_text IS DISTINCT FROM $md$Khi bật chìa khóa ON, một đèn cảnh báo sáng trong bulb check nhưng vẫn sáng mãi sau đó. Điều này cho biết gì?$md$
UNION ALL
SELECT 'LAB-02 pre_lab 25 question_text' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND phase = 'pre_lab' AND question_order = 25 AND question_text IS DISTINCT FROM $md$Trên 0x416, Đèn báo ESP ghi B5 = 0x50, Traction control ghi B5 = 0xE3 (OFF của cả hai là 0x00). Bật cả hai, B5 của frame gộp bằng bao nhiêu?$md$
UNION ALL
SELECT 'LAB-02 pre_lab 34 question_text' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND phase = 'pre_lab' AND question_order = 34 AND question_text IS DISTINCT FROM $md$Icon Cluster wake-up và icon Lights on cũng gửi trên CAN 0x3B3. Vì sao phải để hai icon này tắt khi giải mã tín hiệu cửa?$md$
UNION ALL
SELECT 'LAB-02 pre_lab 34 options' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND phase = 'pre_lab' AND question_order = 34 AND options IS DISTINCT FROM $md${"A": "Vì hai icon này làm VCI đổi tốc độ CAN", "B": "Vì chúng làm frame 0x3B3 khác frame nền cửa 44 88 C0 0C E6 00 00 00, byte đọc được không còn khớp bảng cửa", "C": "Vì IPC sẽ tắt hẳn khi hai icon cùng bật", "D": "Vì app khóa các nút cửa khi Cluster wake-up đang bật"}$md$::jsonb
UNION ALL
SELECT 'LAB-02 pre_lab 34 hint' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND phase = 'pre_lab' AND question_order = 34 AND hint IS DISTINCT FROM $md$Ví dụ Cluster wake-up đang bật rồi bật nút Driver door: app gửi 40 88 00 12 E6 00 03 3B thay vì 44 88 C0 0C E6 00 00 11.$md$
UNION ALL
SELECT 'LAB-02 pre_lab 37 options' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND phase = 'pre_lab' AND question_order = 37 AND options IS DISTINCT FROM $md${"A": "Đổi tốc độ CAN của app sang 125 kbps", "B": "Bấm Cluster wake-up để bật lại icon này", "C": "Gửi lặp frame 0x3B3 tùy ý bằng FRAME COMPOSER", "D": "Bật rồi tắt 1 nút cửa để app đặt frame nền cửa cho 0x3B3"}$md$::jsonb
UNION ALL
SELECT 'LAB-02 pre_lab 37 hint' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND phase = 'pre_lab' AND question_order = 37 AND hint IS DISTINCT FROM $md$Bật/tắt 1 nút cửa để app đặt frame nền cửa 44 88 C0 0C E6 00 00 00 cho 0x3B3. Bật lại Cluster wake-up thì frame còn lệch hơn.$md$
UNION ALL
SELECT 'LAB-02 pre_lab 38 hint' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND phase = 'pre_lab' AND question_order = 38 AND hint IS DISTINCT FROM $md$Kiểm tra an toàn trước, rồi bật chìa khóa, kết nối VCI và mở Active Test để app gửi chuỗi đánh thức.$md$
UNION ALL
SELECT 'LAB-02 pre_lab 40 question_text' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND phase = 'pre_lab' AND question_order = 40 AND question_text IS DISTINCT FROM $md$Raw Monitor đang chọn bộ lọc ▲ REQUEST, nhóm bấm EXPORT .CSV. Tệp CSV chứa những frame nào?$md$
UNION ALL
SELECT 'LAB-02 post_lab 3 question_text' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND phase = 'post_lab' AND question_order = 3 AND question_text IS DISTINCT FROM $md$Xi nhan trái đang bật. Chu kỳ nháy quan sát được là bao nhiêu?$md$
UNION ALL
SELECT 'LAB-02 post_lab 9 question_text' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND phase = 'post_lab' AND question_order = 9 AND question_text IS DISTINCT FROM $md$Traction control ghi B5 = 0xE3 trên 0x416 (OFF là 0x00). Có bao nhiêu bit bằng 1 trong byte này?$md$
UNION ALL
SELECT 'LAB-02 post_lab 12 question_text' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND phase = 'post_lab' AND question_order = 12 AND question_text IS DISTINCT FROM $md$Chỉ bật Xi nhan trái. Trong Raw Monitor, frame 0x3B2 đổi luân phiên giữa hai nội dung nào?$md$
UNION ALL
SELECT 'LAB-02 post_lab 12 hint' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND phase = 'post_lab' AND question_order = 12 AND hint IS DISTINCT FROM $md$Xi nhan trái: nửa sáng gửi frame ON 44 88 C0 0C 10 50 40 C0, nửa tắt gửi frame OFF toàn 00.$md$
UNION ALL
SELECT 'LAB-02 post_lab 13 question_text' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND phase = 'post_lab' AND question_order = 13 AND question_text IS DISTINCT FROM $md$Xi nhan nháy với nửa chu kỳ sáng 500 ms, frame gửi mỗi 10 ms. Trong một nửa chu kỳ sáng có khoảng bao nhiêu frame mang bit xi nhan?$md$
UNION ALL
SELECT 'LAB-02 post_lab 18 question_text' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND phase = 'post_lab' AND question_order = 18 AND question_text IS DISTINCT FROM $md$Xi nhan trái đang nháy. Cột DELAY của 0x3B2 trong Raw Monitor hiển thị khoảng bao nhiêu?$md$
UNION ALL
SELECT 'LAB-02 post_lab 22 question_text' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND phase = 'post_lab' AND question_order = 22 AND question_text IS DISTINCT FROM $md$Xi nhan trái bật: app gửi 0x3B2 mỗi 10 ms. Trong bản ghi 10 giây, có khoảng bao nhiêu frame 0x3B2 chiều ▲ REQUEST?$md$
UNION ALL
SELECT 'LAB-02 post_lab 23 question_text' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND phase = 'post_lab' AND question_order = 23 AND question_text IS DISTINCT FROM $md$Bấm nút Hill descent trong Active Test, app gửi 0x416 = 40 00 02 12 00 E3 80 02. Biết Traction control ON có B5 = E3, ABS ON có B6 = 80. Frame này là:$md$
UNION ALL
SELECT 'LAB-02 post_lab 23 hint' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND phase = 'post_lab' AND question_order = 23 AND hint IS DISTINCT FROM $md$B5 từ Traction control, B6 từ ABS, các byte còn lại là frame nền 0x416.$md$
UNION ALL
SELECT 'LAB-02 post_lab 35 options' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND phase = 'post_lab' AND question_order = 35 AND options IS DISTINCT FROM $md${"A": "Chung 0x416 với ABS, byte B6", "B": "Chung 0x3C3 với Cảnh báo phanh, byte B0", "C": "Chung 0x3C3 với Cảnh báo phanh, byte B2", "D": "Chung 0x3B2 với xi nhan trái, byte B0"}$md$::jsonb
UNION ALL
SELECT 'LAB-02 post_lab 36 question_text' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND phase = 'post_lab' AND question_order = 36 AND question_text IS DISTINCT FROM $md$Frame ON trên 0x3B2: xi nhan trái 44 88 C0 0C 10 50 40 C0, xi nhan phải 44 88 C0 0C 18 50 00 00, hazard 00 00 00 00 18 00 40 00. Nhận xét nào đúng về hazard?$md$
UNION ALL
SELECT 'LAB-02 post_lab 36 options' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND phase = 'post_lab' AND question_order = 36 AND options IS DISTINCT FROM $md${"A": "Hazard giống hệt frame xi nhan trái", "B": "Hazard dùng một CAN ID khác 0x3B2", "C": "Hazard chỉ khác xi nhan phải ở B7", "D": "Hazard có B4 = 18 giống xi nhan phải và B6 = 40 giống xi nhan trái"}$md$::jsonb
UNION ALL
SELECT 'LAB-02 report 3 question_text' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-02') AND phase = 'report' AND question_order = 3 AND question_text IS DISTINCT FROM $md$Số liệu đo thời gian: chu kỳ gửi 0x421 (10 giá trị DELAY), chu kỳ nháy xi nhan trái (5 lần đo), chu kỳ gửi 0x171 (đọc ở cột DELAY). Tính trung bình, sai số so với giá trị danh định và giải thích nguyên nhân sai lệch. (CĐR01, CĐR02)$md$
UNION ALL
SELECT 'LAB-03 labs.title' AS muc FROM public.labs WHERE code = 'LAB-03' AND title IS DISTINCT FROM $md$Kiểm tra và hiệu chuẩn đồng hồ vòng tua, tốc độ, nhiệt độ$md$
UNION ALL
SELECT 'LAB-03 labs.description' AS muc FROM public.labs WHERE code = 'LAB-03' AND description IS DISTINCT FROM $md$### Chuẩn đầu ra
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

Thời lượng tính cho một nhóm trên một bench. Mỗi nhóm dùng một bench; lớp có nhiều nhóm mà chỉ có một bench thì chia thành nhiều buổi.$md$
UNION ALL
SELECT 'LAB-03 step 1 title' AS muc FROM public.lab_steps WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND step_order = 1 AND title IS DISTINCT FROM $md$Lý thuyết nền – hàm truyền của kim đồng hồ$md$
UNION ALL
SELECT 'LAB-03 step 1 instruction' AS muc FROM public.lab_steps WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND step_order = 1 AND instruction IS DISTINCT FROM $md$### Chuẩn đầu ra: CĐR1.3, CĐR1.5, CĐR2.3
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
- Kiểm tra đồng hồ là một hạng mục trong bảo dưỡng định kỳ. Đồng hồ chỉ sai làm người lái đánh giá sai tình trạng xe.$md$
UNION ALL
SELECT 'LAB-03 step 3 instruction' AS muc FROM public.lab_steps WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND step_order = 3 AND instruction IS DISTINCT FROM $md$### Chuẩn đầu ra: CĐR1.3, CĐR1.5, CĐR1.9, CĐR2.1, CĐR2.3, CĐR3.2

### Các bước
1. Trên giấy, tính trước frame 0x204 cho 5 điểm: 1000, 2000, 3000, 5000, 7000 rpm. Ví dụ 2000 rpm cho raw 1000, tức 0x03E8, nên B3 là 03 và B4 là E8.
2. Trong GAUGE CONTROL, kéo thanh trượt RPM đến 1000 rồi bấm **START**.
3. Chờ kim ổn định. Trong panel bước chọn **10s** rồi bấm **Record 10 s**; trong lúc ghi, đọc kim RPM và ghi vào bảng.
4. Lặp lại cho 4 điểm còn lại, mỗi điểm một bản ghi Record 10 s. Có thể đổi thanh trượt trong khi vẫn START.
5. Trong Raw Monitor, so frame 0x204 thực tế với frame đã tính. Cột DECODED cho biết giá trị app đã gửi.

### Kết quả cần ghi
- Bảng: RPM đặt, frame 0x204 tính, frame 0x204 ghi được, RPM kim chỉ, sai số tuyệt đối, sai số %.
- Các bản ghi frame của 5 điểm. Panel cộng dồn số frame của các bản ghi, cần ít nhất 1000 frame.$md$
UNION ALL
SELECT 'LAB-03 step 4 instruction' AS muc FROM public.lab_steps WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND step_order = 4 AND instruction IS DISTINCT FROM $md$### Chuẩn đầu ra: CĐR1.9, CĐR1.10

### Các bước
1. Tính trước frame 0x202 cho 5 điểm: 20, 40, 60, 100, 120 km/h. Ví dụ 40 km/h cho raw 4000, tức 0x0FA0, nên B6 là 0F và B7 là A0.
2. Kéo thanh trượt SPEED đến từng điểm trong lúc app vẫn đang phát, không bấm STOP.
3. Ở mỗi điểm, chờ kim ổn định, trong panel bước chọn **10s** rồi bấm **Record 10 s** và đọc kim tốc độ.
4. Kiểm tra trong Raw Monitor: khi app đang phát, B4 luôn là F0, giá trị nằm ở B6 và B7.

### Kết quả cần ghi
- Bảng giống bước RPM, thêm cột **đạt / không đạt** theo UN R39: tốc độ hiển thị không nhỏ hơn tốc độ đặt và không lớn hơn 1,1 × tốc độ đặt + 4 km/h.
- Các bản ghi frame của 5 điểm, tổng ít nhất 1000 frame.$md$
UNION ALL
SELECT 'LAB-03 step 5 title' AS muc FROM public.lab_steps WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND step_order = 5 AND title IS DISTINCT FROM $md$Kiểm tra kim nhiệt độ nước – hàm truyền từng đoạn$md$
UNION ALL
SELECT 'LAB-03 step 5 instruction' AS muc FROM public.lab_steps WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND step_order = 5 AND instruction IS DISTINCT FROM $md$### Chuẩn đầu ra: CĐR1.9, CĐR1.10

### Các bước
1. Tính trước byte B0 của frame 0x156 cho 7 điểm: 60, 70, 80, 90, 100, 110, 120 °C, theo hàm từng đoạn ở mục 2.4.1.
2. Kéo thanh trượt COOLANT đến từng điểm trong lúc app vẫn đang phát, không bấm STOP.
3. Ở mỗi điểm, chờ kim ổn định, trong panel bước chọn **10s** rồi bấm **Record 10 s** và ghi vị trí kim, tính bằng số vạch kể từ vạch C hoặc phần trăm thang từ C đến H.
4. Đối chiếu byte B0 ghi được trong Raw Monitor với bảng đã tính.
5. Vẽ vị trí kim theo B0 của 7 điểm rồi nhận xét: vị trí kim có thay đổi đều theo B0 không?

### Kết quả cần ghi
- Bảng: nhiệt độ đặt, B0 tính (hex), B0 ghi được, vị trí kim.
- Nhận xét của nhóm về quan hệ giữa vị trí kim và B0, dẫn số liệu ở 7 điểm.
- Các bản ghi frame của 7 điểm, tổng ít nhất 1400 frame.$md$
UNION ALL
SELECT 'LAB-03 step 7 instruction' AS muc FROM public.lab_steps WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND step_order = 7 AND instruction IS DISTINCT FROM $md$### Chuẩn đầu ra: CĐR1.9, CĐR2.3, CĐR4.1, CĐR4.2, CĐR4.3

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
- 3 bảng hiệu chuẩn và đồ thị nộp trong báo cáo giấy.$md$
UNION ALL
SELECT 'LAB-03 step 8 instruction' AS muc FROM public.lab_steps WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND step_order = 8 AND instruction IS DISTINCT FROM $md$### Chuẩn đầu ra: CĐR1.8, CĐR1.10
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
- Nộp lưu đồ trong báo cáo giấy.$md$
UNION ALL
SELECT 'LAB-03 pre_lab 12 options' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'pre_lab' AND question_order = 12 AND options IS DISTINCT FROM $md${"A": "Bấm START trong GAUGE CONTROL để thử kim", "B": "Kiểm tra nguồn 12 V đúng cực và dây không chạm chập", "C": "Đặt thanh trượt RPM ở 7000 rpm để thử dải đo", "D": "Mở FRAME COMPOSER và gửi thử frame 0x204"}$md$::jsonb
UNION ALL
SELECT 'LAB-03 pre_lab 15 question_text' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'pre_lab' AND question_order = 15 AND question_text IS DISTINCT FROM $md$Xe chạy thật 100 km/h, đồng hồ hiển thị 98 km/h. Theo UN R39, kết luận nào đúng?$md$
UNION ALL
SELECT 'LAB-03 pre_lab 17 options' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'pre_lab' AND question_order = 17 AND options IS DISTINCT FROM $md${"A": "Vì bus CAN 500 kbps chỉ cho phép dữ liệu 2 byte", "B": "Vì B4 đã bị chiếm bởi giá trị F0", "C": "Vì cần 1 byte cho phần nguyên, 1 byte cho dấu", "D": "Vì raw lên tới 22.000 ở 220 km/h, vượt 255"}$md$::jsonb
UNION ALL
SELECT 'LAB-03 pre_lab 17 hint' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'pre_lab' AND question_order = 17 AND hint IS DISTINCT FROM $md$1 byte tối đa 255; 220 × 100 = 22.000 cần 2 byte (tối đa 65.535).$md$
UNION ALL
SELECT 'LAB-03 pre_lab 20 options' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'pre_lab' AND question_order = 20 AND options IS DISTINCT FROM $md${"A": "Bấm START trong GAUGE CONTROL, app tự tính là bằng chứng", "B": "Bấm Record N s trong panel bước trong lúc gauge đang gửi", "C": "Gửi frame 0x204 bằng FRAME COMPOSER 200 lần", "D": "Chụp ảnh kim đồng hồ ở 5 điểm đo"}$md$::jsonb
UNION ALL
SELECT 'LAB-03 post_lab 3 question_text' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'post_lab' AND question_order = 3 AND question_text IS DISTINCT FROM $md$Theo UN R39, khi xe chạy thật 50 km/h, đồng hồ tốc độ được phép hiển thị trong khoảng nào?$md$
UNION ALL
SELECT 'LAB-03 post_lab 6 options' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'post_lab' AND question_order = 6 AND options IS DISTINCT FROM $md${"A": "8 km/h", "B": "80 km/h", "C": "800 km/h", "D": "16.000 rpm"}$md$::jsonb
UNION ALL
SELECT 'LAB-03 post_lab 8 question_text' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'post_lab' AND question_order = 8 AND question_text IS DISTINCT FROM $md$Frame 0x156 ghi được có B0 = 0x85. Giá trị nhiệt độ đặt trên thanh trượt là bao nhiêu?$md$
UNION ALL
SELECT 'LAB-03 post_lab 10 question_text' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'post_lab' AND question_order = 10 AND question_text IS DISTINCT FROM $md$Đặt tốc độ 120 km/h, kim tốc độ chỉ 134 km/h. Theo UN R39, điểm đo này:$md$
UNION ALL
SELECT 'LAB-03 post_lab 12 question_text' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'post_lab' AND question_order = 12 AND question_text IS DISTINCT FROM $md$Nhóm chọn 4500 rpm để kiểm chứng bằng FRAME COMPOSER. Ô Data phải nhập gì?$md$
UNION ALL
SELECT 'LAB-03 post_lab 13 question_text' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'post_lab' AND question_order = 13 AND question_text IS DISTINCT FROM $md$Nhóm nhập CAN ID = 516 trong FRAME COMPOSER (vì 0x204 = 516 thập phân), kim RPM không lên. Nguyên nhân?$md$
UNION ALL
SELECT 'LAB-03 post_lab 15 question_text' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'post_lab' AND question_order = 15 AND question_text IS DISTINCT FROM $md$Muốn kim chỉ 3000 rpm, nhóm gửi bằng FRAME COMPOSER: 00 00 00 DC 05 00 00 00. Lỗi trong frame này là gì?$md$
UNION ALL
SELECT 'LAB-03 post_lab 15 hint' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'post_lab' AND question_order = 15 AND hint IS DISTINCT FROM $md$Đúng là B3 = 05 (byte cao), B4 = DC (byte thấp); 0xDC05 = 56.325 vượt dải.$md$
UNION ALL
SELECT 'LAB-03 post_lab 18 question_text' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'post_lab' AND question_order = 18 AND question_text IS DISTINCT FROM $md$Đặt tốc độ 40 km/h, kim chỉ 49 km/h. Theo UN R39, kết luận nào đúng?$md$
UNION ALL
SELECT 'LAB-03 post_lab 19 options' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'post_lab' AND question_order = 19 AND options IS DISTINCT FROM $md${"A": "Tính lại hàm truyền kim RPM", "B": "Gửi frame 0x204 bằng FRAME COMPOSER", "C": "Nguồn bench, chìa khóa ON và kết nối USB / chuỗi đánh thức", "D": "Thay cơ cấu kim của cụm đồng hồ"}$md$::jsonb
UNION ALL
SELECT 'LAB-03 post_lab 20 question_text' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'post_lab' AND question_order = 20 AND question_text IS DISTINCT FROM $md$Nhóm muốn kim RPM chỉ đúng 2501 rpm bằng FRAME COMPOSER. Kết luận nào đúng?$md$
UNION ALL
SELECT 'LAB-03 report 2 question_text' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-03') AND phase = 'report' AND question_order = 2 AND question_text IS DISTINCT FROM $md$Phân tích sai số: kim RPM và kim tốc độ, kim nào có sai số lớn nhất, ở dải nào? Đồng hồ tốc độ có đạt UN R39 ở cả 5 điểm không? Kết luận đạt / cần hiệu chỉnh / hỏng cho từng kim. (CĐR01, CĐR04)$md$
UNION ALL
SELECT 'LAB-04 labs.description' AS muc FROM public.labs WHERE code = 'LAB-04' AND description IS DISTINCT FROM $md$### Chuẩn đầu ra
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
Chuẩn bị bench, 5S, phân vai 10' → Quiz đầu buổi 15' → Lý thuyết 15' → An toàn và ghi baseline 15' → 3 lỗi mẫu + lưu đồ 75' → 2 case bốc thăm 60' → So baseline, trả bench 15' → Báo cáo nhóm + quiz cuối buổi 35'$md$
UNION ALL
SELECT 'LAB-04 step 1 title' AS muc FROM public.lab_steps WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND step_order = 1 AND title IS DISTINCT FROM $md$Lý thuyết nền – An toàn xưởng và quy trình chẩn đoán$md$
UNION ALL
SELECT 'LAB-04 step 3 title' AS muc FROM public.lab_steps WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND step_order = 3 AND title IS DISTINCT FROM $md$Lỗi mẫu 1 – Sai tốc độ CAN (GV tạo)$md$
UNION ALL
SELECT 'LAB-04 step 4 title' AS muc FROM public.lab_steps WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND step_order = 4 AND title IS DISTINCT FROM $md$Lỗi mẫu 2 – Mất kết nối máy tính bảng với VCI (GV tạo)$md$
UNION ALL
SELECT 'LAB-04 step 4 instruction' AS muc FROM public.lab_steps WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND step_order = 4 AND instruction IS DISTINCT FROM $md$### Chuẩn đầu ra: CĐR1.5, CĐR1.10
### Các bước
1. GV rút cáp USB OTG ở phía máy tính bảng hoặc phía VCI.
2. **Xác nhận triệu chứng**: ô trạng thái VCI trên Raw Monitor là Online hay Offline, danh sách frame có cập nhật không.
3. **Thu thập dữ liệu**: thử gửi lệnh Active Test, ghi phản hồi của app. Nếu Raw Monitor không cập nhật, ghi dấu – cho FRAMES, RATE, UNIQUE IDs.
4. **Kiểm tra cô lập** theo thứ tự: cáp OTG phía máy tính bảng, rồi giắc USB của VCI, cuối cùng thử cáp OTG khác.
5. **Sửa và xác nhận**: cắm lại cáp, cho phép truy cập USB nếu Android hỏi, bấm Connect, mở lại Active Test, gửi một lệnh rồi bấm Take screenshot.

### Kết quả cần ghi
- Thông báo của app khi lỗi; thứ tự điểm đã kiểm tra và kết quả từng điểm; thời gian chẩn đoán.$md$
UNION ALL
SELECT 'LAB-04 step 5 title' AS muc FROM public.lab_steps WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND step_order = 5 AND title IS DISTINCT FROM $md$Lỗi mẫu 3 – IPC không phản ứng với lệnh (GV tạo)$md$
UNION ALL
SELECT 'LAB-04 step 5 instruction' AS muc FROM public.lab_steps WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND step_order = 5 AND instruction IS DISTINCT FROM $md$### Chuẩn đầu ra: CĐR1.5, CĐR1.10
### Các bước
1. GV xoay chìa khóa về OFF, không tắt nguồn bench.
2. **Xác nhận triệu chứng**: bật một đèn báo trong Active Test, quan sát IPC.
3. **Thu thập dữ liệu**: bấm **CLEAR**; ▲ REQUEST có frame lệnh không? Chọn ▼ RESPONSE, sau khoảng 30 s ghi FRAMES, RATE, UNIQUE IDs và so với baseline.
4. **Kiểm tra cô lập**: kiểm tra vị trí chìa khóa trước, rồi mới tới chuỗi đánh thức. Không tháo giắc hay dây nguồn IPC.
5. **Sửa và xác nhận**: bật chìa khóa ON; nếu IPC chưa sáng đủ thì thoát ra rồi mở lại Active Test để app gửi lại chuỗi đánh thức. Bật lại ít nhất 2 đèn báo; GV xác nhận bằng mắt IPC phản ứng đúng.

### Kết quả cần ghi
- Dữ liệu TX / RX lúc lỗi; nguyên nhân; các đèn dùng để xác nhận.$md$
UNION ALL
SELECT 'LAB-04 step 7 title' AS muc FROM public.lab_steps WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND step_order = 7 AND title IS DISTINCT FROM $md$Case bốc thăm A – lỗi chưa biết trước$md$
UNION ALL
SELECT 'LAB-04 step 8 title' AS muc FROM public.lab_steps WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND step_order = 8 AND title IS DISTINCT FROM $md$Case bốc thăm B – xác nhận bằng Active Test$md$
UNION ALL
SELECT 'LAB-04 step 9 instruction' AS muc FROM public.lab_steps WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND step_order = 9 AND instruction IS DISTINCT FROM $md$### Chuẩn đầu ra: CĐR1.9, CĐR4.1, CĐR4.2, CĐR4.3, CĐR5.1
### Các bước
1. Kiểm tra bench đã hết lỗi: Settings → CAN Bus Speed là 500 kbps, FRAME COMPOSER không còn gửi lặp, giắc CAN tại khối nối VCI đã cắm chặt, chìa khóa ON. Thiết lập tốc độ lưu theo tài khoản nên buổi sau vẫn giữ. Bật rồi tắt 1 đèn báo trong Active Test, xác nhận IPC phản ứng đúng.
2. Ở Raw Monitor bấm CLEAR, chọn ▼ RESPONSE. Sau khoảng 30 s ghi FRAMES, RATE, UNIQUE IDs rồi bấm **Record 30 s** để lưu bản ghi cuối buổi. Đọc điện áp trên màn hình nguồn.
3. So với baseline đầu buổi, tính chênh lệch (%).
4. Chọn ALL, bấm **PAUSE** rồi **EXPORT .CSV**. Tệp chứa danh sách đang hiển thị, tối đa 50.000 frame gần nhất, lưu trong thư mục Download của máy tính bảng (thông báo ghi Saved to Downloads). Bấm **RESUME**.
5. Chìa khóa OFF, rút cáp USB OTG, ngắt nguồn bench, rồi sắp xếp cáp, dụng cụ và vệ sinh bàn theo 5S.

### Kết quả cần ghi
- Bảng so sánh baseline đầu / cuối buổi (điện áp, FRAMES, RATE, UNIQUE IDs) và chênh lệch (%).
- Biểu đồ cột RATE của baseline và 3 lỗi mẫu, vẽ trong báo cáo.
- Xác nhận đã trả bench.$md$
UNION ALL
SELECT 'LAB-04 pre_lab 1 options' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'pre_lab' AND question_order = 1 AND options IS DISTINCT FROM $md${"A": "Tắt nguồn bench", "B": "Tăng tốc độ CAN lên 1000 kbps", "C": "Xóa log Raw Monitor", "D": "Bật tất cả đèn báo bằng Active Test"}$md$::jsonb
UNION ALL
SELECT 'LAB-04 pre_lab 6 question_text' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'pre_lab' AND question_order = 6 AND question_text IS DISTINCT FROM $md$Cuối buổi, đưa bench về trạng thái chuẩn (rút USB, ngắt nguồn, xếp cáp đúng chỗ) thuộc chữ S nào trong 5S?$md$
UNION ALL
SELECT 'LAB-04 pre_lab 15 options' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'pre_lab' AND question_order = 15 AND options IS DISTINCT FROM $md${"A": "Vì app không hỗ trợ CAN 500 kbps", "B": "Vì VCI chỉ đọc được ID 29-bit", "C": "Vì mã lỗi chỉ đọc được khi chìa khóa OFF", "D": "Vì bench không có PCM, BCM không trả lời OBD"}$md$::jsonb
UNION ALL
SELECT 'LAB-04 pre_lab 19 hint' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'pre_lab' AND question_order = 19 AND hint IS DISTINCT FROM $md$Vd: "Có frame ở ▼ RESPONSE?" – trả lời bằng Raw Monitor.$md$
UNION ALL
SELECT 'LAB-04 pre_lab 24 options' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'pre_lab' AND question_order = 24 AND options IS DISTINCT FROM $md${"A": "Số UNIQUE IDs của bộ lọc ▼ RESPONSE", "B": "Tên tệp CSV", "C": "Độ sáng màn hình máy tính bảng", "D": "Bộ lọc ▲ REQUEST và SEND LOG ở tab SEND, xem có frame nào đang được gửi lặp"}$md$::jsonb
UNION ALL
SELECT 'LAB-04 pre_lab 29 options' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'pre_lab' AND question_order = 29 AND options IS DISTINCT FROM $md${"A": "Xem giá trị CAN Bus Speed trong Settings", "B": "Đếm số đèn đang sáng trên IPC", "C": "Bấm EXPORT .CSV và mở tệp", "D": "Đổi bộ lọc sang ALL"}$md$::jsonb
UNION ALL
SELECT 'LAB-04 pre_lab 39 question_text' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'pre_lab' AND question_order = 39 AND question_text IS DISTINCT FROM $md$Bấm EXPORT .CSV khi đang chọn bộ lọc ▼ RESPONSE thì tệp CSV chứa gì?$md$
UNION ALL
SELECT 'LAB-04 pre_lab 40 options' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'pre_lab' AND question_order = 40 AND options IS DISTINCT FROM $md${"A": "Dùng Active Test bật rồi tắt ít nhất 2 đèn báo hoặc cần số", "B": "Chỉ chụp màn hình trạng thái kết nối VCI", "C": "Chỉ xuất tệp CSV của Raw Monitor", "D": "Hỏi nhóm bên cạnh xem IPC có sáng không"}$md$::jsonb
UNION ALL
SELECT 'LAB-04 post_lab 2 options' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'post_lab' AND question_order = 2 AND options IS DISTINCT FROM $md${"A": "Cáp USB bị rút", "B": "Máy tính bảng hết bộ nhớ", "C": "IPC chưa sẵn sàng (chìa khóa OFF hoặc chưa được đánh thức)", "D": "Tệp CSV bị lỗi"}$md$::jsonb
UNION ALL
SELECT 'LAB-04 post_lab 3 options' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'post_lab' AND question_order = 3 AND options IS DISTINCT FROM $md${"A": "Để tăng tốc độ bus", "B": "Để xóa lỗi trong IPC", "C": "Để mở khóa Active Test", "D": "Có mốc so sánh số liệu khi xuất hiện lỗi"}$md$::jsonb
UNION ALL
SELECT 'LAB-04 post_lab 5 hint' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'post_lab' AND question_order = 5 AND hint IS DISTINCT FROM $md$Đảo cực, chập dây có thể làm hỏng ECU – không bao giờ dùng để tạo lỗi.$md$
UNION ALL
SELECT 'LAB-04 post_lab 10 options' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'post_lab' AND question_order = 10 AND options IS DISTINCT FROM $md${"A": "Bật chìa khóa ON; nếu IPC chưa sáng đủ thì thoát ra rồi mở lại Active Test để app gửi lại chuỗi đánh thức", "B": "Đổi tốc độ CAN sang 125 kbps rồi gửi lại lệnh", "C": "Thay cáp OTG mới rồi gửi lại lệnh", "D": "Xuất CSV rồi khởi động lại máy tính bảng"}$md$::jsonb
UNION ALL
SELECT 'LAB-04 post_lab 10 hint' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'post_lab' AND question_order = 10 AND hint IS DISTINCT FROM $md$IPC cần chìa khóa ON; app gửi chuỗi đánh thức khi mở Active Test lúc VCI đang kết nối.$md$
UNION ALL
SELECT 'LAB-04 post_lab 20 options' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'post_lab' AND question_order = 20 AND options IS DISTINCT FROM $md${"A": "Rút cáp USB OTG → xếp cáp, dụng cụ → ngắt nguồn bench → chìa khóa OFF", "B": "Chìa khóa OFF → rút cáp USB OTG → ngắt nguồn bench → xếp cáp, dụng cụ", "C": "Ngắt nguồn bench → rút cáp USB OTG → chìa khóa OFF → xếp cáp, dụng cụ", "D": "Rút giắc CAN → ngắt nguồn bench → rút cáp USB OTG → chìa khóa OFF"}$md$::jsonb
UNION ALL
SELECT 'LAB-04 post_lab 20 hint' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'post_lab' AND question_order = 20 AND hint IS DISTINCT FROM $md$Theo bước trả bench của bài: chìa khóa OFF, rút cáp USB OTG, ngắt nguồn bench, rồi xếp cáp, dụng cụ theo 5S.$md$
UNION ALL
SELECT 'LAB-04 post_lab 31 question_text' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'post_lab' AND question_order = 31 AND question_text IS DISTINCT FROM $md$VCI Online nhưng ▼ RESPONSE trống khi chìa khóa ON. Bước cô lập nào nên làm trước?$md$
UNION ALL
SELECT 'LAB-04 post_lab 34 options' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'post_lab' AND question_order = 34 AND options IS DISTINCT FROM $md${"A": "App tự tăng tốc độ gửi khi đèn sáng", "B": "Bus đã chuyển sang 1000 kbps", "C": "Có thêm một nguồn gửi 0x421 với chu kỳ khoảng 100 ms", "D": "IPC đang trả lời lại từng frame 0x421"}$md$::jsonb
UNION ALL
SELECT 'LAB-04 post_lab 37 options' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'post_lab' AND question_order = 37 AND options IS DISTINCT FROM $md${"A": "Kim RPM có chỉ đúng giá trị không?", "B": "Raw Monitor có báo VCI Online không?", "C": "Đèn ABS có sáng khi bật không?", "D": "Tệp CSV có đủ cột SOURCE không?"}$md$::jsonb
UNION ALL
SELECT 'LAB-04 post_lab 40 options' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'post_lab' AND question_order = 40 AND options IS DISTINCT FROM $md${"A": "▼ RESPONSE có frame mới từ bus không?", "B": "Màn hình máy tính bảng có đủ sáng không?", "C": "Tệp CSV đã xuất chưa?", "D": "Cần số đang ở vị trí nào?"}$md$::jsonb
UNION ALL
SELECT 'LAB-04 report 1 question_text' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'report' AND question_order = 1 AND question_text IS DISTINCT FROM $md$Mô tả lưu đồ chẩn đoán của nhóm cho chuỗi máy tính bảng → USB → VCI → bus → IPC (3 lỗi mẫu + 2 case): liệt kê các ô quyết định theo thứ tự, mỗi ô ghi câu hỏi Có/Không và dữ liệu dùng để trả lời. Lưu đồ vẽ tay nộp kèm báo cáo giấy. (CĐR01)$md$
UNION ALL
SELECT 'LAB-04 report 2 question_text' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'report' AND question_order = 2 AND question_text IS DISTINCT FROM $md$Bảng tổng hợp 5 lỗi (3 mẫu + 2 case): Triệu chứng | Số liệu Raw Monitor / Active Test (FRAMES, RATE, UNIQUE IDs) | Giả thuyết | Nguyên nhân thật | Cách xác nhận | Thời gian chẩn đoán. (CĐR01, CĐR04)$md$
UNION ALL
SELECT 'LAB-04 report 3 question_text' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'report' AND question_order = 3 AND question_text IS DISTINCT FROM $md$Số liệu an toàn và baseline: điện áp đọc trên màn hình nguồn đầu buổi và cuối buổi (V); FRAMES, RATE và UNIQUE IDs của ▼ RESPONSE đầu buổi và cuối buổi, chênh lệch (%). Bench đã trở về trạng thái bình thường chưa? Nhận xét. (CĐR04, CĐR05)$md$
UNION ALL
SELECT 'LAB-04 report 4 question_text' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'report' AND question_order = 4 AND question_text IS DISTINCT FROM $md$Tự đánh giá theo CĐR01–CĐR05: mỗi CĐR nêu một minh chứng nhóm làm được trong buổi; nêu tình huống suýt mất an toàn nếu có. (CĐR01–CĐR05)$md$
UNION ALL
SELECT 'LAB-04 report 5 question_text' AS muc FROM public.lab_questions WHERE lab_id = (SELECT id FROM public.labs WHERE code = 'LAB-04') AND phase = 'report' AND question_order = 5 AND question_text IS DISTINCT FROM $md$Phân công vai trò trong nhóm (thao tác, ghi số liệu, vẽ lưu đồ) và nhận xét cách phối hợp khi chẩn đoán case chưa biết trước. (CĐR03)$md$;

COMMIT;
