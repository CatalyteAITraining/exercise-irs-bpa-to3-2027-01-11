#!/usr/bin/env python3
"""Makes this exercise's repository, the folder work:  python3 start.py
Its two first commits are the desk team's. Everything after them is yours. You don't need to read this code."""
import os, shutil, subprocess, sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
WORK = HERE / "work"
DEV = WORK / "deploy/overlays/dev/kustomization.yaml"


def git(*args, day="2027-02-17"):
    team = {"GIT_AUTHOR_NAME": "Desk Team", "GIT_AUTHOR_EMAIL": "desk-team@example.com", "GIT_AUTHOR_DATE": f"{day}T09:00:00-05:00"}
    team |= {k.replace("AUTHOR", "COMMITTER"): v for k, v in team.items()}
    subprocess.run(["git", "-c", "core.autocrlf=false", "-c", "core.safecrlf=false", "-c", "commit.gpgsign=false", *args], cwd=WORK, env={**os.environ, **team}, check=True)


if WORK.exists():
    sys.exit("The folder work is here already, so nothing was changed. To start again, remove that folder first. Your commits in it go with it.")
shutil.copytree(HERE / "desk", WORK, ignore=shutil.ignore_patterns("target", "release", "__pycache__", "local.properties"))
now = DEV.read_text()
DEV.write_text(now.replace('newTag: "2.4.0"', 'newTag: "2.3.0"'))
git("init", "-q", "-b", "main")
git("add", "-A")
git("commit", "-q", "-m", "The case desk, with 2.3.0 in dev and in test")
DEV.write_text(now)
git("commit", "-q", "-a", "-m", "Promote 2.4.0 to dev", day="2027-02-18")
print("The folder work is ready. Its history:")
sys.stdout.flush()
subprocess.run(["git", "--no-pager", "log", "--oneline"], cwd=WORK)
