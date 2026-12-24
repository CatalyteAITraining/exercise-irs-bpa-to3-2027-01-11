#!/bin/sh
# The answer's run. Load the connection first, in the course folder: source week-02/connect.sh
# Then: sh week-02/day-03/answers/exercise-02-four-questions-across-the-tables/commands.sh
# It uses a database of its own, questions_answer, which it removes. The last line starts Done:.
set -e
answer="$(cd "$(dirname "$0")" && pwd)"
exercise="$answer/../../exercise-02-four-questions-across-the-tables"
dropdb --if-exists questions_answer
createdb questions_answer
cd "$exercise"
psql -d questions_answer -v ON_ERROR_STOP=1 -f setup.sql
cd "$answer"
mine="$(mktemp)"
for q in q1 q2 q3 q4 s1; do
    psql -d questions_answer --csv -f "queries/$q.sql" > "$mine"
    diff "$mine" "$exercise/expected/$q.csv"
    echo "$q: no difference"
done
psql -d questions_answer --csv -f queries/q2-again.sql > "$mine"
diff "$mine" "$exercise/expected/q2.csv"
echo "q2-again: no difference"
dropdb questions_answer
echo "Done: every query gives the expected rows."
