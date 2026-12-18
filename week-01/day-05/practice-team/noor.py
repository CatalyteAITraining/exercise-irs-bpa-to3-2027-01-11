"""Play your teammate Noor: python3 noor.py readme, or python3 noor.py limit

readme: Noor adds a line to README.md and pushes it to main in team.git.
limit:  Noor raises the review limit to 1500.00, with her test, and pushes it to main.
Run it from the folder mine, as python3 ../noor.py. It changes nothing in your own clone.
"""
import pathlib
import sys

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parent))
import start  # noqa: E402  (the same folder's start.py)


def main() -> None:
    if len(sys.argv) != 2 or sys.argv[1] not in ("readme", "limit"):
        start.stop("Usage: python3 ../noor.py readme, or python3 ../noor.py limit")
    if not start.TEAM.exists():
        start.stop("team.git is not here. Run python3 start.py in the folder practice-team first.")
    step = sys.argv[1]
    target = start.up_to(step)
    if start.main_at() == target:
        start.stop(f"Noor has already pushed that change: main is at {target[:7]}. Nothing was changed.")
    start.move_main(target)
    print(f"Noor pushed to main in team.git: {target[:7]} {start.COMMITS[step][3]}")


if __name__ == "__main__":
    main()
