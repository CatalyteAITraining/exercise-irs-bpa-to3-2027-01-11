-- Pairs of case workers who have worked on a case together, each pair once.
SELECT DISTINCT one.worker_no, other.worker_no AS other_worker_no
FROM case_assignment one
JOIN case_assignment other ON other.case_id = one.case_id
                          AND other.worker_no > one.worker_no
ORDER BY one.worker_no, other_worker_no;
