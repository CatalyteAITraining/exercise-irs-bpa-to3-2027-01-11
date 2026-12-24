-- The returns filed on one day.
EXPLAIN ANALYZE
SELECT return_no, tax_year
FROM tax_return
WHERE filed_on = '2026-03-02';
