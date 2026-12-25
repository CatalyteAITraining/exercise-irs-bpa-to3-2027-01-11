#!/usr/bin/env python3
"""How recorded.txt was made. Start the afternoon exercise's service with its answer, then:  CASEDESK_IMPORT_KEY=<its key> python3 record.py > recorded.txt
Every 5 seconds it reads the counter from the metrics page. In the meantime it plays the nightly import: a payment every 5 seconds.
After 75 seconds the import sends an old key, so every payment is refused. After 225 seconds it has the right key again."""
import json, os, re, time, urllib.error, urllib.request

ADDRESS, KEY = os.environ.get("ADDRESS", "http://localhost:8080"), os.environ["CASEDESK_IMPORT_KEY"]
began = time.time()
print("seconds  counter  the import's answer")
for step in range(61):
    time.sleep(max(0, began + step * 5 - time.time()))
    page = urllib.request.urlopen(ADDRESS + "/actuator/prometheus").read().decode()
    value = re.search(r"^casedesk_payments_imported_total\S*\s+(\S+)", page, re.M)[1]
    key = "the-old-key-of-last-month" if 75 <= step * 5 < 225 else KEY
    ask = urllib.request.Request(ADDRESS + "/api/imports/payments", json.dumps({"caseId": 1049, "paidOn": "2027-02-15", "amount": 80.00}).encode(),
                                 {"Content-Type": "application/json", "X-Import-Key": key, "X-Request-Id": f"alert-{step}"})
    try: status = urllib.request.urlopen(ask).status
    except urllib.error.HTTPError as e: status = e.code
    print(f"{step * 5:7}  {float(value):7g}  {status}", flush=True)
