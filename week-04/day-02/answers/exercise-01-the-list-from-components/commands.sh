#!/bin/sh
# The answer's run. In a terminal in the exercise folder, week-04/day-02/exercise-01-the-list-from-components:
#   sh ../answers/exercise-01-the-list-from-components/commands.sh
#   sh ../answers/exercise-01-the-list-from-components/commands.sh stretch    (the answer with the first stretch step)
# It copies the exercise's supplied start (the last commit's copy, or the folder as it is when the folder
# is not committed yet) into a new folder beside the exercises, puts this answer's files over it, runs the
# type check and the check there, and removes the folder. Your own folder is not touched. The last line is Done:.
# The copy must stand inside week-04/, because the week's packages are there.
set -e
answer="$(cd "$(dirname "$0")" && pwd)"
exercise="$answer/../../exercise-01-the-list-from-components"
work="$(mktemp -d "$answer/../../.try-XXXXXX")"
trap 'rm -rf "$work"' EXIT
prefix="$(git -C "$exercise" rev-parse --show-prefix)"
if git -C "$exercise" cat-file -e "HEAD:${prefix}check.mjs" 2>/dev/null; then
  git -C "$(git -C "$exercise" rev-parse --show-toplevel)" archive "HEAD:${prefix%/}" | tar -C "$work" -xf -
else
  (cd "$exercise" && tar --exclude=node_modules -cf - .) | tar -C "$work" -xf -
fi
cp -R "$answer"/finished/. "$work"/
if [ "$1" = "stretch" ]; then
  cp -R "$answer"/stretch/. "$work"/
fi
cd "$work"
npm --prefix screen run check
node check.mjs
