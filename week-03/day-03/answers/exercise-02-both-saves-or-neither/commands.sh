#!/bin/sh
# The answer's run. Load the connection first, in the course folder: source week-02/connect.sh
# Then: sh week-03/day-03/answers/exercise-02-both-saves-or-neither/commands.sh
# It works in a new temporary folder, and in the check's own database, casedesk_check. Your files, your service and the
# database casedesk are not touched. Near the end you should see a line with Done: at its start.
set -e
answer="$(cd "$(dirname "$0")" && pwd)"
work="$(mktemp -d)"
cp -R "$answer/../../exercise-02-both-saves-or-neither" "$work/"
cd "$work/exercise-02-both-saves-or-neither"
cp -R "$answer/finished/." .
rm src/main/java/casedesk/penalties/InMemoryPenaltyStore.java
java Check.java
