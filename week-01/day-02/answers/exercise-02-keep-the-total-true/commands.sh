#!/bin/sh
# The answer's run. In a terminal in the exercise folder, week-01/day-02/exercise-02-keep-the-total-true:
#   sh ../answers/exercise-02-keep-the-total-true/commands.sh
# It works in any clone of the course. It copies the exercise's supplied start (the last commit's
# copy, or the folder as it is when the folder is not committed yet) into a new temporary folder,
# puts this answer's files over it, and runs there the commands the steps give. Your own folder is
# not touched. The last line is Done:.
set -e
answer="$(cd "$(dirname "$0")" && pwd)"
exercise="$answer/../../exercise-02-keep-the-total-true"
work="$(mktemp -d)"
prefix="$(git -C "$exercise" rev-parse --show-prefix)"
if git -C "$exercise" cat-file -e "HEAD:${prefix}pom.xml" 2>/dev/null; then
  git -C "$(git -C "$exercise" rev-parse --show-toplevel)" archive "HEAD:${prefix%/}" | tar -C "$work" -xf -
else
  (cd "$exercise" && tar --exclude=./target -cf - .) | tar -C "$work" -xf -
fi
cp "$answer"/src/main/java/*.java "$work/src/main/java/"
cp "$answer"/src/test/java/*.java "$work/src/test/java/"
cp "$answer"/numbers.txt "$answer"/placement.txt "$work/"
cd "$work"
./mvnw -q compile
java -cp target/classes Main
./mvnw test
java Check.java
