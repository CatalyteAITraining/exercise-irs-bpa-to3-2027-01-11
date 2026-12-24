-- Part 1. For each case worker, the closed case that collected the most, and every closed case tied with it.
-- Rows I expect, before I run it: 

-- The first step is given: what each case collected. Your own step goes after it, with a comma between the two.
WITH collected AS (
    SELECT case_id, sum(amount) AS collected
    FROM payment
    GROUP BY case_id
)
SELECT *
FROM collected
ORDER BY case_id;
