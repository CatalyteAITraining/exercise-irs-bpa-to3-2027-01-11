#!/usr/bin/env python3
"""Renders dev and test, compares them with the page's table, and says what is left. It changes nothing:  python3 check.py"""
import copy, hashlib
from check_tools import HERE, Stop, differences, finish, look, rendered

DESK = ("Deployment", "case-desk")
SETTINGS = ("ConfigMap", "case-desk-settings")
GIVEN = "abbb597095c37bfb"   # the mark of deploy/base and deploy/overlays/dev as they were supplied


def check():
    files = sorted(p for part in ("deploy/base", "deploy/overlays/dev") for p in (HERE / part).rglob("*") if p.is_file())
    mark = hashlib.sha256(b"".join(p.relative_to(HERE).as_posix().encode() + p.read_bytes().replace(b"\r\n", b"\n") for p in files)).hexdigest()[:16]
    look("something in deploy/base or deploy/overlays/dev is not as it was supplied. git restore deploy/base deploy/overlays/dev brings it back, and only the test environment changes", mark == GIVEN)
    dev = rendered(HERE, "dev")
    if not (HERE / "deploy/overlays/test").is_dir(): raise Stop("there is no folder deploy/overlays/test")
    test = rendered(HERE, "test")
    if DESK not in test or SETTINGS not in test: raise Stop("./render test does not show the Deployment and the ConfigMap of the base. Does test start from the base?")
    want = copy.deepcopy(dev)
    try:
        one, box, data = test[DESK]["spec"], test[DESK]["spec"]["template"]["spec"]["containers"][0], test[SETTINGS]["data"]
        image, _, version = box["image"].rpartition(":")
    except (KeyError, IndexError, TypeError): raise Stop("./render test shows a Deployment or a ConfigMap that has lost a part. Compare it with ./render dev")
    look("test: an object is in another project than casedesk-test", all(o["metadata"].get("namespace") == "casedesk-test" for o in test.values()))
    look(f"test: the image is {box['image']}. The table asks for the same image as in dev, in version 2.3.0", (image, version) == ("registry.example.com/casedesk/case-desk", "2.3.0"))
    look(f"test: the platform would run {one.get('replicas')} copies. The table says 3", one.get("replicas") == 3)
    limit = ((box.get("resources") or {}).get("limits") or {}).get("memory")
    look(f"test: the most memory for a copy is {limit}. The table says 896Mi", limit == "896Mi")
    pool = data.get("SPRING_DATASOURCE_HIKARI_MAXIMUMPOOLSIZE")
    if look(f"test: SPRING_DATASOURCE_HIKARI_MAXIMUMPOOLSIZE is {pool}. The table says 5", str(pool) == "5"):
        look("test: the 5 in the ConfigMap is a number there, and the platform takes only text in a ConfigMap", isinstance(pool, str))
    # Everything that the table does not name must be as in the base. Dev's two own values are taken back first.
    for o in want.values(): o["metadata"]["namespace"] = "casedesk-test"
    w = want[DESK]["spec"]["template"]["spec"]["containers"][0]
    want[DESK]["spec"]["replicas"], w["image"] = one.get("replicas"), box["image"]
    w["resources"]["limits"]["memory"], w["resources"]["requests"]["cpu"] = limit, "100m"
    want[SETTINGS]["data"].update(LOGGING_LEVEL_CASEDESK="INFO", SPRING_DATASOURCE_HIKARI_MAXIMUMPOOLSIZE=pool)
    more = [d for d in differences(test, want) if "namespace" not in d]
    look("test differs from the base in something that the table does not name: " + ", ".join(more)[:250], not more)


finish(check, "test is what the table says, and dev and the base are as they were.")
