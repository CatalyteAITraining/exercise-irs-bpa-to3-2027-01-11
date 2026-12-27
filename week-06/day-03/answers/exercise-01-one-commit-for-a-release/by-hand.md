# Exercise 1: the commits by hand

For a learner who has too little time left. Don't hand out lines of `commands.sh`: `version` and `connections` are defined only inside that script.

First, in the folder `work`, type `git status`. If it names changed files, throw those changes away with `git restore --staged --worktree .`

The check wants all these commits, in this order. In the folder `work`, look with `git log --oneline` which one is the newest, and go on with the next row. Save each file before you commit.

`kustomization.yaml` and `settings.yaml` are in `work/deploy/overlays/test/`.

| Step | Change in the file | Then type |
|---|---|---|
| 2 | `kustomization.yaml`: `2.3.0` becomes `2.4.0` | `git commit -am "Promote 2.4.0 to test"` |
| 3 | nothing | `git revert --no-edit HEAD` |
| 4 | `kustomization.yaml`: `2.3.0` becomes `2.4.0`, and `settings.yaml`: `"5"` becomes `"8"` | `git commit -am "Promote 2.4.0 to test, and more connections"` |
| 5 | nothing | `git revert --no-edit HEAD` |
| 6, first | `settings.yaml`: `"5"` becomes `"8"` | `git commit -am "Test gets 8 connections for each copy"` |
| 6, second | `kustomization.yaml`: `2.3.0` becomes `2.4.0` | `git commit -am "Promote 2.4.0 to test"` |

The form `what-i-saw.md`, in the exercise folder, still needs its three lines. Then type `cd ..` and `python3 check.py`.
