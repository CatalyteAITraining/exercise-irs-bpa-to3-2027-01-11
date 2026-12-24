#!/bin/sh
# The answer's run. Load the connection first, in the course folder: source week-02/connect.sh
# Then: sh week-03/day-03/answers/exercise-01-cases-that-stay/commands.sh
# It works in a new temporary folder and builds the database casedesk again, so stop your service first. Your files are
# not touched. Near the end you should see a line with Done: at its start.
set -e
answer="$(cd "$(dirname "$0")" && pwd)"
work="$(mktemp -d)"
cp -R "$answer/../../exercise-01-cases-that-stay" "$work/"
cd "$work/exercise-01-cases-that-stay"
cp -R "$answer/finished/." .
rm src/main/java/casedesk/cases/InMemoryCaseStore.java
dropdb --if-exists casedesk
createdb casedesk
psql -d casedesk -v ON_ERROR_STOP=1 -f db/tables.sql -f db/rows.sql
psql -d casedesk --csv -f report.sql > my-report.csv
diff my-report.csv expected/report.csv
java Check.java
