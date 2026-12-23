-- The name, however it was typed. There is an index on full_name.
EXPLAIN ANALYZE
SELECT taxpayer_id, full_name FROM taxpayer WHERE lower(full_name) = 'filer 7104';
