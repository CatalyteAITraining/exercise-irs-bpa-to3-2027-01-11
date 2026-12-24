-- Paid on the due date, so it was not late.
BEGIN;
INSERT INTO late_payment_penalty (case_id, unpaid_tax, due_on, paid_on, months, amount)
VALUES (1042, 500.00, '2026-04-15', '2026-04-15', 1, 2.50);
ROLLBACK;
