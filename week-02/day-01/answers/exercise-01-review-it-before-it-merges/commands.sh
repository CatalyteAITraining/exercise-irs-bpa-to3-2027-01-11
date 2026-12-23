#!/bin/sh
# The answer's run. In a terminal in the exercise folder:
#   sh ../answers/exercise-01-review-it-before-it-merges/commands.sh [stretch]
# It copies the exercise's supplied files into a new temporary folder and runs there the commands the steps
# give, putting this answer's forms in where the steps ask you to write. Your own folder is not touched.
# With the word stretch it also makes the correction of "Finished early?". The last line starts Done:
set -e
answer="$(cd "$(dirname "$0")" && pwd)"
exercise="$answer/../../exercise-01-review-it-before-it-merges"
place="$(mktemp -d)"
(cd "$exercise" && tar --exclude=./work --exclude=./shared.git --exclude=./notes -cf - .) | tar -C "$place" -xf -
cd "$place"
set -x
# Step 1
python3 start.py
git clone shared.git work
cd work
# Steps 2 and 3
cp "$answer/notes/1-problem.txt" "$answer/notes/2-work-items.txt" ../notes/
# Step 4
git switch small-balance-rule
git --no-pager diff main...small-balance-rule
# Step 5
./mvnw test
for balance in 40.00 24.99 25.00 25.01; do java -cp target/classes cases.Main "$balance"; done
java -cp target/classes cases.Main 25.00 | grep -F "$(sed -n 's/^output: //p' "$answer/notes/3-review.txt")"
# Steps 6 and 7
cp "$answer/notes/3-review.txt" "$answer/notes/4-description.txt" ../notes/
if [ "$1" = stretch ]; then
  cp "$answer/notes/5-answer.txt" ../notes/
  git switch -c include-the-limit
  cp "$answer/stretch/SmallBalanceRuleTest.java" src/test/java/cases/
  if ./mvnw test; then echo "The new test must fail before the correction."; exit 1; fi
  cp "$answer/stretch/SmallBalanceRule.java" src/main/java/cases/
  ./mvnw test
  git add src
  git -c user.name="${GIT_AUTHOR_NAME:-Sam Ortega}" -c user.email="${GIT_AUTHOR_EMAIL:-sam.ortega@example.com}" commit -m "Count the limit itself as a small balance"
fi
# Step 8
java ../Check.java
