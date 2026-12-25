#!/usr/bin/env python3
"""Reads the commits of the folder work, and what-i-saw.md, and says what is left. It changes nothing:  python3 check.py"""
import subprocess
from check_tools import HERE, Stop, answer, differences, finish, folder, look, read, rendered, run, words
import sys
sys.path.insert(0, str(HERE / "desk/tools"))   # miniyaml

WORK, TEST = HERE / "work", "deploy/overlays/test/kustomization.yaml"
OLD, NEW, POOL = "2.3.0", "2.4.0", "8"


def git(*args): return run(["git", *args], WORK)[1]


def state(sha, place):
    """What test would be at this commit, or None when it can't be rendered."""
    at = place / sha[:12]; at.mkdir()
    tar = subprocess.run(["git", "archive", sha, "deploy"], cwd=WORK, capture_output=True).stdout
    subprocess.run(["tar", "-x", "-C", str(at)], input=tar, capture_output=True)
    try: return rendered(at, "test")
    except Stop as e:
        if "installed" in str(e): raise
        return None


def version(test): return test[("Deployment", "case-desk")]["spec"]["template"]["spec"]["containers"][0]["image"].rpartition(":")[2] if test else None
def pool(test): return str(test[("ConfigMap", "case-desk-settings")]["data"].get("SPRING_DATASOURCE_HIKARI_MAXIMUMPOOLSIZE")) if test else None


def check():
    if not (WORK / ".git").exists(): raise Stop("there is no folder work with a repository in it. python3 start.py makes it")
    place, steps, before = folder(), [], None
    for sha in git("rev-list", "--reverse", "--first-parent", "HEAD").split():
        now = state(sha, place)
        files = git("show", "--name-only", "--format=", sha).split()
        steps.append({"sha": sha, "from": version(before), "to": version(now), "was": pool(before), "pool": pool(now), "files": files,
                      "other": [d for d in differences(before, now) if not d.endswith("/image")] if before and now else [], "says": git("log", "-1", "--format=%B", sha)})
        before = now
    steps = steps[2:]   # the first two are the desk team's
    up = [s for s in steps if (s["from"], s["to"]) == (OLD, NEW) and "This reverts commit" not in s["says"]]
    back = lambda s: next((r for r in steps[steps.index(s):] if f"This reverts commit {s['sha']}" in r["says"]), None)
    alone = [s for s in up if s["files"] == [TEST] and not s["other"]]
    mixed = [s for s in up if s["pool"] == POOL != s["was"]]

    if look(f"no commit promotes {NEW} to test and changes nothing else", alone):
        look("no promotion of its own was taken back with git revert", any(back(s) for s in alone))
    if look(f"no commit holds both at once, on purpose: the promotion, and {POOL} connections for test", mixed):
        look("the commit that holds both was not taken back with git revert", any(back(s) for s in mixed))
    end = steps[-1] if steps else {}
    look(f"at the end test must run {NEW}. It runs {version(before)}", version(before) == NEW)
    if look(f"at the end test must have {POOL} connections for each copy. It has {pool(before)}", pool(before) == POOL):
        last = max((i for i, s in enumerate(steps) if s in up), default=-1)
        work = max((i for i, s in enumerate(steps) if s["pool"] == POOL != s["was"]), default=-1)
        look("at the end the two changes must stand in two commits: one for the connections, and one for the version", last >= 0 and work >= 0 and last != work and steps[last] in alone)
    look("something in work is not committed. git status names it", not git("status", "--porcelain").strip())
    form = read("what-i-saw.md")
    for line in ("After the first revert, test had", "After the second revert, test had", "What a promotion commit may hold, and why"):
        look(f"what-i-saw.md: \"{line}\" needs an answer", words(answer(form, line)) >= 3)


finish(check, "promoted, taken back and promoted again, each in a commit of its own. Your trainer reads your sentences.")
