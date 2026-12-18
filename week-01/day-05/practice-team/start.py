"""Build today's practice repository: python3 start.py

It makes team.git in this folder, a repository that stands in for the one a team shares on GitHub.
Its main branch holds one commit: a small project with one rule, a balance due over a limit is sent
for review. noor.py later adds your teammate Noor's commits to it. The files come from history/,
and the commits are the same on every computer. You do not need to read this code.
"""
import os
import pathlib
import shutil
import subprocess
import sys
import tempfile

HERE = pathlib.Path(__file__).resolve().parent
TEAM = HERE / "team.git"
MINE = HERE / "mine"

# Who made each commit, when, and its message. Fixed, so the ids are the same on every computer.
COMMITS = {
    "start": ("Course Team", "course-team@example.com", "2027-01-11T14:00:00 +0000",
              "Send a balance due over 1000.00 for review"),
    "readme": ("Noor Haddad", "noor.haddad@example.com", "2027-01-15T09:10:00 +0000",
               "Say who looks after the review limit"),
    "limit": ("Noor Haddad", "noor.haddad@example.com", "2027-01-15T10:20:00 +0000",
              "Raise the review limit to 1500.00"),
}
ORDER = ["start", "readme", "limit"]
FOLDERS = {"start": "start", "readme": "noor-readme", "limit": "noor-limit"}
LEFTOVERS = {"target", "bin", ".settings", ".vscode", ".classpath", ".factorypath", ".project", ".DS_Store"}


def settings(home: str, who: tuple) -> dict:
    """An environment in which Git reads no settings of this computer, with a fixed author and date."""
    env = {k: v for k, v in os.environ.items() if not k.startswith("GIT_")}
    name, email, date, _ = who
    env.update(HOME=home, XDG_CONFIG_HOME=home, GIT_CONFIG_NOSYSTEM="1", GIT_CONFIG_GLOBAL=os.devnull,
               GIT_AUTHOR_NAME=name, GIT_AUTHOR_EMAIL=email, GIT_AUTHOR_DATE=date,
               GIT_COMMITTER_NAME=name, GIT_COMMITTER_EMAIL=email, GIT_COMMITTER_DATE=date)
    return env


def git(env: dict, *args: str, data: bytes = None) -> str:
    """Run Git on team.git and give back what it printed."""
    run = subprocess.run(["git", "--git-dir", str(TEAM), *args], env=env, input=data,
                         stdout=subprocess.PIPE, stderr=subprocess.PIPE)
    if run.returncode != 0:
        raise RuntimeError(run.stderr.decode("utf-8", "replace").strip())
    return run.stdout.decode("utf-8", "replace").strip()


def commit(step: str, parent: str = None) -> str:
    """Store one commit in team.git: the parent's files, with history/<step>'s put over them."""
    who = COMMITS[step]
    files = HERE / "history" / FOLDERS[step]
    with tempfile.TemporaryDirectory(prefix=".building-", dir=HERE) as home:
        env = settings(home, who)
        env["GIT_INDEX_FILE"] = str(pathlib.Path(home) / "index")
        git(env, "read-tree", *([parent] if parent else ["--empty"]))
        for path in sorted(p for p in files.rglob("*") if p.is_file()):
            name = path.relative_to(files)
            if LEFTOVERS & set(name.parts):
                continue
            content = path.read_bytes().replace(b"\r\n", b"\n")
            blob = git(env, "hash-object", "-w", "--stdin", data=content)
            mode = "100755" if name.as_posix() == "mvnw" else "100644"
            git(env, "update-index", "--add", "--cacheinfo", f"{mode},{blob},{name.as_posix()}")
        tree = git(env, "write-tree")
        return git(env, "commit-tree", tree, *(["-p", parent] if parent else []),
                   data=(who[3] + "\n").encode())


def move_main(to: str) -> None:
    """Point team.git's main at one commit."""
    git(settings(str(HERE), COMMITS["start"]), "update-ref", "refs/heads/main", to)


def main_at() -> str:
    return git(settings(str(HERE), COMMITS["start"]), "rev-parse", "refs/heads/main")


def up_to(step: str) -> str:
    """The id of the commit for `step`, storing it and every commit before it."""
    parent = None
    for each in ORDER[:ORDER.index(step) + 1]:
        parent = commit(each, parent)
    return parent


def stop(message: str) -> None:
    print(message)
    sys.exit(1)


def main() -> None:
    if len(sys.argv) != 1:
        stop("Usage: python3 start.py")
    if MINE.exists() and (not MINE.is_dir() or any(MINE.iterdir())):
        stop("The folder mine is here already, so nothing was changed. To start the practice again,\n"
             "run this in the course folder: python3 reset.py practice-team\nIt removes your work here.")
    if TEAM.exists():
        shutil.rmtree(TEAM)
    subprocess.run(["git", "init", "--quiet", "--bare", str(TEAM)], env=settings(str(HERE), COMMITS["start"]),
                   check=True, stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
    git(settings(str(HERE), COMMITS["start"]), "symbolic-ref", "HEAD", "refs/heads/main")
    first = up_to("start")
    move_main(first)
    print(f"The practice repository is ready: team.git, main at {first[:7]}.")


if __name__ == "__main__":
    main()
