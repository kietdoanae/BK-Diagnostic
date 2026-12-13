LAB = {
    "code": "LAB-06",
    "order": 6,
    "title": "Tổng hợp — Chẩn đoán lỗi do giảng viên tạo",
    "pre_threshold": 60,
    "description": """### Mục tiêu (L.O.1 – L.O.6)
Sau buổi này, sinh viên có thể:
1. Vẽ lưu đồ chẩn đoán cho lỗi chưa biết trước (L.O.1)
2. Tự chẩn đoán và khắc phục lỗi trên bench bằng Raw Monitor và Active Test (L.O.2, L.O.6)
3. Phối hợp nhóm, viết báo cáo và thuyết trình kết quả (L.O.3, L.O.4)
4. Tuân thủ an toàn điện và 5S trong suốt buổi (L.O.5)

### Thiết bị
- Bench IPC + BCM + cụm chìa khóa Ford Ranger, VCI (STM32 + MCP2515), tablet có app BK Diagnostic
- Đồng hồ VOM, giấy A3 vẽ lưu đồ

### Thời lượng
5 tiết: Pre-quiz → Lý thuyết nền → Baseline → 3 case study → 5S → Thuyết trình nhóm → Post-quiz""",
    "steps": [
        {
            "title": "Lý thuyết nền — Chẩn đoán lỗi chưa biết trước",
            "evidence_type": "none",
            "required_count": 0,
            "hint": "Buổi này nhóm không biết trước lỗi. Bám chặt quy trình 5 bước.",
            "instruction": """### Mục tiêu (L.O.1 – L.O.6)
Vận dụng toàn bộ kiến thức LAB-01 đến LAB-05 để chẩn đoán lỗi do GV tạo.

### Cách tổ chức
- GV tạo lỗi khi nhóm không quan sát; mỗi nhóm **bốc thăm 3 case**
- Lỗi chỉ thuộc nhóm an toàn, phục hồi được: cấu hình app, kết nối USB/VCI, dây CAN tại khối nối VCI, nguồn IPC, chìa khóa/wake-up, frame lặp từ Frame Composer
- Nhóm **không được** tự tháo điện trở đầu cuối, chập dây hay đảo cực

### Quy trình cho mỗi case
1. **Xác nhận triệu chứng**: ghi đúng điều thấy được, chưa vội kết luận
2. **Thu thập dữ liệu**: Raw Monitor (FRAMES, RATE, UNIQUE IDs, ▲ REQUEST / ▼ RESPONSE, DELAY, SEND LOG) và Active Test
3. **Đưa giả thuyết**: khoanh vùng khâu lỗi trong chuỗi Tablet → USB → VCI → bus → IPC
4. **Kiểm tra cô lập**: mỗi lần thay đổi một yếu tố; **tắt nguồn** trước khi thao tác dây, giắc
5. **Sửa và xác nhận**: so số liệu với baseline, thử lại đèn báo / kim

### Gợi ý đọc dữ liệu
- Mất kết nối VCI → khâu Tablet / USB / VCI
- Có kết nối, không có frame hợp lệ → tốc độ CAN hoặc đường bus
- Có frame TX nhưng IPC không phản ứng → khâu IPC
- Đèn báo không tắt dù đã tắt icon → kiểm tra có nguồn nào khác đang gửi frame lặp (▲ REQUEST, Frame Composer)""",
        },
        {
            "title": "Kiểm tra baseline & an toàn đầu buổi",
            "evidence_type": "raw_frames",
            "required_count": 30,
            "hint": "Baseline phải được ghi trước khi GV tạo lỗi. Nếu chưa đủ frame, ghi thêm.",
            "instruction": """### Các bước
1. Thực hiện 5S, kiểm tra giắc và dây bằng mắt
2. Dùng VOM đo điện áp nguồn bench, xác nhận đúng cực, rồi cấp nguồn
3. Kết nối tablet với VCI, mở Raw Monitor ở 500 kbps
4. Ghi FRAMES, RATE, UNIQUE IDs; dùng **Ghi N giây** (chọn 30 giây) lưu baseline
5. Active Test: thử 1 đèn báo và kim RPM, xác nhận IPC phản ứng
6. Báo GV sẵn sàng để GV tạo lỗi

### Kết quả cần ghi
- Điện áp nguồn (V)
- RATE và số UNIQUE IDs của baseline
- Chức năng đã thử và kết quả""",
        },
        {
            "title": "Case 1 — Chẩn đoán lỗi bốc thăm thứ nhất",
            "evidence_type": "screenshot",
            "required_count": 1,
            "hint": "Đừng sửa ngay khi đoán được. Thu dữ liệu chứng minh giả thuyết trước.",
            "instruction": """### Các bước
1. **Xác nhận triệu chứng**: thử Raw Monitor và Active Test, mô tả điều thấy được
2. **Thu thập dữ liệu**: so FRAMES, RATE, UNIQUE IDs với baseline; xem ▲ REQUEST / ▼ RESPONSE
3. **Đưa giả thuyết**: lỗi ở khâu nào? Cần dữ liệu gì để chứng minh?
4. **Kiểm tra cô lập** từng khâu, tắt nguồn trước khi chạm dây, giắc
5. **Sửa và xác nhận**: chụp màn hình Raw Monitor / Active Test sau khi sửa
6. Vẽ nhánh lưu đồ cho case này

### Kết quả cần ghi
- Triệu chứng, dữ liệu, giả thuyết, nguyên nhân thật
- Ảnh màn hình xác nhận đã sửa
- Thời gian chẩn đoán""",
        },
        {
            "title": "Case 2 — Chẩn đoán lỗi bốc thăm thứ hai",
            "evidence_type": "screenshot",
            "required_count": 1,
            "hint": "So sánh với case 1: triệu chứng nào giống, dữ liệu nào giúp phân biệt?",
            "instruction": """### Các bước
1. **Xác nhận triệu chứng** và ghi lại
2. **Thu thập dữ liệu** bằng Raw Monitor và Active Test, so với baseline
3. **Đưa giả thuyết** và **kiểm tra cô lập** (một yếu tố mỗi lần)
4. **Sửa và xác nhận**, chụp màn hình sau khi sửa
5. Bổ sung nhánh lưu đồ

### Kết quả cần ghi
- Triệu chứng, dữ liệu, giả thuyết, nguyên nhân thật
- Dữ liệu giúp phân biệt case 2 với case 1
- Ảnh màn hình xác nhận đã sửa""",
        },
        {
            "title": "Case 3 — Chẩn đoán lỗi bốc thăm thứ ba",
            "evidence_type": "active_test",
            "required_count": 2,
            "hint": "Xác nhận cuối cùng phải dùng Active Test: bật/tắt ít nhất 2 chức năng sau khi sửa.",
            "instruction": """### Các bước
1. **Xác nhận triệu chứng** và ghi lại
2. **Thu thập dữ liệu** bằng Raw Monitor (kể cả SEND LOG nếu có Frame Composer) và Active Test
3. **Đưa giả thuyết** và **kiểm tra cô lập**
4. **Sửa và xác nhận**: dùng Active Test bật rồi tắt ít nhất 2 đèn báo hoặc cần số, xác nhận IPC phản ứng đúng
5. Hoàn thiện lưu đồ cho cả 3 case

### Kết quả cần ghi
- Triệu chứng, dữ liệu, giả thuyết, nguyên nhân thật
- Các lệnh Active Test dùng để xác nhận""",
        },
        {
            "title": "Xuất dữ liệu & trả bench (5S)",
            "evidence_type": "screenshot",
            "required_count": 1,
            "hint": "Bench phải trở về đúng trạng thái baseline trước khi rời bàn.",
            "instruction": """### Các bước
1. Ghi lại một bản baseline sau khi sửa xong, so với baseline đầu buổi
2. **EXPORT .CSV** dữ liệu Raw Monitor làm minh chứng
3. Chụp ảnh lưu đồ hoàn chỉnh
4. Tắt nguồn bench, rút USB, sắp xếp cáp, dụng cụ, vệ sinh bàn theo 5S

### Kết quả cần ghi
- So sánh baseline đầu và cuối buổi
- Ảnh lưu đồ hoàn chỉnh
- Xác nhận đã trả bench""",
        },
        {
            "title": "Thuyết trình nhóm (5 phút)",
            "evidence_type": "none",
            "required_count": 0,
            "hint": "Mỗi thành viên trình bày ít nhất một phần.",
            "instruction": """### Các bước
1. Trình bày lưu đồ chẩn đoán của nhóm
2. Chọn 1 case khó nhất: triệu chứng → dữ liệu → giả thuyết → nguyên nhân → xác nhận
3. Nêu bài học về an toàn và 5S trong buổi
4. Trả lời câu hỏi của GV và các nhóm khác

### Kết quả cần ghi
- Câu hỏi nhận được và cách nhóm trả lời""",
        },
    ],
    "pre": [
        {
            "text": "Khi bắt đầu một case lỗi chưa biết trước, việc đầu tiên nhóm cần làm là gì?",
            "options": {"A": "Thay VCI khác", "B": "Xác nhận và ghi lại triệu chứng", "C": "Đổi tốc độ CAN để thử", "D": "Tháo giắc IPC ngay"},
            "answer": "B",
            "hint": "Bước 1 của quy trình: xác nhận triệu chứng.",
        },
        {
            "text": "Vì sao phải ghi baseline trước khi GV tạo lỗi?",
            "options": {"A": "Để app mở khóa Frame Composer", "B": "Để IPC lưu cấu hình", "C": "Để có số liệu bình thường làm mốc so sánh", "D": "Để tăng RATE của bus"},
            "answer": "C",
            "hint": "Không có mốc thì khó biết số liệu lúc lỗi có bất thường hay không.",
        },
        {
            "text": "App mất kết nối với VCI. Theo chuỗi Tablet → USB → VCI → bus → IPC, lỗi có nhiều khả năng ở đâu?",
            "options": {"A": "Khâu Tablet / USB / VCI", "B": "Kim RPM trên IPC", "C": "Đèn báo ABS", "D": "Cần số"},
            "answer": "A",
            "hint": "Mất kết nối VCI là dấu hiệu khâu gần tablet.",
        },
        {
            "text": "Đèn báo trên IPC vẫn sáng dù nhóm đã tắt icon trong Active Test. Nên kiểm tra gì trong Raw Monitor?",
            "options": {"A": "Số UNIQUE IDs của filter ▼ RESPONSE", "B": "Tên file CSV", "C": "Độ sáng màn hình tablet", "D": "Filter ▲ REQUEST và SEND LOG xem có frame nào vẫn đang được gửi lặp"},
            "answer": "D",
            "hint": "Một nguồn khác (vd Frame Composer chế độ LẶP LẠI) có thể vẫn đang gửi frame.",
        },
        {
            "text": "Trước khi rút giắc dây CAN tại khối nối VCI để kiểm tra, cần làm gì?",
            "options": {"A": "Bật Gauge Start", "B": "Xoá log", "C": "Tắt nguồn bench", "D": "Đổi sang 125 kbps"},
            "answer": "C",
            "hint": "An toàn điện: tắt nguồn trước khi thao tác dây, giắc.",
        },
    ],
    "post": [
        {
            "text": "Nhóm thấy app kết nối VCI bình thường nhưng Raw Monitor không có frame hợp lệ nào. Hai khâu nên nghi ngờ trước là gì?",
            "options": {"A": "Đèn báo và kim RPM", "B": "Cấu hình tốc độ CAN và đường dây bus", "C": "Pin tablet và độ sáng màn hình", "D": "Cần số và nút điều hướng"},
            "answer": "B",
            "hint": "Có kết nối VCI nhưng không có frame hợp lệ → tốc độ CAN hoặc đường bus.",
        },
        {
            "text": "Sau khi sửa lỗi, cách xác nhận tốt nhất là gì?",
            "options": {"A": "So số liệu với baseline và thử lại chức năng bằng Active Test", "B": "Hỏi nhóm khác", "C": "Khởi động lại tablet", "D": "Xuất CSV rồi kết thúc"},
            "answer": "A",
            "hint": "Xác nhận cần dữ liệu và chức năng đều trở lại bình thường.",
        },
        {
            "text": "Trong lưu đồ chẩn đoán, một ô quyết định tốt cần có gì?",
            "options": {"A": "Tên người thao tác", "B": "Màu sắc khác nhau", "C": "Thời gian bắt đầu buổi", "D": "Câu hỏi Có/Không và dữ liệu dùng để trả lời"},
            "answer": "D",
            "hint": "Vd: \"Có frame ▼ RESPONSE không?\" — trả lời bằng Raw Monitor.",
        },
        {
            "text": "IPC không hiển thị gì dù Raw Monitor thấy frame TX do app gửi đi. Nguyên nhân nào phù hợp nhất?",
            "options": {"A": "Sai tên file CSV", "B": "Tablet chưa cài phông chữ", "C": "IPC mất nguồn hoặc chìa khóa ở OFF", "D": "Filter đang ở ▼ RESPONSE"},
            "answer": "C",
            "hint": "Lệnh đã ra khỏi VCI → khoanh vùng IPC; IPC mất nguồn thì không hiển thị.",
        },
        {
            "text": "Hoạt động nào thể hiện L.O.3 (hợp tác nhóm) rõ nhất trong buổi?",
            "options": {"A": "Phân vai thao tác, ghi số liệu, vẽ lưu đồ và cùng thuyết trình", "B": "Một người làm hết các case", "C": "Mỗi người làm một bench riêng", "D": "Chỉ trưởng nhóm làm post-quiz"},
            "answer": "A",
            "hint": "Hợp tác = chia việc rõ ràng và cùng chịu trách nhiệm kết quả.",
        },
    ],
    "report": [
        {
            "type": "image_upload",
            "text": "Tải lên lưu đồ chẩn đoán hoàn chỉnh của nhóm cho 3 case.",
            "hint": "Có ô quyết định Có/Không và dữ liệu dùng để trả lời.",
        },
        {
            "type": "free_text",
            "text": "Lập bảng 3 case: Triệu chứng | Dữ liệu Raw Monitor / Active Test | Giả thuyết | Nguyên nhân thật | Cách xác nhận | Thời gian.",
            "hint": "Có thể viết dạng gạch đầu dòng nếu không kẻ bảng được.",
        },
        {
            "type": "free_text",
            "text": "So sánh baseline đầu buổi và cuối buổi (RATE, UNIQUE IDs). Bench đã trở về trạng thái bình thường chưa?",
            "hint": "Nêu số liệu cụ thể.",
        },
        {
            "type": "free_text",
            "text": "Tự đánh giá: nhóm đạt L.O nào trong L.O.1 – L.O.6 qua buổi này? Mỗi L.O nêu một minh chứng.",
            "hint": "Vd L.O.5: đo điện áp, tắt nguồn trước khi thao tác giắc.",
        },
        {
            "type": "free_text",
            "text": "Phân công trong nhóm và tóm tắt câu hỏi nhận được khi thuyết trình.",
            "hint": "L.O.3, L.O.4.",
        },
    ],
}
