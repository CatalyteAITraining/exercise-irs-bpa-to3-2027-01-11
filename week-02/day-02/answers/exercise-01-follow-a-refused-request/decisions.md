# Exercise 1: Follow a refused request: the answer

The answer is one file, `trace.md`. `commands.sh` puts it over the supplied start in a temporary folder and runs the check. Each quote below is from the day's reading (week 2, day 2), with its section.

## Each part, and why

| Part | Reason, in plain words | The reading's line |
|---|---|---|
| Step 1, the drawing | Three tiers; the three layers sit inside one of them | "the layers all sit inside one tier, the application server" (§ Divide the server's code into layers) |
| Step 2, nine lines | Each layer calls only the one below, so the way back passes the same places | "Each layer calls only the one below." (§ Divide the server's code into layers) |
| Step 3, the request | `POST` sends something to be handled; the path names the case; a header says who is asking | "`POST` sends something to be handled" (§ Read the two messages) |
| Step 3, 404 | The path names case 9042, and there is none. Not 409: that needs a case whose state is in the way | "So ask first: does the thing exist? If it does not, 404." (§ Read the two messages) |
| Step 4, `Layer: service` | The repository reports that it found nothing. Whether a payment may go on without a case is the desk's rule | "The desk's rules, or a case's state? It belongs to the service." (§ Divide the server's code into layers) |
| Step 4, lines 7 and 8 | On line 3 the service does not know yet. On line 8 the controller turns the refusal into a code | "One layer decides to refuse." (same section) |
| Step 5 | The case must last; who is asking travels with each request; what is not sent stays in the browser | "ask who would miss it if the application server restarted" (§ Keep nothing between requests) |
| Step 6 | One gain and one cost, about payments | "remote calls are slow and are always at risk of failure" (§ Weigh a separate service) |

## What else the check accepts

- Any drawing that holds the six names. Any words after each place in the list, and `the` before a place.
- Other headers, in any order and any case. Any JSON body in the response that says what is wrong.
- `the service`, `the service layer` or `service`; a line number with words around it, such as `line 7, service`.
- 500 or 503 in "Finished early?".
- It cannot judge a reason. It asks for five words or more, and the recap does the rest.

## Each requirement, and the clause that checks it

| What the README asks | Clause of `Check.java` |
|---|---|
| Step 1: six names | the drawing's words |
| Step 2: nine lines, in order, each with what happens | the list's places against the one possible order; a line with nothing after its place |
| Step 3: both messages | method, path, header for who is asking, JSON header, blank line, body; code and its name |
| Step 4: layer, two lines, reason | `layer`: service, 7, 8, five words |
| Step 5: three places and reasons | `places` |
| Step 6: a gain and a cost, each with "payment" | the two sentences differ, and each uses the word |

## The answer set, with what the check printed

Run on 2026-12-22 on the writer's machine. The supplied start prints `Not yet: 6 left.` Each row below is the answer with one change.

| Change | Printed |
|---|---|
| no trace.md | `Not yet: there is no trace.md here. Run this check in the folder week-02/day-02/exercise-01-follow-a-refused-request, as: java Check.java. If you deleted the file, run this in the course folder: python3 reset.py week-02/day-02/exercise-01-follow-a-refused-request` |
| drawing without the repository | `Not yet: 1 left.` / `- Step 1: the drawing does not name: repository.` |
| list skips the repository on the way back | `Not yet: 1 left.` / `- Step 2: line 6 is service. Each place calls only the one below it, and the answer comes back the same way. Which place is next after line 5?` |
| list ends at the controller | `Not yet: 1 left.` / `- Step 2: the list has 8 lines. It has nine: down to the database, and back to the browser.` |
| a line with a place and nothing after it | `Not yet: 1 left.` / `- Step 2: line 4 (repository) does not say what happens there.` |
| GET in place of POST | `Not yet: 1 left.` / `- Step 3: the request: the method is GET. Which method records a payment? See exchanges/2-record-a-payment.txt.` |
| case 1042 in the path | `Not yet: 1 left.` / `- Step 3: the request: the path is /cases/1042/payments. It should name case 9042 and its payments, in the form of exchanges/2-record-a-payment.txt.` |
| no Authorization header | `Not yet: 1 left.` / `- Step 3: the request: no header says who is asking. See the third line of each request in exchanges/.` |
| no blank line in the request | `Not yet: 1 left.` / `- Step 3: the request: there is no body after a blank line.` |
| amount as a bare number | `Not yet: 1 left.` / `- Step 3: the request: the body should be the amount 250.00, in the form of exchanges/2-record-a-payment.txt.` |
| 400 | `Not yet: 1 left.` / `- Step 3: the response: the code is 400, but this request can be read: its form is right. What is wrong?` |
| 409 | `Not yet: 1 left.` / `- Step 3: the response: the code is 409. Ask first: does the thing the path names exist?` |
| 500 | `Not yet: 1 left.` / `- Step 3: the response: the code is 500, which says that the server is at fault. Is it?` |
| 200 with an error body | `Not yet: 1 left.` / `- Step 3: the response: the code is 200, which says that it went well.` |
| 404 with the wrong name | `Not yet: 1 left.` / `- Step 3: the response: write the code's name after 404. The README's list and today's slides have it.` |
| Layer: controller | `Not yet: 1 left.` / `- Step 4: the controller checks the request's form, and this request's form is right. Who decides after that?` |
| Layer: repository | `Not yet: 1 left.` / `- Step 4: the repository fetches rows and reports what it found. Who decides what finding nothing means?` |
| Layer: database | `Not yet: 1 left.` / `- Step 4: "database" is not one of the three layers. Write one: controller, service or repository.` |
| Layer: the service layer (accepted) | `Done: the parts, their order and both messages are in place. Keep trace.md for the recap.` / `Finished early: 500 fits, and your reason is there for the recap.` |
| Decided on line 3 | `Not yet: 1 left.` / `- Step 4: line 3 of the list is not where it decides. What must have come back before it can?` |
| Decided on line left blank | `Not yet: 1 left.` / `- Step 4: write one line number of your step 2 list after "Decided on line:".` |
| Decided on "line 7, service" (accepted) | `Done: the parts, their order and both messages are in place. Keep trace.md for the recap.` / `Finished early: 500 fits, and your reason is there for the recap.` |
| status code written on line 7 | `Not yet: 1 left.` / `- Step 4: line 7 of the list is not where the status code is written. Which layer knows HTTP?` |
| no reason for the layer | `Not yet: 1 left.` / `- Step 4: write a sentence after Because: that says what this layer knows.` |
| who is asking: the server's memory | `Not yet: 1 left.` / `- Step 5: "Who is asking:" is not kept in the application server's memory. HTTP is stateless: where does the server find it, each time?` |
| half-typed amount: the database | `Not yet: 1 left.` / `- Step 5: "A half-typed amount:" is not kept in the database. Nothing has been sent yet. Who knows about it?` |
| a place with no reason | `Not yet: 1 left.` / `- Step 5: "The case:" has a place and no reason. Write because, then why.` |
| cost does not mention payments | `Not yet: 1 left.` / `- Step 6: the sentence after Cost: does not use the word "payment". Say it about this desk.` |
| gain copied into cost | `Not yet: 1 left.` / `- Step 6: the gain and the cost are the same sentence.` |
| stretch left blank | `Done: the parts, their order and both messages are in place. Keep trace.md for the recap.` / `The "Finished early?" part is not started. It is optional.` |
| stretch: 404 | `Done: the parts, their order and both messages are in place. Keep trace.md for the recap.` / `Finished early: 404 is not it. The request is fine, and the server cannot answer it. Which class says that?` |
| stretch: 503 | `Done: the parts, their order and both messages are in place. Keep trace.md for the recap.` / `Finished early: 503 fits, and your reason is there for the recap.` |
| Windows line ends | `Done: the parts, their order and both messages are in place. Keep trace.md for the recap.` / `Finished early: 500 fits, and your reason is there for the recap.` |
| bold labels, places without "the" | `Done: the parts, their order and both messages are in place. Keep trace.md for the recap.` / `Finished early: 500 fits, and your reason is there for the recap.` |

## Trainer gaps

- Not run on a course workstation yet. The exercise needs only `java`.
