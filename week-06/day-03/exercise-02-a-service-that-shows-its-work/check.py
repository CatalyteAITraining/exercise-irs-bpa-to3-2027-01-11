#!/usr/bin/env python3
"""Starts your service with a database of its own, sends it payments, and reads its metrics page and its log:  python3 check.py
Your files, your database and your running services stay as they are. It needs psql and local.properties."""
import json, re, time
from check_tools import Database, Service, copy_to, finish, folder, jar_of, look

NAME = "casedesk_payments_imported_total"


def value(service):
    m = re.search(rf"^{NAME}(?:\{{[^}}]*\}})?\s+([0-9.eE+-]+)\s*$", service.call("/actuator/prometheus")[1], re.M)
    return float(m[1]) if m else None


def objects(service, name):
    """The JSON objects among the log's lines that name this request."""
    found = []
    for line in service.lines():
        if name in line:
            try: found.append(json.loads(line))
            except ValueError: pass
    return found


def about(found, case): return [o for o in found if re.search(rf"\b{case}\b", json.dumps(o))]


def check():
    service = Service(jar_of(copy_to(folder() / "desk")), Database())
    before = value(service) or 0
    look("a payment with the right key must still be saved with 201", service.pay("check-saved") == 201)
    after = value(service)
    if look(f"/actuator/prometheus shows no {NAME} after a saved payment", after is not None):
        look(f"one saved payment moved the counter by {after - before:g}, and not by 1", after - before == 1)
        service.pay("check-no-key", key="not-the-key"); service.pay("check-no-amount", amount=0)
        look("a payment without the right key, or with no amount, moved the counter", value(service) == after)
        moved = value(service)
        look("a payment for a case that the desk doesn't have must be refused with 409", service.pay("check-no-case", case=9999) == 409)
        look("a payment that the database refused moved the counter", value(service) == moved)
    time.sleep(0.5)
    ordinary = [l for l in service.lines() if re.match(r"\d{4}-\d\d-\d\dT", l)]
    look("the service's log is not JSON, one object on each line", not ordinary and any(l.startswith("{") for l in service.lines()))
    look("no JSON line names both the request and the case of a saved payment", about(objects(service, "check-saved"), 1049))
    said = {o.get("message") for o in about(objects(service, "check-saved"), 1049)}
    look("a refused payment gets the same log line as a saved one", not [o for o in objects(service, "check-no-case") if str(o.get("message")).replace("9999", "1049") in said])


finish(check, "each saved payment moves the counter by one, and leaves one JSON line with its request's name.")
