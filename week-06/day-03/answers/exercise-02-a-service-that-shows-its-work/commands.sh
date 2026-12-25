#!/bin/sh
# The answer's run. In a terminal in the exercise folder, week-06/day-03/exercise-02-a-service-that-shows-its-work:
#   sh ../answers/exercise-02-a-service-that-shows-its-work/commands.sh
# It copies the exercise's supplied start (the last commit's copy, or the folder as it is when the
# folder is not committed yet) into a new folder beside this answer, does the answer's work there, runs the
# check, and removes the folder. Your own folder is not touched. The last line is Done:.
# It needs Java, psql, and your own local.properties in the exercise folder (step 1 of the exercise makes it).
set -e
answer="$(cd "$(dirname "$0")" && pwd)"
exercise="$answer/../../exercise-02-a-service-that-shows-its-work"
work="$(mktemp -d "$answer/.run-XXXXXX")"
trap 'rm -rf "$work"' EXIT
prefix="$(git -C "$exercise" rev-parse --show-prefix)"
if git -C "$exercise" cat-file -e "HEAD:${prefix}check.py" 2>/dev/null; then
  git -C "$(git -C "$exercise" rev-parse --show-toplevel)" archive "HEAD:${prefix%/}" | tar -C "$work" -xf -
else
  cp -R "$exercise"/. "$work"/
fi
cp -R "$answer"/finished/. "$work"/
cp "$exercise/local.properties" "$work/local.properties"
cd "$work"
python3 check.py
