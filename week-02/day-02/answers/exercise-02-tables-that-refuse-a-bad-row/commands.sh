#!/bin/sh
# The answer's run. Load the connection first, in the course folder: source week-02/connect.sh
# Then: sh week-02/day-02/answers/exercise-02-tables-that-refuse-a-bad-row/commands.sh
# It builds the exercise in a new temporary folder and a database of its own, casework_answer, which it
# removes. Your own folder and your database casework are not touched. The last lines start Done: and
# Finished early:.
set -e
answer="$(cd "$(dirname "$0")" && pwd)"
work="$(mktemp -d)"
cp -R "$answer/../../exercise-02-tables-that-refuse-a-bad-row" "$work/"
cd "$work/exercise-02-tables-that-refuse-a-bad-row"
rm -rf work
python3 start.py
cd work
git switch -q -c case-tables
cp "$answer/schema.sql" "$answer/relationships.md" "$answer/refusals.md" .
dropdb --if-exists casework_answer
createdb casework_answer
psql -q -d casework_answer -v ON_ERROR_STOP=1 -f schema.sql
psql -q -d casework_answer -v ON_ERROR_STOP=1 -f good-rows.sql
for change in changes/change-1.sql changes/change-2.sql changes/change-3.sql changes/change-4.sql \
              more-changes/change-5.sql more-changes/change-6.sql more-changes/change-7.sql more-changes/change-8.sql; do
    if psql -d casework_answer -v ON_ERROR_STOP=1 -f "$change"; then
        echo "$change was accepted, and it should be refused"
        exit 1
    fi
done
dropdb casework_answer
git add schema.sql relationships.md refusals.md
git -c user.name="Course Team" -c user.email="course-team@example.com" commit -q -m "Add the case desk's tables"
java ../Check.java
