#!/bin/sh
# The answer's run. In the course folder: sh week-03/day-04/answers/exercise-02-refuse-and-settle/commands.sh
# It works in a new temporary folder, and your files are not touched. It needs no database.
# At the end you should see a line with Done: at its start.
set -e
answer="$(cd "$(dirname "$0")" && pwd)"
work="$(mktemp -d)"
cp -R "$answer/../../exercise-02-refuse-and-settle" "$work/"
cd "$work/exercise-02-refuse-and-settle"
cp -R "$answer/finished/." .
java Check.java
