-- A tool can be out only once at a time.
CREATE UNIQUE INDEX loan_open_once ON loan (tool_code) WHERE returned_on IS NULL;
