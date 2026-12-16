#!/bin/sh
# The answer's run. In a terminal in the exercise folder:
#   sh ../answers/exercise-01-report-bad-lines-and-merge/commands.sh [stretch]
# It works in any clone of the course. It copies the exercise's supplied start (the last commit's copy,
# or the folder as it is when it is not committed yet) into a new temporary folder and runs there the
# commands the steps give, putting this answer's files in where the steps ask you to write. Your own
# folder is not touched. Git uses your name and email. With the word stretch it does both "Finished
# early?" steps too. The last line starts Done: (with stretch, the line after it names the extra step).
set -e
answer="$(cd "$(dirname "$0")" && pwd)"
exercise="$answer/../../exercise-01-report-bad-lines-and-merge"
place="$(mktemp -d)"
prefix="$(git -C "$exercise" rev-parse --show-prefix)"
if git -C "$exercise" cat-file -e "HEAD:${prefix}start.py" 2>/dev/null; then
  git -C "$(git -C "$exercise" rev-parse --show-toplevel)" archive "HEAD:${prefix%/}" | tar -C "$place" -xf -
else
  (cd "$exercise" && tar --exclude=./work --exclude=./shared.git -cf - .) | tar -C "$place" -xf -
fi
cd "$place"
set -x
# Step 1
python3 start.py
git clone shared.git work
cd work
# Step 2
git switch -c report-bad-lines
cp ../given/BadAmountTest.java src/test/java/returns/
# Red, as step 2 says: the batch stops at the first bad line. A pass, or another failure, stops this script.
if ./mvnw test > ../step-2.txt 2>&1; then
  cat ../step-2.txt; echo "Step 2: the tests passed, and the given test must fail here."; exit 1
fi
cat ../step-2.txt
grep -F "BadLine income is not an amount: '88x00.00'" ../step-2.txt
grep -F "Tests run: 2, Failures: 0, Errors: 1, Skipped: 0" ../step-2.txt
# Step 3
cp "$answer"/step-3/src/main/java/returns/BatchReport.java src/main/java/returns/
./mvnw test
java -cp target/classes returns.Main
git status
git add src
git commit -m "Report each line whose amount cannot be read"
# Step 4
python3 ../teammate.py
git fetch
# The merge stops on the conflict, in BatchReport.java alone. A merge that does not stops this script.
if git merge origin/main; then
  echo "Step 4: the merge ended with no conflict, and it must stop on one here."; exit 1
fi
test "$(git diff --name-only --diff-filter=U)" = src/main/java/returns/BatchReport.java
# Step 5
cat src/main/java/returns/BatchReport.java
cp "$answer"/step-5/src/main/java/returns/BatchReport.java src/main/java/returns/
./mvnw test
java -cp target/classes returns.Main
git add src
git commit --no-edit
git log --oneline --graph
# Step 6
git push -u origin report-bad-lines
# Step 7
cp "$answer"/pull-request.txt ..
if [ "$1" = stretch ]; then
  cp "$answer"/stretch/src/main/java/returns/ReturnFile.java src/main/java/returns/
  cp "$answer"/stretch/src/test/java/returns/ShortLineTest.java src/test/java/returns/
  ./mvnw test
  echo "R-5009|Indy Rook|J|51300.00" >> returns.txt
  java -cp target/classes returns.Main
  git status
  git add src
  git status
  git --no-pager diff
  git --no-pager diff --staged
  git commit -m "Report a line with the wrong number of fields"
  git --no-pager diff
  git add returns.txt
  git --no-pager diff
  git --no-pager diff --staged
  git commit -m "Add a short line to the sample file"
  git push
fi
# Step 8
java ../Check.java
