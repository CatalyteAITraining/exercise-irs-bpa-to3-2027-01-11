#!/bin/sh
# The answer's run. In the course folder: sh week-03/day-01/answers/exercise-02-the-case-service-in-three-layers/commands.sh
# It works in a new temporary folder; your files are not touched. It needs no database, and uses no port 8080.
# First it checks that the service stops at its start without a store, as step 2 says. At the end you should see a line
# with Done: at its start.
set -e
answer="$(cd "$(dirname "$0")" && pwd)"
work="$(mktemp -d)"
cp -R "$answer/../../exercise-02-the-case-service-in-three-layers" "$work/"
cd "$work/exercise-02-the-case-service-in-three-layers"
cases=src/main/java/casedesk/cases
cp "$answer/$cases/CaseService.java" $cases/
if ./mvnw -q spring-boot:run > no-store.txt 2>&1; then echo "It started without a store, and it should not."; exit 1; fi
grep "required a bean of type" no-store.txt
cp "$answer/$cases/InMemoryCaseStore.java" "$answer/$cases/CaseController.java" $cases/
cp "$answer/src/main/resources/application-dev.yml" src/main/resources/
cp "$answer/notes.md" .
java Check.java
