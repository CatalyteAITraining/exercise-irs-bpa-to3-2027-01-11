-- Taxpayers who filed a return and never paid.
SELECT t.taxpayer_ref, t.full_name
FROM taxpayer t
WHERE EXISTS (SELECT 1
              FROM tax_return r
              WHERE r.taxpayer_id = t.taxpayer_id)
  AND NOT EXISTS (SELECT 1
                  FROM tax_return r
                  JOIN tax_case c ON c.return_id = r.return_id
                  JOIN payment p ON p.case_id = c.case_id
                  WHERE r.taxpayer_id = t.taxpayer_id)
ORDER BY t.taxpayer_ref;
