#!/bin/sh
# The answer's run. In a terminal in the exercise folder, week-05/day-05/exercise-01-the-second-routine-alone:
#   sh ../answers/exercise-01-the-second-routine-alone/commands.sh
# It copies the exercise's supplied start (the last commit's copy, or the folder as it is when the
# folder is not committed yet) into a new folder beside this answer, puts the answer's files over it, runs the
# check there, and removes the folder. Your own folder is not touched. The last line is Done:.
# If you have committed your own work, the answer's files still take its place in the copy.
set -e
answer="$(cd "$(dirname "$0")" && pwd)"
exercise="$answer/../../exercise-01-the-second-routine-alone"
work="$(mktemp -d "$answer/.run-XXXXXX")"
trap 'rm -rf "$work"' EXIT
prefix="$(git -C "$exercise" rev-parse --show-prefix)"
if git -C "$exercise" cat-file -e "HEAD:${prefix}check.mjs" 2>/dev/null; then
  git -C "$(git -C "$exercise" rev-parse --show-toplevel)" archive "HEAD:${prefix%/}" | tar -C "$work" -xf -
else
  cp -R "$exercise"/. "$work"/
fi
cp -R "$answer"/finished/. "$work"/
cd "$work"
node check.mjs
