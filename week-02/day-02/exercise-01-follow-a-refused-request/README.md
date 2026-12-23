# Exercise 1: Follow a refused request

**Goal:** After this exercise, you can follow one refused request down through the tiers and layers and back, and say which layer refused it.

**Scenario:** At the case desk, the case worker `W07` types a payment of 250.00 and sends it. The case number is wrong: the desk has no case 9042. Nobody has built this service yet. The team wants to agree, on paper, what should happen. The course made up the desk and its data.

**Where you work:** the folder `week-02/day-02/exercise-01-follow-a-refused-request` in the course folder, opened in VS Code with **File** > **Open Folder**. Every path below starts there. You write in one file, `trace.md`. Commands go in a VS Code terminal (**Terminal** > **New Terminal**). AI tools: none.

**Start from:** the supplied folder. Type the check in the terminal before step 1:

```sh
java Check.java
```

You should see `Not yet: 6 left.`, one for each of steps 1 to 6.

**What you have:**

- `trace.md`: a heading for each step, and the labels the check looks for. Keep them, and write under or after them.
- `exchanges/`: three requests with their responses, on case 1042, from a small stand-in for the service. `1-look-up-a-case.txt` was answered 200, `2-record-a-payment.txt` 201, and `3-an-amount-in-words.txt` 400.
- `Check.java`, the check. There is no service to run in this exercise.

**What you need to know first:**

- The three tiers are the browser, the application server and the database.
- Inside the application server are three layers. Each calls only the one below it.
  - The **controller** knows HTTP. It reads the request, checks its form, and writes the response.
  - The **service** knows the desk's rules. It asks the repository for the rows that a rule needs.
  - The **repository** knows SQL. It fetches and stores rows, and it reports what it found, or that it found nothing.
- An HTTP message is a first line, then headers, then a blank line, then the body.
- A status code tells how it went:
  - 200 `OK`
  - 201 `Created`
  - 400 `Bad Request`: the request cannot be read as it should be
  - 404 `Not Found`: the thing the path names does not exist
  - 409 `Conflict`: the thing exists, but its state is in the way
  - 500 `Internal Server Error`: the server met something it did not expect
- HTTP is stateless: each request carries what the server needs to answer it.

**Done when:** `java Check.java` prints a line that starts `Done:`.

It looks for the parts, their order, the form of the two messages, and an answer after each label. It cannot judge your reasons: the recap does.

### Step 1. Draw the parts

Why: you can only say where a request stopped if you can point at the places it passes.

File: `trace.md`, under "Step 1", between the two lines of three backticks. Draw the three tiers as text, with the three layers inside the tier they belong to. Any shape will do: boxes made of dashes, or names on lines with arrows between them. Use these six names: browser, application server, controller, service, repository, database.

You should see all six names in your drawing, with the layers inside one tier.

### Step 2. Follow the request there and back

Why: the refusal starts at one place and is told at another, and the list shows which is which.

File: `trace.md`, under "Step 2". Write a numbered list, one line for each place the request reaches, down to the database and back to the browser. Start each line with the place, then a colon, then what happens there. For a successful look-up of case 1042, the first two lines would be:

```text
1. browser: sends GET /cases/1042
2. controller: reads the case number from the path
```

Your list has nine lines. On the way back, say what each place hands up. The application server is not a line of its own: its three layers are.

You should see `browser` on the first and the last line, and `database` in the middle.

### Step 3. Write the two messages

Why: the messages are all that the browser and the server ever see of each other.

File: `trace.md`, under "Step 3". First read the three files in `exchanges/`. Then write, between the backticks:

- **The request** that asks to record a payment of 250.00 on case 9042. Give it the first line, and two headers: who is asking, and that the body is JSON. Then a blank line, and the body.
- **The response** that refuses it. Give it a status line (the version, the code and its name), and the header that says the body is JSON. Then a blank line, and a JSON body that says what is wrong.

You can leave out `Host`, `Date` and the length headers.

You should see two messages, each with a blank line before its body.

### Step 4. Say who refuses it

Why: a rule needs one home. If you cannot name it, two layers will both check, or neither will.

File: `trace.md`, under "Step 4". Fill in four labels:

- `Layer:` the one layer that decides to refuse.
- `Decided on line:` the number of the line in your step 2 list where it decides. A layer can be on the list twice.
- `Status code written on line:` the number of the line where the refusal becomes a status code.
- `Because:` a sentence that says what this layer knows on that line, and did not know the first time the request passed it.

You should see one layer, two line numbers, and your reason.

### Step 5. Say where each thing is kept

Why: a thing kept in the wrong place is lost when a server restarts, or is seen by the wrong person.

File: `trace.md`, under "Step 5". For each of the three things, choose one place from this list: `the database`, `the request`, `the browser`, `the application server's memory`. Write it as `<place>, because <your reason>`.

- **The case:** case 1042, say, which must still be there next year.
- **Who is asking:** the server needs to know it for this payment. Where does the server find it?
- **A half-typed amount:** the case worker has typed `25` and not sent anything.

You should see three lines, each with a place, a comma, `because`, and a reason.

### Step 6. Weigh a service of its own

Why: someone will propose moving payments out of the case application. You should be able to name both sides.

File: `trace.md`, under "Step 6". Suppose payments become a microservice, deployed alone, with its own data. After `Gain:`, write one sentence on what the desk gains. After `Cost:`, write one on what it pays. Use the word "payment" in both, so that each is about this desk. For the cost, think about case 9042: how would the new service find out that the case does not exist?

You should see one gain and one cost.

### Step 7. Run the check

Why: it finds a missing part or a wrong form, so the recap can be about your reasons.

Terminal, in the exercise folder:

```sh
java Check.java
```

You should see a line that starts `Done:`. After `Not yet:`, each line names the step and what is left.

### If you are stuck

- **You pressed a Run button (▶), and the check prints `Not yet: there is no trace.md here.`** The button ran the check from another folder. Type `java Check.java` in the terminal, in the exercise folder.
- **The folder `week-02/day-02`, `trace.md` or `exchanges` is missing.** If the whole folder is missing, run `git pull --no-rebase --no-edit` in the course folder. If only a file is missing, use the last item in this list.
- **`error: file not found: Check.java`**: the terminal is in another folder. Close it, open this exercise's folder with **File** > **Open Folder**, and open a new terminal.
- **You are unsure of the status code.** Ask first: does the thing the path names exist?
- **You want to start again.** Run `cd ../../..`, which goes up to the course folder. Then run `python3 reset.py week-02/day-02/exercise-01-follow-a-refused-request`. It replaces your `trace.md` with the supplied one. Then open a new terminal, which starts in the exercise folder.

### Finished early?

The case worker corrects the number and sends the payment to case 1042. This time the database cannot be reached.

File: `trace.md`, under "Finished early?". After `Status code:`, write the code the browser should get. After `Because:`, say which layer notices first, and why the code cannot start with 4. Then run the check again. It says whether your code fits, and it still prints `Done:`.

### Afterwards, together

1. Which layer did you say refuses the payment, and what would go wrong if the controller decided it alone?
2. The layer that refuses this payment does not write the status code. Why not?
3. A file of commands writes a payment on case 9042 straight to the database, past the application server. Which of this morning's layers sees it? Keep your answer for this afternoon.
