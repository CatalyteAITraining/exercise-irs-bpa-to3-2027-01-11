-- Supplied, for "Finished early?". One date.
EXPLAIN ANALYZE
SELECT count(*), sum(amount)
FROM payment
WHERE paid_on = '2026-03-02';
