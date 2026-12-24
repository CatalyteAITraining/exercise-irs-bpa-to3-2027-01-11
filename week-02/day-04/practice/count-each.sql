-- The number of returns of each of the first 40 taxpayers, counted once for each of them.
EXPLAIN ANALYZE
SELECT t.taxpayer_ref,
       (SELECT count(*) FROM tax_return r WHERE r.taxpayer_id = t.taxpayer_id) AS returns
FROM taxpayer t
WHERE t.taxpayer_id <= 40;
