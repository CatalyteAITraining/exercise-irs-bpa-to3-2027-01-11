#!/bin/sh
# The answer's run. Load the connection first, in the course folder: source week-02/connect.sh
# Then: sh week-03/day-01/answers/exercise-01-a-view-and-a-procedure-for-the-case-desk/commands.sh
# It works in a new temporary folder. It builds the database closing again, so a change of your own in it is gone
# afterwards; your files are not touched. Three of the four calls stop with an error, and they should.
# At the end you should see a line with Done: at its start.
set -e
answer="$(cd "$(dirname "$0")" && pwd)"
work="$(mktemp -d)"
cp -R "$answer/../../exercise-01-a-view-and-a-procedure-for-the-case-desk" "$work/"
cd "$work/exercise-01-a-view-and-a-procedure-for-the-case-desk"
cp "$answer/case-money.sql" "$answer/close-case.sql" "$answer/notes.md" .
dropdb --if-exists closing
createdb closing
psql -d closing -v ON_ERROR_STOP=1 -f setup.sql
psql -d closing -v ON_ERROR_STOP=1 -f case-money.sql
psql -d closing -c "SELECT * FROM case_money ORDER BY case_id"
psql -d closing -v ON_ERROR_STOP=1 -f close-case.sql
for id in 1050 1042 1052 1099; do
    psql -d closing -c "CALL close_case($id, '2027-01-25')" || echo "Case $id: refused"
    psql -d closing -c "SELECT case_id, status, closed_on FROM tax_case WHERE case_id = $id"
done
java Check.java
