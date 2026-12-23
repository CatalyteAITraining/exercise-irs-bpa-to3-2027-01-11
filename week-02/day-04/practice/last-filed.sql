-- The last return filed in each tax year, and every return filed on that same day.
WITH placed AS (
    SELECT tax_year, return_no, filed_on,
           rank() OVER (PARTITION BY tax_year ORDER BY filed_on DESC) AS place
    FROM tax_return
)
SELECT tax_year, return_no, filed_on
FROM placed
WHERE place = 1
ORDER BY tax_year, return_no;
