"""Put one exercise folder back as it was supplied: python3 reset.py <folder>

<folder> is the folder's path from the course folder, such as week-01/day-01/practice, or its path from
the terminal's folder, such as practice in week-01/day-01. A name alone works too when only one day has
a folder of that name. Several days have folders named practice and practice-project, so for those give
the path.

The supplied state is the commit tagged `start` (for a day added after you cloned, or a clone with no
such tag, the latest commit). Your changes in that folder are replaced, not repaired; no other folder
is touched. A folder whose starting state is a Git repository of its own holds start.py, which this
runs to build that repository again.
"""
import pathlib
import subprocess
import sys

KIT = pathlib.Path(__file__).resolve().parent
# A day's folders that hold no exercise's starting state.
SHARED = {"answers", "figures"}

# Each folder by its path from the course folder, such as week-01/day-01/practice.
places = sorted(p.relative_to(KIT).as_posix() for p in KIT.glob("week-*/day-*/*")
                if p.is_dir() and p.name not in SHARED)


def find(given: str) -> str:
    """The path from the course folder of the folder the learner named, or a message and exit."""
    # A path: from the terminal's folder first, then from the course folder.
    for base in (pathlib.Path.cwd(), KIT):
        try:
            path = (base / given).resolve().relative_to(KIT).as_posix()
        except ValueError:
            continue
        if path in places:
            return path
    # A path that is not one of the folders: refuse, rather than guess a folder of the same name
    # elsewhere. Your clone `practice` inside an exercise is not one; reset the exercise instead.
    if "/" in given or "\\" in given or (pathlib.Path.cwd() / given).exists():
        print(f"{given} is not a folder that reset.py puts back, so nothing was changed. To start an\n"
              "exercise again, give the exercise's folder, which also removes the repositories made in it.\n"
              "Usage: python3 reset.py <folder>, one of:\n  " + "\n  ".join(places))
        sys.exit(1)
    # A name alone, when only one day has a folder of that name.
    named = [p for p in places if p.rsplit("/", 1)[-1] == given]
    if len(named) == 1:
        return named[0]
    if named:
        print(f"More than one day has a folder named {given}, so nothing was changed:\n  "
              + "\n  ".join(named)
              + f"\nRun this in the course folder with the one you mean, for example:\n"
              f"  python3 reset.py {named[0]}")
        sys.exit(1)
    print("Usage: python3 reset.py <folder>, one of:\n  " + "\n  ".join(places))
    sys.exit(1)


if len(sys.argv) != 2:
    print("Usage: python3 reset.py <folder>, one of:\n  " + "\n  ".join(places))
    sys.exit(1)
place = find(sys.argv[1])
# A day added after you cloned is not in the commit tagged `start`; its folder comes back as the
# latest commit has it.
in_start = subprocess.run(["git", "-C", str(KIT), "cat-file", "-e", f"start:{place}"],
                          stderr=subprocess.DEVNULL).returncode == 0
subprocess.run(["git", "-C", str(KIT), "restore", f"--source={'start' if in_start else 'HEAD'}",
                "--staged", "--worktree", "--", place], check=True)
# Git leaves a folder your terminal is in (it says "Refusing to remove current working
# directory"); start.py then empties it in place.
subprocess.run(["git", "-C", str(KIT), "clean", "-ffdxq", "--", place], check=True,
               stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
if (KIT / place / "start.py").exists():
    subprocess.run([sys.executable, "start.py"], cwd=KIT / place, check=True)
print(f"{place} is back as it was supplied.")
