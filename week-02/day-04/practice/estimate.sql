-- The returns for 2024 that were filed in 2025.
EXPLAIN ANALYZE
SELECT return_no
FROM tax_return
WHERE tax_year = 2024
  AND filed_on BETWEEN '2025-01-01' AND '2025-12-31';
