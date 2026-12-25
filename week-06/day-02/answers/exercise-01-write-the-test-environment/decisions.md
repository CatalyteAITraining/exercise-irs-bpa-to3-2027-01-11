# Exercise 1: Write the test environment: the answer

The answer is in `finished/deploy/overlays/test/`: three small files. `commands.sh` puts them into a copy of the starter and runs the check. The reading is the day's (week 6, day 2).

## Each choice, and its reason

| Choice | Reason | The reading |
|---|---|---|
| `resources:` names `../../base`, and not `../dev` | on dev, test would also get dev's log level and its small request for the processor | § One base, and a small folder for each environment |
| the copies in `replicas:`, and not in a patch | one line, found by the Deployment's name | § The file that lists what an environment has |
| the memory and the connections in two patches | one patch for one thing, and each belongs to another object | § A patch holds a path and one value |
| `"5"` and `"2.3.0"` in quotation marks | in a ConfigMap every value is text, and a version is text too | § Settings that everybody may read |
| the request for memory stays 320Mi | the table names the most, and not what is kept free | § Promise some memory, and set a limit |

Also right: the same two patches written in place, under `patches:` in `kustomization.yaml`.

## What the check said

Run on 2026-12-24 on the writer's machine, with Kustomize. The check takes about a second.

| Work handed in | The check |
|---|---|
| the starter | `Not yet: 1 left.` |
| the answer; the patches written in place | `Done:` |
| a patch that is not listed; a patch with another file name; a patch for an object that is not there; the request in place of the limit; a number in the ConfigMap; one copy; dev's version; an image without its registry; dev's project; dev's log level too; a change in the base; test built on dev | `Not yet:`, each with a line that names it |

## Finished early

1. A value that both environments want belongs in the base. The processor's request is an example: if test wanted 50m too, the line would move to the base, and dev's `size.yaml` would go. The move touches the base, dev's list of patches and one file.
2. About ten lines in one file: no patch is needed, because one copy and the base's settings are what it wants.
3. For example: Dev's one copy, `1/1`, would be `3/3` for test. The most memory, 640Mi, would be 896Mi. The connections, `"10"`, would be `"5"`. The project's name would be casedesk-test. DEBUG and 50m are dev's own: test has the base's INFO and 100m. The version of the image isn't in the file. The processor limit of 1 is in none of our files: the project's limit range set it.

## The debrief questions

1. In `deploy/overlays/test/kustomization.yaml`, in the line `newTag: "2.3.0"`. Tomorrow that line changes.
2. Dev gets 700Mi, because it has no limit of its own. Test keeps 896Mi, because its patch wins.
3. The log level DEBUG and the request of 50m for the processor. Test should be as near as possible to what people will use. A test that logs more, or has less of the processor kept for it, tells you less.
