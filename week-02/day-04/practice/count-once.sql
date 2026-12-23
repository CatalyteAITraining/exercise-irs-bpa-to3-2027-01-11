-- The same numbers, counted in one pass.
EXPLAIN ANALYZE
SELECT t.taxpayer_ref, count(r.return_id) AS returns
FROM taxpayer t
LEFT JOIN tax_return r ON r.taxpayer_id = t.taxpayer_id
WHERE t.taxpayer_id <= 40
GROUP BY t.taxpayer_id;
