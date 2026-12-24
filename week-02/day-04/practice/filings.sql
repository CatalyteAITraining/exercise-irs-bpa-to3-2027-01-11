-- Supplied. The same seven tables with many made-up returns, for the demos on plans and indexes.
-- The rows are the same each time.
\set QUIET on
\set ON_ERROR_STOP on
\ir schema.sql
INSERT INTO taxpayer (taxpayer_ref, full_name, city)
SELECT 'TP-' || (100000 + n), 'Filer ' || n, (ARRAY['Akron', 'Dayton', 'Toledo', 'Lima', 'Parma'])[1 + n % 5]
FROM generate_series(1, 25000) AS n;

INSERT INTO tax_return (return_no, taxpayer_id, tax_year, filed_on)
SELECT 'R-' || (100000 + n),
       1 + (n * 7919) % 25000,
       2022 + (n - 1) / 25000,
       make_date(2023 + (n - 1) / 25000, 1, 15) + (n * 31 + (n - 1) / 25000 * 37) % 100
FROM generate_series(1, 100000) AS n;
ANALYZE;
\echo The filings are ready: 25000 taxpayers, 100000 returns.
