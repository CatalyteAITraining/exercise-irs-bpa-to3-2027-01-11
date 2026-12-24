# Week 5, day 1: lines for the "Your turn" slides

You type these with your trainer. The practice is a small service in which the desk orders its office supplies. Neither exercise uses it, so what you change here may stay. In VS Code, open the folder `week-05/day-01` with **File** > **Open Folder**.

If you see `Could not find a valid Docker environment`, containers do not run on your workstation. Type this once in each new terminal, in the folder `practice/service`, and run the test again:

```sh
source ../../../../week-03/day-04/ordinary-database.sh
```

# Morning

Open a new terminal (**Terminal** > **New Terminal**):

```sh
cd practice/service
```

## Test a limit

An order may cost 50.00. A cent more, and a supervisor must sign it. In `src/test/java/supplies/SignatureRuleTests.java`, write this test in place of the comment:

```java
    @ParameterizedTest
    @CsvSource({"3.75, false", "50.00, false", "50.01, true"})
    void anOrderOverFiftyDollarsNeedsASignature(BigDecimal amount, boolean needsSignature) {
        assertEquals(needsSignature, rule.needsSignature(amount));
    }
```

```sh
./mvnw -q test -Dtest=SignatureRuleTests
```

With `-q`, Maven prints nothing when all is well. You should see an empty line, or nothing at all.

## Break the rule on purpose

In `src/main/java/supplies/SignatureRule.java`, change `> 0` to `>= 0`. Which of the three rows will notice? Write it down, and run the same command.

You should see `Failures: 1`, and this line:

```text
SignatureRuleTests.anOrderOverFiftyDollarsNeedsASignature:18 expected: <false> but was: <true>
```

Put the file back as Git has it, and look whether it is back:

```sh
git restore src/main/java/supplies/SignatureRule.java
git status --short .
```

You should see only your test, ` M src/test/java/supplies/SignatureRuleTests.java`. Run the test once more: nothing is printed.

## Place each fault at one level

In `practice/plan.md`, fill in the two empty columns of three rows. Ask for each fault: what is the lowest level that can see it?

## Look at what was saved

In `src/test/java/supplies/OrderApiTests.java`, write this test under the comment that starts `Morning`:

```java
    @Test
    void aSupervisorSignsAnOrderAndTheRowSaysSo() throws Exception {
        mvc.perform(post("/api/orders/3/signature")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_SUPERVISOR"))))
                .andExpect(status().isOk());

        assertEquals("signed", jdbc.sql("SELECT status FROM supply_order WHERE order_id = 3").query(String.class).single());
    }
```

`query(String.class).single()` gives the one value that the statement finds, as text.

```sh
./mvnw -q test -Dtest=OrderApiTests
```

You should see the service's log, and no line with `ERROR`. Now let the service forget. In `src/main/java/supplies/OrderController.java`, put `//` in front of `orders.sign(orderId);`. The answer is still 200. Does the test notice? Run it.

You should see this line near the end:

```text
OrderApiTests.aSupervisorSignsAnOrderAndTheRowSaysSo:44 expected: <signed> but was: <new>
```

Put the file back:

```sh
git restore src/main/java/supplies/OrderController.java
```

## Find one row in the browser

This page has a button `Sign` in each row. Make a new file, `practice/screen/e2e/sign-one-order.spec.ts`:

```ts
import { expect, test } from '@playwright/test';

test('the button signs one order', async ({ page }) => {
  await page.goto('/');
  const row = page.getByRole('row').filter({ hasText: 'office chair' });
  await row.getByRole('button', { name: 'Sign' }).click();
  await expect(row).toContainText('signed');
});
```

`filter({ hasText: ... })` keeps only the rows that hold this text. The button is then looked for in that row alone. In the terminal:

```sh
cd ../screen
npm run e2e
```

You should see `1 passed`. This test starts the page itself, so no other program must run.

Now look at your trainer's screen. Your trainer breaks the button: in `practice/screen/src/OrderTable.tsx`, `onClick={() => sign(order.orderId)}` is taken out. The test then says `1 failed`, and prints these two lines:

```text
Expected substring: "signed"
Received string:    "3office chairnewSign"
```

You can try it yourself later. `git restore src/OrderTable.tsx`, in the folder `screen`, puts the file back. For now, go back to the service's folder:

```sh
cd ../service
```

# Afternoon

First, in the window of exercise 1, stop the service and the screen with **Ctrl+C**, if they still run. Then open the folder `week-05/day-01` again, with **File** > **Open Folder**, and a new terminal, with **Terminal** > **New Terminal**.

The sign-in server must run. If its terminal is gone, start it again in a terminal of its own:

```sh
cd ../sign-in
./mvnw spring-boot:run
```

You should see `Started SignInApplication` near the end. In a second terminal, in the folder `week-05/day-01`, make an empty database and start the practice service:

```sh
cd practice/service
source ../../../../week-02/connect.sh
dropdb --if-exists practice
createdb practice
./mvnw spring-boot:run
```

You should see `Started SuppliesApplication`. Leave it running. In a third terminal, in the folder `week-05/day-01`:

```sh
cd practice/service
ROBIN=$(node ../../../sign-in/token.mjs robin)
```

## Ask for somebody else's order

Order 1 is robin's, and order 3 is dana's. Ask for both as robin:

```sh
curl -i http://localhost:8080/api/orders/1 -H "Authorization: Bearer $ROBIN"
curl -i http://localhost:8080/api/orders/3 -H "Authorization: Bearer $ROBIN"
```

You should see `200` twice, and `"orderedBy":"dana"` in the second answer. The token is good, and nobody asked whose order it is.

`person` is whoever the token names. In `src/main/java/supplies/OrderController.java`, in `find`, put these three lines above `return order;`:

```java
        if (!order.orderedBy().equals(person.getName())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
```

Stop the service in the second terminal with **Ctrl+C**, and start it again. Send both requests once more. You should see `200`, and then `403`.

## Put a quote into the search

Robin looks for an order by its item. `-G` puts the text into the address, and `--data-urlencode` writes spaces and quotes in the way that an address needs:

```sh
curl -i -G http://localhost:8080/api/orders -H "Authorization: Bearer $ROBIN" --data-urlencode "item=desk lamp"
```

You should see `200` and one order. Now type one quote:

```sh
curl -i -G http://localhost:8080/api/orders -H "Authorization: Bearer $ROBIN" --data-urlencode "item='"
```

You should see `500`. In the second terminal, the log says `bad SQL grammar`, and shows the whole statement. Open `src/main/java/supplies/OrderStore.java`, find the line that puts `item` into the statement, and write down what the database gets when somebody types this:

```sh
curl -i -G http://localhost:8080/api/orders -H "Authorization: Bearer $ROBIN" --data-urlencode "item=x' or 'a' = 'a"
```

Then send it. You should see `200` and all five orders, with dana's among them.

## Test what was typed

In `src/test/java/supplies/OrderApiTests.java`, write this test under the comment that starts `Afternoon`:

```java
    @Test
    void aQuoteInTheItemIsOnlyText() throws Exception {
        mvc.perform(get("/api/orders").param("item", "x' or 'a' = 'a")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_WORKER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }
```

`$` is the whole answer, and `$.length()` is the number of orders in it. The fault is still there, so this test must fail:

```sh
./mvnw -q test -Dtest=OrderApiTests
```

You should see this line near the end:

```text
OrderApiTests.aQuoteInTheItemIsOnlyText:53 JSON path "$.length()" expected:<0> but was:<5>
```

## Give the text to the database apart

In `OrderStore.java`, in `search`, change two places. The statement gets a name in place of the text, and the text goes beside it:

```java
                + " WHERE ordered_by = :person AND item = :item"
```

```java
                .param("person", person)
                .param("item", item)
```

Run the test again. You should see no line with `ERROR`. Start the service again, and send the last request and the one for the desk lamp. You should see `200` with `[]`, and then the desk lamp.

## Search for a part of the item

Robin wants to type `lamp`, or `LAMP`, and find the desk lamp. That is `LIKE`, with a `%` on each side. Your trainer first shows a way that does not work. Look only:

```java
                + " WHERE ordered_by = :person AND item LIKE '%:item%'"
```

A search for `lamp` then gives `200` with `[]`, and there is no error in the log. You can try it yourself later. Inside quotes, `:item` is not a name. It is ordinary text, and no item holds it. So the `%` belongs in the value. Now you type. Change the statement and the second `.param`:

```java
                + " WHERE ordered_by = :person AND item ILIKE :pattern"
```

```java
                .param("person", person)
                .param("pattern", "%" + item + "%")
```

`ILIKE` is PostgreSQL's `LIKE` that takes uppercase and lowercase letters as the same. The other way is `lower(item) LIKE lower(:pattern)`.

Start the service again, and ask for `LAMP`:

```sh
curl -i -G http://localhost:8080/api/orders -H "Authorization: Bearer $ROBIN" --data-urlencode "item=LAMP"
```

You should see the desk lamp.

Then stop the service in the second terminal with **Ctrl+C**, because the exercise uses the same port. Leave the sign-in server running.

## Name the class, and refuse a change

Open `practice/findings.md`. The ten categories of the OWASP Top 10 stand at its top. Fill in findings 1 and 2. Then read `practice/small-change.diff`, and fill in finding 3. A line that starts with `+` is new.

## If you are stuck

- **`Port 8080 was already in use`**: another service still runs. Stop it in its terminal with **Ctrl+C**.
- **`The sign-in server does not answer. Start it first.`**: the first terminal has stopped, or is still starting.
- **`401` for a token that was good**: the sign-in server was started again since, and has new keys. Type the line that starts with `ROBIN=` again.
- **`Cannot find package '@playwright/test'`**, or `playwright: not found`: in the folder `week-05`, type `npm ci`.
- **`git restore` says `did not match any file(s) known to git`**: the terminal is in another folder, or the name has a typing mistake.
- **You want to start again.** In the folder `practice`, type `python3 ../../../reset.py week-05/day-01/practice`. It removes your changes.
