#!/bin/sh
# The answer's run. In a terminal in the exercise folder, week-01/day-04/exercise-01-sort-total-and-group:
#   sh ../answers/exercise-01-sort-total-and-group/commands.sh
# It works in any clone of the course. It copies the exercise's supplied start (the last commit's
# copy, or the folder as it is when the folder is not committed yet) into a new temporary folder,
# puts this answer's files over it, and runs there the commands the steps give. Your own folder is
# not touched. The last line is Done:.
set -e
answer="$(cd "$(dirname "$0")" && pwd)"
exercise="$answer/../../exercise-01-sort-total-and-group"
work="$(mktemp -d)"
prefix="$(git -C "$exercise" rev-parse --show-prefix)"
if git -C "$exercise" cat-file -e "HEAD:${prefix}pom.xml" 2>/dev/null; then
  git -C "$(git -C "$exercise" rev-parse --show-toplevel)" archive "HEAD:${prefix%/}" | tar -C "$work" -xf -
else
  (cd "$exercise" && tar --exclude=./target -cf - .) | tar -C "$work" -xf -
fi
cp "$answer"/src/main/java/returns/*.java "$work/src/main/java/returns/"
cp "$answer"/prediction.txt "$work/"
cd "$work"
./mvnw -q compile
java -cp target/classes returns.Main
java Check.java
