#!/bin/sh
# The answer's run. In a terminal in the exercise folder, week-03/day-02/exercise-02-the-contract-and-the-calendar:
#   sh ../answers/exercise-02-the-contract-and-the-calendar/commands.sh
#   sh ../answers/exercise-02-the-contract-and-the-calendar/commands.sh stretch    (the answer with the first stretch step)
# It copies the exercise's supplied start (the last commit's copy, or the folder as it is when the
# folder is not committed yet) into a new temporary folder, puts this answer's files over it, and
# runs the tests and the check there. Your own folder is not touched. The last line is Done:.
set -e
answer="$(cd "$(dirname "$0")" && pwd)"
exercise="$answer/../../exercise-02-the-contract-and-the-calendar"
work="$(mktemp -d)"
prefix="$(git -C "$exercise" rev-parse --show-prefix)"
if git -C "$exercise" cat-file -e "HEAD:${prefix}pom.xml" 2>/dev/null; then
  git -C "$(git -C "$exercise" rev-parse --show-toplevel)" archive "HEAD:${prefix%/}" | tar -C "$work" -xf -
else
  (cd "$exercise" && tar --exclude=./target -cf - .) | tar -C "$work" -xf -
fi
(cd "$answer" && tar --exclude=./stretch --exclude=./commands.sh --exclude=./decisions.md -cf - .) | tar -C "$work" -xf -
if [ "$1" = "stretch" ]; then
  cp -R "$answer"/stretch/. "$work"/
fi
cd "$work"
./mvnw -B test
java Check.java
