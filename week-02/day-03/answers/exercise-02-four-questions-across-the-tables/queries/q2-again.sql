-- Question 2 in another way: join every table, then keep the taxpayers with no payment among their rows.
SELECT t.taxpayer_ref, t.full_name
FROM taxpayer t
JOIN tax_return r ON r.taxpayer_id = t.taxpayer_id
LEFT JOIN tax_case c ON c.return_id = r.return_id
LEFT JOIN payment p ON p.case_id = c.case_id
GROUP BY t.taxpayer_ref, t.full_name
HAVING count(p.payment_id) = 0
ORDER BY t.taxpayer_ref;
