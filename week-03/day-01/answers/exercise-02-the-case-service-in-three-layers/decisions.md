# Exercise 2: The case service in three layers: the answer

The answer is four new files, `CaseService.java`, `InMemoryCaseStore.java`, `CaseController.java` and `application-dev.yml`, and `notes.md`. `commands.sh` first shows that the service stops at its start without a store, then adds the rest and runs the check. `finished-early/` holds the four Java files of the first step under "Finished early?". Quotes are from `contract.md` and from the day's reading (week 3, day 1).

## Each choice, and why

| Choice | Reason, in plain words | Where it comes from |
|---|---|---|
| `CaseService` asks for `CaseStore`, not for `InMemoryCaseStore` | On Wednesday another store comes, and this class stays as it is | "Then the service is tied to that one store" (§ Say what a class needs in its constructor) |
| `orElseThrow` in the service | The desk's rule is: ask for a case that isn't there, and you get no case. The store only says that it found nothing | § Join a request to a method |
| The number, the status and the date in the store | The interface says so: the store gives them | the comment in `CaseStore`; "The desk gives the next number" (the contract) |
| One counter that starts at 1053 | The samples end at 1052, and the first new case is 1053 with or without them | "The first new case is 1053" (the contract) |
| `synchronized` on both methods | Every request shares the one store. Without it, two requests at the same moment could get the same number | "No two cases ever have the same number" (the contract) |
| `CaseDeskSettings` in the store's constructor | Spring fills it from the settings files, so the same code starts empty or with samples | § Keep settings outside the code |
| `@ResponseStatus(HttpStatus.CREATED)` on the method that opens | Without it the answer is 200 | "201" (the contract) |
| Two lines in `application-dev.yml` | A profile's file holds only what is different | § Change the settings for one start |

Right in other forms too: a path on the class with `@RequestMapping`; a `ConcurrentHashMap` with an `AtomicInteger` in place of `synchronized`; `@Component` in place of `@Repository`, though the right name tells a reader more.

## The five starts

| Start | Starts? | Case 1042 |
|---|---|---|
| 1, as supplied | yes | `404`: no method has this path |
| 2, the service and no store | no: `required a bean of type 'casedesk.cases.CaseStore' that could not be found` | |
| 3, with the store | yes | not asked; it would be `404`, there is no controller |
| 4, with the controller | yes | `404`: the desk has no such case |
| 5, with `dev` | yes | `200` |

## Which class holds what

| Line | Class | What would make it change |
|---|---|---|
| the number of a new case | the store | another way to keep the cases, such as a database that numbers them |
| the 201 | the controller | the contract with the callers |
| "there is no such case" | the service | a rule of the desk for cases it does not have |

Other reasons are good too. Hear them at the recap.

## "Finished early?"

1. All three classes get a method, and so does the interface `CaseStore`. With `dev`, `GET /api/cases?status=open` gives seven cases: 1042, 1044, 1045, 1046, 1049, 1050 and 1051.
2. `Parameter 0 of constructor in casedesk.cases.CaseService required a single bean, but 2 were found:`, then the names of both. Spring does not choose for you.

## "Afterwards, together"

1. Start 2 stops, and the line under `Description:` says why. For any other start that stopped, the same line names what was missing.
2. The status alone does not tell you. Ask for something that should work: open a case and look it up. In start 1, that fails as well.
3. Only the store. The controller and the service know only that something keeps cases.

## Each requirement, and the clause that checks it

| What the README asks | Clause of `Check.java` |
|---|---|
| Three classes, each asking for what it needs | the files are there; the constructor of `CaseService` names `CaseStore`, that of `CaseController` names `CaseService`; neither says `new` for one of them; the controller does not name the store, keeps no map, and throws nothing for a missing case |
| Spring connects them | the service starts, twice |
| A case that isn't there | 1042 without a profile and 9999 with `dev` give `404` |
| A case that is there | with `dev`, 1042 and 1052 give `200` and every one of their values. An empty service gives `404` for everything, so the check asks for these too |
| Open a case | three in a row, 1053 to 1055, and 1053 with `dev`: `201`, every value right, today's date, and each can be looked up afterwards |
| One request at a time in the store | a plain map needs `synchronized` twice; a `ConcurrentHashMap` passes without |
| `notes.md` | every line is filled; the number is in the store, the 201 in the controller, "no such case" in the service, each with a few words more; the type is `CaseStore`; the statuses are 404 and 200; the last line names `application-dev.yml`. A wrong expectation passes |

## The answer set, with what the check printed

Run on 2026-12-23 on the writer's machine, with Java 21 and Spring Boot 4.2.1. The supplied start prints `Not yet: 5 left.` Each row is the answer with one change.

| Change | Printed after the `Not yet:` line |
|---|---|
| The answer | `Done:` |
| No `@Repository` | The service stops at its start. Spring says: Parameter 0 of constructor in casedesk.cases.CaseService required a bean of type 'casedesk.cases.CaseStore' that could not be found. |
| No `@Service` | The service stops at its start. Spring says: Parameter 0 of constructor in casedesk.cases.CaseController required a bean of type 'casedesk.cases.CaseService' that could not be found. |
| No `@RestController` | Step 5: POST /api/cases answers 404, and the contract says 201.<br>Step 6: with the profile dev, GET /api/cases/1042 answers 404, and the contract says 200. Look at the annotations and the path in CaseController, at application-dev.yml, and at when the store takes the sample cases. |
| `@Component` on the store (works) | `Done:` |
| The service makes its store with `new` | Step 2: the constructor of CaseService does not ask for a CaseStore, the interface.<br>Step 2: CaseService says new InMemoryCaseStore. Let Spring make it and pass it in.<br>Step 3: without a profile, the service already holds case 1042. When does the store take the sample cases? |
| The service asks for `InMemoryCaseStore` | Step 2: the constructor of CaseService does not ask for a CaseStore, the interface. |
| The controller calls the store | Step 4: the constructor of CaseController does not ask for a CaseService.<br>Step 4: CaseController uses the store. Which class should it call?<br>Step 4: GET /api/cases/1042 without a profile answers 500, and the contract says 404.<br>Step 4: with the profile dev, GET /api/cases/9999 answers 500, and the contract says 404. |
| Sample cases always loaded | Step 3: without a profile, the service already holds case 1042. When does the store take the sample cases? |
| Sample cases never loaded | Step 6: with the profile dev, GET /api/cases/1042 answers 404, and the contract says 200. Look at the annotations and the path in CaseController, at application-dev.yml, and at when the store takes the sample cases. |
| Numbers start at 1 | Step 5: a new case is not as the contract says: caseId is 1, and should be 1053. |
| The number does not go up | Step 5: a new case is not as the contract says: caseId is 1053, and should be 1054. |
| The new case is not kept | Step 5: case 1053 was opened, and then GET /api/cases/1053 answers 404. |
| The caller's words in the wrong order | Step 5: a new case is not as the contract says: returnNo is math error, and should be R-1006. |
| Status `OPEN` | Step 5: a new case is not as the contract says: status is OPEN, and should be open. |
| No date | Step 5: a new case is not as the contract says: openedOn is null, and should be 2026-12-23. |
| POST answers 200 | Step 5: POST /api/cases answers 200, and the contract says 201. |
| No `@RequestBody` | Step 5: a new case is not as the contract says: returnNo is null, and should be R-1006. |
| `orElse(null)` for a missing case | Step 2: GET /api/cases/1042 without a profile answers 200 with nothing in it. What does CaseService do when the store finds no case?<br>Step 4: with the profile dev, GET /api/cases/9999 answers 200, and the contract says 404. |
| Another exception for a missing case | Step 4: GET /api/cases/1042 without a profile answers 500, and the contract says 404.<br>Step 4: with the profile dev, GET /api/cases/9999 answers 500, and the contract says 404. |
| Path `/api/case/{caseId}` | Step 5: case 1053 was opened, and then GET /api/cases/1053 answers 404.<br>Step 6: with the profile dev, GET /api/cases/1042 answers 404, and the contract says 200. Look at the annotations and the path in CaseController, at application-dev.yml, and at when the store takes the sample cases. |
| Path on the class, the rest on the methods (right) | `Done:` |
| `application-dev.yml` with the setting at the margin | Step 6: with the profile dev, GET /api/cases/1042 answers 404, and the contract says 200. Look at the annotations and the path in CaseController, at application-dev.yml, and at when the store takes the sample cases. |
| `application-dev.yml` with a tab | Step 6: with the profile dev, the service stops at its start. Start it yourself, and read its last lines. |
| `application.yml` changed, and an empty file for dev | Step 3: without a profile, the service already holds case 1042. When does the store take the sample cases? |
| A missing import | Your service does not build yet. The first error: casedesk/cases/CaseController.java:[21,27] cannot find symbol (class PathVariable) |
| A `HashMap` and no `synchronized` | Step 3: two requests can be in the store at the same moment. Write synchronized after public on each of its methods. |
| Two stores | The service stops at its start. Spring says: Parameter 0 of constructor in casedesk.cases.CaseService required a single bean, but 2 were found: |
| Notes: another type | Step 2, notes.md: this is not the type that Spring could not find. In the line under Description:, it stands after "a bean of type". |
| Notes: 200 in start 4 | Step 4, notes.md: for case 1042 in start 4, a right service answers another status. Ask it again. |
| Notes: the wrong file | Step 6, notes.md: the last line does not name the file that made the difference. |
| Notes under the labels (right) | `Done:` |
| No `@PathVariable` | Step 4: GET /api/cases/1042 without a profile answers 500, and the contract says 404.<br>Step 5: case 1053 was opened, and then GET /api/cases/1053 answers 500.<br>Step 6: with the profile dev, GET /api/cases/1042 answers 500, and the contract says 200. Look at the annotations and the path in CaseController, at application-dev.yml, and at when the store takes the sample cases. |
| The number is 1053 and the number of cases | Step 5: with the profile dev, a new case is not as the contract says: caseId is 1065, and should be 1053. |
| The number is 1053, then always 1054 | Step 5: a new case is not as the contract says: caseId is 1054, and should be 1055. |
| The controller throws for a missing case | Step 4: CaseController does work of its own on cases. Which class should keep them, and which should say that there is no such case?<br>Step 5: case 1053 was opened, and then GET /api/cases/1053 answers 404. |
| The controller keeps a map | Step 4: CaseController does work of its own on cases. Which class should keep them, and which should say that there is no such case? |
| `ConcurrentHashMap` and `AtomicInteger`, no `synchronized` (right) | `Done:` |
| Notes: the number is given by the service | Step 5, notes.md: in the answer, another class holds what this line asks for: "The class that gives a new case its number, and what would make that line change". Find it in your code. |
| Notes: a class and no reason | Step 5, notes.md: you named the class. Say too what would make the line change: "The class that answers 201, and what would make that line change". |
| The check run in another folder | Not yet: run this check in the exercise folder, week-03/day-01/exercise-02-the-case-service-in-three-layers, as: java Check.java |

What it cannot see: whether a reason is a good one, whether an expectation was written before the start, and a rule in the wrong class that still gives the right answer. Look at these as you walk round.
