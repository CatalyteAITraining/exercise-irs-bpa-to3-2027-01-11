# Exercise 2: Ready, and alive: the answer

The answer is in `finished/`: `application.yml` with the health group, and both settings files. `commands.sh` puts them into a copy of the starter and runs the check. The reading is the day's (week 6, day 1).

## Each choice, and its reason

| Choice | Reason | The reading |
|---|---|---|
| `include: readinessState,db`, under `endpoint:` | without its database, the case desk can answer no request about a case | § Let the service answer |
| Nothing for liveness | a new start doesn't bring a database back | § Ask two questions of a running service |
| `connection-timeout` stays at 2000 | without it, readiness would wait 30 seconds before it says no | § Let a bad release fail in safety |
| One jar, two files | test must run what dev ran | § Keep one jar, and change only the settings |
| No password and no key in the files | they go to Git. The key stays in `local.properties` | the same |

The three lines of the answer:

```yaml
      group:
        readiness:
          include: readinessState,db
```

`test.env` may leave the log level out: `INFO` is what the service does without a setting.

## What the steps show

Run on 2026-12-24 on the writer's machine, with Java 21 and PostgreSQL 15 in a container. `psql` and `createdb` were stand-ins that call the container's own programs.

| Step | What was done | What was seen |
|---|---|---|
| 2 | both questions, and a payment | 200, 200, 201 |
| 3 | readiness, after the change | 200, and the answer names `db` |
| 4 | the database away | readiness 503, liveness 200, the payment 500. A second question took 2.0 seconds |
| 4 | the database back | 200, without a new start |
| 5 | a payment to each service | 201 twice. `Import key accepted` stands in dev's terminal only |
| Finished early, 1 | the database in liveness too, and away | liveness 503. On a real cluster: 4 restarts in less than 4 minutes, see part 3 of `on-a-cluster.txt` |

## What the check said

| Work handed in | The check |
|---|---|
| the starter | `Not yet: 3 left.` |
| the answer, and the same settings written another way | `Done:` |
| 10 wrong ones: readiness without the database, the database in liveness, the group under `endpoints:`, a part that doesn't exist, a wait of 9 seconds, the wrong port, a wrong variable's name, `DEBUG` in test, a password in the file, a space in the file | `Not yet:`, each with the one line that names it |

## The debrief questions

1. Readiness keeps users away from a copy that can't answer. Liveness, which still says yes, prevents the restart. On a real cluster the pod stayed `Running` with 0 restarts, and was `0/1` until the database was back.
2. The health group is in the jar, so it needed a build. The two settings files are not.
3. A password or a key. On this machine it goes into `local.properties`. Wednesday shows its place on the platform.
