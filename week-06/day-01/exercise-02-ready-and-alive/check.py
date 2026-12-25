#!/usr/bin/env python3
"""Starts your service with a database of its own, takes that database away, and says what is left:  python3 check.py
Your files, your database and your running services stay as they are. It needs psql and local.properties."""
import re
from check_tools import Database, Service, Stop, copy_to, finish, folder, jar_of, look, read, stop_services

DEBUG = re.compile(r"\bDEBUG\b.*\bcasedesk\b|\"DEBUG\"")


def env_file(name):
    """{name: value} of a settings file, or None when it can't be used with env."""
    text = read(name)
    if not look(f"there is no {name}, or it is empty", text.strip()): return None
    bad = [l for l in text.split("\n") if l.strip() and not re.fullmatch(r"[A-Z][A-Z0-9_]*=\S*", l)]
    if not look(f"{name}: each line must be NAME=value, with no space and no quotes. This one is not: {bad[0] if bad else ''}", not bad): return None
    return dict(l.split("=", 1) for l in text.split("\n") if l.strip())


def health(jar):
    db = Database(); service = Service(jar, db)
    live, ready = "/actuator/health/liveness", "/actuator/health/readiness"
    if not look("with the database there, readiness and liveness must both answer 200", service.call(live)[0] == 200 and service.call(ready)[0] == 200): return
    db.open(False)
    service.call(ready)
    status, _, took = service.call(ready)
    look(f"with the database away, readiness still answers {status}: the platform would go on sending requests", status == 503)
    look(f"with the database away, readiness takes {took:.0f} seconds to answer. It should need three at most", took < 4)
    status = service.call(live)[0]
    look(f"with the database away, liveness answers {status}: the platform would restart a service that is not broken", status == 200)
    db.open(True)
    look("with the database back, readiness does not come back to 200", any(service.call(ready)[0] == 200 for _ in range(6)))


def environment(jar, name, port, detailed):
    env = env_file(f"settings/{name}.env")
    if env is None: return
    look(f"settings/{name}.env: the {name} service must listen on port {port}", env.get("SERVER_PORT") == port)
    secret = [k for k in env if re.search("PASSWORD|KEY", k)]
    look(f"settings/{name}.env holds {', '.join(secret)}. This file goes to Git, so no password and no key belongs in it", not secret)
    service = Service(jar, Database(), env)
    service.pay("check-1"); service.pay("check-2", key="not-the-key")
    seen = any(DEBUG.search(l) for l in service.lines())
    look(f"settings/{name}.env: " + ("the service's own DEBUG lines do not show" if detailed else f"the {name} service shows its DEBUG lines"), seen == detailed)


def check():
    jar = jar_of(copy_to(folder() / "desk"))
    # One service after the other, so that a small workstation is enough.
    for part, *given in ((health,), (environment, "dev", "8080", True), (environment, "test", "8081", False)):
        try: part(jar, *given)
        except Stop as e: look(str(e), False)
        finally: stop_services()


finish(check, "readiness asks the database, liveness does not, and one jar runs with two sets of settings.")
