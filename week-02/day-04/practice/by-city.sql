-- The number of returns from each city.
EXPLAIN ANALYZE
SELECT t.city, count(*) AS returns
FROM taxpayer t
JOIN tax_return r ON r.taxpayer_id = t.taxpayer_id
GROUP BY t.city;
