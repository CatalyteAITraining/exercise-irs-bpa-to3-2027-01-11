"""Build this exercise's repository: python3 start.py

It makes the folder work: a repository on the branch payment-plan, whose last commit holds the test for the
change. The files come from history. It also copies the forms you fill in to the folder notes, unless
that folder is there. The commit is the same on every computer. You do not need to read
this code.
"""
import os
import pathlib
import shutil
import subprocess
import sys
import tempfile

HERE = pathlib.Path(__file__).resolve().parent
FOLDER = "week-02/day-01/exercise-02-pass-the-gate-then-one-small-change"
WORK = HERE / "work"
NOTES = HERE / "notes"
COURSE = ("Course Team", "course-team@example.com", "2027-01-15T14:00:00 +0000")
# The commit's id. It depends on the files in history; Check.java names the same one.
START_ID = "389b1e2e6a5a8af19c27e7954c8e0405e269bf4b"

# What an editor or a build may leave in history/.
LEFTOVERS = {"target", "bin", ".settings", ".vscode", ".classpath", ".factorypath", ".project", ".DS_Store"}


def settings(home: str, who: tuple) -> dict:
    """An environment in which Git reads no settings of this computer, with a fixed author and date."""
    env = {k: v for k, v in os.environ.items() if not k.startswith("GIT_")}
    name, email, date = who
    env.update(HOME=home, XDG_CONFIG_HOME=home, GIT_CONFIG_NOSYSTEM="1", GIT_CONFIG_GLOBAL=os.devnull,
               GIT_AUTHOR_NAME=name, GIT_AUTHOR_EMAIL=email, GIT_AUTHOR_DATE=date,
               GIT_COMMITTER_NAME=name, GIT_COMMITTER_EMAIL=email, GIT_COMMITTER_DATE=date)
    return env


def git(where: pathlib.Path, *args: str, env: dict, data: bytes = None) -> str:
    """Run Git on one repository and give back what it printed."""
    run = subprocess.run(["git", "--git-dir", str(where), *args], env=env, input=data,
                         stdout=subprocess.PIPE, stderr=subprocess.PIPE)
    if run.returncode != 0:
        raise RuntimeError(run.stderr.decode("utf-8", "replace").strip())
    return run.stdout.decode("utf-8", "replace").strip()


def commit(repo: pathlib.Path, home: str, files: pathlib.Path, who: tuple, message: str,
           parent: str = None) -> str:
    """Add one commit to repo: the parent's files, with those under `files` put over them."""
    env = settings(home, who)
    env["GIT_INDEX_FILE"] = str(pathlib.Path(home) / "index")
    git(repo, "read-tree", *([parent] if parent else ["--empty"]), env=env)
    for path in sorted(p for p in files.rglob("*") if p.is_file()):
        name = path.relative_to(files)
        if LEFTOVERS & set(name.parts):
            continue
        blob = git(repo, "hash-object", "-w", "--stdin", env=env, data=path.read_bytes().replace(b"\r\n", b"\n"))
        mode = "100755" if name.as_posix() == "mvnw" else "100644"
        git(repo, "update-index", "--add", "--cacheinfo", f"{mode},{blob},{name.as_posix()}", env=env)
    tree = git(repo, "write-tree", env=env)
    return git(repo, "commit-tree", tree, *(["-p", parent] if parent else []), env=env,
               data=(message + "\n").encode())


def stop(message: str) -> None:
    print(message)
    sys.exit(1)


def main() -> None:
    if WORK.exists() and (not WORK.is_dir() or any(WORK.iterdir())):
        stop("The folder work is here already, so nothing was changed. To start the whole exercise again,\n"
             f"run this in the course folder: python3 reset.py {FOLDER}\nIt removes your work here.")
    with tempfile.TemporaryDirectory(prefix=".building-", dir=HERE) as home:
        env = settings(home, COURSE)
        subprocess.run(["git", "init", "--quiet", str(WORK)], env=env, check=True)
        repo = WORK / ".git"
        made = commit(repo, home, HERE / "history" / "start", COURSE, "Test the payment plan before writing it")
        if made != START_ID:
            shutil.rmtree(WORK)
            stop(f"The files in history are not as they were supplied ({made}). In this folder, run:\n"
                 "  git restore history\nThen run python3 start.py again.")
        git(repo, "symbolic-ref", "HEAD", "refs/heads/payment-plan", env=env)
        git(repo, "update-ref", "refs/heads/payment-plan", made, env=env)
        subprocess.run(["git", "-C", str(WORK), "reset", "--quiet", "--hard"], env=env, check=True)
    if not NOTES.exists():
        shutil.copytree(HERE / "forms", NOTES)
    print(f"The folder work is ready: branch payment-plan, at {START_ID[:7]}.\nYour forms are in the folder notes.")


if __name__ == "__main__":
    main()
