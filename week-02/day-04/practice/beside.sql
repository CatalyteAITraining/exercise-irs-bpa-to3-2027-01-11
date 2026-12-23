-- Each payment, with its case's total beside it.
SELECT case_id, paid_on, amount,
       sum(amount) OVER (PARTITION BY case_id) AS case_total
FROM payment
ORDER BY case_id, paid_on;
