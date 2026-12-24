# Week 4, day 5: lines for the "Your turn" slides

You type these with your trainer. Today you work in the exercise's folder from the start, so the three programs are started once.

- Before the first talk: [start the three programs](#start-the-three-programs)
- During the first talk: [a test that answers for the service](#51-answer-in-place-of-the-service) and [read a trace](#read-a-trace)
- After the break: [deploy/](deploy/README.md), files that we read together. You open another folder for it: `week-04`
- After that: [explain-your-code.md](explain-your-code.md)

## Start the three programs

First stop whatever still runs, with **Ctrl+C**. In VS Code, open `week-04/day-05/exercise-01-break-it-on-purpose` with **File** > **Open Folder**. You need four terminals now, and a fifth in the exercise. Open each one with **+**. Leave the first three running.

**First terminal**, the sign-in server:

```sh
cd ../../sign-in
./mvnw spring-boot:run
```

You should see `Started SignInApplication`.

**Second terminal**, a new database and the service:

```sh
cd service
source ../../../../week-02/connect.sh
dropdb --if-exists casedesk
createdb casedesk
./mvnw spring-boot:run
```

You should see `Started CaseDeskApplication`.

**Third terminal**, the screen:

```sh
cd screen
npm run dev
```

You should see `VITE` and a link after `Local:`. Hold **Ctrl** and click the link. Sign in as `robin`, with the password `practice`. You should see 12 cases.

**Fourth terminal**, for the tests. All must pass before we break anything:

```sh
cd screen
npm run e2e
```

You should see `1 passed`.

## 5.1 Answer in place of the service

Your database is full of cases. What does the screen show when there are none? Don't empty the database. Let the test give the answer.

Make a new file, `screen/e2e/empty-list.spec.ts`:

```ts
import { expect, test } from '@playwright/test';
import { signIn } from './sign-in';

test('a desk without cases says so', async ({ page }) => {
  await page.route('**/api/cases', (route) =>
    route.fulfill({ status: 200, json: [] }));
  await signIn(page, 'robin');
  await expect(page.getByText('The desk has no cases.')).toBeVisible();
});
```

`status: 200` says that all went well, and `json: []` is an empty list. `page.route` comes before the sign-in, because the page asks for its list as soon as you are signed in. In the fourth terminal:

```sh
npm run e2e -- empty-list
```

What stands behind `--` goes on to the test program: here, run only the file with this name.

You should see `1 passed`. The service still runs, and nobody asked it.

## Read a trace

Now make the test fail. In the last line, change `has no cases` to `has 12 cases`, save, and run the same command again.

You should see `1 failed`. Read the lines that start `Locator:`, `Expected:` and `Timeout:`. Near the end, a line that starts `npx playwright show-trace` names a file `trace.zip`. That command needs a window, so use the one for the terminal. Copy the path of `trace.zip` from your own line. Put it in place of `<the path of trace.zip>`, without the `<` and the `>`:

```sh
npx playwright trace open <the path of trace.zip>
npx playwright trace actions
npx playwright trace requests
npx playwright trace close
```

You should see the test's steps, with a mark at the step that failed. In the list of requests, look for `cases`, at the end. It stands there two times. The first has `ERR`: React runs an effect twice while you develop, and the first call is stopped. The second has 200, and the word `fulfilled`: your test gave that answer. On some screens the first line says it too.

Put the right words back, save, and run the test once more. You should see `1 passed`. The file may stay.

## If you are stuck

- **`Port 5173 is already in use`** (or 8080, or 9000): one of the programs already runs in another terminal. Stop it there with **Ctrl+C**.
- **`Not yet: the packages of the week are not here`, or `vite: not found`**: in a terminal in the folder `week-04`, type `npm ci`.
- **`Executable doesn't exist`**: the browser for the tests is missing. In `week-04`, type `npx playwright install --only-shell chromium`.
- **`dropdb` says that the database is being accessed by other users**: another service still runs. Stop it first.
- **`Migration checksum mismatch`**: the database is not new. Stop the service, and do `dropdb` and `createdb` again.
- **The sign-in shows an error**: is the first terminal still running? After it was started again, close the browser tab and open the page again.
- **`ERR_CONNECTION_REFUSED`, or the test stops while it signs in**: one of the three programs does not run.
- **This folder is missing.** In the course folder, run `git pull --no-rebase --no-edit`. If it is still missing, run `git restore week-04/day-05/practice` there.
