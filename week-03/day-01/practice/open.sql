-- 90 cases in 100 are open. There is an index on status.
EXPLAIN ANALYZE
SELECT case_id, balance_due FROM tax_case WHERE status = 'open';
