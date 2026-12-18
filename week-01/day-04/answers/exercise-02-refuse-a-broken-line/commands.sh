#!/bin/sh
# The answer's run. In a terminal in the exercise folder, week-01/day-04/exercise-02-refuse-a-broken-line:
#   sh ../answers/exercise-02-refuse-a-broken-line/commands.sh
# It works in any clone of the course. It copies the exercise's supplied start (the last commit's
# copy, or the folder as it is when the folder is not committed yet) into a new temporary folder,
# puts this answer's files over it, and runs there the commands the steps give. Your own folder is
# not touched. Main stops on line 27 of returns.txt with MalformedLineException, as the core asks:
# that run's exit code is not 0, so it is not counted. The last line is Done:.
set -e
answer="$(cd "$(dirname "$0")" && pwd)"
exercise="$answer/../../exercise-02-refuse-a-broken-line"
work="$(mktemp -d)"
prefix="$(git -C "$exercise" rev-parse --show-prefix)"
if git -C "$exercise" cat-file -e "HEAD:${prefix}pom.xml" 2>/dev/null; then
  git -C "$(git -C "$exercise" rev-parse --show-toplevel)" archive "HEAD:${prefix%/}" | tar -C "$work" -xf -
else
  (cd "$exercise" && tar --exclude=./target -cf - .) | tar -C "$work" -xf -
fi
cp "$answer"/src/main/java/returns/*.java "$work/src/main/java/returns/"
cp "$answer"/src/test/java/returns/*.java "$work/src/test/java/returns/"
cp "$answer"/prediction.txt "$answer"/decisions.txt "$work/"
cd "$work"
./mvnw -q compile
java -cp target/classes returns.Main || true
./mvnw test
java Check.java
