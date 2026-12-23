-- Cases that owe less than half the average of their own status.
SELECT c.case_id, c.status, c.balance_due
FROM tax_case c
WHERE c.balance_due < (SELECT avg(same.balance_due) / 2
                       FROM tax_case same
                       WHERE same.status = c.status)
ORDER BY c.case_id;
