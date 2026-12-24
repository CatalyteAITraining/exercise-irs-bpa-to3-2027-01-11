#!/bin/sh
# Robin's plan for case 1043, as the desk would send it: a token for the sign-in name robin, and one PUT request.
# In the exercise folder: sh send-plan.sh      In the folder service: sh ../send-plan.sh
cd "$(dirname "$0")" || exit 1
TOKEN=$(node ../../sign-in/token.mjs robin) || exit 1
curl -i -X PUT \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"workerNo": "W07", "callOn": "2027-02-18", "note": "Ask for the late notice."}' \
  http://localhost:8080/api/cases/1043/callback
echo
