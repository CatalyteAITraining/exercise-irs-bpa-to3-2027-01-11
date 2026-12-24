# For a workstation that cannot run containers. In a terminal, in an exercise's folder:
#   source ../ordinary-database.sh
# It makes the database casedesk_test on the course's PostgreSQL server, and names it in the setting CASEDESK_TEST_DB.
# The tests then use that database, and empty it first. The setting lasts as long as this terminal.
. "$(dirname "${BASH_SOURCE[0]:-$0}")/../../week-02/connect.sh"
unset CASEDESK_TEST_DB
if ! there="$(psql -d postgres -X -q -t -A -c "SELECT 1 FROM pg_database WHERE datname = 'casedesk_test'")"; then
  echo "Stopped: PostgreSQL on $PGHOST, port $PGPORT, did not answer. The message above says why. The tests have no database yet. Tell your trainer."
  return 1 2>/dev/null || exit 1
fi
if [ "$there" != 1 ] && ! createdb casedesk_test; then
  echo "Stopped: the database casedesk_test could not be made on $PGHOST. The message above says why. The tests have no database yet. Tell your trainer."
  return 1 2>/dev/null || exit 1
fi
export CASEDESK_TEST_DB="jdbc:postgresql://$PGHOST:$PGPORT/casedesk_test?user=$PGUSER${PGPASSWORD:+&password=$PGPASSWORD}"
echo "The tests now use the database casedesk_test on $PGHOST."
