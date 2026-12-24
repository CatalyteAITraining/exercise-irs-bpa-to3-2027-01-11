# Where the course's PostgreSQL server is. In a terminal in the course folder: source week-02/connect.sh
# This one line is the only place that names the server. If your trainer gives another server, change it here.
export PGHOST=localhost PGPORT=5432 PGUSER=postgres PGDATABASE=casework

# Week 3's Java programs read these. Each is made from the line above, so there is nothing to change here.
export CASEDESK_DB_URL="jdbc:postgresql://$PGHOST:$PGPORT/casedesk"
export PRACTICE_DB_URL="jdbc:postgresql://$PGHOST:$PGPORT/practice"
export MIGRATIONS_DB_URL="jdbc:postgresql://$PGHOST:$PGPORT/migrations"
export CASEDESK_DB_USER="$PGUSER" CASEDESK_DB_PASSWORD="${PGPASSWORD:-${CASEDESK_DB_PASSWORD:-}}"
