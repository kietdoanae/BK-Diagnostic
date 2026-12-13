"""Ngân hàng câu hỏi bổ sung — LAB-05 Quy trình chẩn đoán & an toàn xưởng (TR4021)."""

PRE_EXTRA = [
    {
        "text": "Cuối buổi, đưa bench về trạng thái chuẩn (tắt nguồn, rút USB, xếp cáp đúng chỗ) thuộc chữ S nào trong 5S?",
        "options": {"A": "Sàng lọc", "B": "Sắp xếp", "C": "Săn sóc", "D": "Sẵn sàng"},
        "answer": "D",
        "hint": "Sẵn sàng = trả bench về trạng thái chuẩn để buổi sau dùng ngay.",
    },
    {
        "text": "Các lỗi GV được phép tạo trên bench trong LAB-05 có đặc điểm chung nào?",
        "options": {
            "A": "Phải thay linh kiện mới mới sửa được",
            "B": "An toàn và phục hồi được hoàn toàn",
            "C": "Chỉ xảy ra khi chìa khóa ở ON",
            "D": "Luôn làm IPC ghi lại mã lỗi",
        },
        "answer": "B",
        "hint": "Chỉ dùng lỗi cấu hình, kết nối, nguồn, wake-up — không làm hỏng thiết bị.",
    },
    {
        "text": "Trước khi cấp nguồn cho bench, dùng đồng hồ VOM để làm gì?",
        "options": {
            "A": "Đo điện áp nguồn và xác nhận đúng cực (+/−)",
            "B": "Đo tốc độ truyền của bus CAN",
            "C": "Đếm số frame trên bus mỗi giây",
            "D": "Kiểm tra dung lượng pin tablet",
        },
        "answer": "A",
        "hint": "Đảo cực có thể hỏng ECU, nên phải đo điện áp và cực tính trước.",
    },
    {
        "text": "Quy tắc an toàn nào sau đây đúng với bench trong LAB-05?",
        "options": {
            "A": "Được cắm lại giắc CAN khi đang có nguồn nếu làm nhanh",
            "B": "Rút cáp OTG bằng cách kéo dây để khỏi chạm giắc",
            "C": "Không tháo điện trở đầu cuối của bus CAN",
            "D": "Chỉ cần đo cực tính khi đổi sang nguồn mới",
        },
        "answer": "C",
        "hint": "Tài liệu bài cấm chập dây và tháo điện trở đầu cuối của bus.",
    },
    {
        "text": "App vẫn kết nối VCI nhưng không thấy frame hợp lệ từ bus. Theo bảng dấu hiệu, nên nghi khâu nào?",
        "options": {
            "A": "Cáp USB OTG giữa tablet và VCI",
            "B": "Đèn báo trên cụm đồng hồ",
            "C": "Cấu hình tốc độ CAN hoặc đường bus",
            "D": "Bộ nhớ lưu trữ của tablet",
        },
        "answer": "C",
        "hint": "Còn kết nối VCI → USB ổn; không có frame hợp lệ → tốc độ CAN hoặc dây bus.",
    },
    {
        "text": "Trong chuỗi Tablet → USB → VCI → bus CAN → IPC, khâu nào chuyển lệnh từ USB thành frame CAN?",
        "options": {
            "A": "VCI (STM32 + MCP2515)",
            "B": "BCM của bench",
            "C": "Cụm chìa khóa",
            "D": "Cụm đồng hồ IPC",
        },
        "answer": "A",
        "hint": "VCI nhận lệnh qua USB, MCP2515 phát và nhận frame trên bus CAN.",
    },
    {
        "text": "Ở bước \"Xác nhận triệu chứng\", sinh viên cần làm gì?",
        "options": {
            "A": "Thay ngay linh kiện nghi hỏng",
            "B": "Đổi tốc độ CAN để thử",
            "C": "Kết luận nguyên nhân dựa vào kinh nghiệm",
            "D": "Mô tả đúng điều quan sát được",
        },
        "answer": "D",
        "hint": "Bước đầu chỉ ghi nhận hiện tượng, chưa suy đoán nguyên nhân.",
    },
    {
        "text": "Bus CAN trên bench dùng ID 11-bit. Dải CAN ID hợp lệ là bao nhiêu?",
        "options": {"A": "0x000 – 0x3FF", "B": "0x000 – 0x7FF", "C": "0x000 – 0xFFF", "D": "0x0000 – 0xFFFF"},
        "answer": "B",
        "hint": "11 bit → 2^11 = 2048 giá trị, từ 0x000 đến 0x7FF.",
    },
    {
        "text": "Trong Raw Monitor, filter ▼ RESPONSE hiển thị loại frame nào?",
        "options": {
            "A": "Frame do app gửi xuống bus",
            "B": "Chỉ frame wake-up của app",
            "C": "Frame VCI nhận được từ bus",
            "D": "Chỉ frame do Frame Composer gửi",
        },
        "answer": "C",
        "hint": "▼ RESPONSE = chiều nhận từ bus; ▲ REQUEST = chiều app gửi.",
    },
    {
        "text": "Vì sao LAB-05 không dùng màn hình OBD để đọc mã lỗi khi chẩn đoán?",
        "options": {
            "A": "Vì app không hỗ trợ CAN 500 kbps",
            "B": "Vì VCI chỉ đọc được ID 29-bit",
            "C": "Vì mã lỗi chỉ đọc được khi chìa OFF",
            "D": "Vì bench không có PCM, BCM không trả lời OBD",
        },
        "answer": "D",
        "hint": "Bench chỉ có IPC + BCM + chìa khóa, nên chỉ dùng Active Test và Raw Monitor.",
    },
    {
        "text": "Khi app mất kết nối VCI, thứ tự kiểm tra cô lập hợp lý là gì?",
        "options": {
            "A": "Cáp OTG → giắc USB của VCI → đèn nguồn VCI",
            "B": "Đèn nguồn VCI → IPC → cáp OTG",
            "C": "Tốc độ CAN → giắc CAN-H → cáp OTG",
            "D": "IPC → BCM → giắc USB của VCI",
        },
        "answer": "A",
        "hint": "Kiểm tra từ khâu gần tablet nhất trước.",
    },
    {
        "text": "Active Test điều khiển đèn báo trên IPC bằng cách nào?",
        "options": {
            "A": "Gửi lệnh UDS yêu cầu IPC tự bật đèn",
            "B": "Phát thay frame broadcast lên bus CAN qua VCI",
            "C": "Cấp điện trực tiếp vào bóng đèn trên IPC",
            "D": "Gửi lệnh tới BCM để BCM bật đèn",
        },
        "answer": "B",
        "hint": "Bench không có ECU thật; app phát thay frame broadcast mà IPC đang chờ.",
    },
    {
        "text": "Chức năng \"Ghi N giây\" trong Raw Monitor dùng để làm gì trong LAB-05?",
        "options": {
            "A": "Đặt lại tốc độ CAN sau N giây",
            "B": "Tắt Active Test sau N giây",
            "C": "Gửi lặp một frame trong N giây",
            "D": "Lưu bản ghi frame, ví dụ baseline 30 giây",
        },
        "answer": "D",
        "hint": "Bản ghi N giây là bằng chứng raw_frames và là mốc so sánh khi có lỗi.",
    },
    {
        "text": "Trong lưu đồ chẩn đoán của nhóm, mỗi ô quyết định cần có gì?",
        "options": {
            "A": "Tên người thao tác bước đó",
            "B": "Thời gian thực hiện bước đó",
            "C": "Câu hỏi Có/Không và dữ liệu dùng để trả lời",
            "D": "Mã lỗi OBD tương ứng với bước đó",
        },
        "answer": "C",
        "hint": "Vd: \"Có frame RX?\" — trả lời bằng Raw Monitor.",
    },
    {
        "text": "Câu nào là mô tả triệu chứng, KHÔNG phải giả thuyết nguyên nhân?",
        "options": {
            "A": "Cáp OTG bị đứt ngầm bên trong",
            "B": "Bấm icon Check Engine nhưng đèn trên IPC không sáng",
            "C": "Tốc độ CAN trong app bị đặt sai",
            "D": "Cụm đồng hồ chưa được wake-up",
        },
        "answer": "B",
        "hint": "Triệu chứng là điều quan sát được; ba phương án còn lại là suy đoán nguyên nhân.",
    },
]

POST_EXTRA = [
    {
        "text": "GV chỉ thao tác trong app, không chạm vào bench. Sau đó app vẫn báo USB CONNECTED nhưng ▼ RESPONSE không còn frame. Nguyên nhân hợp lý nhất?",
        "options": {
            "A": "Cáp USB OTG bị lỏng",
            "B": "Nguồn 12 V của IPC bị ngắt",
            "C": "Tốc độ CAN trong app bị đổi khác 500 kbps",
            "D": "Đèn báo trên IPC bị cháy",
        },
        "answer": "C",
        "hint": "USB vẫn kết nối, lỗi tạo trong app → nghi cấu hình tốc độ CAN.",
    },
    {
        "text": "Bus chạy 500 kbps. Thời gian của một bit trên bus là bao nhiêu?",
        "options": {"A": "2 µs", "B": "5 µs", "C": "8 µs", "D": "0,5 µs"},
        "answer": "A",
        "hint": "1 / 500 000 bit/s = 2 µs; ở 125 kbps là 8 µs nên không giải mã được.",
    },
    {
        "text": "Bấm bật Check Engine, filter ▲ REQUEST thấy 0x421. Frame nào xác nhận app đã gửi lệnh BẬT?",
        "options": {
            "A": "00 4A 06 12 00 50 00 02",
            "B": "0C 4A 06 12 00 50 00 02",
            "C": "40 AF FF 12 00 50 00 02",
            "D": "0C 4A 06 12 00 50 80 02",
        },
        "answer": "B",
        "hint": "Check Engine ON: B0 = 0x0C; OFF: B0 = 0x00, các byte khác giữ nguyên.",
    },
    {
        "text": "Đèn Túi khí (0x04C) có B0 = 0x40 khi ON và 0x00 khi OFF. Bit nào của B0 điều khiển đèn?",
        "options": {"A": "Bit 4", "B": "Bit 2", "C": "Bit 7", "D": "Bit 6"},
        "answer": "D",
        "hint": "0x40 = 0100 0000b → chỉ bit 6 bằng 1.",
    },
    {
        "text": "Lỗi 3: ▲ REQUEST có frame lệnh, IPC không phản ứng, kiểm tra thấy chìa khóa đang OFF. Cách sửa phù hợp?",
        "options": {
            "A": "Bật chìa ON, rút cắm lại USB để app gửi lại chuỗi wake-up",
            "B": "Đổi tốc độ CAN sang 125 kbps rồi gửi lại lệnh",
            "C": "Thay cáp OTG mới rồi gửi lại lệnh",
            "D": "Xuất CSV rồi khởi động lại tablet",
        },
        "answer": "A",
        "hint": "IPC cần chìa ON và chuỗi wake-up (app gửi khi vừa kết nối USB).",
    },
    {
        "text": "App kết nối VCI bình thường, tốc độ đã đúng 500 kbps, nhưng không có frame ▼ RESPONSE và Active Test không tác dụng. Nên kiểm tra gì tiếp?",
        "options": {
            "A": "Cài lại app trên tablet",
            "B": "Thay cáp USB OTG khác",
            "C": "Giắc CAN-H / CAN-L tại khối nối của VCI (tắt nguồn trước)",
            "D": "Đổi vị trí cần số trong Active Test",
        },
        "answer": "C",
        "hint": "USB và tốc độ đã loại trừ → khâu tiếp theo là đường bus CAN.",
    },
    {
        "text": "Lỗi 2: chỉ thay cáp OTG bằng cáp khác, app kết nối lại VCI ngay. Kết luận đúng là gì?",
        "options": {
            "A": "VCI bị lỗi nguồn",
            "B": "Cáp OTG cũ là nguyên nhân",
            "C": "Tốc độ CAN bị đặt sai",
            "D": "Cổng USB của tablet hỏng",
        },
        "answer": "B",
        "hint": "Chỉ đổi một yếu tố và triệu chứng hết → yếu tố đó là nguyên nhân.",
    },
    {
        "text": "Nhóm cùng lúc thay cáp OTG và cắm lại nguồn VCI, app kết nối lại. Nhận xét đúng về kết quả này?",
        "options": {
            "A": "Chắc chắn lỗi do nguồn VCI",
            "B": "Chắc chắn lỗi do cáp OTG",
            "C": "Lỗi do cả hai khâu cùng hỏng",
            "D": "Chưa xác định được nguyên nhân thật",
        },
        "answer": "D",
        "hint": "Đổi hai yếu tố cùng lúc nên không biết yếu tố nào làm hết lỗi.",
    },
    {
        "text": "Vừa cắm USB, chưa bấm Active Test, ▲ REQUEST đã có một loạt frame do app gửi. Đó là gì?",
        "options": {
            "A": "Chuỗi 22 frame wake-up cụm đồng hồ",
            "B": "Frame lỗi do sai tốc độ CAN",
            "C": "Frame BCM trả lời yêu cầu của app",
            "D": "Frame Composer đang gửi lặp",
        },
        "answer": "A",
        "hint": "App tự gửi chuỗi 22 frame wake-up khi vừa kết nối USB.",
    },
    {
        "text": "Để xác nhận sau khi sửa, nhóm đặt kim RPM 2000 rpm (0x204, raw = RPM × 0,5, B3 cao – B4 thấp). Frame đúng là?",
        "options": {
            "A": "00 00 00 07 D0 00 00 00",
            "B": "00 00 00 E8 03 00 00 00",
            "C": "00 00 00 03 E8 00 00 00",
            "D": "00 00 00 00 F0 00 03 E8",
        },
        "answer": "C",
        "hint": "2000 × 0,5 = 1000 = 0x03E8 → B3 = 03, B4 = E8.",
    },
    {
        "text": "▲ REQUEST ghi được frame 0x202: 00 00 00 00 F0 00 0F A0 (raw = km/h × 100, B6–B7). Kim tốc độ phải chỉ bao nhiêu?",
        "options": {"A": "4 km/h", "B": "40 km/h", "C": "400 km/h", "D": "25 km/h"},
        "answer": "B",
        "hint": "0x0FA0 = 4000; 4000 / 100 = 40 km/h.",
    },
    {
        "text": "Bật Check Engine (0x421) và ESP (0x416); mỗi ID app gửi lặp khoảng 10 ms. RATE của ▲ REQUEST tăng thêm khoảng bao nhiêu?",
        "options": {"A": "20 frame/s", "B": "100 frame/s", "C": "1000 frame/s", "D": "200 frame/s"},
        "answer": "D",
        "hint": "Mỗi ID 10 ms → 100 frame/s; hai ID → khoảng 200 frame/s.",
    },
    {
        "text": "Chìa khóa ON, ▼ RESPONSE vẫn có frame như baseline, ▲ REQUEST có lệnh, nhưng IPC tối hoàn toàn. Khâu nghi ngờ nhất?",
        "options": {
            "A": "Nguồn 12 V cấp cho IPC (cầu chì, công tắc)",
            "B": "Tốc độ CAN cấu hình trong app",
            "C": "Cáp USB OTG giữa tablet và VCI",
            "D": "Giắc CAN-H tại khối nối của VCI",
        },
        "answer": "A",
        "hint": "Bus và lệnh đều bình thường, IPC không sáng gì → nghi nguồn IPC.",
    },
    {
        "text": "Đang bật ESP + ABS (0x416 = 40 00 02 12 00 50 80 02), tắt riêng ABS. Byte nào thay đổi?",
        "options": {
            "A": "B5: 0x50 → 0x00",
            "B": "B0: 0x40 → 0x00",
            "C": "B6: 0x80 → 0x00",
            "D": "B7: 0x02 → 0x00",
        },
        "answer": "C",
        "hint": "ABS dùng B6 = 0x80; ESP (B5 = 0x50) vẫn giữ nguyên.",
    },
    {
        "text": "Kết thúc buổi thực hành, thứ tự trả bench đúng là gì?",
        "options": {
            "A": "Rút USB → xếp cáp → tắt nguồn bench",
            "B": "Tắt nguồn bench → rút USB → xếp cáp, dụng cụ",
            "C": "Xếp cáp → rút USB → tắt nguồn bench",
            "D": "Rút giắc CAN → tắt nguồn → rút USB",
        },
        "answer": "B",
        "hint": "Luôn tắt nguồn trước, sau đó rút USB và sắp xếp theo 5S.",
    },
]
