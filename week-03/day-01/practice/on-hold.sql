-- 1 case in 100 is on hold. The same index on status is there.
EXPLAIN ANALYZE
SELECT case_id, balance_due FROM tax_case WHERE status = 'on hold';
