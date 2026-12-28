# Full Stack Development: practice exercises

You practise each day's Java in small exercises, in the order of the days. Each exercise is a folder
with a `README.md` that gives its steps, a check that you run, and a Maven project. On days 1 and 5 you
clone that project into the folder first.

All names, data and scenarios are made up for the course. Use only the supplied course data.

## The case every exercise shares

Every exercise works on invented tax returns. No real taxpayer is in them, and the rules are made up too, except week 3's late-payment penalty, which is real tax law.

| Part | What it holds |
|---|---|
| The return `SYN-0042` | a made-up filer with two income lines (wages 52,400.00, interest 318.75) and two payments (withholding 4,950.00, an estimated payment 400.00) |
| The filing status | a code, `S`, `J` or `H`, each with a made-up standard deduction: 10,000.00, 20,000.00 and 15,000.00 |
| The tax | already computed: 6,584.25 for `SYN-0042` |
| The penalty rule | "the penalty is 2 percent of the amount owed for each full 30 days the payment is late, worked out on the whole amount and rounded once, at the end, to the cent by the half-even rule; a refund carries no penalty, and the days late are zero or more." |

Each exercise starts from its own copy of the case in its own folder. An exercise never needs what you
did in another exercise.

## Where you work

[WORKSTATION.md](WORKSTATION.md) is a short guide to the workstation: opening the course folder,
getting each day's files, reading a README, running checks, and the usual surprises. Keep it open in
week 1.

- **VS Code on the Google Cloud Workstation:** open the course folder, or one exercise's folder, with
  **File** > **Open Folder**. Type each command in a VS Code terminal (**Terminal** > **New Terminal**).
  The terminal starts in the folder you opened: `pwd` prints which one it is in.
- **Java and Maven:** JDK 21 (Eclipse Temurin). Each Maven project holds its own Maven wrapper,
  `./mvnw`, beside its `pom.xml`. It downloads Maven the first time it runs. You do not install Maven.
- **AI tools:** none. Week 1's exercises use no AI tool. From week 2 on, an exercise says so when one
  may be used, and only the tool your trainer names.
- **The coding agents:** none.

## Set up once

1. In a terminal, give Git your name and email, for your commits:

   ```sh
   git config --global user.name "Your Name"
   git config --global user.email "you@example.com"
   ```

2. Get the course:

   ```sh
   git clone https://github.com/GitRollTraining/irs-bpa-to3-2027-01-11-exercises.git
   ```

   Then open its folder with **File** > **Open Folder**.

   This makes a folder named `irs-bpa-to3-2027-01-11-exercises`: the course folder. Any folder
   works: every path in the exercises is relative to the course folder or to the exercise. Keep it in
   your home folder, which the workstation keeps when it stops.

3. In a terminal in the course folder, check the setup:

   ```sh
   java CheckSetup.java
   ```

   It checks Java 21 and its compiler, Git with your name and email, Python 3 (for `reset.py`), and
   that the workstation reaches Maven Central, where the Maven wrapper downloads from. Continue when it
   prints `Setup OK`. If it prints `Missing:`, follow each line and run the check again. It does
   not build a project or look at VS Code: day 1's exercise shows whether those work.

4. Add Java to VS Code. The workstation's VS Code has no Java extension, so it cannot mark mistakes
   in Java code until you add one:
   1. Click the Extensions icon (four squares) in the left bar, and search for `redhat.java`.
   2. On **Language Support for Java(TM) by Red Hat**, click the small arrow beside the blue button and
      choose **Install Release Version**. The blue button itself installs a test version.
   3. When asked whether you trust the publisher Red Hat ("not verified" is the label of the store the
      workstation uses), choose **Trust Publisher & Install**. It takes under a minute.

   The first time you open a Java project, two pop-ups appear: a usage-data question (choose **Deny**
   or close it) and an offer of the Extension Pack for Java (close it; it is not needed). The status bar
   says `Java: Ready` 10 to 20 seconds later.

### If setup needs attention

- **Git name or email missing:** run the two `git config --global` commands in step 1, with your own
  details.
- **Java is older than 21:** `java -version` names the version. Tell the trainer.
- **Maven Central cannot be reached:** tell the trainer. No exercise builds until the wrapper can
  download.
- **VS Code marks nothing in a Java file with a mistake:** the Java extension is missing, or still
  starting. Do step 4, and wait for `Java: Ready` in the status bar.
- **VS Code shows red marks in a Java file that builds:** open the exercise's own folder with
  **File** > **Open Folder**, so the Java extension reads the project's `pom.xml`. On day 1, open
  `practice` instead, the clone you make inside that folder.

## Get today's files

The course team adds and fixes days during the week. At the start of each day, in a terminal in the
course folder:

```sh
git switch main
git pull --no-rebase --no-edit
```

`git switch main` leaves a branch that you worked on, and nothing on it is lost. The pull's two options
keep your own commits, such as Monday's `notes.txt`, and ask no questions.

`git pull` brings the new and changed files into the course folder. It does not replace a file that you
changed: it stops and names the file. It does not touch a repository that you cloned inside an
exercise's folder.

If either line stops and names a file you changed, save your copy, put the course's file back, and pull
again. This example is for day 2's `TaxReturn.java`. In the first line, put the path that Git
names between the quotation marks. Then run the lines in the course folder. If Git names more
than one file, run the first two lines for each, then the last two:

```sh
FILE="week-01/day-02/exercise-01-a-penalty-to-the-cent/src/main/java/TaxReturn.java"
cp --backup=numbered "$FILE" ~/ && git restore --staged --worktree "$FILE"
git switch main
git pull --no-rebase --no-edit
```

Your copy is now in your home folder, under the file's own name. The second line undoes your change only
when the copy is made, and it keeps a copy you saved there earlier. If Git still stops, or says
`untracked`, `CONFLICT` or `divergent`, do no more and tell the trainer.

## Week 1

| Day | Exercises |
|---|---|
| 1 | [week-01/day-01/README.md](week-01/day-01/README.md) |
| 2 | [week-01/day-02/README.md](week-01/day-02/README.md) |
| 3 | [week-01/day-03/README.md](week-01/day-03/README.md) |
| 4 | [week-01/day-04/README.md](week-01/day-04/README.md) |
| 5 | [week-01/day-05/README.md](week-01/day-05/README.md) |

## Week 2

Week 2's case is a case desk: taxpayers, their returns, the desk's cases about a return, and the payments on a case. All of it is made up.

| Day | Exercises |
|---|---|
| 1 | [week-02/day-01/README.md](week-02/day-01/README.md) |
| 2 | [week-02/day-02/README.md](week-02/day-02/README.md) |
| 3 | [week-02/day-03/README.md](week-02/day-03/README.md) |
| 4 | [week-02/day-04/README.md](week-02/day-04/README.md) |

## Week 3

Week 3's case is the same case desk. Its service, in Java with Spring Boot, grows from day to day. All of it is made up, except the late-payment penalty's rule, which is real.

| Day | Exercises |
|---|---|
| 1 | [week-03/day-01/README.md](week-03/day-01/README.md) |
| 2 | [week-03/day-02/README.md](week-03/day-02/README.md) |
| 3 | [week-03/day-03/README.md](week-03/day-03/README.md) |
| 4 | [week-03/day-04/README.md](week-03/day-04/README.md) |
| 5 | [week-03/day-05/README.md](week-03/day-05/README.md) |

## Start an exercise again

To discard your work in one exercise, run its reset from the course folder:

```sh
python3 reset.py <folder>
```

In place of `<folder>`, type the folder's path from the course folder, without `<` or `>`. For
example: `python3 reset.py week-01/day-01/practice`. The path matters because several days have a
folder named `practice` or `practice-project`. An exercise's README gives you its whole line.

Reset puts that folder back as it was supplied: your edits in it are removed, and its starting files
are made again. It also removes every repository made inside the folder, with all that you committed and
pushed there: `practice` and `practice.git` on day 1, `work` and `shared.git` on day 5. First copy what
you want to keep to a place outside the exercise's folder. Other exercises and the answers are not
touched.

## Check your work

Each exercise says how to run its check and what `Done:` means. If you need help, its day's
`answers/<exercise folder>/` holds a worked answer: the finished files, `commands.sh`, which runs the
check on the answer, and `decisions.md`, which gives each change, its reason, and the line of the
day's reading it rests on. Try the exercise before you open the answer.
The exercise that you do alone on the Friday of week 6 is judged: your trainer gives you its answer after the recap.
