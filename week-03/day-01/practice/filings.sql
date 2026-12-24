-- Supplied. The same seven tables with many made-up rows, for the demos on when an index does not help.
-- The rows are the same each time. 90 cases in 100 are open, 9 are closed, and 1 is on hold.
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

INSERT INTO tax_case (return_id, issue, status, opened_on, closed_on, balance_due)
SELECT n, 'late filing',
       CASE WHEN n % 100 = 0 THEN 'on hold' WHEN n % 100 < 10 THEN 'closed' ELSE 'open' END,
       date '2026-05-04' + n % 90,
       CASE WHEN n % 100 BETWEEN 1 AND 9 THEN date '2026-09-01' + n % 60 END,
       CASE WHEN n % 100 BETWEEN 1 AND 9 THEN 0.00 ELSE (n % 500) + 10.00 END
FROM generate_series(1, 100000) AS n;
CREATE INDEX case_by_status ON tax_case (status);
CREATE INDEX taxpayer_by_name ON taxpayer (full_name);
ANALYZE;
\echo The filings are ready: 25000 taxpayers, 100000 returns, 100000 cases, and two indexes.
