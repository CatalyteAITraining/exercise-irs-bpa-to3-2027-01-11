-- Step 6. Cases that are not closed, by issue: only issues with two or more of them.
SELECT issue,
       count(*)         AS cases,
       sum(balance_due) AS total,
       min(balance_due) AS smallest,
       max(balance_due) AS largest
FROM tax_case
WHERE status <> 'closed'
GROUP BY issue
HAVING count(*) >= 2
ORDER BY issue;
