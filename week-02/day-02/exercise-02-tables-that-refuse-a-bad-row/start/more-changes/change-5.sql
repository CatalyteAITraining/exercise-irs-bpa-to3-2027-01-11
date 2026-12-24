-- A clerk corrects a payment by recording another one on case 1042.
INSERT INTO payment (case_id, paid_on, posted_on, amount)
    VALUES (1042, '2026-09-03', NULL, -40.00);
