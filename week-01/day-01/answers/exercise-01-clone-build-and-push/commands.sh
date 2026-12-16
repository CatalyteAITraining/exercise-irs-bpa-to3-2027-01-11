#!/bin/sh
# The answer's run. In a terminal in the exercise folder:
#   sh ../answers/exercise-01-clone-build-and-push/commands.sh [stretch]
# It works in any clone of the course. It copies the exercise's supplied start (the last commit's copy,
# or the folder as it is when it is not committed yet) into a new temporary folder and runs there the
# commands the steps give, putting this answer's files in where the steps ask you to write. Your own
# folder is not touched. Git uses your name and email. With the word stretch it does both "Finished
# early?" steps too. The last line starts Done: (with stretch, two "Finished early:" lines follow it).
# The temporary folder is removed at the end.
set -e
answer="$(cd "$(dirname "$0")" && pwd)"
exercise="$answer/../../exercise-01-clone-build-and-push"
place="$(mktemp -d)"
trap '{ set +x; } 2>/dev/null; cd /; rm -rf "$place"' EXIT
trap 'exit 1' HUP INT TERM
prefix="$(git -C "$exercise" rev-parse --show-prefix)"
if git -C "$exercise" cat-file -e "HEAD:${prefix}start.py" 2>/dev/null; then
  git -C "$(git -C "$exercise" rev-parse --show-toplevel)" archive "HEAD:${prefix%/}" | tar -C "$place" -xf -
else
  (cd "$exercise" && tar --exclude=./practice --exclude=./practice.git -cf - .) | tar -C "$place" -xf -
fi
cd "$place"
set -x
# Step 1
python3 start.py
git clone practice.git
cd practice
# Step 2
javac src/main/java/ShowReturn.java
ls src/main/java
java -cp src/main/java ShowReturn
# Step 3. First what the build says before the mend, as "If you are stuck" gives it: a pass stops this script.
if ./mvnw clean test > ../step-3.txt 2>&1; then
  cat ../step-3.txt; echo "Step 3: the build passed, and the type error must stop it here."; exit 1
fi
grep -F "PenaltyRule.java:[3,32] incompatible types: java.lang.String cannot be converted to int" ../step-3.txt
cp "$answer"/src/main/java/PenaltyRule.java src/main/java/
# Step 4
./mvnw test
# Step 5
git status
git add src/main/java/PenaltyRule.java
git commit -m "Hold the penalty period as a number" -m "Checked with ./mvnw test, because it compiles every class and runs the test."
# Step 6
git push
git status
if [ "$1" = stretch ]; then
  # Finished early, 1
  cp ../given/PeriodReadsWellTest.java src/test/java/
  cp "$answer"/stretch/pom.xml .
  ./mvnw test
  ./mvnw dependency:tree
  git add pom.xml src
  git commit -m "Add hamcrest for tests"
  # Finished early, 2
  mkdir -p src/main/java/gov/example/penalty src/test/java/gov/example/penalty
  git mv src/main/java/PenaltyRule.java src/main/java/gov/example/penalty/
  git mv src/test/java/*.java src/test/java/gov/example/penalty/
  cp "$answer"/stretch/src/main/java/gov/example/penalty/*.java src/main/java/gov/example/penalty/
  cp "$answer"/stretch/src/test/java/gov/example/penalty/*.java src/test/java/gov/example/penalty/
  ./mvnw clean package
  ls target
  jar tf target/practice-1.0.jar
  git add src
  git commit -m "Move the penalty rule into its package"
  git push
fi
# Step 7
java ../Check.java
