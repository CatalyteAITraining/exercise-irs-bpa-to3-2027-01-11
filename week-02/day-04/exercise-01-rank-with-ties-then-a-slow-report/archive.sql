-- Supplied. Builds the desk's archive for part 2: the same seven tables, with one million payments.
-- Every row is made up by this script, and it makes the same rows each time. It takes a few seconds.
-- Run it on an empty database. Do not change this file.
\set QUIET on
\set ON_ERROR_STOP on
\i schema.sql
INSERT INTO taxpayer (taxpayer_ref, full_name, city)
SELECT 'TP-' || lpad(n::text, 5, '0'), 'Taxpayer ' || n, (ARRAY['Dayton', 'Toledo', 'Akron'])[1 + n % 3]
FROM generate_series(1, 20000) AS n;

INSERT INTO tax_return (return_no, taxpayer_id, tax_year, filed_on)
SELECT 'R-' || lpad(n::text, 5, '0'), n, 2024, date '2025-02-01' + n % 70
FROM generate_series(1, 20000) AS n;

-- 60,000 cases, three on each return, opened over 600 days.
INSERT INTO tax_case (return_id, issue, status, opened_on, balance_due)
SELECT 1 + (n - 1) / 3, (ARRAY['income mismatch', 'late filing', 'missing form'])[1 + n % 3], 'open',
       date '2025-04-01' + (n * 7919) % 600, 100 + n % 900
FROM generate_series(1, 60000) AS n;

-- The rule that a payment is on a case is taken off for the load and put back after it: the load is quicker.
ALTER TABLE payment DROP CONSTRAINT payment_is_on_a_case;
INSERT INTO payment (case_id, paid_on, posted_on, amount)
SELECT 1 + (n * 7919::bigint) % 60000, date '2025-05-01' + (n + n / 60000 * 37) % 600, date '2025-05-03' + (n + n / 60000 * 37) % 600, 5 + n % 400
FROM generate_series(1, 1000000) AS n;
ALTER TABLE payment ADD CONSTRAINT payment_is_on_a_case FOREIGN KEY (case_id) REFERENCES tax_case (case_id);

VACUUM ANALYZE;
\set QUIET off
SELECT 'Ready: ' || (SELECT count(*) FROM tax_case) || ' cases, ' || (SELECT count(*) FROM payment) || ' payments.' AS archive;
