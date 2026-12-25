#!/bin/sh
# The answer's run. In a terminal in the exercise folder, week-06/day-01/exercise-02-ready-and-alive:
#   sh ../answers/exercise-02-ready-and-alive/commands.sh
# It copies the exercise's supplied start (the last commit's copy, or the folder as it is when the
# folder is not committed yet) into a new folder beside this answer, puts the answer's files over it,
# runs the check there, and removes the folder. Your own folder is not touched. The last line is Done:.
# The check needs the JDK, psql, and your local.properties in the exercise folder (step 1 of the exercise).
set -e
answer="$(cd "$(dirname "$0")" && pwd)"
exercise="$answer/../../exercise-02-ready-and-alive"
work="$(mktemp -d "$answer/.run-XXXXXX")"
trap 'rm -rf "$work"' EXIT
prefix="$(git -C "$exercise" rev-parse --show-prefix)"
if git -C "$exercise" cat-file -e "HEAD:${prefix}check.py" 2>/dev/null; then
  git -C "$(git -C "$exercise" rev-parse --show-toplevel)" archive "HEAD:${prefix%/}" | tar -C "$work" -xf -
else
  cp -R "$exercise"/. "$work"/
fi
cp -R "$answer"/finished/. "$work"/
if [ ! -f "$exercise/local.properties" ]; then
  echo "There is no local.properties in the exercise folder. Make it as in step 1 of the exercise." >&2
  exit 1
fi
cp "$exercise/local.properties" "$work"/
cd "$work"
python3 check.py
