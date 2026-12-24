# Exercise 1: Who may do what: the answer

The answer is in `finished/`: `AccessRules.java` with the desk's rules, and `AccessTests.java` with three tests. `commands.sh` puts them into a copy of the starter and runs the check. `stretch/` holds the two report tests, and rules that end with `denyAll()`. The reading is the day's (week 4, day 4).

## Each choice, and its reason

| Choice | Reason | The reading |
|---|---|---|
| Two rules with a role, then `.anyRequest().authenticated()` | only two rows say no to a worker; the last line covers every other request | § Turn a role into a rule |
| `HttpMethod.POST` in the penalty rule | the table speaks of recording a penalty, and of nothing else at that address | § Turn a role into a rule |
| `/api/reports/**`, not the one report | the next report is limited too, before anybody thinks of it | § Turn a role into a rule |
| Three tests of one request | a refusal shows that the door is locked, and the supervisor's test shows that the key fits | § Test the refusals |
| `ROLE_WORKER` in a test, `"SUPERVISOR"` in a rule | `hasRole` adds `ROLE_` by itself | § Turn a role into a rule |

## What the steps show

Run on 2026-12-23 on the writer's machine, with Java 21 and PostgreSQL 15 in a container.

| Step | What was done | What was printed |
|---|---|---|
| 2 | the report as nobody, as robin, as dana | `401`, `403`, `200` with three offices |
| 3 | the three tests | `Tests run: 3, Failures: 0` |
| 4 | everybody let in | `Tests run: 3, Failures: 2`: `expected:<401> but was:<201>` and `expected:<403> but was:<201>` |
| Finished early, 1 | the report's rule taken out | only the worker's test fails: `expected:<403> but was:<200>` |
| Finished early, 2 | `denyAll()` in place of the last line | the three tests stay green, although robin can't list the cases any more |
| Finished early, 3 | all tests, with the rules in | `Tests run: 30, Failures: 10`, each with a `401` |

## What the check said

| Work handed in | The check |
|---|---|
| the starter | `Not yet: 3 left.` |
| the answer; a second right answer; the stretch | `Done:` |
| the report left open to workers; opening a case kept from workers; the general rule first; no test for nobody; a worker's test with nobody signed in, or with another role's name; tests that pass when nobody is let in | `Not yet: 1 left.`, each with a line of its own |

A rule and tests for `/api/last-days/**` may stay.

## The debrief questions

1. A rule that lets nobody in, not even a supervisor, or a role that is written wrongly in the rule.
2. That a real token is taken, and that the service reads the role from it.
3. Only a supervisor, because the rule ends with `/**`. None of the three tests would notice: they ask for a penalty only. The report tests of "Finished early?" ask for the other report.
