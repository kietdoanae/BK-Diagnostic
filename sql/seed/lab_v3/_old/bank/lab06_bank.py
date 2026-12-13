# Ngân hàng câu hỏi bổ sung cho LAB-06 — Tổng hợp: chẩn đoán lỗi do giảng viên tạo.
# Số liệu CAN lấy từ lab02.py, lab03.py, lab04.py, lab05.py, lab06.py và spec v3 (2026-12-12).

PRE_EXTRA = [
    {
        "text": "Lỗi nào sau đây thuộc danh sách lỗi GV được phép tạo trên bench ở LAB-06?",
        "options": {
            "A": "Tháo điện trở đầu cuối của bus CAN",
            "B": "Đặt sai tốc độ CAN trong app, vd 125 kbps",
            "C": "Chập dây CAN-H với dây nguồn 12 V",
            "D": "Đảo cực nguồn 12 V cấp cho IPC",
        },
        "answer": "B",
        "hint": "Lỗi chỉ thuộc nhóm an toàn, phục hồi được; sai tốc độ CAN trong app là một trong số đó.",
    },
    {
        "text": "Khi nghi lỗi ở dây CAN, nhóm được phép tự làm gì?",
        "options": {
            "A": "Tắt nguồn bench rồi kiểm tra, cắm lại giắc CAN-H/CAN-L tại khối nối VCI",
            "B": "Nối tắt CAN-H với CAN-L để xem bus có thay đổi không",
            "C": "Tháo điện trở đầu cuối để đo lại điện trở bus",
            "D": "Giữ nguồn bench và rút cắm giắc CAN liên tục để thử",
        },
        "answer": "A",
        "hint": "Nhóm không được chập dây hay tháo điện trở đầu cuối; thao tác giắc chỉ khi đã tắt nguồn.",
    },
    {
        "text": "Bản ghi baseline đầu buổi được lưu bằng chức năng nào và trong bao lâu?",
        "options": {
            "A": "EXPORT .CSV, ghi trong 5 giây",
            "B": "Frame Composer, lặp trong 30 giây",
            "C": "Ghi N giây, chọn 30 giây",
            "D": "Gauge Start, chạy trong 10 giây",
        },
        "answer": "C",
        "hint": "Bước baseline: dùng Ghi N giây (chọn 30 giây) để lưu bản ghi.",
    },
    {
        "text": "Ở bước kiểm tra an toàn đầu buổi, đồng hồ VOM dùng để làm gì trước khi cấp nguồn?",
        "options": {
            "A": "Đo tốc độ bit của bus CAN",
            "B": "Đo chu kỳ gửi frame của app",
            "C": "Đo nhiệt độ nước làm mát trên IPC",
            "D": "Đo điện áp nguồn bench và xác nhận đúng cực",
        },
        "answer": "D",
        "hint": "An toàn điện 12 V: đo điện áp, xác nhận đúng cực (+/−) rồi mới cấp nguồn.",
    },
    {
        "text": "Nhóm vừa thấy triệu chứng đã đoán ngay được nguyên nhân. Theo hướng dẫn, nên làm gì tiếp?",
        "options": {
            "A": "Sửa ngay theo phỏng đoán để tiết kiệm thời gian",
            "B": "Thu thập dữ liệu chứng minh giả thuyết rồi mới sửa",
            "C": "Bỏ qua case này và chuyển sang case khác",
            "D": "Báo GV kết thúc case vì đã biết nguyên nhân",
        },
        "answer": "B",
        "hint": "Đừng sửa ngay khi đoán được; cần dữ liệu chứng minh giả thuyết trước.",
    },
    {
        "text": "Thứ tự đúng của chuỗi khoanh vùng lỗi dùng trong LAB-06 là gì?",
        "options": {
            "A": "Tablet → VCI → USB → IPC → bus",
            "B": "IPC → bus → Tablet → USB → VCI",
            "C": "Tablet → USB → VCI → bus → IPC",
            "D": "VCI → Tablet → bus → USB → IPC",
        },
        "answer": "C",
        "hint": "Lệnh đi từ tablet qua USB, VCI, ra bus CAN rồi tới IPC.",
    },
    {
        "text": "Mỗi nhóm phải chẩn đoán bao nhiêu case lỗi bốc thăm trong buổi?",
        "options": {"A": "1 case", "B": "2 case", "C": "5 case", "D": "3 case"},
        "answer": "D",
        "hint": "GV tạo lỗi, mỗi nhóm bốc thăm 3 case.",
    },
    {
        "text": "Vì sao LAB-06 không dùng màn hình OBD để đọc mã lỗi trên bench?",
        "options": {
            "A": "Vì bench không có PCM, BCM không trả lời yêu cầu OBD",
            "B": "Vì tốc độ CAN 500 kbps quá chậm cho OBD",
            "C": "Vì VCI chỉ đọc được ID 29-bit",
            "D": "Vì IPC chặn mọi frame có ID 11-bit",
        },
        "answer": "A",
        "hint": "Bench chỉ có IPC + BCM + khóa; công cụ dùng là Active Test và Raw Monitor.",
    },
    {
        "text": "Muốn biết lệnh Active Test có thật sự được app gửi xuống bus hay không, chọn filter nào trong Raw Monitor?",
        "options": {
            "A": "▼ RESPONSE",
            "B": "▲ REQUEST",
            "C": "UNIQUE IDs",
            "D": "EXPORT .CSV",
        },
        "answer": "B",
        "hint": "▲ REQUEST = frame app gửi (TX); ▼ RESPONSE = frame nhận từ bus (RX).",
    },
    {
        "text": "Chìa khóa đã ON nhưng IPC vẫn không sáng sau khi kết nối. Cách gửi lại chuỗi wake-up là gì?",
        "options": {
            "A": "Đổi tốc độ CAN sang 125 kbps rồi đổi lại",
            "B": "Bấm EXPORT .CSV",
            "C": "Rút rồi cắm lại USB để app tự gửi lại wake-up",
            "D": "Bấm Gauge Start trong Gauge Control",
        },
        "answer": "C",
        "hint": "App tự gửi chuỗi 22 frame wake-up khi vừa kết nối USB.",
    },
    {
        "text": "Frame Composer đang gửi ở chế độ LẶP LẠI. Muốn ngừng gửi, bấm nút nào?",
        "options": {
            "A": "CLEAR",
            "B": "Ghi N giây",
            "C": "EXPORT .CSV",
            "D": "DỪNG",
        },
        "answer": "D",
        "hint": "DỪNG kết thúc việc gửi lặp; CLEAR chỉ xóa danh sách frame đang hiển thị.",
    },
    {
        "text": "Trả bench về đúng trạng thái baseline trước khi rời bàn ứng với chữ S nào trong 5S?",
        "options": {"A": "Sẵn sàng", "B": "Sàng lọc", "C": "Sạch sẽ", "D": "Sắp xếp"},
        "answer": "A",
        "hint": "Sẵn sàng: trả bench về trạng thái chuẩn khi kết thúc.",
    },
    {
        "text": "Phần thuyết trình nhóm 5 phút cuối buổi gắn trực tiếp nhất với chuẩn đầu ra nào?",
        "options": {
            "A": "L.O.5 – Tuân thủ an toàn",
            "B": "L.O.6 – Dùng thiết bị chuyên dụng",
            "C": "L.O.2 – Thực hiện chẩn đoán cơ bản",
            "D": "L.O.4 – Thiết kế báo cáo, trình bày",
        },
        "answer": "D",
        "hint": "L.O.4 gồm báo cáo, bảng số liệu và trình bày; LAB-06 thể hiện qua thuyết trình.",
    },
    {
        "text": "Vẽ lưu đồ chẩn đoán cho lỗi chưa biết trước thể hiện chuẩn đầu ra nào?",
        "options": {
            "A": "L.O.3 – Hợp tác nhóm",
            "B": "L.O.1 – Vẽ quy trình chẩn đoán",
            "C": "L.O.5 – Tuân thủ an toàn",
            "D": "L.O.6 – Dùng thiết bị chuyên dụng",
        },
        "answer": "B",
        "hint": "L.O.1 là vẽ quy trình chẩn đoán, bảo dưỡng.",
    },
    {
        "text": "Ở Case 3, việc xác nhận cuối cùng sau khi sửa phải làm bằng cách nào?",
        "options": {
            "A": "Dùng Active Test bật rồi tắt ít nhất 2 đèn báo hoặc cần số",
            "B": "Chỉ chụp màn hình trạng thái kết nối VCI",
            "C": "Chỉ xuất file CSV của Raw Monitor",
            "D": "Hỏi nhóm bên cạnh xem IPC có sáng không",
        },
        "answer": "A",
        "hint": "Case 3 yêu cầu bằng chứng Active Test: bật/tắt ít nhất 2 chức năng.",
    },
]

POST_EXTRA = [
    {
        "text": "Đèn Check Engine vẫn sáng dù đã tắt icon. ▲ REQUEST thấy 0x421 xen kẽ 0C 4A 06 12 00 50 00 02 và 00 4A 06 12 00 50 00 02. Kết luận nào đúng?",
        "options": {
            "A": "IPC hỏng nên không nhận frame OFF",
            "B": "Tốc độ CAN sai nên frame bị lỗi",
            "C": "App gửi frame OFF, một nguồn khác vẫn lặp frame ON",
            "D": "BCM đang tự phát lệnh bật Check Engine",
        },
        "answer": "C",
        "hint": "B0 = 0C là ON, 00 là OFF; hai nội dung xen kẽ cho thấy có hai nguồn cùng gửi 0x421.",
    },
    {
        "text": "SEND LOG có frame 0x04C = 40 AF FF 12 00 50 00 02 đang lặp. Frame này bật đèn nào, qua bit nào?",
        "options": {
            "A": "Đèn Túi khí, bit 6 của B0",
            "B": "Đèn Túi khí, bit 4 của B0",
            "C": "Đèn ABS, bit 7 của B6",
            "D": "Đèn Check Engine, bit 2 của B0",
        },
        "answer": "A",
        "hint": "0x04C là đèn Túi khí; B0 = 0x40 = 0100 0000b → bit 6.",
    },
    {
        "text": "Kim RPM đứng yên dù đã bấm Stop. SEND LOG có 0x204 = 00 00 00 07 D0 00 00 00 lặp. Kim đang chỉ khoảng bao nhiêu?",
        "options": {"A": "2000 rpm", "B": "1000 rpm", "C": "3500 rpm", "D": "4000 rpm"},
        "answer": "D",
        "hint": "B3–B4 = 0x07D0 = 2000 = raw; RPM = raw / 0,5 = 4000.",
    },
    {
        "text": "Raw Monitor ghi được 0x202 = 00 00 00 00 F0 00 1F 40. Kim tốc độ phải chỉ bao nhiêu?",
        "options": {"A": "8 km/h", "B": "80 km/h", "C": "40 km/h", "D": "160 km/h"},
        "answer": "B",
        "hint": "B6–B7 = 0x1F40 = 8000; km/h = 8000 / 100 = 80.",
    },
    {
        "text": "Byte B0 của frame 0x156 là 0x9D. Theo bảng tra, kim nhiệt độ nước chỉ bao nhiêu?",
        "options": {"A": "90 °C", "B": "120 °C", "C": "100 °C", "D": "110 °C"},
        "answer": "C",
        "hint": "100 °C → INT((100 − 90) × 37/30) + 145 = 157 = 0x9D.",
    },
    {
        "text": "App vẫn kết nối VCI nhưng ▼ RESPONSE trống khi chìa ON. Bước cô lập nào nên làm trước?",
        "options": {
            "A": "Kiểm tra tốc độ CAN trong app; nếu đúng 500 kbps mới tắt nguồn kiểm tra giắc CAN",
            "B": "Tắt nguồn và thay IPC bằng cụm đồng hồ khác",
            "C": "Rút USB và cài lại app trên tablet",
            "D": "Gửi frame bằng Frame Composer để đánh thức bus",
        },
        "answer": "A",
        "hint": "Kiểm tra cấu hình (không tháo lắp) trước, rồi mới tới đường bus; mỗi lần một yếu tố.",
    },
    {
        "text": "App báo mất kết nối VCI. Nhóm đã cắm chắc lại cáp OTG nhưng vẫn mất kết nối. Điểm cần kiểm tra tiếp theo là gì?",
        "options": {
            "A": "Tốc độ CAN trong app",
            "B": "Kim RPM và kim tốc độ trên IPC",
            "C": "Giắc CAN-H/CAN-L phía IPC",
            "D": "Giắc USB của VCI và đèn nguồn VCI",
        },
        "answer": "D",
        "hint": "Thứ tự kiểm tra: cáp OTG → giắc USB của VCI → đèn nguồn VCI.",
    },
    {
        "text": "Bật ESP làm byte B5 của 0x416 bằng 0x50. Những bit nào của B5 đang bật?",
        "options": {
            "A": "Bit 5 và bit 0",
            "B": "Bit 4 và bit 6",
            "C": "Bit 3 và bit 5",
            "D": "Bit 6 và bit 7",
        },
        "answer": "B",
        "hint": "0x50 = 0101 0000b → bit 6 và bit 4.",
    },
    {
        "text": "Baseline: 0x421 chỉ do app gửi, khoảng 100 frame/s. Lúc lỗi, ▲ REQUEST đếm 0x421 khoảng 110 frame/s. Giải thích hợp lý nhất?",
        "options": {
            "A": "App tự tăng tốc độ gửi khi đèn sáng",
            "B": "Bus đã chuyển sang 1 Mbps",
            "C": "Có thêm một nguồn gửi 0x421 với chu kỳ khoảng 100 ms",
            "D": "IPC đang trả lời lại từng frame 0x421",
        },
        "answer": "C",
        "hint": "App 10 ms ≈ 100 frame/s; thêm nguồn 100 ms ≈ 10 frame/s → tổng ≈ 110.",
    },
    {
        "text": "Sau khi sửa, nhóm chọn số N trong Active Test để xác nhận. Frame 0x171 đúng trong ▲ REQUEST là gì?",
        "options": {
            "A": "36 60 00 00 00 00 00 00",
            "B": "40 36 00 00 00 00 00 00",
            "C": "36 20 00 00 00 00 00 00",
            "D": "36 40 00 00 00 00 00 00",
        },
        "answer": "D",
        "hint": "B0 = 36 cố định; B1: P 00, R 20, N 40, D 60, S 80.",
    },
    {
        "text": "Nhóm bấm nút OK trong Active Test để xác nhận IPC phản ứng. Frame PRESS của 0x081 là gì?",
        "options": {
            "A": "10 00 10 00 00 00 00 00",
            "B": "04 00 04 00 00 00 00 00",
            "C": "10 00 00 00 00 00 00 00",
            "D": "01 00 01 00 00 00 00 00",
        },
        "answer": "A",
        "hint": "OK = bit 4 = 0x10, đặt ở cả B0 và B2.",
    },
    {
        "text": "Lưu đồ đi theo chuỗi Tablet → USB → VCI → bus → IPC. Ô quyết định đầu tiên hợp lý là gì?",
        "options": {
            "A": "Kim RPM có chỉ đúng giá trị không?",
            "B": "App có báo kết nối VCI (USB CONNECTED) không?",
            "C": "Đèn ABS có sáng khi bật không?",
            "D": "File CSV có đủ cột SOURCE không?",
        },
        "answer": "B",
        "hint": "Kiểm tra từ khâu gần tablet nhất: có kết nối VCI chưa.",
    },
    {
        "text": "Vừa cắm lại USB, ▲ REQUEST xuất hiện một loạt frame dù nhóm chưa bấm Active Test. Đó là gì?",
        "options": {
            "A": "Frame lỗi do bus bị nhiễu",
            "B": "Frame Composer tự gửi lại lệnh cũ",
            "C": "Chuỗi frame wake-up app tự gửi khi kết nối",
            "D": "Frame trả lời OBD từ BCM",
        },
        "answer": "C",
        "hint": "App tự gửi chuỗi 22 frame wake-up khi vừa kết nối USB.",
    },
    {
        "text": "Baseline cuối buổi có RATE cao hơn đầu buổi và SEND LOG còn một frame lặp. Kết luận nào đúng?",
        "options": {
            "A": "Bench đã chuẩn, RATE cao hơn là bình thường",
            "B": "Bench chưa về chuẩn: DỪNG frame lặp rồi ghi lại baseline",
            "C": "VCI bị lỗi, cần thay VCI khác",
            "D": "Chỉ cần xuất CSV rồi tắt nguồn",
        },
        "answer": "B",
        "hint": "Frame lặp còn sót làm số liệu khác baseline; phải dừng và ghi lại để xác nhận.",
    },
    {
        "text": "Nhóm đặt lại 500 kbps và cắm lại giắc CAN-L cùng lúc, lỗi hết. Vấn đề của cách làm này là gì?",
        "options": {
            "A": "Không xác định được yếu tố nào là nguyên nhân thật",
            "B": "Tốc độ 500 kbps không đúng với bench",
            "C": "Cắm giắc CAN-L làm đổi CAN ID của IPC",
            "D": "Active Test sẽ không hoạt động sau đó",
        },
        "answer": "A",
        "hint": "Kiểm tra cô lập: mỗi lần chỉ thay đổi một yếu tố.",
    },
]
