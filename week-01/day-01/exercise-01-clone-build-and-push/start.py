"""Build this exercise's practice repository: python3 start.py [address of an empty GitHub repository]

With no address it builds practice.git in this folder: a repository that stands in for your own one on
GitHub. With an address it sends the same first commit there instead. The files come from history/start.
The commit is the same on every computer. You do not need to read this code.
"""
import os
import pathlib
import shutil
import subprocess
import sys
import tempfile

HERE = pathlib.Path(__file__).resolve().parent
BARE = HERE / "practice.git"
CLONE = HERE / "practice"
FOLDER = "exercise-01-clone-build-and-push"

# The commit's id. It depends on the files in history/start and on the names and the date below;
# Check.java names the same one.
START_ID = "f0931200506efaaa1d57f1025c368a1a0594107c"
AUTHOR = "Course Team"
EMAIL = "course-team@example.com"
DATE = "2027-01-11T14:00:00 +0000"
MESSAGE = "Add the practice project"

# What an editor or a build may leave in history/.
LEFTOVERS = {"target", "bin", ".settings", ".vscode", ".classpath", ".factorypath", ".project", ".DS_Store"}
# The build file is kept under another name, so that an editor opened on the course folder does not
# take history/start for a project.
NAMES = {"pom.txt": "pom.xml"}


def own_settings() -> dict:
    """The environment with none of the Git variables that point at another repository."""
    return {k: v for k, v in os.environ.items()
            if k not in ("GIT_DIR", "GIT_WORK_TREE", "GIT_INDEX_FILE", "GIT_OBJECT_DIRECTORY",
                         "GIT_NAMESPACE", "GIT_COMMON_DIR", "GIT_PREFIX")}


def no_settings(home: str) -> dict:
    """An environment in which Git reads no settings of this computer, with a fixed author and date."""
    env = {k: v for k, v in os.environ.items() if not k.startswith("GIT_")}
    env.update(HOME=home, XDG_CONFIG_HOME=home, GIT_CONFIG_NOSYSTEM="1", GIT_CONFIG_GLOBAL=os.devnull,
               GIT_AUTHOR_NAME=AUTHOR, GIT_AUTHOR_EMAIL=EMAIL, GIT_AUTHOR_DATE=DATE,
               GIT_COMMITTER_NAME=AUTHOR, GIT_COMMITTER_EMAIL=EMAIL, GIT_COMMITTER_DATE=DATE)
    return env


def git(repo: pathlib.Path, *args: str, env: dict, data: bytes = None) -> str:
    """Run Git on one repository and give back what it printed."""
    run = subprocess.run(["git", "--git-dir", str(repo), *args], env=env, input=data,
                         stdout=subprocess.PIPE, stderr=subprocess.PIPE)
    if run.returncode != 0:
        raise RuntimeError(run.stderr.decode("utf-8", "replace").strip())
    return run.stdout.decode("utf-8", "replace").strip()


def build(repo: pathlib.Path, home: str) -> None:
    """Make the bare repository repo, with main at its one commit."""
    env = no_settings(home)
    subprocess.run(["git", "init", "--quiet", "--bare", str(repo)], env=env, check=True,
                   stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
    git(repo, "symbolic-ref", "HEAD", "refs/heads/main", env=env)
    env["GIT_INDEX_FILE"] = str(pathlib.Path(home) / "index")
    git(repo, "read-tree", "--empty", env=env)
    files = HERE / "history" / "start"
    for path in sorted(p for p in files.rglob("*") if p.is_file()):
        name = path.relative_to(files)
        if LEFTOVERS & set(name.parts) or name.suffix == ".class":
            continue
        name = NAMES.get(name.as_posix(), name.as_posix())
        content = path.read_bytes().replace(b"\r\n", b"\n")
        blob = git(repo, "hash-object", "-w", "--stdin", env=env, data=content)
        mode = "100755" if name == "mvnw" else "100644"
        git(repo, "update-index", "--add", "--cacheinfo", f"{mode},{blob},{name}", env=env)
    tree = git(repo, "write-tree", env=env)
    made = git(repo, "commit-tree", tree, env=env, data=(MESSAGE + "\n").encode())
    if made != START_ID:
        shutil.rmtree(repo)
        stop("The files in history are not as they were supplied. In this folder, run:\n"
             "  git restore history\nThen run python3 start.py again.")
    git(repo, "update-ref", "refs/heads/main", made, env=env)


def refs(url: str) -> str:
    """The branches and tags at url, one a line; nothing for an empty repository."""
    run = subprocess.run(["git", "ls-remote", url], env=own_settings(), stdout=subprocess.PIPE,
                         stderr=subprocess.PIPE)
    if run.returncode != 0:
        raise RuntimeError(run.stderr.decode("utf-8", "replace").strip())
    return run.stdout.decode("utf-8", "replace").strip()


def stop(message: str) -> None:
    print(message)
    sys.exit(1)


def main() -> None:
    if len(sys.argv) > 2 or (len(sys.argv) == 2 and sys.argv[1].startswith("-")):
        stop("Usage: python3 start.py, or python3 start.py <address of an empty GitHub repository>")
    if CLONE.exists() and (not CLONE.is_dir() or any(CLONE.iterdir())):
        stop("The folder practice is here already, so nothing was changed. If you did not mean to start again,\n"
             "go on with the next step. To start again, run this in the course folder. It removes your work here:\n"
             f"  python3 reset.py week-01/day-01/{FOLDER}")
    url = sys.argv[1] if len(sys.argv) == 2 else None
    if url:
        try:
            found = refs(url)
        except RuntimeError as problem:
            stop(f"Git cannot read {url}:\n{problem}\nCheck the address and your sign-in, or run "
                 "python3 start.py with no address.")
        if found:
            stop(f"{url} is not empty, so nothing was changed. Use a new repository with no README and no "
                 "other file in it.")
    if BARE.exists():
        shutil.rmtree(BARE)
    with tempfile.TemporaryDirectory(prefix=".building-", dir=HERE) as home:
        repo = pathlib.Path(home) / "repository.git" if url else BARE
        build(repo, home)
        if url:
            try:
                # Git uses this computer's sign-in, and none of its hooks.
                git(repo, "-c", f"core.hooksPath={os.devnull}", "-c", "push.gpgSign=false", "push", "--quiet", url,
                    f"{START_ID}:refs/heads/main", env=own_settings())
            except RuntimeError as problem:
                stop(f"Git cannot push to {url}:\n{problem}\nCheck that you may write to it.")
    print(f"The practice repository is ready: {url or 'practice.git'}, main at {START_ID[:7]}.")


if __name__ == "__main__":
    main()
