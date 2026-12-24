"""Ngân hàng câu hỏi bổ sung cho LAB-03 (Kiểm tra & hiệu chuẩn đồng hồ RPM / tốc độ / nhiệt độ)."""

PRE_EXTRA = [
    {
        "text": "Với công thức raw = RPM × 0,5, khi raw tăng thêm 1 đơn vị thì đồng hồ vòng tua tăng bao nhiêu?",
        "options": {"A": "0,5 rpm", "B": "1 rpm", "C": "2 rpm", "D": "4 rpm"},
        "answer": "C", "lo": "CĐR02",
        "hint": "RPM = raw / 0,5 = raw × 2, nên độ phân giải là 2 rpm.",
    },
    {
        "text": "Với công thức raw = km/h × 100, độ phân giải của tín hiệu tốc độ trong frame là bao nhiêu?",
        "options": {"A": "0,01 km/h", "B": "0,1 km/h", "C": "1 km/h", "D": "100 km/h"},
        "answer": "A", "lo": "CĐR02",
        "hint": "1 đơn vị raw = 1/100 km/h = 0,01 km/h.",
    },
    {
        "text": "Trong frame nhiệt độ nước (CAN 0x156), giá trị nhiệt độ nằm ở byte nào?",
        "options": {
            "A": "B4, luôn bằng 07",
            "B": "B0",
            "C": "B3 = byte cao, B4 = byte thấp",
            "D": "B6 = byte cao, B7 = byte thấp",
        },
        "answer": "B", "lo": "CĐR01",
        "hint": "Nhiệt độ chỉ dùng 1 byte B0; B4 luôn = 07.",
    },
    {
        "text": "Kim tốc độ trên cụm đồng hồ được điều khiển bằng frame có CAN ID nào?",
        "options": {"A": "0x204", "B": "0x156", "C": "0x171", "D": "0x202"},
        "answer": "D", "lo": "CĐR01",
        "hint": "0x202 = tốc độ, 0x204 = RPM, 0x156 = nhiệt độ nước, 0x171 = cần số.",
    },
    {
        "text": "Theo hàm truyền nhiệt độ nước mà app dùng, khi đặt nhiệt độ từ 120 °C trở lên, byte B0 của frame 0x156 là bao nhiêu?",
        "options": {"A": "0xB6", "B": "0x6E", "C": "0x91", "D": "0x78"},
        "answer": "A", "lo": "CĐR01",
        "hint": "T ≥ 120 °C → 182 = 0xB6 (giá trị bão hòa).",
    },
    {
        "text": "Đặt RPM = 3000, đồng hồ chỉ 2900 rpm. Sai số tuyệt đối là bao nhiêu?",
        "options": {"A": "+100 rpm", "B": "−3,3 %", "C": "−100 rpm", "D": "+3,3 %"},
        "answer": "C", "lo": "CĐR01",
        "hint": "Sai số tuyệt đối = đồng hồ chỉ − giá trị đặt = 2900 − 3000 = −100 rpm.",
    },
    {
        "text": "Trước khi cấp nguồn cho bench, việc nào bắt buộc phải làm?",
        "options": {
            "A": "Bấm START trong GAUGE CONTROL để thử đồng hồ",
            "B": "Kiểm tra nguồn 12 V đúng cực và dây không chạm chập",
            "C": "Đặt thanh trượt RPM ở 7000 rpm để thử dải đo",
            "D": "Mở FRAME COMPOSER và gửi thử frame 0x204",
        },
        "answer": "B", "lo": "CĐR05",
        "hint": "Checklist an toàn: đúng cực 12 V, không chạm chập, rồi mới cấp nguồn.",
    },
    {
        "text": "Trong Raw Monitor, muốn chỉ xem các frame do app gửi xuống bus thì chọn bộ lọc nào?",
        "options": {
            "A": "Lọc theo CAN ID 0x3B3",
            "B": "Chỉ hiện frame có DLC nhỏ hơn 8",
            "C": "Lọc theo cột DELAY lớn hơn 100 ms",
            "D": "▲ REQUEST",
        },
        "answer": "D", "lo": "CĐR02",
        "hint": "Frame app gửi đều hiện với chiều ▲ REQUEST.",
    },
    {
        "text": "Tính trước frame 0x204 để đồng hồ vòng tua chỉ 5000 rpm (raw = RPM × 0,5; B3 = byte cao, B4 = byte thấp):",
        "options": {
            "A": "00 00 00 09 C4 00 00 00",
            "B": "00 00 00 13 88 00 00 00",
            "C": "00 00 00 C4 09 00 00 00",
            "D": "00 00 00 00 F0 00 09 C4",
        },
        "answer": "A", "lo": "CĐR01",
        "hint": "5000 × 0,5 = 2500 = 0x09C4 → B3 = 09, B4 = C4.",
    },
    {
        "text": "Xe chạy thật 100 km/h, đồng hồ hiển thị 98 km/h. Theo UN R39, kết luận nào đúng?",
        "options": {
            "A": "Đạt, vì sai số chỉ 2 %",
            "B": "Đạt, vì nhỏ hơn 1,1 × 100 + 4 km/h",
            "C": "Không đạt, vì hiển thị nhỏ hơn tốc độ thật",
            "D": "Không đạt, vì vượt quá 104 km/h",
        },
        "answer": "C", "lo": "CĐR01",
        "hint": "R39: tốc độ hiển thị không được nhỏ hơn tốc độ thật.",
    },
    {
        "text": "Đo đồng hồ vòng tua tại 5 điểm 1000, 2000, 3000, 5000, 7000 rpm, đồng hồ lệch cố định +50 rpm ở mọi điểm. Sai số tương đối lớn nhất ở điểm nào?",
        "options": {"A": "7000 rpm", "B": "1000 rpm", "C": "3000 rpm", "D": "Bằng nhau ở mọi điểm"},
        "answer": "B", "lo": "CĐR01",
        "hint": "Cùng sai số tuyệt đối, chia cho giá trị đặt nhỏ nhất cho % lớn nhất: 50/1000 = 5 %.",
    },
    {
        "text": "Vì sao giá trị raw của tốc độ phải dùng 2 byte (B6–B7) thay vì 1 byte?",
        "options": {
            "A": "Vì bus CAN 500 kbps chỉ cho phép dữ liệu 2 byte",
            "B": "Vì B4 đã bị chiếm bởi giá trị F0",
            "C": "Vì cần 1 byte cho phần nguyên, 1 byte cho dấu",
            "D": "Vì raw lên tới 22.000 ở 220 km/h, vượt 255",
        },
        "answer": "D", "lo": "CĐR01",
        "hint": "1 byte tối đa 255; 220 × 100 = 22.000 cần 2 byte (tối đa 65.535).",
    },
    {
        "text": "Hàm truyền nhiệt độ nước mà app dùng khác hàm truyền vòng tua ở điểm nào?",
        "options": {
            "A": "Nhiệt độ là hàm từng đoạn: hai đoạn gần tuyến tính, bão hòa ở 60 °C và 120 °C; RPM chỉ có một hệ số 0,5",
            "B": "Nhiệt độ dùng 2 byte, RPM chỉ dùng 1 byte",
            "C": "Nhiệt độ gửi mỗi 10 ms, RPM gửi mỗi 100 ms",
            "D": "Nhiệt độ dùng ID 29-bit, RPM dùng ID 11-bit",
        },
        "answer": "A", "lo": "CĐR01",
        "hint": "RPM: raw = INT(RPM × 0,5) trên cả dải. Nhiệt độ: B0 tăng khoảng 1,17/°C ở 60–90 °C, khoảng 1,23/°C ở 90–120 °C, giữ 110 khi T ≤ 60 °C và 182 khi T ≥ 120 °C.",
    },
    {
        "text": "Vì sao kiểm tra đồng hồ là một hạng mục trong bảo dưỡng định kỳ?",
        "options": {
            "A": "Vì đồng hồ sai làm bus CAN chậm lại",
            "B": "Vì cụm đồng hồ quyết định tốc độ CAN của xe",
            "C": "Vì đồng hồ sai làm người lái đánh giá sai tình trạng xe",
            "D": "Vì đồng hồ sai làm BCM ngừng phát frame",
        },
        "answer": "C", "lo": "CĐR01",
        "hint": "Người lái dựa vào đồng hồ để biết tốc độ, vòng tua, nhiệt độ động cơ.",
    },
    {
        "text": "Ở bước kiểm tra đồng hồ vòng tua, bằng chứng (≥ 1000 frame) được tạo bằng cách nào?",
        "options": {
            "A": "Bấm START trong GAUGE CONTROL, app tự tính là bằng chứng",
            "B": "Bấm Record N s trong panel bước trong lúc gauge đang gửi",
            "C": "Gửi frame 0x204 bằng FRAME COMPOSER 200 lần",
            "D": "Chụp ảnh đồng hồ ở 5 điểm đo",
        },
        "answer": "B", "lo": "CĐR02",
        "hint": "Bấm START không tự thành bằng chứng; panel cộng số frame trong các bản ghi Record N s.",
    },
]

POST_EXTRA = [
    {
        "text": "Raw Monitor ghi được frame 0x202: 00 00 00 00 F0 00 1F 40. Kim tốc độ phải chỉ bao nhiêu?",
        "options": {"A": "8 km/h", "B": "80 km/h", "C": "800 km/h", "D": "16.000 rpm"},
        "answer": "B", "lo": "CĐR01",
        "hint": "B6–B7 = 0x1F40 = 8000; 8000 / 100 = 80 km/h.",
    },
    {
        "text": "Frame 0x204 ghi được: 00 00 00 07 D0 00 00 00. Đồng hồ vòng tua phải chỉ bao nhiêu?",
        "options": {"A": "1000 rpm", "B": "2000 rpm", "C": "20 km/h", "D": "4000 rpm"},
        "answer": "D", "lo": "CĐR01",
        "hint": "0x07D0 = 2000 = raw; RPM = 2000 / 0,5 = 4000.",
    },
    {
        "text": "Frame 0x156 ghi được có B0 = 0x85. Giá trị nhiệt độ đặt trên thanh trượt là bao nhiêu?",
        "options": {"A": "80 °C", "B": "70 °C", "C": "90 °C", "D": "100 °C"},
        "answer": "A", "lo": "CĐR01",
        "hint": "80 × 7/6 = 93,3 → INT = 93; 93 + 40 = 133 = 0x85.",
    },
    {
        "text": "Frame 0x156 ghi được có B0 = 0xA9. Nhiệt độ đặt là bao nhiêu? (90 < T < 120: INT((T − 90) × 37/30) + 145)",
        "options": {"A": "100 °C", "B": "105 °C", "C": "110 °C", "D": "120 °C"},
        "answer": "C", "lo": "CĐR01",
        "hint": "(110 − 90) × 37/30 = 24,67 → 24; 24 + 145 = 169 = 0xA9.",
    },
    {
        "text": "Đặt tốc độ 120 km/h, kim tốc độ chỉ 134 km/h. Theo UN R39, điểm đo này:",
        "options": {
            "A": "Đạt, vì nằm trong 120–136 km/h",
            "B": "Không đạt, vì lệch hơn 10 %",
            "C": "Không đạt, vì lớn hơn tốc độ thật",
            "D": "Đạt, vì chỉ cần lệch dưới 20 km/h",
        },
        "answer": "A", "lo": "CĐR01",
        "hint": "Giới hạn trên 1,1 × 120 + 4 = 136 km/h; 134 nằm trong khoảng cho phép.",
    },
    {
        "text": "Đặt 3000 rpm, Raw Monitor ghi đúng 00 00 00 05 DC 00 00 00 đều mỗi 100 ms, nhưng đồng hồ chỉ 2500 rpm. Khoanh vùng lỗi:",
        "options": {
            "A": "Lỗi app tính sai hàm truyền",
            "B": "Nghi phía cụm đồng hồ (phần hiển thị, hiệu chuẩn)",
            "C": "Lỗi VCI không gửi được frame",
            "D": "Sai tốc độ CAN trên app",
        },
        "answer": "B", "lo": "CĐR01",
        "hint": "Frame đúng giá trị và đúng chu kỳ mà đồng hồ vẫn sai → lỗi nằm ở phía IPC.",
    },
    {
        "text": "Nhóm chọn 4500 rpm để kiểm chứng bằng FRAME COMPOSER. Ô Data phải nhập gì?",
        "options": {
            "A": "00 00 00 11 94 00 00 00",
            "B": "00 00 00 CA 08 00 00 00",
            "C": "08 CA 00 00 00 00 00 00",
            "D": "00 00 00 08 CA 00 00 00",
        },
        "answer": "D", "lo": "CĐR01",
        "hint": "4500 × 0,5 = 2250 = 0x08CA → B3 = 08, B4 = CA.",
    },
    {
        "text": "Nhóm nhập CAN ID = 516 trong FRAME COMPOSER (vì 0x204 = 516 thập phân), đồng hồ vòng tua không lên. Nguyên nhân?",
        "options": {
            "A": "Data phải nhập ở dạng thập phân",
            "B": "Interval 100 ms là quá chậm",
            "C": "Ô CAN ID đã là hex, frame bị gửi tới ID 0x516",
            "D": "Phải bấm SEND ONCE thay vì REPEAT",
        },
        "answer": "C", "lo": "CĐR02",
        "hint": "Ô CAN ID nhận hex, chỉ cần nhập 204.",
    },
    {
        "text": "Trong lưu đồ kiểm tra đồng hồ, cột DELAY của Raw Monitor dùng để trả lời câu hỏi nào?",
        "options": {
            "A": "Frame gauge có được gửi đều khoảng 100 ms không",
            "B": "Giá trị raw trong frame có đúng không",
            "C": "Cụm đồng hồ có sáng không",
            "D": "Frame do app gửi hay do BCM gửi",
        },
        "answer": "A", "lo": "CĐR01",
        "hint": "DELAY = thời gian tính từ frame trước có cùng CAN ID và cùng chiều, nên đọc ở dòng 0x204 / 0x202 / 0x156 là ra chu kỳ gửi của frame đó.",
    },
    {
        "text": "Muốn đồng hồ chỉ 3000 rpm, nhóm gửi bằng FRAME COMPOSER: 00 00 00 DC 05 00 00 00. Lỗi trong frame này là gì?",
        "options": {
            "A": "Sai CAN ID, phải dùng 0x202",
            "B": "Quên nhân raw với 0,5",
            "C": "Thiếu byte F0 ở B4",
            "D": "Đảo thứ tự byte cao và byte thấp",
        },
        "answer": "D", "lo": "CĐR02",
        "hint": "Đúng là B3 = 05 (byte cao), B4 = DC (byte thấp); 0xDC05 = 56.325 vượt dải.",
    },
    {
        "text": "Gauge đang START. Trong bản ghi Record 10 s, số frame có ID 0x204, 0x202 và 0x156 cộng lại xấp xỉ bao nhiêu?",
        "options": {"A": "30", "B": "100", "C": "300", "D": "1000"},
        "answer": "C", "lo": "CĐR02",
        "hint": "3 frame mỗi 100 ms ≈ 30 frame/s; 30 × 10 s = 300 frame.",
    },
    {
        "text": "Thanh trượt SPEED chỉ đặt được số nguyên km/h. Muốn gửi 25,5 km/h bằng FRAME COMPOSER, hai byte B6–B7 của frame 0x202 là gì?",
        "options": {"A": "09 F6", "B": "00 FF", "C": "F6 09", "D": "00 19"},
        "answer": "A", "lo": "CĐR01",
        "hint": "25,5 × 100 = 2550 = 0x09F6 → B6 = 09, B7 = F6.",
    },
    {
        "text": "Đặt tốc độ 40 km/h, kim chỉ 49 km/h. Theo UN R39, kết luận nào đúng?",
        "options": {
            "A": "Đạt, vì hiển thị lớn hơn tốc độ thật",
            "B": "Không đạt, vì vượt giới hạn trên 48 km/h",
            "C": "Đạt, vì sai số dưới 25 %",
            "D": "Không đạt, vì vượt giới hạn trên 44 km/h",
        },
        "answer": "B", "lo": "CĐR01",
        "hint": "Giới hạn trên 1,1 × 40 + 4 = 48 km/h; 49 > 48 nên không đạt.",
    },
    {
        "text": "Cụm đồng hồ không sáng, Raw Monitor không có frame nào. Theo lưu đồ, nên kiểm tra gì trước?",
        "options": {
            "A": "Tính lại hàm truyền đồng hồ vòng tua",
            "B": "Gửi frame 0x204 bằng FRAME COMPOSER",
            "C": "Nguồn bench và kết nối USB / chuỗi đánh thức",
            "D": "Thay cơ cấu kim của cụm đồng hồ",
        },
        "answer": "C", "lo": "CĐR01",
        "hint": "Nút đầu tiên của lưu đồ: cụm đồng hồ có sáng không (nguồn, chuỗi đánh thức).",
    },
    {
        "text": "Nhóm muốn đồng hồ vòng tua chỉ đúng 2501 rpm bằng FRAME COMPOSER. Kết luận nào đúng?",
        "options": {
            "A": "Được, raw = 0x09C5",
            "B": "Được, chỉ cần đổi B4 thành 0xE3",
            "C": "Không được, raw = 1250,5 không phải số nguyên; chỉ đặt được bội số 2 rpm",
            "D": "Không được, vì vượt dải 0–2500 rpm",
        },
        "answer": "C", "lo": "CĐR02",
        "hint": "Độ phân giải RPM là 2 rpm: 2500 → raw 1250, 2502 → raw 1251.",
    },
]
