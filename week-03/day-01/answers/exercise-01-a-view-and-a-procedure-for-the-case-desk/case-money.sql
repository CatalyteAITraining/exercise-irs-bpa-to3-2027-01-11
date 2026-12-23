-- Part 1. The view case_money: one line for each case, with its money.
-- Rows I expect, before I run it: 12

-- This line is given, so that you can run the file again after a change.
DROP VIEW IF EXISTS case_money;

CREATE VIEW case_money AS
SELECT c.case_id, c.status, c.balance_due,
       count(p.payment_id) AS payments,
       COALESCE(sum(p.amount), 0) AS paid
FROM tax_case c
LEFT JOIN payment p ON p.case_id = c.case_id
GROUP BY c.case_id;
