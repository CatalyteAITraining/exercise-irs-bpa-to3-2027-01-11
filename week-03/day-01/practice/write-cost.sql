-- The same 100,000 rows written twice: into a table with no index, then into one with four.
CREATE TEMPORARY TABLE plain   (case_id integer, status text, opened_on date, balance_due numeric(12,2));
CREATE TEMPORARY TABLE indexed (case_id integer, status text, opened_on date, balance_due numeric(12,2));
CREATE INDEX ON indexed (case_id);
CREATE INDEX ON indexed (status);
CREATE INDEX ON indexed (opened_on);
CREATE INDEX ON indexed (balance_due);
\timing on
INSERT INTO plain   SELECT case_id, status, opened_on, balance_due FROM tax_case;
INSERT INTO indexed SELECT case_id, status, opened_on, balance_due FROM tax_case;
\timing off
