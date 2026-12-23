"""Build the practice repository: python3 start.py

It builds team.git in this folder: a repository that stands in for the one a team shares on GitHub. It
holds main and two branches: reminder-rule, by Noor Haddad, and letter-amount, which holds a test
written before its code. The commits are the same on every computer. You do not need to read this code.
"""
import os
import pathlib
import shutil
import subprocess
import sys
import tempfile

HERE = pathlib.Path(__file__).resolve().parent
FOLDER = "week-02/day-01/practice-team"
SHARED = HERE / "team.git"
CLONE = HERE / "mine"
COURSE = ("Course Team", "course-team@example.com", "2027-01-15T14:00:00 +0000")
NOOR = ("Noor Haddad", "noor.haddad@example.com", "2027-01-15T19:30:00 +0000")
# Each branch, its files, who committed it, the message, and the commit's id.
COMMITS = [
    ("main", "start", COURSE, "Keep one case with its status and balance", "21c854eb1711bd6840bbd80d113cbf01fb5e491b"),
    ("reminder-rule", "reminder", NOOR, "Remind taxpayers about old cases", "d138373ad0ce22bd2a0ec4dc72012b38b7c9451b"),
    ("letter-amount", "letter", COURSE, "Test the whole-dollar amount before writing it", "bf93391455a604ebdd4159a54e69d477087fbefe"),
]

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
    if CLONE.exists() and (not CLONE.is_dir() or any(CLONE.iterdir())):
        stop(f"The folder {CLONE.name} is here already, so nothing was changed. To start again, run this in\n"
             f"the course folder: python3 reset.py {FOLDER}\nIt removes your work here.")
    if SHARED.exists():
        shutil.rmtree(SHARED)
    with tempfile.TemporaryDirectory(prefix=".building-", dir=HERE) as home:
        env = settings(home, COURSE)
        subprocess.run(["git", "init", "--quiet", "--bare", str(SHARED)], env=env, check=True)
        git(SHARED, "symbolic-ref", "HEAD", "refs/heads/main", env=env)
        first = None
        for branch, files, who, message, expected in COMMITS:
            made = commit(SHARED, home, HERE / "history" / files, who, message, first)
            if made != expected:
                stop(f"The files in history are not as they were supplied ({branch} is {made}). In this folder, run:\n"
                     "  git restore history\nThen run python3 start.py again.")
            git(SHARED, "update-ref", f"refs/heads/{branch}", made, env=env)
            first = first or made
    print(f"The shared repository is ready: {SHARED.name}, main at {first[:7]}.")


if __name__ == "__main__":
    main()
