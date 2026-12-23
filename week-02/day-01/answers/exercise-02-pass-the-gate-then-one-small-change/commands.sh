#!/bin/sh
# The answer's run, on the route without an assistant. In a terminal in the exercise folder:
#   sh ../answers/exercise-02-pass-the-gate-then-one-small-change/commands.sh [stretch]
# It copies the exercise's supplied files into a new temporary folder and runs there the commands the steps
# give, putting this answer's forms in where the steps ask you to write. Your own folder is not touched.
# With the word stretch it also makes the vaguer change of "Finished early?". The last line starts Done:
set -e
answer="$(cd "$(dirname "$0")" && pwd)"
exercise="$answer/../../exercise-02-pass-the-gate-then-one-small-change"
place="$(mktemp -d)"
(cd "$exercise" && tar --exclude=./work --exclude=./notes -cf - .) | tar -C "$place" -xf -
cd "$place"
export GIT_AUTHOR_NAME="${GIT_AUTHOR_NAME:-Sam Ortega}" GIT_AUTHOR_EMAIL="${GIT_AUTHOR_EMAIL:-sam.ortega@example.com}"
export GIT_COMMITTER_NAME="$GIT_AUTHOR_NAME" GIT_COMMITTER_EMAIL="$GIT_AUTHOR_EMAIL"
set -x
# Step 1
python3 start.py
# Steps 2 to 4
cp "$answer/notes/1-gate.txt" "$answer/notes/2-rewrite.txt" notes/
java Check.java gate
# Step 5: four failures, as the step says
cd work
if ./mvnw test > ../step-5.txt 2>&1; then echo "Step 5: the tests must fail here."; exit 1; fi
grep -F "Tests run: 6, Failures: 4" ../step-5.txt
cp "$answer/notes/3-request.txt" ../notes/
# Step 6
git apply ../given/suggested-change.patch
git status --short
# Step 7: one failure, in the test of the check that was removed
git --no-pager diff
if ./mvnw test > ../step-7.txt 2>&1; then echo "Step 7: a test must fail here."; exit 1; fi
grep -F "TaxCaseTest.refusesABalanceBelowZero" ../step-7.txt
grep -F "Tests run: 6, Failures: 1" ../step-7.txt
git restore src/main/java/cases/TaxCase.java
./mvnw test
# Step 8
cp "$answer/notes/4-record.txt" ../notes/
git add src
git commit -m "Split a balance into monthly payments"
git --no-pager show --stat
if [ "$1" = stretch ]; then
  git switch -c vague 389b1e2
  git apply ../given/vague-change.patch
  git add src
  git --no-pager diff --staged --stat
  ./mvnw test
  git commit -m "A vaguer request, for comparison"
  git switch payment-plan
fi
# Step 9
java ../Check.java
