#!/bin/sh
# In a terminal in the exercise folder, week-05/day-03/exercise-02-the-rules-in-an-old-routine:
#   sh ../answers/exercise-02-the-rules-in-an-old-routine/commands.sh
# It copies the exercise into a new folder, puts our rule list there, runs the check, and removes the folder.
# Your own folder is not touched. Two parts are left empty: "What never runs" and "Wrong in the explanation".
# Your trainer has them, until the recap. So the check ends with one line about each, and not with Done:.
answer="$(cd "$(dirname "$0")" && pwd)"
work="$(mktemp -d "$answer/.run-XXXXXX")"
trap 'rm -rf "$work"' EXIT
cp -R "$answer/../../exercise-02-the-rules-in-an-old-routine"/. "$work"/
cp "$answer/finished/rules.md" "$work"/
cd "$work" && node check.mjs
