#!/bin/sh
# The answer's run. In a terminal in the exercise folder, week-05/day-01/exercise-01-three-tests-for-closing-a-case:
#   sh ../answers/exercise-01-three-tests-for-closing-a-case/commands.sh
#   sh ../answers/exercise-01-three-tests-for-closing-a-case/commands.sh stretch    (the answer with the stretch steps)
# It copies the exercise's supplied start (the last commit's copy, or the folder as it is when the
# folder is not committed yet) into a new folder beside this answer, puts the answer's files over it, runs the
# check there, and removes the folder. Your own folder is not touched. The last line is Done:.
# The sign-in server must run: the exercise's README, step 4.
# It needs Docker, or another PostgreSQL as the exercise's README says, and the week's packages: npm ci in the folder week-05, once.
set -e
answer="$(cd "$(dirname "$0")" && pwd)"
exercise="$answer/../../exercise-01-three-tests-for-closing-a-case"
work="$(mktemp -d "$answer/.run-XXXXXX")"
trap 'rm -rf "$work"' EXIT
prefix="$(git -C "$exercise" rev-parse --show-prefix)"
if git -C "$exercise" cat-file -e "HEAD:${prefix}check.mjs" 2>/dev/null; then
  git -C "$(git -C "$exercise" rev-parse --show-toplevel)" archive "HEAD:${prefix%/}" | tar -C "$work" -xf -
else
  cp -R "$exercise"/. "$work"/
fi
cp -R "$answer"/finished/. "$work"/
if [ "$1" = "stretch" ]; then
  cp -R "$answer"/stretch/. "$work"/
fi
cd "$work"
node check.mjs
