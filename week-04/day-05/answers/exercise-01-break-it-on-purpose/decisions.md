# Exercise 1: Break it on purpose: the answer

`finished/` holds the new test, `screen/e2e/list-fails.spec.ts`, and the table with all five rows. `commands.sh` puts them over the supplied start in a folder of its own and runs the check. The sign-in server must run.

## What notices each break

Each break was made on 2026-12-23. The 31 Java tests were run with each of the four, and the browser test with breaks 2, 3 and 4. In step 2 the learners run only the browser tests, to save time.

| Break | Noticed by | Its message says |
|---|---|---|
| 3 a worker may record a penalty | `AccessTests.aWorkerIsRefused` | `Status expected:<403> but was:<201>` |
| 2 the service keeps nothing | the browser test, at its last line, after the reload | the case's words are not found |
| 4 the list's failure is lost | nothing, until the new test | the alert is not found |
| 1 the upper limit gone (Finished early) | `CaseApiTests.refusesABalanceAboveTheLimit` | `Status expected:<400> but was:<409>` |

## Why

- **Break 2:** the Java tests of a new case read the service's answer, and the answer is right. The browser test loads the page again, so it asks for the list a second time.
- **Break 4:** no Java test sees the screen, and in the browser test the list always arrives. The place that nobody walks through is a failed list.
- **Break 1:** the rule stands in three places. With the service's rule gone, the database still refuses the case, with its own status. That is why the message says 409 and not 201.
- **`page.route` before the sign-in:** the page asks for its list as soon as somebody is signed in. A rule that comes later comes too late.
- **Two things to look for,** the alert and the button: with only the alert, a sign-in that failed could also satisfy the test, because `App.tsx` shows that failure as an alert too. `signIn` waits for `Signed in as robin` first, so here one is enough. Both are what the person needs.

## What else the check accepts

- `route.abort()` in place of the status 500: no answer at all is a failure too.
- The words of the message in place of the role.
- The new test in the same file as another test.
- Row 1 empty.

## What a wrong answer prints

Run on 2026-12-23 on the writer's machine. The supplied start prints `Not yet: 2 left.` Each row is the answer with one change.

| Change | The line starts |
|---|---|
| a new test that looks at nothing, or waits for the heading | `Your new test: with break 4 in the screen, every browser test still passes.` |
| only this morning's test of the empty list | the same |
| `page.route` after the sign-in | `Browser tests: with nothing broken, one fails.` |
| no new test | `Your new test: there is no new file in screen/e2e` |
| a row not written | `what-noticed.md has 3 full rows of 4` |
| a supplied file changed | `Not as it was supplied:` and the file's name |
| break 4 still there | `Something is still broken.` |
| the sign-in server stopped | `The sign-in server does not answer.` |
