-- Supplied. Builds the desk's tables and adds the rows. Run it on an empty database. Do not change this file.
\set QUIET on
\set ON_ERROR_STOP on
\i schema.sql
\i rows.sql
\set QUIET off
SELECT 'Ready: ' || (SELECT count(*) FROM tax_case) || ' cases, ' || (SELECT count(*) FROM payment) || ' payments, '
       || (SELECT count(*) FROM case_worker) || ' case workers.' AS desk;
