-- The case, the case it was referred from, and so on, back to the first.
WITH RECURSIVE chain AS (
    SELECT case_id, issue, referred_from
    FROM tax_case
    WHERE case_id = 1049
    UNION
    SELECT c.case_id, c.issue, c.referred_from
    FROM tax_case c
    JOIN chain ON chain.referred_from = c.case_id
)
SELECT * FROM chain;
