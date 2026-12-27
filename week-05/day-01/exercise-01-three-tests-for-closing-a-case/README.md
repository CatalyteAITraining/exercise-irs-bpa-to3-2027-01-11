# Exercise 1: Three tests for closing a case

**Goal:** After this exercise, you can place a test at the lowest level that sees the fault, and show that it fails when the code is wrong.

**Scenario:** The head of the desk asked for a button that closes a case. The team built it, and it works. It has one test, for a worker who may not close a case. Everything else could break tomorrow, and nobody would notice. You plan three tests, one at each level, and write them. The desk, its people and its data are made up.

**Where you work:** the folder `week-05/day-01/exercise-01-three-tests-for-closing-a-case` in the course folder, opened in VS Code with **File** > **Open Folder**. Every path below starts there. Commands go in VS Code terminals (**Terminal** > **New Terminal**). AI tools: none.

**Start from:** the supplied project, a service and a screen that can close a case. The code is right. You break it on purpose, one line at a time, and put it back each time.

**What you have:**

- `change-request.md`: what the desk asked for, and where each part of it is built.
- `test-plan.md`: the plan. One row is filled in, and three are yours.
- `service/src/test/java/casedesk/closing/ClosingRuleTests.java` and `ClosingApiTests.java`, beside it: two test classes with their imports, and no test in them.
- `screen/e2e/open-a-case.spec.ts`: last week's browser test, a model for yours.
- `check.mjs`: the check. It breaks the code in the same three ways, in a copy, and looks whether your tests notice.

**What you need to know first:**

- `rule.mayClose(new BigDecimal("4.00"))` says `true` or `false`.
- `POST /api/cases/1050/closing` closes case 1050. Only a supervisor may send it.
- `jdbc.sql("SELECT ...").query(String.class).single()` gives the one value that the statement finds. The table is `tax_case`, with the columns `case_id` and `status`.
- `page.getByRole('row').filter({ hasText: issue })` finds the row that holds this text.
- `git restore <file>` puts a file back as Git has it. It also removes your own changes in that file.

**Done when:** `node check.mjs` prints a line that starts `Done:`.

It looks for these:

- `test-plan.md` has three rows of your own, one each at the levels `rule`, `request` and `browser`. Every column is full. The last one says in four words or more how you broke the code, and holds the line that said why the test failed.
- `ClosingRuleTests` starts no Spring. It fails when the limit moves by a cent, in either direction.
- `ClosingApiTests` looks at what was saved, and not only at the answer.
- Your browser test clicks `Close`, and looks again after a reload.
- The supplied code is back as it was.

### Step 1. Read what was built, and plan three tests

Why: a plan shows you a fault that two tests look for, and one that nobody looks for.

Read `change-request.md`, and then open `ClosingRule.java`, `close` in `JpaCaseStore.java`, and `CaseRow.tsx`. The table in `change-request.md` says where they are.

File: `test-plan.md`. Fill in the first two columns of three rows. For each level, write one thing that could go wrong there, and that no lower level can see. Ask yourself:

- What could be wrong in a single amount?
- What could be wrong although the service answers `200`?
- What could be wrong although every test of the service passes?

You should see one row each for `rule`, `request` and `browser`. The other two columns come later.

### Step 2. Test the rule alone

Why: this test needs no database and no Spring, so it can try many amounts very quickly.

File: `ClosingRuleTests.java`. The imports are there. Write one test in place of the comment. It has a row for the limit itself, and one for a cent more. In a terminal:

```sh
cd service
./mvnw -q test -Dtest=ClosingRuleTests
```

You should see no `ERROR`. Now break the rule: in `ClosingRule.java`, change the comparison so that the limit moves by a cent. Run the test again. You should see `Failures: 1`, and below it a line with `expected:` and `but was:`.

Put the file back, and fill in the row of your plan. For the third column, write the class and the method. For the last one, write what you changed, and copy the line.

```sh
git restore src/main/java/casedesk/closing/ClosingRule.java
```

### Step 3. Test a request, and look at what was saved

Why: an answer of `200` says what the service thinks it did. The row says what it did.

File: `ClosingApiTests.java`. The imports are there. Write one test in place of the comment:

1. A supervisor closes case 1050, and the answer is `200`.
2. The row of case 1050 has the status `closed`.

This test needs a database. If containers do not run on your workstation, first type `source ../../../../week-03/day-04/ordinary-database.sh` in this same terminal, in `service`.

```sh
./mvnw -q test -Dtest=ClosingApiTests
```

You should see the service's log and no `ERROR`. Now make the service forget: in `close` in `JpaCaseStore.java`, put `//` in front of the line that saves the case. Run the test again. You should see `Failures: 1`, with `closed` expected. Fill in the row of your plan as in step 2, and put the file back:

```sh
git restore src/main/java/casedesk/cases/JpaCaseStore.java
```

### Step 4. Start the three programs

Why: the browser test does what Dana does, so everything must run.

If the sign-in server does not run, start it in a terminal of its own, from the exercise folder:

```sh
cd ../../sign-in
./mvnw spring-boot:run
```

In the terminal where you are, in `service`, make a new, empty database and start the service. Leave it running:

```sh
source ../../../../week-02/connect.sh
dropdb --if-exists casedesk
createdb casedesk
./mvnw spring-boot:run
```

You should see `Started CaseDeskApplication` near the end. In a third terminal:

```sh
cd screen
npm run dev
```

You should see `VITE` and a line with `Local:`. Leave it running. You need not open the page: your test opens it, as Dana.

### Step 5. Write the browser test

Why: only a browser finds out whether the button does anything.

Make a new file, `screen/e2e/close-a-case.spec.ts`. It starts like this:

```ts
import { expect, test } from '@playwright/test';
import { signIn } from './sign-in';

test('a case that dana closes is still closed after a reload', async ({ page }) => {
  // The test opens a case of its own, because a case can be closed only once.
  const issue = `test ${Date.now()}`;
  await signIn(page, 'dana');
  await expect(page.getByRole('table')).toBeVisible();
  await page.getByLabel('Return number').fill('R-1003');
  await page.getByLabel('Issue').fill(issue);
  await page.getByLabel('Balance due').fill('0');
  await page.getByRole('button', { name: 'Open case' }).click();

});
```

Write the rest:

1. Find the row that holds `issue`, and click `Close` in this row.
2. Say that the row must hold the text `closed`.
3. Reload the page, and say number 2 again.

In a fourth terminal, in the exercise folder:

```sh
npm --prefix screen run e2e -- close-a-case
```

You should see `1 passed`. Now break the button: in `CaseRow.tsx`, take out `onClick={() => onClose(deskCase.caseId)}`, and run the test again. You should see `1 failed`, with `Expected substring:` and `Received string:`. Fill in the row of your plan as in step 2, with the line `Expected substring:`, and put the file back:

```sh
git restore screen/src/CaseRow.tsx
```

### Step 6. Check it

Why: the check breaks the code in all three ways, and each of your tests must notice its own.

In the exercise folder, with the sign-in server running. If containers do not run on your workstation, and this is a new terminal, type `source ../../../week-03/day-04/ordinary-database.sh` first:

```sh
node check.mjs
```

You should see a line that starts `Done:` in less than a minute. After `Not yet:`, each line says what is missing. At the end, stop the service and the screen with **Ctrl+C**. Leave the sign-in server running: you need it this afternoon.

### If you are stuck

- **`Could not find a valid Docker environment`**: containers do not run on your workstation. In the terminal that shows it, in the folder `service`, type `source ../../../../week-03/day-04/ordinary-database.sh`. Then run the test or the check again there. For the check, go back with `cd ..` first. The setting lasts for one terminal, so type the line once in each new one.
- **No `ERROR`, and you doubt that your test ran**: a method without `@Test` or `@ParameterizedTest` is not run, and Maven says nothing about it. Leave out `-q`, and look for `Tests run:`.
- **The rule test passes although you broke the rule**: your rows are too far from the limit. Try the amount that the change request names.
- **Your request test gets 403**: `jwt()` has no authority. A supervisor's is `ROLE_SUPERVISOR`. `AccessTests` shows how to give it.
- **`Port 8080 was already in use`**, or `Port 5173 is already in use`: another program still runs. Stop it in its terminal.
- **`Migration checksum mismatch`**, or `relation "tax_case" already exists`: do `dropdb` and `createdb` from step 4 again.
- **The browser test finds no button `Close`**: look for it in the row, with `row.getByRole(...)`. If the case owes more than nothing, or is closed, the desk may not close it.
- **`strict mode violation`**: the test found two elements for one search. Look inside the row of your own case.
- **`Not as it was supplied:`**: a file still holds your break. `git restore` and the file's name put it back.
- **You want to start again.** In the exercise folder, type `python3 ../../../reset.py week-05/day-01/exercise-01-three-tests-for-closing-a-case`. It removes your changes.

### Finished early? Go further. Nothing here is checked

1. The change request has a sentence about a case on hold. Case 1048 is on hold. At which level would you test it? Write the test, and break the code to see it fail.
2. A second click: what must the service answer when a supervisor closes a case that is closed already? Find the class that decides it, and write the test.
3. Run all tests of the service with `./mvnw test`. Which class took the longest, and which the shortest? Look for `Time elapsed`.

### Afterwards, together

1. Imagine that the `onClick` is gone again. Which of your three tests notices, and which two stay green?
2. Could the browser test have tried 5.00 and 5.01 as well? What would it have cost?
3. Which fault in closing a case would none of your tests notice?
