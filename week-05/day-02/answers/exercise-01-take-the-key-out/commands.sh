#!/bin/sh
# The answer's run. In a terminal in the exercise folder, week-05/day-02/exercise-01-take-the-key-out:
#   sh ../answers/exercise-01-take-the-key-out/commands.sh
# It copies the exercise's supplied start (the last commit's copy, or the folder as it is when the
# folder is not committed yet) into a new folder beside this answer, puts the answer's files over it, makes
# a new key, runs the check there, and removes the folder. Your own folder is not touched. The last line is Done:.
# The check starts the service, so it needs Docker, or first: source ../../../week-03/day-04/ordinary-database.sh
# It needs the week's packages: npm ci in the folder week-05, once.
set -e
answer="$(cd "$(dirname "$0")" && pwd)"
exercise="$answer/../../exercise-01-take-the-key-out"
work="$(mktemp -d "$answer/.run-XXXXXX")"
trap 'rm -rf "$work"' EXIT
prefix="$(git -C "$exercise" rev-parse --show-prefix)"
if git -C "$exercise" cat-file -e "HEAD:${prefix}check.mjs" 2>/dev/null; then
  git -C "$(git -C "$exercise" rev-parse --show-toplevel)" archive "HEAD:${prefix%/}" | tar -C "$work" -xf -
else
  cp -R "$exercise"/. "$work"/
fi
cp -R "$answer"/finished/. "$work"/
echo "CASEDESK_IMPORT_KEY=$(openssl rand -hex 16)" > "$work/service/local.properties"
cd "$work"
node check.mjs
