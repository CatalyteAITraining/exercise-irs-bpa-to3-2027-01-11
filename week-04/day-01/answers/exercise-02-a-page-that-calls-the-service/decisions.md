# Exercise 2: A page that calls the service: the answer

One file, `finished/page/desk.js`. `commands.sh` puts it over the supplied start in a folder of its own and runs the check. `stretch/` holds both steps under "Finished early?".

## Each part, and why

| Part | Reason, in plain words |
|---|---|
| `cell.textContent = value` | An issue is text that somebody typed. With `innerHTML` a tag in it would run |
| `if (!response.ok) throw ...` | `fetch` does not count an answer such as 409 or 500 as a failure |
| `event.preventDefault()` first | After any error in the function, the browser would load the page again and the message would be gone |
| `message.textContent = ''` at the start | An old message must not stay beside a new success |
| `Number(...)` for the balance | A field's `value` is text, and the contract asks for a number |
| `list.prepend(rowFor(await response.json()))` | Only the service knows the number, the status and the date |

## What else the check accepts

- `then` and `catch` in place of `await`.
- A listener on the button's `click` in place of `submit`, although Enter in a field then needs a thought of its own.
- After a saved case, the whole list loaded again in place of one new row.
- `innerText`, and any words in the two messages.
- The balance sent as text. The service took `"120.50"` in our run, but the contract says a number.

## What a wrong answer prints

Run on 2026-12-23 on the writer's machine. The supplied start prints `Not yet: 5 left.` Each row is the answer with one change.

| Change | The lines start |
|---|---|
| `innerHTML` in place of `textContent` | `List: a case's words must show exactly as they were sent` and `New case: it must be in the list one time` |
| a row made from what was typed, and nothing sent | `Form: the button must send one POST` and `Failure: when a case can't be opened` |
| a 500 from the list is passed over in silence | `Failure: when the list can't be loaded` |
| no `preventDefault` | `Form: the button must send one POST` and `Failure: when a case can't be opened` |
| `append` in place of `prepend` | `New case: it must come first in the list.` |
| no `Content-Type` | `Form: what is sent must be JSON`, and both `New case:` lines |

## Against the real service

Run on 2026-12-23: 12 cases, from 1052 to 1041. The new case for `R-1005` got 1053. The same case again got 409, and nothing was added. After the service was stopped and started, the next case got 1055: the refused one had used up 1054.
