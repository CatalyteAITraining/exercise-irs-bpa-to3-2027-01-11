-- Supplied. Run this on an empty database. It makes the tables, then copies files/sheet-3.csv into
-- case_sheet, line for line. An empty place in the file becomes NULL. Do not change this file.
\ir setup.sql
\copy case_sheet FROM 'files/sheet-3.csv' WITH (FORMAT csv, HEADER true)
