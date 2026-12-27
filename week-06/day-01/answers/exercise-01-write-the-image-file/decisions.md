# Exercise 1: Write the image file: the answer

The answer is in `finished/`: a `Containerfile` and a filled-in `build-log.md`. `commands.sh` puts them into a copy of the starter and runs the check. The reading is the day's (week 6, day 1).

## Each choice, and its reason

| Choice | Reason | The reading |
|---|---|---|
| Two stages | Maven, the source and the downloaded libraries are needed to build, and not to run | § Build in one stage, run in another |
| `USER root` in the first stage | `WORKDIR /build` makes a folder that belongs to root, and Maven must write in it. This stage is thrown away | § Read why a build stopped |
| `-DskipTests` | the tests need a database, and a build has none. The tests run before the image is built | § Build in one stage, run in another |
| The whole path after `--from=build` | it is read from `/`, not from the folder where Maven ran | the same |
| `USER 185` at the end | a number that is not 0. The platform picks another number (1008750000 on the cluster that we tried), and the case desk writes no file in its image | § Run as a number that nobody knew |

## Other right answers

Each was built and run with Docker as user 1000770000 when the exercise was made, and passes the check:

- The first stage has no `USER` and no `WORKDIR`: Maven works in `/home/default`, which user 185 may write in. The path is then `/home/default/target/case-desk-2.4.0.jar`.
- `RUN mkdir /work && chown 185 /work` as root, and then `USER 185` and `WORKDIR /work`.
- No `ENTRYPOINT`, with the one jar in `/deployments`: Red Hat's image starts it by itself.
- Another number than 185, such as 1001.

The numbers in the right-hand column of `build-log.md` belong to the learner's own file. They differ from ours when the file differs.

## The two logs

| | Answer |
|---|---|
| `build-1.txt`: the first stage starts; Maven makes the jar; the jar moves | lines 2, 47 and 59. The check takes any line of the same step |
| `build-2.txt`: why it stopped | line 28, `Cannot create resource output directory: /build/target/classes` |
| The cause | line 2 of that build's file, `WORKDIR /build`, with user 185 at work in it |

## What the check said

Run on 2026-12-24 on the writer's machine, on the files as they stand here.

| Work handed in | The check |
|---|---|
| the starter | `Not yet: 9 left.` |
| the answer, and two other right answers | `Done:` |
| 18 wrong files and forms, such as one stage, a user's name, root at the end, the tests in the build, a folder that the build can't write in, a path that is not from `/`, a wrong line of the log | `Not yet:`, each with a line that names it |
| on 2026-12-26, 8 more wrong files: a name after `COPY` that is not in the folder, `src` missing, copied too late or without its folder, `./mvnw` that was not copied, no `EXPOSE` or another port | `Not yet:`, each with a line that names it |

The check reads the form, and not the sense of the sentences. Read them yourself. It builds nothing.

## The debrief questions

1. None. Only the jar comes over.
2. `WORKDIR /build`: it made the folder as root. The Maven line is correct. A real cluster stopped at the same step, with the same reason.
3. Here nothing, because the service writes no file. A service that writes needs a folder in which root's group may write, as in the morning's practice.
