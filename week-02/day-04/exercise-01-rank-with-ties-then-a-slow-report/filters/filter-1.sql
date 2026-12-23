-- Supplied, for "Finished early?". One case.
EXPLAIN ANALYZE
SELECT count(*), sum(amount)
FROM payment
WHERE case_id = 31007;
