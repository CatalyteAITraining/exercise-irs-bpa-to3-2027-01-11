-- Every case worker, with their open and their closed cases.
SELECT w.worker_no,
       w.worker_name,
       count(*) FILTER (WHERE c.status = 'open')   AS open_cases,
       count(*) FILTER (WHERE c.status = 'closed') AS closed_cases
FROM case_worker w
LEFT JOIN case_assignment a ON a.worker_no = w.worker_no
LEFT JOIN tax_case c ON c.case_id = a.case_id
GROUP BY w.worker_no, w.worker_name
ORDER BY w.worker_no;
