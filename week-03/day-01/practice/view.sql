-- The desk's open cases, with the name of the taxpayer behind each one.
DROP VIEW IF EXISTS open_case;

CREATE VIEW open_case AS
SELECT c.case_id, t.full_name,
       c.issue, c.balance_due
FROM tax_case c
JOIN tax_return r
  ON r.return_id = c.return_id
JOIN taxpayer t
  ON t.taxpayer_id = r.taxpayer_id
WHERE c.status = 'open';
