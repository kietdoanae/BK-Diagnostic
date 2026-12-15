-- Q-0473 trùng ý Q-0148 (OBD) -> hỏi vị trí 2 điện trở kết cuối (CĐR1.4)
BEGIN;
UPDATE lab_questions SET question_text=$t$Khi khoanh vùng lỗi mất điện trở kết cuối, hai điện trở 120 Ω của mạng CAN trên bench nằm ở đâu?$t$, options=$o${"A": "Một điện trở trong hộp mô hình, một trên module MCP2515 của VCI", "B": "Cả hai nằm bên trong cụm đồng hồ IPC", "C": "Cả hai nằm trên cáp DLC–DB9", "D": "Bench không cần điện trở kết cuối vì dây ngắn"}$o$::jsonb, correct_answer='A', hint=$h$R1 120 Ω đặt trong hộp mô hình, R2 120 Ω có sẵn trên module MCP2515 trong VCI; mắc song song nên điện trở tương đương giữa CAN-H và CAN-L là 60 Ω.$h$
WHERE code='Q-0473' AND question_text='Vì sao LAB-04 không dùng màn hình OBD để đọc mã lỗi trên bench?';
COMMIT;
