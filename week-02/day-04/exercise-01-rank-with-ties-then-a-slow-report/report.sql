-- Supplied. What has been collected on the cases that were opened on one day?
SELECT count(*) AS payments, sum(p.amount) AS collected
FROM tax_case c
JOIN payment p ON p.case_id = c.case_id
WHERE c.opened_on = '2026-03-02';
