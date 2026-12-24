# Week 4, day 4: lines for the "Your turn" slides

You type these with your trainer. There is one small service for the morning, and a service with a screen for the afternoon. They keep a desk's notes. Neither exercise uses them, so what you change here may stay. In VS Code, open the folder `week-04/day-04` with **File** > **Open Folder**.

The sign-in server is for this class only. It knows two made-up people, `robin` and `dana`. Both have the password `practice`, and everybody can read it in the program. A real sign-in server never keeps a password like that.

# Morning

Two programs run, each in its own terminal. Open the first terminal (**Terminal** > **New Terminal**), and start the sign-in server. Leave it running all day:

```sh
cd ../sign-in
./mvnw spring-boot:run
```

You should see `Started SignInApplication` near the end. Open a second terminal with **+**, and start the service:

```sh
cd practice/morning
./mvnw spring-boot:run
```

You should see `Started NotesApplication`. Open a third terminal with **+**. You type the rest there:

```sh
cd practice/morning
```

## 4.1 Read a token

`token.mjs` signs in for you, as the screen will do this afternoon. With `read`, it shows what the token says:

```sh
node ../../../sign-in/token.mjs robin read
```

Write down three things: for whom the token was made (`aud`), which role it gives, and how long it lasts. `exp` minus `iat` is that time in seconds. Then do the same for `dana`. Which line about the person's rights is different?

Now see the token itself, as it travels:

```sh
node ../../../sign-in/token.mjs robin
```

You should see one long line with two dots in it.

## 4.1 Change a token

Put two tokens into two names. `NAME=$(command)` keeps what a command prints, and `$NAME` gives it back. The second token is robin's, with `WORKER` changed to `SUPERVISOR` inside it:

```sh
ROBIN=$(node ../../../sign-in/token.mjs robin)
CHANGED=$(node ../change-token.mjs)
```

Say first what each request gets: is it let in, or refused? Then send both. The token travels in the header `Authorization`, after the word `Bearer` and a space:

```sh
curl -i http://localhost:8080/api/notes -H "Authorization: Bearer $ROBIN"
curl -i http://localhost:8080/api/notes -H "Authorization: Bearer $CHANGED"
```

The first line of each answer has the status. You should see `200` and the notes, and then `401` with `Invalid signature` in a header.

## 4.2 Write a rule

First ask for a last day with no token at all:

```sh
curl -i http://localhost:8080/api/last-days/2026-04-15
```

You should see `200`. Anybody gets the answer. In `src/main/java/notes/AccessRules.java`, write these two lines in place of `.anyRequest().permitAll())`:

```java
                        .requestMatchers("/api/last-days/**").hasRole("SUPERVISOR")
                        .anyRequest().authenticated())
```

Stop the service in the second terminal with **Ctrl+C**, and start it again. In the third terminal, get dana's token too. Write down three statuses, and then send the three requests:

```sh
DANA=$(node ../../../sign-in/token.mjs dana)
curl -i http://localhost:8080/api/last-days/2026-04-15
curl -i http://localhost:8080/api/last-days/2026-04-15 -H "Authorization: Bearer $ROBIN"
curl -i http://localhost:8080/api/last-days/2026-04-15 -H "Authorization: Bearer $DANA"
```

You should see `401`, `403` and `200`. Now look in the second terminal. `The controller was called` stands there once since the start: the first two requests never got that far.

A rule can name the method too, and `*` stands for one part of the path. Write the first of the two rules like this:

```java
                        .requestMatchers(HttpMethod.GET, "/api/last-days/*").hasRole("SUPERVISOR")
```

`HttpMethod` needs an import. In this file it is there already: `import org.springframework.http.HttpMethod;`. Start the service again, and send robin's request once more. You should see `403`, as before.

## 4.2 Test the refusals

In `src/test/java/notes/AccessTests.java`, write three tests in place of the comment:

```java
    @Test
    void nobodySignedInIsRefused() throws Exception {
        mvc.perform(get("/api/last-days/2026-04-15"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void aWorkerIsRefused() throws Exception {
        mvc.perform(get("/api/last-days/2026-04-15")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_WORKER"))))
                .andExpect(status().isForbidden());
    }

    @Test
    void aSupervisorGetsTheLastDay() throws Exception {
        mvc.perform(get("/api/last-days/2026-04-15")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_SUPERVISOR"))))
                .andExpect(status().isOk());
    }
```

```sh
./mvnw test -Dtest=AccessTests
```

You should see `Tests run: 3, Failures: 0`. Now let everybody in: in `AccessRules.java`, put the one line `.anyRequest().permitAll())` back in place of both rules. Which tests will notice? Run the same command.

You should see `Tests run: 3, Failures: 2`. The test for the supervisor stays green, because a supervisor may still do it. Put your two rules back, and run once more.

Then stop the service in the second terminal with **Ctrl+C**, because the exercise uses the same port. The sign-in server may run on.

# Afternoon

Exercise 1 has its own folder open in VS Code. So first open the folder `week-04/day-04` again, with **File** > **Open Folder**, and then a new terminal, with **Terminal** > **New Terminal**. Three programs run now. If the sign-in server has stopped, start it as in the morning. In the second terminal, in the folder `week-04/day-04`:

```sh
cd practice/afternoon/service
./mvnw spring-boot:run
```

This is the morning's service with the rules in. In the third terminal, in the folder `week-04/day-04`:

```sh
cd practice/afternoon/screen
npm run dev
```

Hold **Ctrl** and click the link after `Local:`. You should see `The notes could not be loaded.` The service refuses a screen without a token. Open a fourth terminal with **+**, for the tests:

```sh
cd practice/afternoon/screen
```

All files below are in `practice/afternoon/screen`.

## 4.3 Sign in from the screen

In `src/main.tsx`, two settings are empty. Fill them in. The sign-in server allows exactly these values:

```tsx
      client_id="case-desk-screen"
      redirect_uri={`${here}/`}
```

`here` is the address at which your browser opened the screen. Then change `src/App.tsx`, so that it is this:

```tsx
import { useAuth } from 'react-oidc-context';
import NoteBoard from './NoteBoard';

export default function App() {
  const auth = useAuth();

  return (
    <main>
      <h1>Notes</h1>
      {auth.isLoading && <p role="status">Looking for your sign-in...</p>}
      {auth.error && <p role="alert">The sign-in failed: {auth.error.message}</p>}
      {!auth.isLoading && !auth.user && (
        <button type="button" onClick={() => auth.signinRedirect()}>Sign in</button>
      )}
      {auth.user && (
        <>
          <p>Signed in as {auth.user.profile.sub}</p>
          <NoteBoard token={auth.user.access_token} />
        </>
      )}
    </main>
  );
}
```

Save. You should see only a button. Click it, and sign in as `robin` with the password `practice`. You should see `Signed in as robin`, and still `The notes could not be loaded.`

## 4.3 Send the token

The screen has the token now, but the call does not carry it. In `src/api.ts`, change the line with `headers`:

```ts
    headers: { 'Content-Type': 'application/json', Authorization: `Bearer ${token}` },
```

Save. You should see two notes. Now find the token on its way. Open your browser's tools with **F12**, choose **Network**, and reload the page. Click a line `notes`, and look under **Headers** > **Request Headers**.

- When your screen's address starts with `http://localhost`, the header is called `Authorization`.
- On a workstation it is called `X-Desk-Authorization`, although your code says `Authorization`. A supplied file, `workstation.mjs`, changes the name on the way out, and changes it back before the service sees it.

To be `dana`, open the same address in a private window, and sign in there.

## 4.5 Let a test use the screen

Make a new file, `e2e/note.spec.ts`:

```ts
import { expect, test } from '@playwright/test';
import { signIn } from './sign-in';

test('a note that robin writes is kept', async ({ page }) => {
  const text = `Call back ${Date.now()}`;
  await signIn(page, 'robin');
  // A person waits for the list before they type. So does the test.
  await expect(page.getByText('The printer is out of paper.')).toBeVisible();
  await page.getByLabel('Note').fill(text);
  await page.getByRole('button', { name: 'Save note' }).click();
  await expect(page.getByText(text)).toBeVisible();
});
```

In the fourth terminal:

```sh
npm run e2e
```

You should see `1 passed`. The browser opened no window. Reload your own page: the test's note is there.

## 4.5 Read a failure

Let the test look for the wrong button: write `'Save notes'` in place of `'Save note'`, and run it. The step waits for a button that never comes, so this takes 20 seconds. You should see `Test timeout of 20000ms exceeded`, and the line of the click. Near the end stands the path of a picture, `test-failed-1.png`. Click it in the **Explorer**, under `test-results`: this is what the browser saw. Write the right name again, and see `1 passed`.

## 4.5 Lose the note

Now the service forgets what it is told. In `practice/afternoon/service/src/main/java/notes/NoteController.java`, put `//` in front of `notes.addFirst(note);`. Stop the service with **Ctrl+C**, and start it again. Does the test notice? Write down yes or no, and run it:

```sh
npm run e2e
```

You should see `1 passed`. The service answered `201`, and the screen shows what the answer said. Add two lines at the end of the test, before `});`:

```ts
  await page.reload();
  await expect(page.getByText(text)).toBeVisible();
```

Run it again. You should see `1 failed`, and the line of your last `expect`. Take the `//` away, start the service again, and see `1 passed`.

Stop the service and the screen with **Ctrl+C**, because the exercise uses the same ports. The sign-in server may run on.

## If you are stuck

- **`Port 8080 was already in use`**, or `Port 5173 is already in use`: another service or screen still runs. Stop it in its terminal with **Ctrl+C**.
- **`The sign-in server does not answer. Start it first.`**: the first terminal has stopped, or is still starting.
- **`401` for a token that was good**: the sign-in server was started again since, and has new keys. Get a new token. In the browser, close the tab and open the address in a new one, and sign in again.
- **`Cannot find module` and a path that ends in `token.mjs`**: the terminal is in another folder. The commands of the morning belong in `practice/morning`.
- **The sign-in page shows an error in place of two fields**: `client_id` or `redirect_uri` is not exactly as above. The last `/` counts.
- **`Not yet: the packages of the week are not here`**, or `vite: not found`: in the folder `week-04`, type `npm ci`.
- **You want to start again.** In the folder `practice`, type `python3 ../../../reset.py week-04/day-04/practice`. It removes your changes.
