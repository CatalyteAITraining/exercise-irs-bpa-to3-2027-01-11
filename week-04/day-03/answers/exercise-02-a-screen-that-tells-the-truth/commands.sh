#!/bin/sh
# The answer's run. In a terminal in the exercise folder, week-04/day-03/exercise-02-a-screen-that-tells-the-truth:
#   sh ../answers/exercise-02-a-screen-that-tells-the-truth/commands.sh
#   sh ../answers/exercise-02-a-screen-that-tells-the-truth/commands.sh stretch    (the answer with the contract, and the service's own tests)
# It copies the exercise's supplied start (the last commit's copy, or the folder as it is when the
# folder is not committed yet) into a new folder beside this answer, puts the answer's files over it, runs the
# check there, and removes the folder. Your own folder is not touched. The last line is Done:.
# The Java tests need Docker, or first: source ../../../week-03/day-04/ordinary-database.sh
# It needs the week's packages: npm ci in the folder week-04, once.
set -e
answer="$(cd "$(dirname "$0")" && pwd)"
exercise="$answer/../../exercise-02-a-screen-that-tells-the-truth"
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
  (cd "$work/service" && ./mvnw -B test)
fi
cd "$work"
node check.mjs
