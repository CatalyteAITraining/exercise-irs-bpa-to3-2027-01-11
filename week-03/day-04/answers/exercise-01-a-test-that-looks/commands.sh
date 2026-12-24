#!/bin/sh
# The answer's run. In the course folder: sh week-03/day-04/answers/exercise-01-a-test-that-looks/commands.sh
# Without containers, first go to the exercise's folder, type: source ../ordinary-database.sh
# and come back to the course folder in the same terminal.
# It works in a new temporary folder, and your files are not touched. At the end you should see a line with Done: at its start.
set -e
answer="$(cd "$(dirname "$0")" && pwd)"
work="$(mktemp -d)"
cp -R "$answer/../../exercise-01-a-test-that-looks" "$work/"
cd "$work/exercise-01-a-test-that-looks"
cp -R "$answer/finished/." .
java Check.java
