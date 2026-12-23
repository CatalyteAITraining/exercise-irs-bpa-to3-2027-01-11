SELECT w.office, COUNT(c.case_id) AS open_cases, COALESCE(SUM(c.balance_due), 0) AS balance_due,
       RANK() OVER (ORDER BY COALESCE(SUM(c.balance_due), 0) DESC) AS place
FROM case_worker w
LEFT JOIN case_assignment a ON a.worker_no = w.worker_no AND a.role = 'lead'
LEFT JOIN tax_case c ON c.case_id = a.case_id AND c.status = 'open'
GROUP BY w.office
ORDER BY place, w.office;
