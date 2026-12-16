"""Play your teammate Noor: python3 teammate.py

This makes Noor's commit and pushes it straight to main in the shared repository, as if her change had
been merged there while you worked. No pull request of hers exists.
It changes nothing in your own repository, work. Her files are in history/noor. You do not need to
read this code.
"""
import pathlib
import subprocess
import sys
import tempfile

sys.dont_write_bytecode = True
import start  # noqa: E402


def mine(*args: str) -> subprocess.CompletedProcess:
    """Read the learner's repository; nothing in it changes."""
    env = start.own_settings()
    env["GIT_OPTIONAL_LOCKS"] = "0"
    return subprocess.run(["git", "-C", str(start.WORK), *args], env=env, stdout=subprocess.PIPE,
                          stderr=subprocess.DEVNULL, universal_newlines=True)


def main() -> None:
    url = start.URL_FILE.read_text(encoding="utf-8").strip() if start.URL_FILE.exists() else None
    if not url and not start.SHARED.is_dir():
        start.stop("Not yet: there is no shared repository. Do step 1 first.")
    if not (start.WORK / ".git").exists():
        start.stop("Not yet: there is no clone in the folder work. Do step 1 first.")
    try:
        at = start.refs(url or str(start.SHARED)).get("refs/heads/main")
    except RuntimeError as problem:
        start.stop(f"Git cannot read the shared repository:\n{problem}")
    if at == start.NOOR_ID:
        print("Noor's change is on the shared main already. Go on with git fetch.")
        return
    if at != start.START_ID:
        start.stop("The shared main has moved, and not by Noor: was your own work pushed to main? To start the "
                   "exercise again,\nrun this in the course folder: python3 reset.py " + start.FOLDER)
    branch = mine("symbolic-ref", "--quiet", "HEAD").stdout.strip()[len("refs/heads/"):]
    if branch in ("", "main"):
        start.stop("Not yet: you are " + ("on main" if branch else "on no branch") + ". Put your change on a branch "
                   "first: git switch -c report-bad-lines (step 2).")
    if mine("rev-list", "--count", start.START_ID + "..HEAD").stdout.strip() in ("", "0"):
        start.stop(f"Not yet: {branch} has no commit of yours. Commit your change first (step 3).")
    report = ":src/main/java/returns/BatchReport.java"
    if mine("rev-parse", "HEAD" + report).stdout == mine("rev-parse", start.START_ID + report).stdout:
        start.stop("Not yet: your commit does not change BatchReport. Make the change and commit it first (step 3).")
    if mine("status", "--porcelain", "--untracked-files=all").stdout.strip():
        start.stop("Not yet: git status lists a file whose changes are in no commit. Commit it, or delete it if "
                   "you do not want it (step 3).")
    with tempfile.TemporaryDirectory(prefix=".building-", dir=start.HERE) as home:
        repo = pathlib.Path(home) / "repository.git"
        start.build(repo, home)
        start.add_noor(repo, home)
        try:
            start.send(repo, url or str(start.SHARED), start.NOOR_ID)
        except RuntimeError as problem:
            start.stop(f"Git cannot push to the shared repository:\n{problem}")
    print(f"Noor's change reached the shared main while you worked. It is now at {start.NOOR_ID[:7]}, \"{start.NOOR[3]}\".")


if __name__ == "__main__":
    main()
