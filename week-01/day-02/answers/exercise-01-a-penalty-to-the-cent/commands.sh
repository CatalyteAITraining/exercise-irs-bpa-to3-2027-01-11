#!/bin/sh
# The answer's run. From the course folder: sh week-01/day-02/answers/exercise-01-a-penalty-to-the-cent/commands.sh
# It takes the exercise's supplied start from the last commit (git archive) into a new temporary
# folder, puts this answer's files over it, and runs the exercise's check there. Your own folder is
# not touched. The last line is Done:.
set -e
answer="$(cd "$(dirname "$0")" && pwd)"
course="$answer/../../../.."
work="$(mktemp -d)"
git -C "$course" archive HEAD:week-01/day-02/exercise-01-a-penalty-to-the-cent | tar -C "$work" -xf -
cp "$answer"/src/main/java/*.java "$work/src/main/java/"
cp "$answer"/prediction.txt "$work/"
cd "$work"
java Check.java
