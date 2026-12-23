-- Case 1042 gets a penalty, then a second one. The table should refuse the second INSERT.
BEGIN;
INSERT INTO late_payment_penalty (case_id, unpaid_tax, due_on, paid_on, months, amount)
VALUES (1042, 500.00, '2026-04-15', '2026-05-01', 1, 2.50);
INSERT INTO late_payment_penalty (case_id, unpaid_tax, due_on, paid_on, months, amount)
VALUES (1042, 900.00, '2026-04-15', '2026-06-01', 2, 9.00);
ROLLBACK;
