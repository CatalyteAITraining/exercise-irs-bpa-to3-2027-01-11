# Exercise 2: Sign in, and prove that a case is kept: the answer

The answer is in `finished/screen/`: the two settings in `main.tsx`, the sign-in in `App.tsx`, the token through `CaseDesk.tsx`, the header in `api.ts`, and `e2e/open-a-case.spec.ts`. `commands.sh` puts them into a copy of the starter and runs the check; the sign-in server and the service must run. `stretch/` holds a test of a refused balance, and a button `Sign out`. `CaseForm.tsx` is as supplied. The reading is the day's (week 4, day 4).

## Each choice, and its reason

| Choice | Reason | The reading |
|---|---|---|
| `redirect_uri` is built from `here` | a learner's browser comes by another address on a workstation | § Give the browser one address |
| The desk only when `auth.user` is there and has not expired | an old sign-in in the tab would show a desk whose every call gets 401 | § Sign in from the screen |
| The token is a prop, and stands in the effect's square brackets | another person's sign-in must load the list again | § Sign in from the screen |
| The header is added in `send` | one place for every call, so none is forgotten | § Sign in from the screen |
| The wait for the table, before typing | a person waits for the list too, and a late list would take the new case's place | § Sign in once for a test |
| `Date.now()` in the issue | the desk takes one case for each return and issue, so a fixed issue passes once | § Sign in once for a test |
| The look for the case, and the same look after the reload | the first shows the screen's memory, the second the database | § Reload the page |

## What the steps show

Run on 2026-12-23 on the writer's machine, with Java 21, PostgreSQL 15 and Playwright's own Chromium.

| Step | What was done | What was printed |
|---|---|---|
| 5 | the test, twice | `1 passed`, `1 passed` |
| Finished early, 1 | the service keeps nothing | `1 failed`, `expect(locator).toBeVisible() failed`, at the last line |
| Finished early, 1 | the same, without the last two lines | `1 passed` |
| Finished early, 2 | the test of the balance `-1`, beside the first | `2 passed` |

The test waits for the list before it types. Without that wait, the first run after a service start sometimes failed: the list came after the new case and took its place. The check accepts a test without the wait, because its own list is quick. The screen has this small fault too: `load` puts the whole list in place of what is there.

## What the check said

| Work handed in | The check |
|---|---|
| the starter | `Not yet: 3 left.` |
| the answer; a second right answer; the stretch | `Done:` |
| a browser test without the reload; a browser test that works once; `localhost` written in the settings | `Not yet: 1 left.` |
| no token when a case is opened; another screen's name; the list shown to everybody | `Not yet: 2 left.` |

## The debrief questions

1. That the service gives the case back and the screen shows it, so the whole way there and back works. The row alone shows only that it was written. Without the reload, the screen shows what the service answered, `201` and the case in it.
2. A call without its token, a token that the service does not take, or a name that differs between the screen and the service. In the morning's tests nobody uses the screen, and `jwt()` makes the token up.
3. Whether a supervisor may record a penalty with her real token. Opening a case needs only a sign-in, so no role is tested.
