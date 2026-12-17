#!/bin/sh
# The answer's run. In a terminal in the exercise folder:
#   sh ../answers/exercise-01-clone-build-and-push/commands.sh
# It works in any clone of the course. It copies the exercise's supplied start (the last commit's copy,
# or the folder as it is when it is not committed yet) into a new temporary folder and runs there the
# commands the steps give, writing the answer's two lines into notes.txt where step 2 asks you to.
# Your own folder is not touched. Git uses your name and email. The last line starts Done:.
# The temporary folder is removed at the end.
set -e
exercise="$(cd "$(dirname "$0")" && pwd)/../../exercise-01-clone-build-and-push"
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
# Step 2: what the editor does, done with sed.
git status
sed -i -e 's/^My name:$/My name: Sam Rivera/' -e 's/^One thing I want to build:$/One thing I want to build: a tool that checks a return for missing lines/' notes.txt
cat notes.txt
# Step 3
git status
git add notes.txt
git status
git commit -m "Add my name and goal to the notes"
git status
# Step 4
git push
git status
# Step 5
./mvnw test
git status
# Step 6
java ../Check.java
