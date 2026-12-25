#!/bin/sh
# Sends one payment, as the nightly import does. This is the fixed request of the week. It needs no sign-in, only the import key.
#   sh send-payment.sh                               to the service on this machine
#   sh send-payment.sh night-2                       the same payment, and the request has another name
#   sh send-payment.sh night-3 9999                  a payment for case 9999, which the desk doesn't have
#   sh send-payment.sh night-1 1049 https://...      to a service somewhere else
name=${1:-night-1}
case=${2:-1049}
address=${3:-http://localhost:8080}
# The key comes from the environment, or from local.properties. It is never written here, and never printed.
key=${CASEDESK_IMPORT_KEY:-$(sed -n 's/^CASEDESK_IMPORT_KEY=//p' "$(dirname "$0")/local.properties" 2>/dev/null | tr -d '\r')}

curl -sS -i -X POST "$address/api/imports/payments" \
  -H "X-Request-Id: $name" \
  -H "X-Import-Key: $key" \
  -H "Content-Type: application/json" \
  -d "{\"caseId\": $case, \"paidOn\": \"2027-02-15\", \"amount\": 80.00}"
echo
