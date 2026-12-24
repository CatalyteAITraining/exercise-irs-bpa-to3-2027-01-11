#!/bin/sh
# The answer's run. From the course folder: sh week-02/day-02/answers/exercise-01-follow-a-refused-request/commands.sh
# It copies the exercise's folder into a new temporary folder, puts this answer's trace.md over it, and
# runs the exercise's check there. Your own folder is not touched. The last lines start Done: and Finished early:.
set -e
answer="$(cd "$(dirname "$0")" && pwd)"
work="$(mktemp -d)"
cp -R "$answer/../../exercise-01-follow-a-refused-request/." "$work/"
cp "$answer/trace.md" "$work/"
cd "$work"
java Check.java
