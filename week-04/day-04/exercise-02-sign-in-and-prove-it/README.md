# Exercise 2: Sign in, and prove that a case is kept

**Goal:** After this exercise, you can sign a person in from a React screen, send the token with each call, and write a browser test that fails when the service keeps nothing.

**Scenario:** Since this morning the service refuses everybody without a sign-in, and the desk's screen has no sign-in. So nobody can work. You give the screen its sign-in. Then you write one test that does what robin does: sign in, open a case, and find it again after a reload. The desk, its people and its data are made up.

**Where you work:** the folder `week-04/day-04/exercise-02-sign-in-and-prove-it` in the course folder, opened in VS Code with **File** > **Open Folder**. Every path below starts there. Commands go in VS Code terminals (**Terminal** > **New Terminal**). AI tools: none.

**Start from:** the supplied project: the service with the morning's rules, and yesterday's screen, both finished. Nothing in it is yours yet, and step 1 starts it.

**What you have:**

- `screen/src/main.tsx`: the library's `AuthProvider` stands around the screen. Two of its settings are empty.
- `screen/src/App.tsx`: the top of the page, and the desk. You add the sign-in here.
- `screen/src/CaseDesk.tsx`: the list and the form. It hands an empty text to both, where the token belongs. You change it in step 4.
- `screen/src/api.ts`: every call to the service goes through its `send`. `send` gets the token already, and does nothing with it yet. You add the header.
- `screen/src/CaseForm.tsx`: ready. It takes the token, and hands it to its call.
- `screen/e2e/sign-in.ts`: ready. `signIn(page, 'robin')` opens the screen and signs robin in.
- `screen/workstation.mjs`: ready. You don't change it.
- `check.mjs`: the check. It starts a screen of its own, and answers its calls in the service's place, so it leaves no case in your database. The sign-in server and the service must run all the same.

**What you need to know first:**

- `const auth = useAuth()` gives `auth.isLoading`, `auth.error`, `auth.user` and `auth.signinRedirect()`. `auth.user` is empty when nobody is signed in.
- `auth.user.profile.sub` is the person's name. `auth.user.access_token` is the token for the service.
- The token goes in a header: `` Authorization: `Bearer ${token}` ``. Between `Bearer` and the token is one space.
- `page.getByLabel('Issue')` finds a field, `page.getByRole('button', { name: 'Open case' })` a button, and `page.getByRole('table')` the list. `.fill('...')` types, and `.click()` clicks.
- `await expect(page.getByText('...')).toBeVisible()` waits until the text is there, for up to 5 seconds.
- `await page.reload()` loads the page again.

**Done when:** `node check.mjs` prints a line that starts `Done:`.

It looks for these:

- Somebody who is not signed in sees a button `Sign in`, and no cases.
- After the sign-in, the page says `Signed in as robin`, and shows the cases.
- The call for the list and the call that opens a case both carry the token.
- Your browser test opens a case and passes, the second time too. It fails when the service answers 201 and keeps nothing.

### Step 1. Start the three programs

Why: a sign-in passes through all of them.

If the practice's service or screen still runs, stop it with **Ctrl+C**. The sign-in server must run. If it does not, start it in a terminal of its own:

```sh
cd ../../sign-in
./mvnw spring-boot:run
```

Second terminal. Make a new, empty database, and start the service. Leave it running:

```sh
cd service
source ../../../../week-02/connect.sh
dropdb --if-exists casedesk
createdb casedesk
./mvnw spring-boot:run
```

You should see `Started CaseDeskApplication` near the end. Third terminal:

```sh
cd screen
npm run dev
```

Hold **Ctrl** and click the link after `Local:`. You should see the desk's page with `The cases could not be loaded.` Open your browser's tools with **F12**, choose **Network**, and reload. The last line `cases` has the status 401. React runs the first call twice while you develop, and stops one of them.

Fourth terminal, in the exercise folder:

```sh
node check.mjs
```

You should see `Not yet: 3 left.` The number can grow while you work, because the check looks further.

### Step 2. Fill in the two settings

Why: the sign-in server sends a browser back only to a screen and an address that it knows.

File: `screen/src/main.tsx`. Both values are in the sign-in server's own settings, outside this folder. In the fourth terminal, look for `client-id` and `redirect-uris`:

```sh
cat ../../sign-in/src/main/resources/application.yml
```

There, `${desk.screen-addresses[0]}` stands for the screen's address.

Don't write that address by hand. Build it from `here`, as the line with `authority` does, and end it with `/`. On a workstation your browser comes by another address.

You should see the same page as before. The settings are used in step 3, when somebody signs in.

### Step 3. Show the button, or the desk

Why: the desk belongs only to somebody who is signed in.

File: `screen/src/App.tsx`. Ask `useAuth()` for `auth`, and show under the top of the page what fits:

1. While the library is still finding out: a line of text with `role="status"`.
2. When the sign-in failed: a line with `role="alert"` and the reason, and the button of line 3 too.
3. When nobody is signed in: a button `Sign in`, which calls `auth.signinRedirect()`.
4. When somebody is: `Signed in as` and the name, and then `<CaseDesk />`.

Save. You should see only the button. Click it, and sign in as `robin` with the password `practice`. You should see `Signed in as robin`, and still `The cases could not be loaded.`

### Step 4. Send the token with each call

Why: the service knows nobody. Each request must say who asks.

1. In `App.tsx`, give the access token to `CaseDesk` as a prop, `token`.
2. In `CaseDesk.tsx`, take the prop. Hand it to `listCases` and to `<CaseForm>`, in place of the empty text. The effect uses the token now, so put it in the effect's square brackets.
3. In `api.ts`, add the header in `send`. The calls below it hand the token over already.

In the fourth terminal, `npm --prefix screen run check` finds typing mistakes, such as a prop with another name. It can't find an empty text that you left in `CaseDesk.tsx`.

You should see the list of cases. Open a case for return `R-1003`, with the issue `penalty query` and the balance `120.50`. It stands at the top of the list. Then find the token: in **Network**, click the last line `cases`, and look under **Headers** > **Request Headers**. On a workstation the header is called `X-Desk-Authorization` there, although your code says `Authorization`. A supplied file changes the name on the way, and back again.

### Step 5. Write the browser test

Why: every part has its tests. This one shows that the parts work together, for a person.

Make a new file, `screen/e2e/open-a-case.spec.ts`. It starts like this:

```ts
import { expect, test } from '@playwright/test';
import { signIn } from './sign-in';

test('a case that robin opens is still there after a reload', async ({ page }) => {
  // The desk takes one case for each return and issue, so each run needs an issue of its own.
  const issue = `test ${Date.now()}`;
});
```

Write the rest:

1. Sign robin in.
2. Wait for the list, as a person does before they type: say that `page.getByRole('table')` must be visible. A list that arrives late would take the place of your new case.
3. Fill in `Return number` with `R-1003`, `Issue` with `issue`, and `Balance due` with `120.50`. Press the button.
4. Say that the text of `issue` must be visible.
5. Reload, and say number 4 again.

In the fourth terminal:

```sh
npm --prefix screen run e2e
```

You should see `1 passed`. Run it once more: it must pass the second time too.

### Step 6. Check it

Why: a green test is worth something only if it can turn red. The check runs your test on a service that answers `201` and keeps nothing. If your test fails there, at the look after the reload, it proves that a case is kept.

In the exercise folder, with the sign-in server and the service running:

```sh
node check.mjs
```

You should see a line that starts `Done:` in less than a minute. After `Not yet:`, each line says what is missing. At the end, stop all three programs with **Ctrl+C**.

### If you are stuck

- **The sign-in page shows an error in place of two fields**: `client_id` or `redirect_uri` is not a value that the server knows. The last `/` counts.
- **You click Sign in, and nothing happens**: the sign-in server does not run. Look in its terminal, and then in the browser's **Console**.
- **You are signed in, and every call gets 401**: look at the request's header in **Network**. No such header: `send` does not add it. `Bearer ${token}` as it stands: you typed ordinary quotes, and it needs backquotes. `Bearer` with nothing after it: `CaseDesk.tsx` still hands over the empty text. `Bearer undefined`: the token got lost on its way through the props. If the token is there, the sign-in server was started again since. Close the tab, open the address in a new one, and sign in again.
- **`Port 8080 was already in use`**, or `Port 5173 is already in use`: a program from the practice or the morning still runs. Stop it there.
- **`Migration checksum mismatch`**: do `dropdb` and `createdb` from step 1 again.
- **The browser test fails in `sign-in.ts`**: it looks for the words `Signed in as robin`. Compare them with your page.
- **`strict mode violation`**: the test found two elements for one search. Look for the text that only your case has.
- **The test passes once, and then never again**: the issue is the same each time. Use the `issue` with `Date.now()`.
- **You can't see why the test fails**: open the picture `test-failed-1.png` under `screen/test-results`.
- **The check says that it needs a browser**: type the command it names, once.
- **You want to start again.** Stop the screen. In the exercise folder, run `python3 ../../../reset.py week-04/day-04/exercise-02-sign-in-and-prove-it`. It removes your changes.

### Finished early? Go further. Nothing here is checked

1. Make your own service forget, as the check does. In `service/src/main/java/casedesk/cases/JpaCaseStore.java`, in `open`, put this line above the one with `cases.save`:

   ```java
           if (true) return new CaseView(9001, newCase.returnNo(), newCase.issue(), "open", java.time.LocalDate.now(), newCase.balanceDue());
   ```

   Start the service again. At which line will your test stop? Run it. What does it say when you put `//` in front of the last two lines? Put everything back, start the service again, and run it once more.
2. Write a second browser test: robin types the balance `-1` and presses the button. The page must show its message at the field. Which sentence do you look for? Why does this test need no reload?
3. Add a button `Sign out`. Research `auth.removeUser()`. After a click, the page must show the button `Sign in` and no cases.

### Afterwards, together

1. In the practice, a test without a reload was green over a service that forgets everything. You could also look for the row with `psql`. What does the reload tell you that the row does not?
2. The morning's three tests and this one: which mistake would only this one notice?
3. The test signs in as robin. What does it not tell you about dana?
