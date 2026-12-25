#!/bin/sh
# The answer's run. In a terminal in the exercise folder, week-06/day-03/exercise-01-one-commit-for-a-release:
#   sh ../answers/exercise-01-one-commit-for-a-release/commands.sh
# It copies the exercise's supplied start (the last commit's copy, or the folder as it is when the
# folder is not committed yet) into a new folder beside this answer, does the answer's work there, runs the
# check, and removes the folder. Your own folder is not touched. The last line is Done:.
# It needs git with your name in it, and kustomize or oc.
set -e
answer="$(cd "$(dirname "$0")" && pwd)"
exercise="$answer/../../exercise-01-one-commit-for-a-release"
work="$(mktemp -d "$answer/.run-XXXXXX")"
trap 'rm -rf "$work"' EXIT
prefix="$(git -C "$exercise" rev-parse --show-prefix)"
if git -C "$exercise" cat-file -e "HEAD:${prefix}check.py" 2>/dev/null; then
  git -C "$(git -C "$exercise" rev-parse --show-toplevel)" archive "HEAD:${prefix%/}" | tar -C "$work" -xf -
else
  cp -R "$exercise"/. "$work"/
fi
cp -R "$answer"/finished/. "$work"/
cd "$work"
python3 start.py
cd work
test=deploy/overlays/test
version() { sed -i "s/newTag: .*/newTag: \"$1\"/" $test/kustomization.yaml; }
connections() { sed -i "s/POOLSIZE: .*/POOLSIZE: \"$1\"/" $test/settings.yaml; }

# Promote, and take it back.
version 2.4.0; git commit -q -am "Promote 2.4.0 to test"
git revert --no-edit HEAD
# Once, on purpose: work and a promotion in one commit. Then take that back.
connections 8; version 2.4.0; git commit -q -am "Promote 2.4.0 to test, and more connections"
git revert --no-edit HEAD
# The right way: two commits.
connections 8; git commit -q -am "Test gets 8 connections for each copy"
version 2.4.0; git commit -q -am "Promote 2.4.0 to test"
git --no-pager log --oneline
cd ..
python3 check.py
