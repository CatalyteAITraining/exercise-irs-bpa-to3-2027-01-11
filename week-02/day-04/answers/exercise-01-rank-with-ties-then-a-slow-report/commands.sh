#!/bin/sh
# The answer's run. Load the connection first, in the course folder: source week-02/connect.sh
# Then: sh week-02/day-04/answers/exercise-01-rank-with-ties-then-a-slow-report/commands.sh
# It works in a new temporary folder. It builds the databases ranking and archive again, so an index or a row
# of your own in them is gone afterwards; your files are not touched. Near the end you should see a line with Done: at its start
set -e
answer="$(cd "$(dirname "$0")" && pwd)"
work="$(mktemp -d)"
cp -R "$answer/../../exercise-01-rank-with-ties-then-a-slow-report" "$work/"
cd "$work/exercise-01-rank-with-ties-then-a-slow-report"
rm -f before.txt after.txt my-ranked.csv
cp "$answer/ranked.sql" .
dropdb --if-exists ranking
createdb ranking
psql -d ranking -v ON_ERROR_STOP=1 -f setup.sql
psql -d ranking --csv -f ranked.sql > my-ranked.csv
diff my-ranked.csv expected/ranked.csv
dropdb --if-exists archive
createdb archive
psql -d archive -v ON_ERROR_STOP=1 -f archive.sql
psql -d archive -f report.sql
sed 's/^SELECT/EXPLAIN ANALYZE\nSELECT/' "$answer/../../exercise-01-rank-with-ties-then-a-slow-report/report.sql" > report.sql
psql -d archive -f report.sql > before.txt
cat before.txt
line="$(grep 'Seq Scan on payment' before.txt)"
# The answer's notes.md holds the line of one run. Put this run's line in its place.
awk -v line="$line" '/^Costliest step before/ { print "Costliest step before, its line from before.txt: " line; next } { print }' "$answer/notes.md" > notes.md
cp "$answer/fix.sql" .
psql -d archive -v ON_ERROR_STOP=1 -f fix.sql
psql -d archive -f report.sql > after.txt
cat after.txt
java Check.java
