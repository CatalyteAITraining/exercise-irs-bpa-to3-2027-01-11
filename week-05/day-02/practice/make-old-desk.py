"""Builds the folder old-desk: a small Git repository with a history. Run it with: python3 make-old-desk.py

The program in it is made up, and so is its key. You do not need to read this code.
"""
import os
import pathlib
import shutil
import subprocess

HERE = pathlib.Path(__file__).resolve().parent / "old-desk"
KEY = "-".join(["otter", "mail", "1988"])
STEPS = [
    ("2026-10-05", "Send the monthly newsletter",
     {"mail.properties": f"mail.from=news@example.org\nmail.key={KEY}\n", "newsletter.txt": "The office moves in March.\n"}),
    ("2026-11-02", "Write the November newsletter", {"newsletter.txt": "The new printer is on floor two.\n"}),
    ("2026-11-16", "Take the key out of the settings",
     {"mail.properties": "mail.from=news@example.org\nmail.key=${MAIL_KEY}\n"}),
    ("2026-12-07", "Write the December newsletter", {"newsletter.txt": "The office is closed on December 25.\n"}),
]


def git(*words, day="2026-10-05"):
    settings = {k: v for k, v in os.environ.items() if not k.startswith("GIT_")}
    settings.update(GIT_CONFIG_NOSYSTEM="1", GIT_CONFIG_GLOBAL=os.devnull,
                    GIT_AUTHOR_NAME="Course Team", GIT_AUTHOR_EMAIL="course-team@example.com", GIT_AUTHOR_DATE=f"{day}T14:00:00 +0000",
                    GIT_COMMITTER_NAME="Course Team", GIT_COMMITTER_EMAIL="course-team@example.com", GIT_COMMITTER_DATE=f"{day}T14:00:00 +0000")
    subprocess.run(["git", *words], cwd=HERE, env=settings, check=True, stdout=subprocess.DEVNULL)


shutil.rmtree(HERE, ignore_errors=True)
HERE.mkdir()
git("init", "--quiet", "--initial-branch=main")
for day, message, files in STEPS:
    for name, text in files.items():
        (HERE / name).write_text(text, encoding="utf-8", newline="\n")
    git("add", ".")
    git("-c", "core.autocrlf=false", "commit", "--quiet", "-m", message, day=day)
print("The folder old-desk is ready. It holds a repository with 4 commits.")
