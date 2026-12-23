-- The desk has no case 9999.
BEGIN;
INSERT INTO late_payment_penalty (case_id, unpaid_tax, due_on, paid_on, months, amount)
VALUES (9999, 500.00, '2026-04-15', '2026-05-01', 1, 2.50);
ROLLBACK;
