# Exercise 1: A page for the case desk: the answer

Two files, in `finished/`. `commands.sh` puts them over the supplied start in a folder of its own and runs the check. `stretch/` holds both steps under "Finished early?".

## Each part, and why

| Part | Reason, in plain words |
|---|---|
| `for` and `id` with the same text | A click on the label lands in the field, and a screen reader says the label's words |
| `<th>` in the `thead` | A value means something only under its heading |
| `label { display: block; margin-top: 1rem; }` | The label takes its own line, closer to its own field than to the one above |
| `box-sizing: border-box` | The padding stays inside the field's width |
| `flex-wrap: wrap` with two starting widths | The table drops below when the two widths and the gap no longer fit. Here that is 48rem, and with the page's own padding a window of about 800 pixels |
| `.wide { overflow-x: auto; }` | A table can't be narrower than its words, so it slides and the page doesn't |
| `min-width: 0` on the list | Without it the table's part refuses to get narrower, and pushes the page sideways |

## What else the check accepts

- An `input` inside its `label`, with no `for`.
- A table laid out with grid and a media query, in place of flexbox.
- An amount with a dollar sign or a comma, such as `$2,400.00`, and a case number in a `<th scope="row">`.
- `overflow-x: scroll` in place of `auto`.

The check can't see a field that sticks out by a few pixels into the page's own padding. Look for that yourself, in step 4.

## What a wrong answer prints

Run on 2026-12-23 on the writer's machine. The supplied start prints `Not yet: 8 left.` Each row is the answer with one change.

| Change | The line starts |
|---|---|
| a placeholder in place of the label Issue | `Form: no input has a label "Issue" of its own.` |
| the label Issue without `for` | the same |
| a heading as `<td>` | `Table: each column needs a heading at its top, in a th.` |
| a case without its status | `Table: each case needs one row with its six values.` |
| no `display: flex` | `Layout: on a window 1200 pixels wide,` |
| `overflow-x: hidden` | `Layout: on a window 320 pixels wide,` |
