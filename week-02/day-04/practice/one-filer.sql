-- One taxpayer's returns.
EXPLAIN ANALYZE
SELECT return_no, tax_year, filed_on
FROM tax_return
WHERE taxpayer_id = 7104;
