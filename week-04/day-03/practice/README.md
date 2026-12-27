# Week 4, day 3: lines for the "Your turn" slides

You type these with your trainer. The pages here are only for practice, and what you change in them may stay. In VS Code, open `week-04/day-03` with **File** > **Open Folder**. Then open a new terminal (**Terminal** > **New Terminal**):

```sh
cd practice/screen
npm run dev
```

You should see `VITE` and a line with `Local:` and a link. Leave it running. Hold **Ctrl** and click the link. A page with the heading `Call-back list` opens in your browser. After a change, save the file and look at that page again. If it has not changed, reload it.

To open the browser's tools, press **F12** in the page's tab, or right-click the page and choose **Inspect**.

# Morning

The page is in `practice/screen/index.html` and `practice/screen/src/CallBack.tsx`.

## Give an input its name

1. On the page, click the words `Phone number`. Nothing happens.
2. In the tools, open **Elements**. Click the small arrow at the top left of the tools, then click the first input on the page. Beside **Styles**, open the tab **Accessibility**. If you don't see it, click **»**. Read **Name** and **Role**. The role is `textbox`, and the name is empty.
3. In `CallBack.tsx`, tie the first label to its input. Leave `Best time` as it is:

```tsx
<label htmlFor="phone">Phone number</label>
```

Click the words again. You should see the cursor in the input, and in the tools the name `Phone number`.

Two more names cost one line each. The picture only decorates, so its text is empty. In `CallBack.tsx`:

```tsx
<img src="/phone.svg" alt="" />
```

In `index.html`, say the language of the page:

```html
<html lang="en">
```

## Put the mouse away

Click once on the heading of the page. Now use only the keyboard: **Tab** goes on, **Shift+Tab** goes back, **Enter** and **Space** press a button. Add a phone number to the list.

You can't. Write down where you got stuck. Then, in `CallBack.tsx`, use the element that was made for the job:

```tsx
<button type="button" onClick={add}>Add to the list</button>
```

Try again without the mouse. You should see your number under `To call`.

## Measure a contrast, and tie a message to its input

In **Elements**, choose the line `We call back on working days only.` In **Styles**, find its `color`, and click the small square beside it. Read **Contrast ratio**. You should see about 3. The line is normal text, so it needs 4.5.

In `practice/screen/src/styles.css`, change the color of `.hint` to `#595959`, and measure again. You should see about 7.

Now empty the input `Phone number`, and press the button. A message shows. Choose the input in **Elements**, and look at the **Accessibility** tab. Nothing there speaks of the message.

In `CallBack.tsx`, the input points at the message, and the message gets the name that the input uses. Read `? :` as *if* and *else*: if there is a message, its `id`, and if not, `undefined`, which leaves the attribute out. Read `&&` as *then show*. Change the two places:

```tsx
<input id="phone" value={phone} onChange={(event) => setPhone(event.target.value)}
  aria-describedby={message ? 'phone-error' : undefined} />
{message && <p id="phone-error" className="error">{message}</p>}
```

Press the button again with the input empty. You should see `Give a phone number.` as the input's **Description**.

## Run the scan

Open a second terminal with **+**. It needs no program running:

```sh
cd practice
node scan.mjs index.html
```

You should see `index.html: the scan finds 1 kind of fault.` and below it the piece of the page: `Here: <input id="time" value="">`. That is the label you left. Tie it to `time`, and run the scan again. You should see `0 kinds of fault`.

If you see more than one, each part of the report shows the line that it is about.

Then scan a page that you didn't change:

```sh
node scan.mjs two-boxes.html
```

You should see `0 kinds of fault`. Now open that page: in your browser's address, write `two-boxes.html` after the last `/`. Click its two boxes with the mouse. Then try them with the keyboard alone.

Stop `npm run dev` with **Ctrl+C** in the first terminal, because the exercise uses the same port.

# Afternoon

First stop whatever still runs, with **Ctrl+C**. The exercise had a folder of its own, so open `week-04/day-03` again with **File** > **Open Folder**. Then open a new terminal, and start the page:

```sh
cd practice/screen
npm run dev
```

Open the link, and write `afternoon.html` after the last `/` of the address. The page's parts are in `practice/screen/src`, in `OpenCases.tsx` and `QuickCase.tsx`.

## Say that a call failed, and stop a call

The service doesn't run yet. The page says `Counting the cases...`, and it would say so all day.

In `OpenCases.tsx`, change three places. The state gets a third word:

```tsx
const [state, setState] = useState<'loading' | 'failed' | 'ready'>('loading');
```

The `catch` sets it:

```tsx
} catch (error) {
  console.error(error);
  setState('failed');
}
```

And the state gets its place on the page, above the line that starts `{state === 'ready' &&`. In JSX, `&&` shows what stands after it only when what stands before it is true:

```tsx
{state === 'failed' && (
  <div role="alert">
    <p>The cases could not be counted.</p>
    <button type="button" onClick={() => load()}>Try again</button>
  </div>
)}
```

You should see `The cases could not be counted.` and the button. Now start the service, in a second terminal. Open it with **+**:

```sh
cd exercise-02-a-screen-that-tells-the-truth/service
source ../../../../week-02/connect.sh
./mvnw spring-boot:run
```

You should see `Started CaseDeskApplication`. Leave it running. On the page, press `Try again`. You should see `Open now:` and a number.

In the tools, open **Network**, and reload the page. You should see `cases` two times, because React runs an effect twice while you develop. Give the effect a way to stop its call. In `OpenCases.tsx`:

```tsx
useEffect(() => {
  const stop = new AbortController();
  load(stop.signal);
  return () => stop.abort();
}, []);
```

A call that you stopped yourself is not a failure, so the `catch` asks first:

```tsx
} catch (error) {
  if (signal?.aborted) return;
  console.error(error);
  setState('failed');
}
```

Reload. You should see `(canceled)` beside one of the two calls, and the number is still there.

## Keep what was typed

Stop the service with **Ctrl+C**, in the second terminal. On the page, type `missing signature` under `Issue` and `45.00` under `Balance`, and press `Open case`.

You should see `What you typed is still here.` Look at `Issue`. It is empty, so the message isn't true.

In `QuickCase.tsx`, take the line `setIssue('');` away from its place above `try`. Put it below the `await`, where only a good answer arrives:

```tsx
setIssue('');
setBalance('');
setDone('The case is open.');
```

Save the file, reload the page, and type the issue again. Press `Open case`. You should see the message, and your words are still there. Start the service again with `./mvnw spring-boot:run`, and press the button once more. You should see `The case is open.`

## An empty field is not zero

The page and the service still run. Type `wrong year` under `Issue`, leave `Balance` empty, and press `Open case`. You should see `The case is open.` Nobody typed a balance, and the desk has a case for 0: `Number('')` is 0.

In `QuickCase.tsx`, type these lines above `try`:

```tsx
if (!isAmount(balance)) {
  setFailure('Type the balance as a number, such as 1250.50.');
  return;
}
```

`!` means not, and `return` stops the save before anything is sent. Save the file. Type `late notice` under `Issue`, leave `Balance` empty, and press the button. You should see your message, and no new case. Try `ten`, then `45.00`. You should see `The case is open.` only for the last one.

This is what the two functions say:

| Somebody types | `Number(…)` gives | `isAmount(…)` says |
|---|---|---|
| `1250.50` | 1250.5 | true |
| nothing | 0 | false |
| `ten` | NaN, not a number | false |
| `-1` | -1 | false |
| `500000.01` | 500000.01 | true |

The last one is an amount. Whether the desk may take it is a second question, about the number.

## Go past the screen

Open a third terminal with **+**. No screen is used here:

```sh
cd practice
curl -i -H 'Content-Type: application/json' -d @large-case.json http://localhost:8080/api/cases
```

You should see `201` and `"balanceDue":500000.01`. The desk now has a case that is too large for it.

Write the limit into the service. In `exercise-02-a-screen-that-tells-the-truth/service/src/main/java/casedesk/cases/NewCase.java`, add `@DecimalMax("500000.00")` in front of `@Digits`, and its import among the others:

```java
import jakarta.validation.constraints.DecimalMax;
```

In the second terminal, stop the service and start it again. In the third, send the same request with the `curl` line above. You should see `400`, and `"fields":["balanceDue"]` at the end. This line may stay: it is a part of the exercise.

Now add a rule to a table. In the third terminal:

```sh
source ../../../week-02/connect.sh
psql -d casedesk
```

In `psql`, type these one at a time. The first rule is for a table of returns, and the oldest year in it is 2024:

```sql
ALTER TABLE tax_return ADD CONSTRAINT tax_return_year_known CHECK (tax_year >= 2025);
ALTER TABLE tax_return ADD CONSTRAINT tax_return_year_known CHECK (tax_year BETWEEN 2000 AND 2099);
\q
```

You should see an error first, with `is violated by some row`: PostgreSQL looks at the rows that are there already. Then you should see `ALTER TABLE`.

Last, stop the service and `npm run dev` with **Ctrl+C**. The exercise starts with an empty database, so the case above 500,000.00 goes away there.

# If you are stuck

- **`Port 5173 is already in use`, `Found another Vite dev process`, or `Port 8080 was already in use`**: a page or a service still runs in another terminal. Stop it there with **Ctrl+C**.
- **`Not yet: the packages of the week are not here`, or `vite: not found`**: in a terminal in the folder `week-04`, type `npm ci`.
- **The page is white**: read the terminal where `npm run dev` runs. It names the file and the line.
- **`database "casedesk" does not exist`**: in the second terminal, type `createdb casedesk`, and start the service again.
- **`Try again` does nothing**: the service is still starting. Wait for `Started CaseDeskApplication`.
- **You get `201` for the large case after you added the limit**: the service still runs your old code. Stop it and start it again.
- **`409` for the large case**: the desk has it already, and the limit is not there yet. Look at the line in `NewCase.java`, and start the service again.
- **`curl` says that it can't open or read `large-case.json`**: the terminal is in another folder. Type `cd practice` first.
