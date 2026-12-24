-- Supplied. Makes the desk's tables, adds its cases, and makes the plain table case_sheet, still empty.
-- Do not change this file.
\set QUIET on
\ir schema.sql
\ir cases.sql

-- The plain table for a sheet: one row for each line, in the sheet's own words. It has no rules.
CREATE TABLE case_sheet (
    case_id      integer,
    issue        text,
    worker_no    text,
    worker_name  text,
    office       text,
    assigned_on  date,
    role         text
);
\set QUIET off
