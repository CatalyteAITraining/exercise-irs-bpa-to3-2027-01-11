-- Finished early: open cases that still owe more than 1,000.00 once the waiting payments are taken off.
WITH waiting AS (
    SELECT case_id, sum(amount) AS waiting_amount
    FROM payment
    WHERE posted_on IS NULL
    GROUP BY case_id
), owing AS (
    SELECT c.case_id, c.balance_due - coalesce(w.waiting_amount, 0) AS still_owing
    FROM tax_case c
    LEFT JOIN waiting w ON w.case_id = c.case_id
    WHERE c.status = 'open'
)
SELECT case_id, still_owing
FROM owing
WHERE still_owing > 1000
ORDER BY case_id;
