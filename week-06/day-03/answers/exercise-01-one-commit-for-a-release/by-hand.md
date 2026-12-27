# Exercise 1: the commits by hand

For a learner who has too little time left. `commands.sh` can't be typed line by line, because its short words are its own.

The check wants all these commits, in this order. In the folder `work`, look with `git log --oneline` which one is the newest, and go on with the next row. Save each file before you commit.

`kustomization.yaml` and `settings.yaml` are in `work/deploy/overlays/test/`.

| Step | Change in the file | Then type |
|---|---|---|
| 2 | `kustomization.yaml`: `2.3.0` becomes `2.4.0` | `git commit -am "Promote 2.4.0 to test"` |
| 3 | nothing | `git revert --no-edit HEAD` |
| 4 | `kustomization.yaml`: `2.4.0`, and `settings.yaml`: `"5"` becomes `"8"` | `git commit -am "Promote 2.4.0 to test, and more connections"` |
| 5 | nothing | `git revert --no-edit HEAD` |
| 6, first | `settings.yaml`: `"5"` becomes `"8"` | `git commit -am "Test gets 8 connections for each copy"` |
| 6, second | `kustomization.yaml`: `2.3.0` becomes `2.4.0` | `git commit -am "Promote 2.4.0 to test"` |

The form `what-i-saw.md` still needs its three lines.
