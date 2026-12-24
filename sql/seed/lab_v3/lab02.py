"""Bài 2 – gộp LAB-02 (đèn báo) và LAB-04 cũ (tín hiệu thân xe), 2026-12-13. Bản cũ: _old/lab02.py, _old/lab04.py.
22/12/2026: sửa theo REVIEW_LAB-02 (taplo dùng chung 0x3B3, chuỗi đánh thức, 10 đèn, nhãn nút tiếng Anh, CĐR chi tiết, thời lượng)."""
LAB = {
    "code": "LAB-02",
    "order": 2,
    "title": "Đèn báo và tín hiệu thân xe trên cụm đồng hồ",
    "pre_threshold": 60,
    "description": """### Chuẩn đầu ra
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
Thời lượng tính cho một nhóm 4–5 SV trên một bench. Lớp có nhiều nhóm mà chỉ có một bench thì chia thành nhiều buổi.""",
    "steps": [
        {
            "title": "Lý thuyết nền – Active Test, bit-field và frame gộp",
            "evidence_type": "none",
            "required_count": 0,
            "instruction": """### Chuẩn đầu ra: CĐR1.3, CĐR1.5, CĐR2.1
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
- **Không gửi frame chưa hiểu ý nghĩa** lên xe thật. Bench chỉ dùng cho học tập.""",
            "hint": "Tập đổi nhanh giữa hex và nhị phân, các bước sau dùng liên tục.",
        },
        {
            "title": "Chuẩn bị: an toàn, chuỗi đánh thức và ghi frame nền",
            "evidence_type": "screenshot",
            "required_count": 1,
            "instruction": """### Chuẩn đầu ra: CĐR1.8, CĐR2.2, CĐR3.1, CĐR5.3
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
- B6, B7 của frame nền 0x3B3 và ảnh chụp Raw Monitor ở Bước 7.""",
            "hint": "IPC không sáng: kiểm tra VCI Online và nguồn bench; thoát ra rồi mở lại Active Test để app gửi lại chuỗi đánh thức.",
        },
        {
            "title": "Kiểm tra 6 đèn cảnh báo và 4 đèn báo khác",
            "evidence_type": "active_test",
            "required_count": 10,
            "instruction": """### Chuẩn đầu ra: CĐR1.5, CĐR1.10, CĐR3.2
### Các bước
1. Làm lần lượt với 6 đèn cảnh báo: **Check Engine, ABS, ESP, Airbag, Brake warning, Tire pressure (TPMS)**, rồi 4 đèn báo khác: **Traction control, High beam, Front fog lamp, Rear fog lamp**. Mỗi lần chỉ bật **1 đèn**.
2. Bật icon đèn, xác nhận đèn sáng đúng vị trí trên IPC, đọc frame ON trong Raw Monitor (▲ REQUEST).
3. Tắt icon, xác nhận đèn tắt, đọc frame OFF.
4. Đánh dấu byte khác nhau giữa frame ON và frame OFF, đổi sang nhị phân, tìm bit đổi. Có thể bấm **PAUSE** để dừng màn hình khi đọc, đọc xong bấm **RESUME**. Làm xong một đèn mới sang đèn tiếp theo.

### Kết quả cần ghi
- Bảng 10 đèn: tên đèn | CAN ID | frame ON | frame OFF | byte/bit đổi | sáng đúng | tắt đúng.
- Đèn nào dùng chung CAN ID?""",
            "hint": "Bằng chứng chỉ đếm số lần BẬT icon, cần ít nhất 10 lần. Bật lần lượt đủ 10 đèn, mỗi đèn ít nhất một lần. Frame của đèn sương mù, xi nhan và cửa lấy từ cấu hình app; nếu IPC không phản ứng thì ghi đúng hiện tượng quan sát được và báo GV, chưa kết luận IPC hỏng.",
        },
        {
            "title": "Đo chu kỳ gửi frame Active Test",
            "evidence_type": "raw_frames",
            "required_count": 200,
            "instruction": """### Chuẩn đầu ra: CĐR1.9, CĐR2.3, CĐR4.2
### Các bước
1. Bật **Check Engine** (0x421). Raw Monitor chọn bộ lọc ▲ REQUEST, bấm **CLEAR**.
2. Trong panel bước chọn **5s** rồi bấm **Record 5 s**. Chờ panel báo đã ghi xong.
3. Bấm **PAUSE** trên Raw Monitor. Đọc cột **DELAY** của 0x421 ở 10 dòng liên tiếp; tính trung bình, giá trị nhỏ nhất, lớn nhất.
4. Khi màn hình còn đang PAUSE, bấm **EXPORT .CSV**. Trong tệp, đếm số dòng 0x421 trong 5 s liên tiếp (lọc cột ADDRESS, xem cột TIMESTAMP_MS). Có thể đếm sau buổi trên máy tính.
5. Bấm **RESUME**. Tắt Check Engine; xác nhận 0x421 vẫn được gửi nhưng là frame OFF.

### Kết quả cần ghi
- Bảng 10 giá trị DELAY (ms), trung bình, sai lệch so với 10 ms danh định; đồ thị DELAY theo lần đo.
- Số dòng 0x421 trong 5 s đếm trong CSV, so với số lý thuyết (500). Con số panel báo sau khi Record là tổng mọi CAN ID, cả TX lẫn RX, nên không dùng con số đó.""",
            "hint": "App gửi khoảng 100 frame/s cho mỗi CAN ID đèn/cửa đang dùng; 0x171 chỉ 10 frame/s. 5 giây đủ 200 frame cho bằng chứng.",
        },
        {
            "title": "Frame gộp: đèn ESP + ABS và cửa xe",
            "evidence_type": "active_test",
            "required_count": 6,
            "instruction": """### Chuẩn đầu ra: CĐR1.9, CĐR1.10
### Các bước
1. Kiểm tra icon **Cluster wake-up** và **Lights on** đang tắt (mờ), vì hai icon này dùng chung 0x3B3 với tín hiệu cửa.
2. Tắt hết đèn. Từ frame ON của ESP và ABS đã ghi ở bước kiểm tra 10 đèn, dự đoán trên giấy frame 0x416 khi bật cả hai. Bật **ESP**, rồi bật thêm **ABS**, đọc 0x416 và so với dự đoán. Tắt cả hai.
3. Lần lượt bật từng nút cửa (**Driver door, Passenger door, Rear left door, Rear right door**), mỗi lần 1 cửa; ghi B6, B7 của 0x3B3 so với frame nền.
4. Trên giấy **dự đoán** frame khi Driver door và Passenger door cùng mở, rồi khi cả 4 cửa cùng mở. Bật để kiểm chứng.
5. Tắt hết cửa, xác nhận 0x3B3 trở về frame nền 44 88 C0 0C E6 00 00 00.

### Kết quả cần ghi
- Bảng cửa: B6 (hex, nhị phân) | B7 (hex, nhị phân) | bit bật | hiển thị trên IPC.
- Frame dự đoán và frame đo được cho ESP+ABS, 2 cửa, 4 cửa; đúng/sai, giải thích.
- Bit nào xuất hiện ở mọi cửa? Nhóm đoán ý nghĩa của bit đó.""",
            "hint": "Với các tín hiệu trong bài, gộp bit cho kết quả như phép OR từng byte, ví dụ 0x05 OR 0x0A = 0x0F.",
        },
        {
            "title": "Xi nhan và hazard: đo chu kỳ nháy",
            "evidence_type": "raw_frames",
            "required_count": 300,
            "instruction": """### Chuẩn đầu ra: CĐR1.9, CĐR2.3
### Các bước
1. Raw Monitor chọn bộ lọc ▲ REQUEST, bấm **CLEAR**. Bật **Left turn signal**. Trong panel bước chọn **10s** rồi bấm **Record 10 s**.
2. Trong Raw Monitor theo dõi 0x3B2: frame gửi dày (DELAY ≈ 10 ms) nhưng nội dung đổi qua lại giữa 2 giá trị.
3. Ghi xong thì bấm ngay **PAUSE** rồi **EXPORT .CSV**. Từ cột TIMESTAMP_MS, lấy 5 khoảng thời gian liên tiếp giữa hai lần nội dung 0x3B2 đổi; mỗi khoảng là một lần sáng hoặc một lần tắt. Phần tính trong CSV có thể làm sau buổi.
4. Bấm **RESUME**, tắt xi nhan trái. Bật lần lượt **Right turn signal** và **Hazard lights**, mỗi loại ghi nội dung 0x3B2 lúc đèn sáng rồi tắt. Không cần đo thời gian cho hai loại này.

### Lưu ý
- Bộ đệm Raw Monitor chỉ giữ 50.000 frame gần nhất. Các luồng frame OFF của những đèn đã dùng vẫn chạy, nên bộ đệm có thể chỉ còn khoảng một phút gần nhất. Phải xuất CSV ngay sau khi ghi.

### Kết quả cần ghi
- Bảng 5 khoảng đổi trạng thái của xi nhan trái (ms), trung bình, sai số so với 500 ms.
- Tần số nháy, tính bằng 60.000 / (2 × Δt TB) lần/phút với Δt TB tính bằng ms. Nội dung 0x3B2 lúc đèn sáng của trái, phải, hazard; byte nào khác nhau.""",
            "hint": "Sáng 500 ms và tắt 500 ms là một chu kỳ 1 s, tức 60 lần/phút.",
        },
        {
            "title": "Cần số và nút điều hướng: suy luận rồi kiểm chứng",
            "evidence_type": "active_test",
            "required_count": 9,
            "instruction": """### Chuẩn đầu ra: CĐR1.9, CĐR1.10, CĐR2.1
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
- Bảng nút: nút | frame PRESS | bit bật. Khoảng PRESS → RELEASE. Frame UP dự đoán và kết quả kiểm chứng.""",
            "hint": "DOWN là bit 0 nên frame PRESS của DOWN là 01 00 01 00 …; làm tương tự cho UP.",
        },
        {
            "title": "Hai nguồn cùng một CAN ID",
            "evidence_type": "screenshot",
            "required_count": 1,
            "instruction": """### Chuẩn đầu ra: CĐR1.10, CĐR2.2, CĐR5.3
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
- Giải thích hiện tượng; liên hệ lỗi trên xe thật khi lắp thêm thiết bị gửi frame.""",
            "hint": "IPC dùng frame mới nhất nhận được, nên frame đến sau ghi đè trạng thái của frame trước.",
        },
        {
            "title": "Kết thúc: tắt toàn bộ, kiểm tra dữ liệu và trả bench",
            "evidence_type": "screenshot",
            "required_count": 1,
            "instruction": """### Chuẩn đầu ra: CĐR4.1, CĐR4.3, CĐR5.1, CĐR5.2
### Các bước
1. Tắt mọi icon và nút cửa trong Active Test. Xác nhận IPC không còn đèn cảnh báo nào do app bật; bấm **Take screenshot** màn hình Active Test.
2. Kiểm tra các tệp CSV đã xuất ở bước đo chu kỳ, bước xi nhan và bước hai nguồn có trong thư mục Download của máy tính bảng (thông báo ghi Saved to Downloads). Không cần xuất thêm.
3. Rút cáp USB OTG, ngắt nguồn bench, dọn bàn theo 5S.

### Lưu ý
- Sau khi tắt icon, app vẫn gửi frame OFF mỗi 10 ms, và luồng cần số 0x171 vẫn chạy mỗi 100 ms. Các luồng phát vẫn chạy khi đổi qua lại giữa Active Test và Raw Monitor; chúng dừng khi rút cáp OTG hoặc vào màn hình OBD-II. Trong bài này không dùng OBD-II.

### Kết quả cần ghi
- Kết luận: các đèn và tín hiệu đã kiểm tra Đạt / Không đạt; tình trạng IPC.
- Nếu một đèn không sáng khi Active Test: lỗi nghi ở đâu?""",
            "hint": "Active Test gửi đúng frame mà đèn không sáng → nghi IPC/đèn.",
        },
    ],
    "pre": [
        {
            "text": "Trên bench, Active Test làm sáng đèn báo trên IPC bằng cách nào?",
            "options": {"A": "Đọc mã lỗi OBD-II từ BCM", "B": "App phát thay frame broadcast của ECU tương ứng lên bus CAN", "C": "Cấp điện trực tiếp vào bóng đèn", "D": "Ghi lại firmware IPC"},
            "answer": "B", "lo": "CĐR01",
            "hint": "Bench không có ECU động cơ/ABS; app phát frame broadcast thay chúng.",
        },
        {
            "text": "Active Test bật được đèn ABS trên IPC bình thường, nhưng trên xe thật đèn ABS không bao giờ sáng khi có lỗi ABS. Lỗi nhiều khả năng nằm ở đâu?",
            "options": {"A": "Bóng đèn ABS trên IPC", "B": "Phần mềm Active Test", "C": "Phía ECU ABS / cảm biến / mạng gửi tín hiệu", "D": "Nguồn máy tính bảng"},
            "answer": "C", "lo": "CĐR01",
            "hint": "Active Test chứng minh IPC + đèn tốt → khoanh vùng lỗi về phía nguồn tín hiệu.",
        },
        {
            "text": "Bulb check khi bật chìa khóa ON có mục đích gì trong bảo dưỡng?",
            "options": {"A": "Xóa mã lỗi", "B": "Hiệu chuẩn kim đồng hồ", "C": "Sạc ắc quy", "D": "Tự kiểm tra đèn cảnh báo còn hoạt động, tránh che giấu lỗi thật"},
            "answer": "D", "lo": "CĐR01",
            "hint": "Đèn không sáng khi bulb check = hỏng đèn/mạch, lỗi thật sẽ không được báo.",
        },
        {
            "text": "Byte B0 của frame Check Engine đổi từ 0x0C (ON) sang 0x00 (OFF). Những bit nào thay đổi?",
            "options": {"A": "Bit 2 và bit 3", "B": "Bit 0 và bit 1", "C": "Bit 4 và bit 5", "D": "Bit 7"},
            "answer": "A", "lo": "CĐR01",
            "hint": "0x0C = 0000 1100b → bit 2 và bit 3.",
        },
        {
            "text": "Khi bật 1 đèn bằng Active Test, app gửi frame ON như thế nào?",
            "options": {"A": "Gửi 1 lần duy nhất", "B": "Gửi mỗi 1 giây", "C": "Lặp liên tục mỗi 10 ms cho đến khi bấm tắt", "D": "Chỉ gửi khi IPC hỏi"},
            "answer": "C", "lo": "CĐR01",
            "hint": "Frame broadcast được phát định kỳ; app lặp 10 ms để IPC giữ trạng thái.",
        },
    ],
    "post": [
        {
            "text": "Bật ESP rồi bật thêm ABS. Frame 0x416 trong Raw Monitor là gì?",
            "options": {"A": "40 00 02 12 00 50 00 02", "B": "40 00 02 12 00 00 80 02", "C": "40 00 02 12 00 00 00 02", "D": "40 00 02 12 00 50 80 02"},
            "answer": "D", "lo": "CĐR01",
            "hint": "Frame gộp: ESP ghi B5 = 50, ABS ghi B6 = 80 trên cùng nền OFF.",
        },
        {
            "text": "Đèn Túi khí (0x04C): ON 40 AF FF 12 00 50 00 02, OFF 00 AF FF 12 00 50 00 02. Byte nào điều khiển đèn?",
            "options": {"A": "B0", "B": "B1", "C": "B5", "D": "B7"},
            "answer": "A", "lo": "CĐR01",
            "hint": "Chỉ B0 khác nhau (0x40 ↔ 0x00).",
        },
        {
            "text": "Xi nhan trái đang bật. Chu kỳ nháy quan sát được là bao nhiêu?",
            "options": {"A": "10 ms", "B": "Khoảng 1 s (sáng 500 ms, tắt 500 ms)", "C": "100 ms", "D": "5 s"},
            "answer": "B", "lo": "CĐR01",
            "hint": "Frame 0x3B2 đổi giữa ON và OFF mỗi 500 ms; frame vẫn gửi mỗi 10 ms.",
        },
        {
            "text": "Đã tắt hết đèn trên 0x416 nhưng Raw Monitor (▲ REQUEST) vẫn thấy 0x416 gửi mỗi 10 ms. Điều này là gì?",
            "options": {"A": "Lỗi app, phải khởi động lại", "B": "BCM đang phát 0x416", "C": "Bình thường: app tiếp tục gửi frame OFF để giữ đèn tắt", "D": "VCI bị kẹt bộ đệm"},
            "answer": "C", "lo": "CĐR02",
            "hint": "Sau khi tắt hết icon trên 1 ID, app vẫn gửi frame OFF mỗi 10 ms.",
        },
        {
            "text": "Active Test gửi đúng frame bật đèn Cảnh báo phanh (thấy trong ▲ REQUEST) nhưng đèn trên IPC không sáng, các đèn khác vẫn sáng. Kết luận hợp lý?",
            "options": {"A": "Nghi đèn/mạch hiển thị của đèn đó trên IPC", "B": "Bus CAN đứt", "C": "Sai tốc độ CAN", "D": "Máy tính bảng hỏng"},
            "answer": "A", "lo": "CĐR01",
            "hint": "Các đèn khác sáng → bus và tốc độ ổn; chỉ 1 đèn lỗi → khoanh vùng tại IPC/đèn đó.",
        },
    ],
    "report": [
        {
            "type": "free_text",
            "text": "Bảng kết quả 10 đèn báo (6 đèn cảnh báo và 4 đèn báo khác): tên đèn, CAN ID, frame ON, frame OFF, byte/bit thay đổi, Đạt/Không đạt. Viết 1 đoạn nhận xét tình trạng cụm đồng hồ. (CĐR01, CĐR04)",
            "hint": "Chỉ ghi số liệu nhóm đo được.",
            "lo": "CĐR04",
        },
        {
            "type": "free_text",
            "text": "Bảng giải mã bit-field: 4 cửa (B6, B7), cần số (B1), 5 nút điều hướng (B0/B2), có cột hex, nhị phân và bit bật; ghi kèm frame 0x416 đo được khi bật ESP + ABS. (CĐR01)",
            "hint": "Mỗi bảng ghi rõ CAN ID. Ảnh chụp IPC và bảng vẽ tay nộp trong báo cáo giấy.",
            "lo": "CĐR01",
        },
        {
            "type": "free_text",
            "text": "Số liệu đo thời gian: chu kỳ gửi 0x421 (10 giá trị DELAY), chu kỳ nháy xi nhan trái (5 lần đo), chu kỳ gửi 0x171 (đọc ở cột DELAY). Tính trung bình, sai số so với giá trị danh định và giải thích nguyên nhân sai lệch. (CĐR01, CĐR02)",
            "hint": "Sai lệch có thể do bộ đệm USB, thời điểm app ghi nhận frame, độ phân giải đồng hồ máy tính bảng.",
            "lo": "CĐR01",
        },
        {
            "type": "free_text",
            "text": "Frame gộp và hai nguồn cùng 0x3B3: so sánh dự đoán với kết quả (ESP+ABS, 2 cửa, 4 cửa, nút UP); giải thích hiện tượng quan sát được trên IPC và nêu 2 nguyên tắc an toàn khi gửi frame CAN trên xe thật. (CĐR01, CĐR05)",
            "hint": "Liên hệ thiết bị lắp thêm (camera, định vị…) trên xe thật.",
            "lo": "CĐR05",
        },
        {
            "type": "free_text",
            "text": "Phân công trong nhóm (thao tác, quan sát IPC, ghi bảng) và tự đánh giá đóng góp của từng thành viên. (CĐR03)",
            "hint": "Ghi họ tên và vai trò từng thành viên có mặt.",
            "lo": "CĐR03",
        },
    ],
}
