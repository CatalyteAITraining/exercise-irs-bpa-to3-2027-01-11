#!/bin/sh
# The answer's run. Load the connection first, in the course folder: source week-02/connect.sh
# Then: sh week-02/day-03/answers/exercise-01-fill-the-tables-from-a-flat-file/commands.sh
# It copies the exercise to a new temporary folder and uses a database of its own, loads_answer, which it
# removes. Your own folder and your database loads are not touched. The last line starts Done:.
set -e
answer="$(cd "$(dirname "$0")" && pwd)"
work="$(mktemp -d)"
cp -R "$answer/../../exercise-01-fill-the-tables-from-a-flat-file" "$work/"
cd "$work/exercise-01-fill-the-tables-from-a-flat-file"
cp "$answer/load.sql" "$answer/changes.sql" "$answer/question.sql" "$answer/notes.md" .
again() { dropdb --if-exists loads_answer; createdb loads_answer; psql -d loads_answer -v ON_ERROR_STOP=1 -f "$1"; }
echo "== Step 4: the second sheet, refused on purpose"
again sheet-2.sql
if psql -d loads_answer -v ON_ERROR_STOP=1 -f load.sql; then
    echo "the second sheet was accepted, and it should be refused"
    exit 1
fi
echo "== Finished early, 2: the third sheet, refused, then loaded with ON CONFLICT DO NOTHING"
again sheet-3.sql
if psql -d loads_answer -v ON_ERROR_STOP=1 -f load.sql; then
    echo "the third sheet was accepted, and it should be refused"
    exit 1
fi
again sheet-3.sql
psql -d loads_answer -v ON_ERROR_STOP=1 -f "$answer/load-skip.sql"
echo "== Steps 2, 3, 5 and 6: the first sheet"
again sheet-1.sql
psql -d loads_answer -v ON_ERROR_STOP=1 -f load.sql
psql -d loads_answer -v ON_ERROR_STOP=1 -f changes.sql
psql -d loads_answer --csv -f question.sql > my-question.csv
diff my-question.csv expected/question.csv
echo "== Finished early, 1: the move"
psql -d loads_answer -v ON_ERROR_STOP=1 -f "$answer/move.sql"
dropdb loads_answer
java Check.java
