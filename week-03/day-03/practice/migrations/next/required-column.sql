-- Type these in psql -d migrations, one statement at a time.

-- 1. In one step: refused, because the table has rows, and they have no team.
ALTER TABLE case_worker ADD COLUMN team text NOT NULL;

-- 2. In three steps: add the column, fill it, then require it.
ALTER TABLE case_worker ADD COLUMN team text;
UPDATE case_worker SET team = 'desk';
ALTER TABLE case_worker ALTER COLUMN team SET NOT NULL;
