LAB = {
    "code": "LAB-01",
    "order": 1,
    "title": "Thiết bị chẩn đoán và mạng CAN trên bench",
    "pre_threshold": 60,
    "description": """### Chuẩn đầu ra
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
Thời lượng tính cho một nhóm trên một bench. Mỗi nhóm cần một bench; lớp có nhiều nhóm mà chỉ có một bench thì chia thành nhiều buổi.""",
    "steps": [
        {
            "title": "Lý thuyết nền",
            "evidence_type": "none",
            "required_count": 0,
            "instruction": """### Chuẩn đầu ra: CĐR1.3, CĐR2.1, CĐR5.3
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
- 5S gồm Sàng lọc, Sắp xếp, Sạch sẽ, Săn sóc và Sẵn sàng.""",
            "hint": "RATE và UNIQUE IDs luôn tính theo bộ lọc đang chọn. Đổi bộ lọc thì hai số này đổi theo, dù lưu lượng trên bus không đổi.",
        },
        {
            "title": "Kiểm tra an toàn trước khi cấp nguồn",
            "evidence_type": "none",
            "required_count": 0,
            "instruction": """### Chuẩn đầu ra: CĐR1.8, CĐR2.2, CĐR5.1, CĐR5.3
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
- Ảnh chụp màn hình nguồn và chỗ đấu dây ở cọc nguồn, chụp trước khi cấp điện.""",
            "hint": "Điện áp nguồn 12 V hợp lý nằm khoảng 12–14 V. Nếu màn hình nguồn báo quá dòng hoặc điện áp tụt mạnh, ngắt nguồn ngay và kiểm tra lại dây.",
        },
        {
            "title": "Kết nối VCI và kiểm tra trạng thái",
            "evidence_type": "screenshot",
            "required_count": 1,
            "instruction": """### Chuẩn đầu ra: CĐR2.1, CĐR2.2
Trong bước này: kết nối đúng chuỗi máy tính bảng → CP2102 → STM32 → MCP2515 → bus.

### Các bước
1. Cấp điện cho bench: bật ngõ ra của bộ nguồn. Nếu ở bước trước đã rút giắc nguồn bench thì cắm lại giắc khi bộ nguồn đang tắt, rồi mới bật bộ nguồn. Đọc lại điện áp trên màn hình nguồn khi bench đã có tải.
2. Cắm cáp USB OTG từ máy tính bảng vào VCI, cho phép app truy cập thiết bị USB nếu Android hỏi. VCI lấy nguồn qua cáp này; quan sát đèn báo trên VCI nếu có.
3. Bấm **Connect** cạnh ô trạng thái VCI trên thanh tiêu đề, rồi trên panel bấm **Open Raw Monitor**. Kiểm tra Raw Monitor hiện **VCI Online**.
4. Vào **Settings → CAN Bus Speed**, xác nhận đang là **500 kbps**. Nếu phải đổi, bấm **Disconnect** rồi **Connect** để VCI nhận tốc độ mới.
5. Quay lại Raw Monitor, bấm **Take screenshot** trên panel.

### Kết quả cần ghi
- Trạng thái VCI, Online hay Offline, và tốc độ CAN.
- Đèn báo trên VCI sau khi cắm cáp (nếu có).""",
            "hint": "Vẫn hiện VCI Offline: rút ra cắm lại cáp OTG, kiểm tra đầu cắm rồi bấm Connect lần nữa. Cáp lỏng thì VCI mất cả nguồn lẫn kết nối.",
        },
        {
            "title": "Nghe lưu lượng nền: trước và sau khi đánh thức IPC",
            "evidence_type": "raw_frames",
            "required_count": 20,
            "instruction": """### Chuẩn đầu ra: CĐR1.5, CĐR1.6, CĐR1.10, CĐR3.1, CĐR3.2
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
- Nhận xét: việc đánh thức IPC ảnh hưởng thế nào đến lưu lượng bus?""",
            "hint": "RATE chỉ tính các frame đang hiện theo bộ lọc. Trước khi đánh thức, ▼ RESPONSE không có frame là đúng với bench. Đã bật Cluster wake-up mà bus vẫn im lặng thì kiểm tra CAN Bus Speed 500 kbps và giắc CAN; báo GV nếu vẫn không có frame.",
        },
        {
            "title": "Xác định chu kỳ và danh sách ID",
            "evidence_type": "screenshot",
            "required_count": 1,
            "instruction": """### Chuẩn đầu ra: CĐR1.3, CĐR1.9, CĐR4.1, CĐR4.2
Trong bước này: đọc thông số đặc trưng của các frame định kỳ do các ECU trên bench phát ra.

### Các bước
1. IPC đã được đánh thức và icon Cluster wake-up đang bật từ bước trước. Giữ bộ lọc **▼ RESPONSE**.
2. Bấm **PAUSE**, đếm số lần mỗi ID xuất hiện trong một màn hình, chọn **5 CAN ID** xuất hiện nhiều nhất. Nếu màn hình có ít hơn 5 ID thì lấy tất cả các ID thấy được.
3. Vẫn để PAUSE. Với mỗi ID, đọc cột **DELAY** ở 3 frame khác nhau, tính chu kỳ trung bình (ms) và số frame/s = 1000 / chu kỳ.
4. So các frame của cùng một ID trên màn hình, ghi byte nào thay đổi theo thời gian, byte nào luôn cố định.
5. Vẫn để PAUSE, bấm **Take screenshot** khi màn hình có thanh thống kê và các ID đã chọn. Chụp xong bấm **RESUME**.

### Kết quả cần ghi
- Bảng: CAN ID, chu kỳ (ms), số frame/giây, byte thay đổi.
- ID nào có chu kỳ nhanh nhất? Chậm nhất? Biểu đồ cột vẽ ở báo cáo.""",
            "hint": "DELAY của một ID dao động mạnh giữa 3 lần đọc thì đọc thêm vài frame rồi lấy trung bình. Chỉ ghi các ID thật sự thấy trên màn hình.",
        },
        {
            "title": "Phân biệt frame TX của app và RX từ bus",
            "evidence_type": "active_test",
            "required_count": 1,
            "instruction": """### Chuẩn đầu ra: CĐR2.1, CĐR2.3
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
- RATE ở ▲ REQUEST khi icon bật và khi icon tắt; RATE ở ▼ RESPONSE.""",
            "hint": "Riêng 0x3B3 app gửi khoảng 100 frame/s. Chu kỳ đo được thường dài hơn 10 ms một chút vì máy tính bảng còn mất thời gian xử lý giữa hai lần gửi.",
        },
        {
            "title": "Xuất CSV và kiểm tra dữ liệu",
            "evidence_type": "screenshot",
            "required_count": 1,
            "instruction": """### Chuẩn đầu ra: CĐR1.9, CĐR1.10, CĐR4.1, CĐR4.3
Trong bước này: lưu dữ liệu đo để phân tích và làm báo cáo.

### Các bước
1. Trong Raw Monitor chọn bộ lọc **ALL**, bấm **CLEAR**. Lúc này app vẫn phát frame OFF của 0x3B3 nên danh sách có cả TX lẫn RX.
2. Chờ khoảng 30 giây rồi bấm **PAUSE**.
3. Bấm **EXPORT .CSV**. Thông báo có tên tệp chỉ hiện vài giây: bấm **Take screenshot** ngay và ghi tên tệp. Xong bấm **RESUME**.
4. Mở tệp CSV trong thư mục Download của máy tính bảng (thông báo ghi Saved to Downloads) hoặc chép sang máy tính. Kiểm tra tệp có cột chiều truyền **DIRECTION** và cột nguồn **SOURCE**.
5. Thời gian ghi = (TIMESTAMP_MS dòng cuối − TIMESTAMP_MS dòng đầu) / 1000. Đếm số dòng TX, số dòng RX và số dòng của CAN ID đã chọn ở bước Xác định chu kỳ và danh sách ID (mục 3.7).

### Kết quả cần ghi
- Tên tệp, tổng số dòng, số dòng TX / RX, thời gian ghi, số dòng của CAN ID đã chọn.""",
            "hint": "EXPORT .CSV chỉ xuất các frame đang hiện theo bộ lọc, tối đa 50.000 frame gần nhất. Chọn ALL trước khi xuất. Dòng app gửi có DIRECTION = TX, SOURCE = active_test.",
        },
        {
            "title": "Kết thúc buổi: ngắt nguồn và 5S",
            "evidence_type": "none",
            "required_count": 0,
            "instruction": """### Chuẩn đầu ra: CĐR1.8, CĐR5.1, CĐR5.3
Trong bước này: kết thúc an toàn, trả bench về trạng thái ban đầu.

### Các bước
1. Tắt mọi icon đang bật trong Active Test. Nếu đã đổi CAN Bus Speed thì trả về 500 kbps.
2. Rút cáp USB OTG. Khi cáp đã rút, app không còn phát frame xuống bus.
3. Ngắt nguồn bench.
4. Thu dọn dây, cáp về vị trí; vệ sinh bàn (5S).

### Kết quả cần ghi
- Checklist kết thúc đã đủ 4 mục.""",
            "hint": "Luôn ngắt nguồn trước khi tháo giắc nguồn và giắc CAN.",
        },
    ],
    "pre": [
        {
            "text": "Bus CAN của bench IPC + BCM Ford Ranger chạy ở tốc độ nào?",
            "options": {"A": "125 kbps", "B": "250 kbps", "C": "500 kbps", "D": "1000 kbps"},
            "answer": "C", "lo": "CĐR01",
            "hint": "Bench dùng CAN 500 kbps, ID 11-bit; app đặt 500 kbps khi kết nối.",
        },
        {
            "text": "Trong chuỗi VCI, linh kiện nào là bộ điều khiển CAN?",
            "options": {"A": "MCP2515", "B": "CP2102", "C": "Máy tính bảng", "D": "Cụm chìa khóa"},
            "answer": "A", "lo": "CĐR02",
            "hint": "CP2102 chuyển USB sang UART; MCP2515 là bộ điều khiển CAN của VCI.",
        },
        {
            "text": "Ở trạng thái lặn (recessive), điện áp CAN-H và CAN-L xấp xỉ bao nhiêu?",
            "options": {"A": "CAN-H 5 V, CAN-L 0 V", "B": "Cả hai khoảng 2,5 V", "C": "Cả hai 12 V", "D": "CAN-H 3,5 V, CAN-L 1,5 V"},
            "answer": "B", "lo": "CĐR01",
            "hint": "Recessive: cả hai ~2,5 V (chênh lệch ~0). Dominant: CAN-H ~3,5 V, CAN-L ~1,5 V.",
        },
        {
            "text": "Trước khi cấp nguồn bench, thao tác an toàn đúng là gì?",
            "options": {"A": "Cấp nguồn rồi mới kiểm tra dây và giắc", "B": "Vặn nguồn lên 18 V để bench chắc chắn đủ điện", "C": "Tháo giắc IPC khi đang có điện để kiểm tra", "D": "Đọc điện áp trên màn hình nguồn và kiểm tra đúng cực 12 V"},
            "answer": "D", "lo": "CĐR05",
            "hint": "Đảo cực 12 V có thể làm hỏng BCM/IPC ngay, phải kiểm tra trước khi cấp nguồn.",
        },
        {
            "text": "Một CAN ID có DELAY giữa 2 frame liên tiếp luôn khoảng 100 ms. ID này phát bao nhiêu frame mỗi giây?",
            "options": {"A": "Khoảng 1", "B": "Khoảng 100", "C": "Khoảng 10", "D": "Không xác định được"},
            "answer": "C", "lo": "CĐR01",
            "hint": "Số frame/giây ≈ 1000 / chu kỳ (ms) = 1000 / 100 = 10.",
        },
    ],
    "post": [
        {
            "text": "Trong Raw Monitor, chọn bộ lọc ▼ RESPONSE thì bạn đang xem frame nào?",
            "options": {"A": "Frame do app gửi xuống bus", "B": "Frame VCI nhận được từ bus", "C": "Chỉ frame lỗi", "D": "Chỉ frame đánh thức"},
            "answer": "B", "lo": "CĐR02",
            "hint": "▼ RESPONSE = RX, nhận từ bus; ▲ REQUEST = TX, app gửi.",
        },
        {
            "text": "Bật icon Cluster wake-up trong Active Test, bộ lọc ▲ REQUEST thấy 0x3B3 với DELAY khoảng 10 ms. Tốc độ phát của ID này xấp xỉ?",
            "options": {"A": "100 frame/s", "B": "10 frame/s", "C": "1 frame/s", "D": "1000 frame/s"},
            "answer": "A", "lo": "CĐR01",
            "hint": "App gửi lặp khoảng 10 ms một lần, nên 1000 / 10 = 100 frame/s.",
        },
        {
            "text": "Raw Monitor hiện VCI Online nhưng ▼ RESPONSE không có frame nào dù đã mở Active Test để đánh thức IPC. Cần kiểm tra gì trước?",
            "options": {"A": "Cài lại app", "B": "Thay máy tính bảng khác", "C": "Đổi sang màn hình OBD-II", "D": "Tốc độ CAN 500 kbps và giắc CAN-H/CAN-L tại VCI"},
            "answer": "D", "lo": "CĐR02",
            "hint": "VCI Online nghĩa là đoạn máy tính bảng – VCI ổn; mất frame thường do sai tốc độ hoặc dây CAN.",
        },
        {
            "text": "Trước khi mở Active Test, ▼ RESPONSE không có frame nào. Sau khi app gửi chuỗi đánh thức, bus có vài chục frame mỗi giây. Giải thích hợp lý nhất?",
            "options": {"A": "VCI chỉ nhận được frame sau khi mở Active Test", "B": "Bus đổi sang 125 kbps", "C": "IPC ở chế độ ngủ, chỉ phát frame sau khi nhận frame đánh thức", "D": "App tự xóa frame"},
            "answer": "C", "lo": "CĐR01",
            "hint": "ECU thân xe ngủ để tiết kiệm điện và thức dậy khi nhận frame trạng thái khóa điện; trên bench app phát thay frame này.",
        },
        {
            "text": "Trong tệp CSV xuất từ Raw Monitor, cột nào giúp tách frame app gửi khỏi frame nhận từ bus?",
            "options": {"A": "DLC", "B": "DIRECTION / SOURCE", "C": "TIMESTAMP_MS", "D": "ADDRESS"},
            "answer": "B", "lo": "CĐR02",
            "hint": "DIRECTION cho biết TX/RX; SOURCE = active_test với frame do Active Test gửi.",
        },
    ],
    "report": [
        {
            "type": "free_text",
            "text": "Bảng thông số mạng CAN quan sát được: so sánh trước / sau khi đánh thức IPC (FRAMES, RATE trung bình, UNIQUE IDs) và 5 CAN ID chính (chu kỳ ms, frame/s, byte thay đổi). Nhận xét kết quả. (CĐR01, CĐR04)",
            "hint": "Chỉ ghi số liệu nhóm đo thật trên bench.",
            "lo": "CĐR01",
        },
        {
            "type": "free_text",
            "text": "Ghi điện áp đọc được trên màn hình nguồn bench trước và sau khi cấp điện cho bench (V), cực tính đúng hay sai, và các điểm an toàn nhóm đã kiểm tra trước khi cấp điện. (CĐR05)",
            "hint": "Ảnh màn hình nguồn và chỗ đấu dây ở cọc nguồn dán vào báo cáo giấy, không nộp ở đây.",
            "lo": "CĐR05",
        },
        {
            "type": "free_text",
            "text": "Liệt kê các khâu của chuỗi thiết bị chẩn đoán từ máy tính bảng tới bus CAN của bench (IPC, BCM) và chuẩn giao tiếp giữa từng khâu. (CĐR02)",
            "hint": "Ghi USB, UART 460800 bps, SPI, CAN 500 kbps đúng chỗ. Sơ đồ khối vẽ ở báo cáo giấy.",
            "lo": "CĐR02",
        },
        {
            "type": "free_text",
            "text": "Phân công công việc trong nhóm (ai thao tác máy tính bảng, ai quan sát IPC, ai bấm giờ và ghi số liệu) và cách nhóm đổi vai giữa các bước. (CĐR03)",
            "hint": "Ghi họ tên và vai trò từng thành viên có mặt.",
            "lo": "CĐR03",
        },
    ],
}
