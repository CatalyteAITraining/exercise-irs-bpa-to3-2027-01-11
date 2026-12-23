-- Supplied, for "Finished early?". One case, since a date.
EXPLAIN ANALYZE
SELECT count(*), sum(amount)
FROM payment
WHERE case_id = 31007 AND paid_on >= '2026-01-01';
