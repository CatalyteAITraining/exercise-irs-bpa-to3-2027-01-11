"""Build this exercise's folder work: python3 start.py

work is a Git repository of its own, with the supplied files in its first commit on main.
You do not need to read this code.
"""
import os
import pathlib
import shutil
import subprocess
import sys

HERE = pathlib.Path(__file__).resolve().parent
WORK = HERE / "work"
FOLDER = "week-02/day-02/exercise-02-tables-that-refuse-a-bad-row"


def git(*args: str) -> str:
    env = {k: v for k, v in os.environ.items() if not k.startswith("GIT_")}
    env.update(GIT_CONFIG_NOSYSTEM="1", GIT_CONFIG_GLOBAL=os.devnull,
               GIT_AUTHOR_NAME="Course Team", GIT_AUTHOR_EMAIL="course-team@example.com",
               GIT_COMMITTER_NAME="Course Team", GIT_COMMITTER_EMAIL="course-team@example.com",
               GIT_AUTHOR_DATE="2027-01-20T14:00:00 +0000", GIT_COMMITTER_DATE="2027-01-20T14:00:00 +0000")
    return subprocess.run(["git", "-C", str(WORK), *args], env=env, check=True, capture_output=True, text=True).stdout


if WORK.exists() and any(WORK.iterdir()):
    print("The folder work is here already, so nothing was changed. To start the exercise again,\n"
          f"run this in the course folder: python3 reset.py {FOLDER}\nIt removes your work here.")
    sys.exit(1)
shutil.copytree(HERE / "start", WORK, dirs_exist_ok=True)
git("init", "-q", "-b", "main")
git("config", "core.autocrlf", "false")
git("add", ".")
git("commit", "-q", "-m", "The case desk's requirement and the two given tables")
print("The folder work is ready, on main at " + git("rev-parse", "--short", "HEAD").strip() + ".")
