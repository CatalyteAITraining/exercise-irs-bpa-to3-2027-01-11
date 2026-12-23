#!/bin/sh
# The answer's run, in the course folder:
# sh week-03/day-05/answers/exercise-01-six-cases-before-the-feature/commands.sh
# It works in a new temporary folder, so your files are not touched. At the end you should see a line with Done: at its start.
set -e
answer="$(cd "$(dirname "$0")" && pwd)"
work="$(mktemp -d)"
cp -R "$answer/../../exercise-01-six-cases-before-the-feature" "$work/"
cd "$work/exercise-01-six-cases-before-the-feature"
cp -R "$answer/finished/." .
java Check.java
