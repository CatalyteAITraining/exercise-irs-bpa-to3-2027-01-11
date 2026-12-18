"""Build this exercise's shared repository: python3 start.py [address of an empty GitHub repository]

With no address it builds shared.git in this folder: a repository that stands in for the one a team
shares on GitHub. With an address it sends the same first commit there instead, and keeps the address
in shared-url.txt for teammate.py and the check. It also writes the blank form pull-request.txt.
The files come from history/start. The commit is the same on every computer. You do not need to read
this code.
"""
import os
import pathlib
import shutil
import subprocess
import sys
import tempfile

HERE = pathlib.Path(__file__).resolve().parent
SHARED = HERE / "shared.git"
URL_FILE = HERE / "shared-url.txt"
FORM = HERE / "pull-request.txt"
WORK = HERE / "work"
FOLDER = "exercise-01-report-bad-lines-and-merge"

# The two commits' ids. They depend on the files in history/ and on the names and dates below;
# Check.java names the same two.
START_ID = "2d2ef51a8d37a177438fc063b6bd4e0b15ea20b0"
NOOR_ID = "5a98ad0eab294eca0bfc7458a07bda944940819f"
START = ("Course Team", "course-team@example.com", "2027-01-11T14:00:00 +0000",
         "Read a batch of returns from a file")
NOOR = ("Noor Haddad", "noor.haddad@example.com", "2027-01-14T15:30:00 +0000",
        "Total the balance due of the accepted returns")

FORM_TEXT = """\
The pull request for your branch. Write after each colon. The description is one or two lines.
After why:, say in one sentence why Noor's total sits where you put it.
Fill in the link only if your shared repository is on GitHub.

base:
compare:
title:
description:
why:

link:
"""

# What an editor or a build may leave in history/.
LEFTOVERS = {"target", "bin", ".settings", ".vscode", ".classpath", ".factorypath", ".project", ".DS_Store"}


def own_settings() -> dict:
    """The environment with none of the Git variables that point at another repository."""
    return {k: v for k, v in os.environ.items()
            if k not in ("GIT_DIR", "GIT_WORK_TREE", "GIT_INDEX_FILE", "GIT_OBJECT_DIRECTORY",
                         "GIT_NAMESPACE", "GIT_COMMON_DIR", "GIT_PREFIX")}


def no_settings(home: str, who: tuple) -> dict:
    """An environment in which Git reads no settings of this computer, with a fixed author and date."""
    env = {k: v for k, v in os.environ.items() if not k.startswith("GIT_")}
    name, email, date, _ = who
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


def commit(repo: pathlib.Path, home: str, files: pathlib.Path, who: tuple, parent: str = None) -> str:
    """Add one commit to repo: the parent's files, with those under `files` put over them."""
    env = no_settings(home, who)
    env["GIT_INDEX_FILE"] = str(pathlib.Path(home) / "index")
    git(repo, "read-tree", *([parent] if parent else ["--empty"]), env=env)
    for path in sorted(p for p in files.rglob("*") if p.is_file()):
        name = path.relative_to(files)
        if LEFTOVERS & set(name.parts):
            continue
        content = path.read_bytes().replace(b"\r\n", b"\n")
        blob = git(repo, "hash-object", "-w", "--stdin", env=env, data=content)
        mode = "100755" if name.as_posix() == "mvnw" else "100644"
        git(repo, "update-index", "--add", "--cacheinfo", f"{mode},{blob},{name.as_posix()}", env=env)
    tree = git(repo, "write-tree", env=env)
    return git(repo, "commit-tree", tree, *(["-p", parent] if parent else []), env=env,
               data=(who[3] + "\n").encode())


def build(repo: pathlib.Path, home: str) -> None:
    """Make the bare repository repo, holding the first commit alone, with main at it."""
    env = no_settings(home, START)
    subprocess.run(["git", "init", "--quiet", "--bare", str(repo)], env=env, check=True,
                   stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
    git(repo, "symbolic-ref", "HEAD", "refs/heads/main", env=env)
    first = commit(repo, home, HERE / "history" / "start", START)
    if first != START_ID:
        stop("The files in history are not as they were supplied. In this folder, run:\n"
             "  git restore history\nThen run python3 start.py again.")
    git(repo, "update-ref", "refs/heads/main", first, env=env)


def add_noor(repo: pathlib.Path, home: str) -> None:
    """Store Noor's commit in repo. No branch moves."""
    second = commit(repo, home, HERE / "history" / "noor", NOOR, START_ID)
    if second != NOOR_ID:
        stop("The files in history are not as they were supplied. In this folder, run:\n"
             "  git restore history\nThen run python3 teammate.py again.")


def send(repo: pathlib.Path, url: str, what: str) -> None:
    """Push one commit to main at url. For GitHub, Git uses this computer's sign-in, and none of its hooks."""
    git(repo, "-c", f"core.hooksPath={os.devnull}", "-c", "push.gpgSign=false", "push", "--quiet", url,
        f"{what}:refs/heads/main", env=no_settings(str(repo.parent), START) if url == str(SHARED) else own_settings())


def refs(url: str) -> dict:
    """Each branch or tag at url, with its commit."""
    run = subprocess.run(["git", "ls-remote", url], env=own_settings(), stdout=subprocess.PIPE,
                         stderr=subprocess.PIPE)
    if run.returncode != 0:
        raise RuntimeError(run.stderr.decode("utf-8", "replace").strip())
    lines = run.stdout.decode("utf-8", "replace").splitlines()
    return {line.split("\t")[1]: line.split("\t")[0] for line in lines if "\t" in line}


def stop(message: str) -> None:
    print(message)
    sys.exit(1)


def main() -> None:
    if len(sys.argv) > 2 or (len(sys.argv) == 2 and sys.argv[1].startswith("-")):
        stop("Usage: python3 start.py, or python3 start.py <address of an empty GitHub repository>")
    if WORK.exists() and (not WORK.is_dir() or any(WORK.iterdir())):
        stop("The folder work is here already, so nothing was changed. To start the whole exercise again,\n"
             f"run this in the course folder: python3 reset.py {FOLDER}\nIt removes your work here.")
    url = sys.argv[1] if len(sys.argv) == 2 else None
    if url and pathlib.Path(url).exists():
        url = str(pathlib.Path(url).resolve())
    if url:
        try:
            found = refs(url)
        except RuntimeError as problem:
            stop(f"Git cannot read {url}:\n{problem}\nCheck the address and your sign-in, or run "
                 "python3 start.py with no address.")
        if found:
            stop(f"{url} is not empty, so nothing was changed. Use a new repository with no README and no "
                 "other file in it.")
    if SHARED.exists():
        shutil.rmtree(SHARED)
    if URL_FILE.exists():
        URL_FILE.unlink()
    with tempfile.TemporaryDirectory(prefix=".building-", dir=HERE) as home:
        repo = pathlib.Path(home) / "repository.git" if url else SHARED
        build(repo, home)
        if url:
            try:
                send(repo, url, START_ID)
            except RuntimeError as problem:
                stop(f"Git cannot push to {url}:\n{problem}\nCheck that you may write to it.")
            URL_FILE.write_text(url + "\n", encoding="utf-8")
    if not FORM.exists():
        FORM.write_text(FORM_TEXT, encoding="utf-8")
    print(f"The shared repository is ready: {url or 'shared.git'}, main at {START_ID[:7]}.")


if __name__ == "__main__":
    main()
