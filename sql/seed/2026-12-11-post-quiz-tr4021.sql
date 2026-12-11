-- ════════════════════════════════════════════════════════════════════════════
--  BK Diagnostic — TR4021 Post-lab quiz ("Quiz cuối buổi") — 2026-12-11
--  5 câu trắc nghiệm (A–D, 1 điểm) cho mỗi lab LAB-01..LAB-06, phase = 'post_lab'.
--  Chấm tự động bởi RPC submit_quiz_attempt(p_phase = 'post').
--  Run AFTER sql/migrations/2026-12-11-lab-v3.sql.
--  Idempotent: ON CONFLICT (lab_id, phase, question_order) DO UPDATE.
--  Bench facts: IPC + BCM Ford Ranger, CAN 500 kbps 11-bit; gauge IDs theo
--  app/src/main/assets/can_config/ford_ranger_dashboard.json (RPM 0x204, Speed 0x202).
-- ════════════════════════════════════════════════════════════════════════════

BEGIN;

-- Xoá câu post_lab thừa (nếu sau này giảm số câu)
DELETE FROM public.lab_questions
 WHERE lab_id IN (SELECT id FROM public.labs WHERE code IN ('LAB-01','LAB-02','LAB-03','LAB-04','LAB-05','LAB-06'))
   AND phase = 'post_lab' AND question_order > 5;

-- ── LAB-01 — Nền tảng CAN Bus & Sniffing Traffic: Post-quiz (5 câu) ────────────────────
-- LAB-01 Post-Q 1
INSERT INTO public.lab_questions (lab_id, phase, question_order, question_type, question_text, options, correct_answer, points, hint)
SELECT id, 'post_lab', 1, 'multiple_choice',
    'Trên bench TR4021 (IPC + BCM Ford Ranger), phải đặt CAN Bus Speed bao nhiêu để Raw Monitor bắt được traffic hợp lệ?',
    '{"A":"125 kbps","B":"250 kbps","C":"500 kbps","D":"1 Mbps"}'::jsonb,
    'C',
    1, 'Bench IPC + BCM Ford Ranger chạy CAN 500 kbps, ID 11-bit; app mặc định 500 kbps. Sai tốc độ → không có frame hoặc toàn lỗi.'
FROM public.labs WHERE code = 'LAB-01'
ON CONFLICT (lab_id, phase, question_order) DO UPDATE SET
    question_type  = EXCLUDED.question_type,
    question_text  = EXCLUDED.question_text,
    options        = EXCLUDED.options,
    correct_answer = EXCLUDED.correct_answer,
    points         = EXCLUDED.points,
    hint           = EXCLUDED.hint;
-- LAB-01 Post-Q 2
INSERT INTO public.lab_questions (lab_id, phase, question_order, question_type, question_text, options, correct_answer, points, hint)
SELECT id, 'post_lab', 2, 'multiple_choice',
    'Khi sniff passive và chọn filter "▼ Response" trong Raw Monitor, bạn đang xem những frame nào?',
    '{"A":"Chỉ frame do app gửi xuống bus (TX)","B":"Frame mà gateway STM32 nhận được từ bus (RX)","C":"Chỉ frame lỗi CRC","D":"Chỉ frame do BCM phát"}'::jsonb,
    'B',
    1, 'Response = RX: frame gateway nhận từ bus (SOURCE = gateway_rx). Sniff passive không gửi gì nên chỉ cần xem RX.'
FROM public.labs WHERE code = 'LAB-01'
ON CONFLICT (lab_id, phase, question_order) DO UPDATE SET
    question_type  = EXCLUDED.question_type,
    question_text  = EXCLUDED.question_text,
    options        = EXCLUDED.options,
    correct_answer = EXCLUDED.correct_answer,
    points         = EXCLUDED.points,
    hint           = EXCLUDED.hint;
-- LAB-01 Post-Q 3
INSERT INTO public.lab_questions (lab_id, phase, question_order, question_type, question_text, options, correct_answer, points, hint)
SELECT id, 'post_lab', 3, 'multiple_choice',
    'Một CAN ID có giá trị DELAY_MS giữa 2 frame liên tiếp luôn ổn định khoảng 100 ms. Kết luận hợp lý nhất là gì?',
    '{"A":"Frame bị lỗi nên ECU phải gửi lại","B":"DLC của frame bằng 100","C":"Bus đang quá tải","D":"Đây là frame broadcast định kỳ, chu kỳ ~100 ms (~10 frame/s)"}'::jsonb,
    'D',
    1, 'DELAY_MS đều giữa các frame cùng ID = periodic broadcast; period 100 ms ⇔ ~10 frame/s.'
FROM public.labs WHERE code = 'LAB-01'
ON CONFLICT (lab_id, phase, question_order) DO UPDATE SET
    question_type  = EXCLUDED.question_type,
    question_text  = EXCLUDED.question_text,
    options        = EXCLUDED.options,
    correct_answer = EXCLUDED.correct_answer,
    points         = EXCLUDED.points,
    hint           = EXCLUDED.hint;
-- LAB-01 Post-Q 4
INSERT INTO public.lab_questions (lab_id, phase, question_order, question_type, question_text, options, correct_answer, points, hint)
SELECT id, 'post_lab', 4, 'multiple_choice',
    'GV ngắt BCM khỏi bus trong 30 giây; một số CAN ID biến mất khỏi Raw Monitor rồi xuất hiện lại khi nối lại. Kết luận?',
    '{"A":"Các ID đó do BCM phát","B":"Các ID đó do cluster phát","C":"Các ID đó do app gửi (TX)","D":"Raw Monitor bị treo trong 30 giây"}'::jsonb,
    'A',
    1, 'Phương pháp loại trừ: ID ngừng xuất hiện khi BCM rời bus là ID do BCM transmit; ID còn lại thuộc cluster/node khác.'
FROM public.labs WHERE code = 'LAB-01'
ON CONFLICT (lab_id, phase, question_order) DO UPDATE SET
    question_type  = EXCLUDED.question_type,
    question_text  = EXCLUDED.question_text,
    options        = EXCLUDED.options,
    correct_answer = EXCLUDED.correct_answer,
    points         = EXCLUDED.points,
    hint           = EXCLUDED.hint;
-- LAB-01 Post-Q 5
INSERT INTO public.lab_questions (lab_id, phase, question_order, question_type, question_text, options, correct_answer, points, hint)
SELECT id, 'post_lab', 5, 'multiple_choice',
    'Trong file CSV xuất từ Raw Monitor, cột nào cho biết frame là do app gửi đi hay nhận về từ bus?',
    '{"A":"SEQ","B":"DIRECTION","C":"DELAY_MS","D":"DECODED"}'::jsonb,
    'B',
    1, 'DIRECTION = TX/RX; cột SOURCE cho biết chi tiết nguồn (gateway_rx, user_tx, gauge_event...).'
FROM public.labs WHERE code = 'LAB-01'
ON CONFLICT (lab_id, phase, question_order) DO UPDATE SET
    question_type  = EXCLUDED.question_type,
    question_text  = EXCLUDED.question_text,
    options        = EXCLUDED.options,
    correct_answer = EXCLUDED.correct_answer,
    points         = EXCLUDED.points,
    hint           = EXCLUDED.hint;

-- ── LAB-02 — BCM Active Test: Post-quiz (5 câu) ────────────────────
-- LAB-02 Post-Q 1
INSERT INTO public.lab_questions (lab_id, phase, question_order, question_type, question_text, options, correct_answer, points, hint)
SELECT id, 'post_lab', 1, 'multiple_choice',
    'Trong frame TX `0x7A0  06 2F D0 21 03 01 00 00`, byte đầu tiên `06` có ý nghĩa gì?',
    '{"A":"Số byte dữ liệu UDS theo sau (độ dài single frame ISO-TP)","B":"Service ID","C":"Byte cao của DID","D":"controlParameter"}'::jsonb,
    'A',
    1, '06 = PCI/length: 6 byte UDS theo sau (2F D0 21 03 01 + 1 byte). 2F = SID, D0 21 = DID, 03 = shortTermAdjustment, 01 = data.'
FROM public.labs WHERE code = 'LAB-02'
ON CONFLICT (lab_id, phase, question_order) DO UPDATE SET
    question_type  = EXCLUDED.question_type,
    question_text  = EXCLUDED.question_text,
    options        = EXCLUDED.options,
    correct_answer = EXCLUDED.correct_answer,
    points         = EXCLUDED.points,
    hint           = EXCLUDED.hint;
-- LAB-02 Post-Q 2
INSERT INTO public.lab_questions (lab_id, phase, question_order, question_type, question_text, options, correct_answer, points, hint)
SELECT id, 'post_lab', 2, 'multiple_choice',
    'BCM phản hồi lệnh Active Test (request gửi tới 0x7A0) trên CAN ID nào?',
    '{"A":"0x7A0","B":"0x7DF","C":"0x7E8","D":"0x7A8"}'::jsonb,
    'D',
    1, 'Cặp địa chỉ BCM trong app: request 0x7A0, response 0x7A8 (FordProtocol.kt). 0x7DF/0x7E8 là OBD-II functional/PCM.'
FROM public.labs WHERE code = 'LAB-02'
ON CONFLICT (lab_id, phase, question_order) DO UPDATE SET
    question_type  = EXCLUDED.question_type,
    question_text  = EXCLUDED.question_text,
    options        = EXCLUDED.options,
    correct_answer = EXCLUDED.correct_answer,
    points         = EXCLUDED.points,
    hint           = EXCLUDED.hint;
-- LAB-02 Post-Q 3
INSERT INTO public.lab_questions (lab_id, phase, question_order, question_type, question_text, options, correct_answer, points, hint)
SELECT id, 'post_lab', 3, 'multiple_choice',
    'Nếu BCM chấp nhận lệnh Service 0x2F, byte SID trong positive response sẽ là bao nhiêu?',
    '{"A":"0x7F","B":"0x2F","C":"0x6F","D":"0x40"}'::jsonb,
    'C',
    1, 'Positive response SID = request SID + 0x40 → 0x2F + 0x40 = 0x6F. 0x7F là negative response.'
FROM public.labs WHERE code = 'LAB-02'
ON CONFLICT (lab_id, phase, question_order) DO UPDATE SET
    question_type  = EXCLUDED.question_type,
    question_text  = EXCLUDED.question_text,
    options        = EXCLUDED.options,
    correct_answer = EXCLUDED.correct_answer,
    points         = EXCLUDED.points,
    hint           = EXCLUDED.hint;
-- LAB-02 Post-Q 4
INSERT INTO public.lab_questions (lab_id, phase, question_order, question_type, question_text, options, correct_answer, points, hint)
SELECT id, 'post_lab', 4, 'multiple_choice',
    'Gửi DID không tồn tại, BCM trả `0x7A8  03 7F 2F 31 ...`. NRC 0x31 nghĩa là gì?',
    '{"A":"ConditionsNotCorrect","B":"RequestOutOfRange","C":"SecurityAccessDenied","D":"SubFunctionNotSupported"}'::jsonb,
    'B',
    1, 'Format NRC: 7F + SID bị từ chối + mã NRC. 0x31 = RequestOutOfRange (DID/tham số ngoài phạm vi). ECU không im lặng mà trả NRC.'
FROM public.labs WHERE code = 'LAB-02'
ON CONFLICT (lab_id, phase, question_order) DO UPDATE SET
    question_type  = EXCLUDED.question_type,
    question_text  = EXCLUDED.question_text,
    options        = EXCLUDED.options,
    correct_answer = EXCLUDED.correct_answer,
    points         = EXCLUDED.points,
    hint           = EXCLUDED.hint;
-- LAB-02 Post-Q 5
INSERT INTO public.lab_questions (lab_id, phase, question_order, question_type, question_text, options, correct_answer, points, hint)
SELECT id, 'post_lab', 5, 'multiple_choice',
    'Để tính latency của một lệnh Active Test từ file CSV, bạn lấy hiệu TIMESTAMP_MS giữa hai frame nào?',
    '{"A":"Frame TX request trên 0x7A0 và frame RX response kế tiếp trên 0x7A8","B":"Hai frame TX liên tiếp trên 0x7A0","C":"Frame ON và frame OFF của cùng một lệnh","D":"Frame đầu tiên và frame cuối cùng của file CSV"}'::jsonb,
    'A',
    1, 'Latency = thời điểm RX response (0x7A8) − thời điểm TX request (0x7A0) tương ứng; lọc theo DIRECTION.'
FROM public.labs WHERE code = 'LAB-02'
ON CONFLICT (lab_id, phase, question_order) DO UPDATE SET
    question_type  = EXCLUDED.question_type,
    question_text  = EXCLUDED.question_text,
    options        = EXCLUDED.options,
    correct_answer = EXCLUDED.correct_answer,
    points         = EXCLUDED.points,
    hint           = EXCLUDED.hint;

-- ── LAB-03 — Mô phỏng Kim Đồng hồ: Post-quiz (5 câu) ────────────────────
-- LAB-03 Post-Q 1
INSERT INTO public.lab_questions (lab_id, phase, question_order, question_type, question_text, options, correct_answer, points, hint)
SELECT id, 'post_lab', 1, 'multiple_choice',
    'Khi START stream trong Gauge Control, frame điều khiển kim RPM xuất hiện trên Raw Monitor với CAN ID nào (theo ford_ranger_dashboard.json hiện tại)?',
    '{"A":"0x201","B":"0x202","C":"0x204","D":"0x156"}'::jsonb,
    'C',
    1, 'Config hiện tại: gauges.rpm.canId = 0x204 (đổi từ 0x201 ngày 2026-05-19); 0x202 = speed, 0x156 = coolant.'
FROM public.labs WHERE code = 'LAB-03'
ON CONFLICT (lab_id, phase, question_order) DO UPDATE SET
    question_type  = EXCLUDED.question_type,
    question_text  = EXCLUDED.question_text,
    options        = EXCLUDED.options,
    correct_answer = EXCLUDED.correct_answer,
    points         = EXCLUDED.points,
    hint           = EXCLUDED.hint;
-- LAB-03 Post-Q 2
INSERT INTO public.lab_questions (lab_id, phase, question_order, question_type, question_text, options, correct_answer, points, hint)
SELECT id, 'post_lab', 2, 'multiple_choice',
    'Config RPM: raw = RPM × 0.5, big-endian, byte cao ở byte 3, byte thấp ở byte 4. Với RPM = 3000, frame 0x204 đúng là?',
    '{"A":"00 00 00 2E E0 00 00 00","B":"00 00 00 DC 05 00 00 00","C":"00 05 DC 00 00 00 00 00","D":"00 00 00 05 DC 00 00 00"}'::jsonb,
    'D',
    1, '3000 × 0.5 = 1500 = 0x05DC → byte3 = 0x05, byte4 = 0xDC (big-endian).'
FROM public.labs WHERE code = 'LAB-03'
ON CONFLICT (lab_id, phase, question_order) DO UPDATE SET
    question_type  = EXCLUDED.question_type,
    question_text  = EXCLUDED.question_text,
    options        = EXCLUDED.options,
    correct_answer = EXCLUDED.correct_answer,
    points         = EXCLUDED.points,
    hint           = EXCLUDED.hint;
-- LAB-03 Post-Q 3
INSERT INTO public.lab_questions (lab_id, phase, question_order, question_type, question_text, options, correct_answer, points, hint)
SELECT id, 'post_lab', 3, 'multiple_choice',
    'Speed được encode raw = speed × 100 vào byte 6 (cao) và byte 7 (thấp), template `00 00 00 00 F0 00 00 00`. Frame 0x202 cho 80 km/h là?',
    '{"A":"00 00 00 00 F0 00 1F 40","B":"00 00 00 00 F0 00 40 1F","C":"1F 40 00 00 F0 00 00 00","D":"00 00 00 00 F0 00 00 50"}'::jsonb,
    'A',
    1, '80 × 100 = 8000 = 0x1F40 → byte6 = 0x1F, byte7 = 0x40; byte4 = F0 giữ nguyên theo template.'
FROM public.labs WHERE code = 'LAB-03'
ON CONFLICT (lab_id, phase, question_order) DO UPDATE SET
    question_type  = EXCLUDED.question_type,
    question_text  = EXCLUDED.question_text,
    options        = EXCLUDED.options,
    correct_answer = EXCLUDED.correct_answer,
    points         = EXCLUDED.points,
    hint           = EXCLUDED.hint;
-- LAB-03 Post-Q 4
INSERT INTO public.lab_questions (lab_id, phase, question_order, question_type, question_text, options, correct_answer, points, hint)
SELECT id, 'post_lab', 4, 'multiple_choice',
    'Ở bài đo watchdog: bấm STOP stream khi RPM = 3000 nhưng kim RPM KHÔNG bao giờ rớt về 0. Nghi ngờ hợp lý nhất?',
    '{"A":"Cluster không có watchdog nên kim luôn giữ giá trị","B":"Có nguồn khác trên bus vẫn đang phát frame RPM","C":"Tốc độ bus quá cao","D":"Slider RPM chưa được kéo về 0"}'::jsonb,
    'B',
    1, 'Mất frame định kỳ → cluster timeout và đưa kim về 0. Kim vẫn đứng → còn node khác (ECU/BCM/thiết bị khác) đang phát frame RPM.'
FROM public.labs WHERE code = 'LAB-03'
ON CONFLICT (lab_id, phase, question_order) DO UPDATE SET
    question_type  = EXCLUDED.question_type,
    question_text  = EXCLUDED.question_text,
    options        = EXCLUDED.options,
    correct_answer = EXCLUDED.correct_answer,
    points         = EXCLUDED.points,
    hint           = EXCLUDED.hint;
-- LAB-03 Post-Q 5
INSERT INTO public.lab_questions (lab_id, phase, question_order, question_type, question_text, options, correct_answer, points, hint)
SELECT id, 'post_lab', 5, 'multiple_choice',
    'Fit đường thẳng cho bảng (RPM app gửi → RPM kim cluster đọc) được slope ≈ 0.95. Điều này nghĩa là gì?',
    '{"A":"Cluster chỉ cao hơn giá trị gửi khoảng 5%","B":"Calibration hoàn hảo","C":"Cluster chỉ thấp hơn giá trị gửi khoảng 5% (underreport)","D":"App đang gửi sai CAN ID"}'::jsonb,
    'C',
    1, 'Slope < 1 → kim đọc thấp hơn giá trị gửi (underreport); slope > 1 → overreport; lý tưởng slope = 1, intercept = 0.'
FROM public.labs WHERE code = 'LAB-03'
ON CONFLICT (lab_id, phase, question_order) DO UPDATE SET
    question_type  = EXCLUDED.question_type,
    question_text  = EXCLUDED.question_text,
    options        = EXCLUDED.options,
    correct_answer = EXCLUDED.correct_answer,
    points         = EXCLUDED.points,
    hint           = EXCLUDED.hint;

-- ── LAB-04 — Hệ thống Cảnh báo Dashboard: Post-quiz (5 câu) ────────────────────
-- LAB-04 Post-Q 1
INSERT INTO public.lab_questions (lab_id, phase, question_order, question_type, question_text, options, correct_answer, points, hint)
SELECT id, 'post_lab', 1, 'multiple_choice',
    'Muốn một icon đang mờ (canId = 0x000) bấm được và bật đèn trên cluster, bạn cần làm gì?',
    '{"A":"Sửa ActiveTestScreen.kt rồi build lại app","B":"Đổi CAN Bus Speed sang 125 kbps","C":"Đổi màu icon trong thư mục warning_icons","D":"Điền canId, canData (ON) và canDataOff (OFF) cho icon đó trong ford_ranger_dashboard.json rồi reload app"}'::jsonb,
    'D',
    1, 'Icon canId 0x000 = đã define nhưng chưa có dữ liệu CAN; chỉ cần bổ sung canId/canData/canDataOff trong JSON, không cần sửa code.'
FROM public.labs WHERE code = 'LAB-04'
ON CONFLICT (lab_id, phase, question_order) DO UPDATE SET
    question_type  = EXCLUDED.question_type,
    question_text  = EXCLUDED.question_text,
    options        = EXCLUDED.options,
    correct_answer = EXCLUDED.correct_answer,
    points         = EXCLUDED.points,
    hint           = EXCLUDED.hint;
-- LAB-04 Post-Q 2
INSERT INTO public.lab_questions (lab_id, phase, question_order, question_type, question_text, options, correct_answer, points, hint)
SELECT id, 'post_lab', 2, 'multiple_choice',
    'Khi dò DID bằng `0x7A0  03 22 D0 XX ...`, BCM trả `7F 22 31`. Bạn nên làm gì tiếp?',
    '{"A":"Kết luận BCM hỏng","B":"Gửi lại đúng request đó nhiều lần","C":"Ghi nhận DID 0xD0XX không tồn tại / ngoài phạm vi và thử giá trị XX khác","D":"Đổi sang service 0x2F với cùng DID"}'::jsonb,
    'C',
    1, '7F 22 31 = service 0x22 (ReadDataByIdentifier) bị từ chối với NRC 0x31 RequestOutOfRange → DID không hợp lệ, tiếp tục quét.'
FROM public.labs WHERE code = 'LAB-04'
ON CONFLICT (lab_id, phase, question_order) DO UPDATE SET
    question_type  = EXCLUDED.question_type,
    question_text  = EXCLUDED.question_text,
    options        = EXCLUDED.options,
    correct_answer = EXCLUDED.correct_answer,
    points         = EXCLUDED.points,
    hint           = EXCLUDED.hint;
-- LAB-04 Post-Q 3
INSERT INTO public.lab_questions (lab_id, phase, question_order, question_type, question_text, options, correct_answer, points, hint)
SELECT id, 'post_lab', 3, 'multiple_choice',
    'Vì sao dò bằng service 0x22 (Phương pháp 1) an toàn hơn brute-force bằng service 0x2F (Phương pháp 3)?',
    '{"A":"0x22 chỉ đọc dữ liệu, không tác động actuator; 0x2F điều khiển I/O nên có thể gây phản ứng phụ","B":"0x22 chạy ở tốc độ bus thấp hơn","C":"0x22 không cần BCM phản hồi","D":"0x2F chỉ dùng được trên HS-CAN"}'::jsonb,
    'A',
    1, '0x22 ReadDataByIdentifier = đọc; 0x2F InputOutputControlByIdentifier = điều khiển cơ cấu chấp hành → chỉ làm trên bench.'
FROM public.labs WHERE code = 'LAB-04'
ON CONFLICT (lab_id, phase, question_order) DO UPDATE SET
    question_type  = EXCLUDED.question_type,
    question_text  = EXCLUDED.question_text,
    options        = EXCLUDED.options,
    correct_answer = EXCLUDED.correct_answer,
    points         = EXCLUDED.points,
    hint           = EXCLUDED.hint;
-- LAB-04 Post-Q 4
INSERT INTO public.lab_questions (lab_id, phase, question_order, question_type, question_text, options, correct_answer, points, hint)
SELECT id, 'post_lab', 4, 'multiple_choice',
    'Sau khi sửa ford_ranger_dashboard.json và reload app, icon vừa cấu hình vẫn mờ. Nguyên nhân khả nghi nhất?',
    '{"A":"Termination 120Ω bị lỏng","B":"File JSON lỗi cú pháp (thiếu dấu phẩy/ngoặc) hoặc canId vẫn là 0x000","C":"Cluster chưa được cấp nguồn","D":"Raw Monitor đang ở chế độ STOP"}'::jsonb,
    'B',
    1, 'Độ sáng icon chỉ phụ thuộc config load được và canId ≠ 0x000; JSON parse lỗi → log app báo parse error.'
FROM public.labs WHERE code = 'LAB-04'
ON CONFLICT (lab_id, phase, question_order) DO UPDATE SET
    question_type  = EXCLUDED.question_type,
    question_text  = EXCLUDED.question_text,
    options        = EXCLUDED.options,
    correct_answer = EXCLUDED.correct_answer,
    points         = EXCLUDED.points,
    hint           = EXCLUDED.hint;
-- LAB-04 Post-Q 5
INSERT INTO public.lab_questions (lab_id, phase, question_order, question_type, question_text, options, correct_answer, points, hint)
SELECT id, 'post_lab', 5, 'multiple_choice',
    'ESP (byte5 = 0x50) và ABS (byte6 = 0x80) cùng dùng CAN ID 0x416. Bật cả hai icon cùng lúc, Raw Monitor sẽ thấy gì trên 0x416?',
    '{"A":"Hai frame xen kẽ, mỗi frame chỉ có bit của một đèn","B":"Chỉ frame của icon bật sau cùng","C":"Một frame gộp chứa bit của cả hai: 40 00 02 12 00 50 80 02","D":"Không có frame nào vì xung đột ID"}'::jsonb,
    'C',
    1, 'App gộp các icon cùng CAN ID vào 1 frame (mỗi icon sở hữu bit riêng) — ví dụ đúng trong ford_ranger_dashboard.json _merge_rule.'
FROM public.labs WHERE code = 'LAB-04'
ON CONFLICT (lab_id, phase, question_order) DO UPDATE SET
    question_type  = EXCLUDED.question_type,
    question_text  = EXCLUDED.question_text,
    options        = EXCLUDED.options,
    correct_answer = EXCLUDED.correct_answer,
    points         = EXCLUDED.points,
    hint           = EXCLUDED.hint;

-- ── LAB-05 — Chẩn đoán Lỗi CAN Bus & Auto-Recovery: Post-quiz (5 câu) ────────────────────
-- LAB-05 Post-Q 1
INSERT INTO public.lab_questions (lab_id, phase, question_order, question_type, question_text, options, correct_answer, points, hint)
SELECT id, 'post_lab', 1, 'multiple_choice',
    'Khi GV tháo 1 termination, app lần lượt báo các ERROR code từ STM32. Thứ tự đúng là?',
    '{"A":"0x22 → 0x21 → 0x20 → 0x24","B":"0x20 → 0x22 → 0x21 → 0x23","C":"0x24 → 0x20 → 0x21 → 0x22","D":"0x20 → 0x21 → 0x22 → 0x24"}'::jsonb,
    'D',
    1, 'BUS_WARNING (0x20, >96) → BUS_PASSIVE (0x21, >127) → BUS_OFF (0x22) → BUS_RECOVERED (0x24) sau auto-recovery.'
FROM public.labs WHERE code = 'LAB-05'
ON CONFLICT (lab_id, phase, question_order) DO UPDATE SET
    question_type  = EXCLUDED.question_type,
    question_text  = EXCLUDED.question_text,
    options        = EXCLUDED.options,
    correct_answer = EXCLUDED.correct_answer,
    points         = EXCLUDED.points,
    hint           = EXCLUDED.hint;
-- LAB-05 Post-Q 2
INSERT INTO public.lab_questions (lab_id, phase, question_order, question_type, question_text, options, correct_answer, points, hint)
SELECT id, 'post_lab', 2, 'multiple_choice',
    'ERROR 0x23 RX_BUF_OVERFLOW khác BUS-OFF ở điểm nào?',
    '{"A":"Buffer nhận của MCP2515 bị tràn nên mất frame, nhưng bus vẫn hoạt động","B":"Bus bị ngắt hoàn toàn khỏi mạng","C":"Do baud rate sai","D":"Do frame UART sai checksum"}'::jsonb,
    'A',
    1, '0x23: controller không kịp đọc RX buffer → frame mất; không phải lỗi vật lý bus như BUS-OFF.'
FROM public.labs WHERE code = 'LAB-05'
ON CONFLICT (lab_id, phase, question_order) DO UPDATE SET
    question_type  = EXCLUDED.question_type,
    question_text  = EXCLUDED.question_text,
    options        = EXCLUDED.options,
    correct_answer = EXCLUDED.correct_answer,
    points         = EXCLUDED.points,
    hint           = EXCLUDED.hint;
-- LAB-05 Post-Q 3
INSERT INTO public.lab_questions (lab_id, phase, question_order, question_type, question_text, options, correct_answer, points, hint)
SELECT id, 'post_lab', 3, 'multiple_choice',
    'Ở bài baud mismatch, bench chạy 500 kbps nhưng app đặt tốc độ khác. Hiện tượng đúng và cách khôi phục?',
    '{"A":"Traffic vẫn bình thường, chỉ chậm hơn","B":"Không nhận được frame hợp lệ hoặc báo lỗi liên tục; đặt lại 500 kbps thì traffic trở lại","C":"Cluster bị hỏng vĩnh viễn","D":"Phải thay MCP2515 mới"}'::jsonb,
    'B',
    1, 'Mọi node phải cùng bit rate. Mismatch không hư phần cứng, chỉ mất giao tiếp; nhớ trả về 500 kbps trước khi kết thúc.'
FROM public.labs WHERE code = 'LAB-05'
ON CONFLICT (lab_id, phase, question_order) DO UPDATE SET
    question_type  = EXCLUDED.question_type,
    question_text  = EXCLUDED.question_text,
    options        = EXCLUDED.options,
    correct_answer = EXCLUDED.correct_answer,
    points         = EXCLUDED.points,
    hint           = EXCLUDED.hint;
-- LAB-05 Post-Q 4
INSERT INTO public.lab_questions (lab_id, phase, question_order, question_type, question_text, options, correct_answer, points, hint)
SELECT id, 'post_lab', 4, 'multiple_choice',
    'Gửi từ app một frame UART có TYPE = 0xFF. STM32 xử lý thế nào?',
    '{"A":"Đẩy frame lên CAN bus như bình thường","B":"Reset MCP2515","C":"Trả ERROR 0x04 UNKNOWN_TYPE và không đưa frame lên CAN bus","D":"Trả ERROR 0x11 BAD_LENGTH"}'::jsonb,
    'C',
    1, 'Firmware validate frame host→STM32 trước khi gửi: TYPE lạ → 0x04 UNKNOWN_TYPE; sai độ dài → 0x11 BAD_LENGTH. Cluster không bị ảnh hưởng.'
FROM public.labs WHERE code = 'LAB-05'
ON CONFLICT (lab_id, phase, question_order) DO UPDATE SET
    question_type  = EXCLUDED.question_type,
    question_text  = EXCLUDED.question_text,
    options        = EXCLUDED.options,
    correct_answer = EXCLUDED.correct_answer,
    points         = EXCLUDED.points,
    hint           = EXCLUDED.hint;
-- LAB-05 Post-Q 5
INSERT INTO public.lab_questions (lab_id, phase, question_order, question_type, question_text, options, correct_answer, points, hint)
SELECT id, 'post_lab', 5, 'multiple_choice',
    'Trong giao thức UART STM32 → Android, frame báo lỗi (như BUS_OFF) mang TYPE byte nào?',
    '{"A":"0x01","B":"0x02","C":"0x04","D":"0x03"}'::jsonb,
    'D',
    1, 'STM32 → Android: 0x01 CAN_FRAME_RX, 0x02 ACK, 0x03 ERROR, 0x04 STATUS (FrameProtocol.kt).'
FROM public.labs WHERE code = 'LAB-05'
ON CONFLICT (lab_id, phase, question_order) DO UPDATE SET
    question_type  = EXCLUDED.question_type,
    question_text  = EXCLUDED.question_text,
    options        = EXCLUDED.options,
    correct_answer = EXCLUDED.correct_answer,
    points         = EXCLUDED.points,
    hint           = EXCLUDED.hint;

-- ── LAB-06 — Quy trình Chẩn đoán Tổng hợp: Post-quiz (5 câu) ────────────────────
-- LAB-06 Post-Q 1
INSERT INTO public.lab_questions (lab_id, phase, question_order, question_type, question_text, options, correct_answer, points, hint)
SELECT id, 'post_lab', 1, 'multiple_choice',
    'Case #1: Speed và các đèn vẫn hoạt động, chỉ kim RPM không lên; Raw Monitor (TX) thấy frame RPM đi ra trên 0x205. Root cause hợp lý nhất?',
    '{"A":"Đứt dây CAN_H","B":"canId của gauge RPM trong ford_ranger_dashboard.json bị sai","C":"Điện áp BCM thấp","D":"Sai CAN Bus Speed"}'::jsonb,
    'B',
    1, 'Lỗi chỉ 1 chức năng + frame vẫn ra bus → lỗi config. Đứt dây/sai baud sẽ làm mất mọi frame. ID đúng theo config hiện tại: 0x204.'
FROM public.labs WHERE code = 'LAB-06'
ON CONFLICT (lab_id, phase, question_order) DO UPDATE SET
    question_type  = EXCLUDED.question_type,
    question_text  = EXCLUDED.question_text,
    options        = EXCLUDED.options,
    correct_answer = EXCLUDED.correct_answer,
    points         = EXCLUDED.points,
    hint           = EXCLUDED.hint;
-- LAB-06 Post-Q 2
INSERT INTO public.lab_questions (lab_id, phase, question_order, question_type, question_text, options, correct_answer, points, hint)
SELECT id, 'post_lab', 2, 'multiple_choice',
    'Case #2: tắt nguồn bench, đo điện trở giữa CAN_H và CAN_L để kiểm tra termination. Giá trị nào là BÌNH THƯỜNG?',
    '{"A":"0 Ω","B":"120 Ω","C":"240 Ω","D":"Khoảng 60 Ω"}'::jsonb,
    'D',
    1, 'Hai điện trở 120Ω song song ở 2 đầu = 60Ω. Đo ~120Ω → mất/lỏng 1 đầu termination.'
FROM public.labs WHERE code = 'LAB-06'
ON CONFLICT (lab_id, phase, question_order) DO UPDATE SET
    question_type  = EXCLUDED.question_type,
    question_text  = EXCLUDED.question_text,
    options        = EXCLUDED.options,
    correct_answer = EXCLUDED.correct_answer,
    points         = EXCLUDED.points,
    hint           = EXCLUDED.hint;
-- LAB-06 Post-Q 3
INSERT INTO public.lab_questions (lab_id, phase, question_order, question_type, question_text, options, correct_answer, points, hint)
SELECT id, 'post_lab', 3, 'multiple_choice',
    'Case #3: bấm High Beam, Raw Monitor thấy `0x7A8  03 7F 2F 22`. Bước kiểm tra tiếp theo hợp lý nhất?',
    '{"A":"Đo điện áp cấp cho BCM bằng đồng hồ (NRC 0x22 = ConditionsNotCorrect)","B":"Sửa DID trong file JSON","C":"Đổi CAN Bus Speed","D":"Thay bóng đèn pha"}'::jsonb,
    'A',
    1, 'BCM nhận và trả lời được → bus OK. NRC 0x22 ConditionsNotCorrect: điều kiện không thỏa (vd thiếu áp 8V) → lỗi physical, không sửa bằng JSON.'
FROM public.labs WHERE code = 'LAB-06'
ON CONFLICT (lab_id, phase, question_order) DO UPDATE SET
    question_type  = EXCLUDED.question_type,
    question_text  = EXCLUDED.question_text,
    options        = EXCLUDED.options,
    correct_answer = EXCLUDED.correct_answer,
    points         = EXCLUDED.points,
    hint           = EXCLUDED.hint;
-- LAB-06 Post-Q 4
INSERT INTO public.lab_questions (lab_id, phase, question_order, question_type, question_text, options, correct_answer, points, hint)
SELECT id, 'post_lab', 4, 'multiple_choice',
    'Ở bước SET IN ORDER, triệu chứng nào phải được xếp ưu tiên CAO NHẤT?',
    '{"A":"Một icon hiển thị sai màu","B":"Một kim lệch vài phần trăm","C":"Mất giao tiếp hoàn toàn trên bus (không còn frame nào)","D":"Toast thông báo xuất hiện chậm"}'::jsonb,
    'C',
    1, 'Critical (mất giao tiếp toàn bộ) > partial (1 chức năng) > cosmetic.'
FROM public.labs WHERE code = 'LAB-06'
ON CONFLICT (lab_id, phase, question_order) DO UPDATE SET
    question_type  = EXCLUDED.question_type,
    question_text  = EXCLUDED.question_text,
    options        = EXCLUDED.options,
    correct_answer = EXCLUDED.correct_answer,
    points         = EXCLUDED.points,
    hint           = EXCLUDED.hint;
-- LAB-06 Post-Q 5
INSERT INTO public.lab_questions (lab_id, phase, question_order, question_type, question_text, options, correct_answer, points, hint)
SELECT id, 'post_lab', 5, 'multiple_choice',
    'Sau khi siết lại termination ở Case #2, bằng chứng nào xác nhận fault đã thực sự được khắc phục?',
    '{"A":"App hiện BUS_RECOVERED một lần","B":"Chạy bench thêm vài phút, Raw Monitor không còn ERROR frame mới và traffic ổn định","C":"Cluster sáng đèn khi bật nguồn","D":"Đo lại điện áp BCM đạt 12V"}'::jsonb,
    'B',
    1, 'BUS_RECOVERED chỉ báo phục hồi tạm thời; SUSTAIN = chạy lại đủ lâu, không có lỗi lặp lại, rồi ghi chép.'
FROM public.labs WHERE code = 'LAB-06'
ON CONFLICT (lab_id, phase, question_order) DO UPDATE SET
    question_type  = EXCLUDED.question_type,
    question_text  = EXCLUDED.question_text,
    options        = EXCLUDED.options,
    correct_answer = EXCLUDED.correct_answer,
    points         = EXCLUDED.points,
    hint           = EXCLUDED.hint;

COMMIT;
