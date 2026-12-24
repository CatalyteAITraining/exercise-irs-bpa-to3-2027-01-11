-- The returns of each tax year in the order they were filed, numbered in three ways.
SELECT tax_year, return_no, filed_on,
       row_number() OVER (PARTITION BY tax_year ORDER BY filed_on) AS row_number,
       rank()       OVER (PARTITION BY tax_year ORDER BY filed_on) AS rank,
       dense_rank() OVER (PARTITION BY tax_year ORDER BY filed_on) AS dense_rank
FROM tax_return
ORDER BY tax_year, filed_on, return_no;
