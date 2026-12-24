-- Part 1. For each case worker, the closed case that collected the most, and every closed case tied with it.
-- Rows I expect, before I run it: 6
WITH collected AS (
    SELECT case_id, sum(amount) AS collected
    FROM payment
    GROUP BY case_id
), placed AS (
    SELECT a.worker_no, k.case_id, k.collected,
           rank() OVER (PARTITION BY a.worker_no ORDER BY k.collected DESC) AS place
    FROM collected k
    JOIN tax_case c ON c.case_id = k.case_id
    JOIN case_assignment a ON a.case_id = k.case_id
    WHERE c.status = 'closed'
)
SELECT p.worker_no, w.worker_name, p.case_id, p.collected
FROM placed p
JOIN case_worker w ON w.worker_no = p.worker_no
WHERE p.place = 1
ORDER BY p.worker_no, p.case_id;
