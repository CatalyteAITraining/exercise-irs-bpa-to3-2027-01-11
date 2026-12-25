# The pipeline that we bring to the capstone

One form for each team, 30 minutes. In the capstone your team brings a pipeline, and adapts it to a new application. On the first day of building, that application is still empty, and it reaches the platform through your pipeline, not by hand. So settle now what you bring. Short lines are enough. Start from this week's pipeline of the case desk: its jobs are `tests`, `secrets` and `release`.

## 1. The gates, in their order

A gate is a step that stops the release when it fails. Write one line for each. The first line is an example.

| # | The gate | What it runs | What stops it | What a person sees then | Who keeps it |
|---|---|---|---|---|---|
| example | secrets | `./ci/scan-secrets.sh` | a key in one of the files, as they are now | the job is red, and `release` does not start | |
| 1 | | | | | |
| 2 | | | | | |
| 3 | | | | | |
| 4 | | | | | |

- The capstone asks for tests at three levels: unit, integration and end to end. Which gate runs each level?
- The capstone asks for a scan gate, and for no secret in the repository's history. The scan in the example reads the files as they are now, and not the history. What will you do about the history?
- Why this order? Which gate is the fastest, and which one stops the most?

## 2. What comes after the last gate

- The pipeline's last act is a commit. Which file does it change, and which line?
- Who says yes to the next environment, and how? (One person's name is not enough: what if they are away?)
- Something is wrong an hour later. Who takes the commit back, and with which command?

## 3. What changes when the application is a new one

Write the names that stand in your pipeline today and that belong to the case desk only.

| It stands in | Today it says | Who changes it |
|---|---|---|
| | | |
| | | |
| | | |

## 4. How we will show that it works

The capstone wants two runs. Say how you will make each one.

- The run that stops: which test will we break on purpose, and which job must then not start?
- The run that goes through: which small change will we ship, and how do we see it in the running application?

## 5. What we don't know yet

- One thing that must be true on the capstone's platform, and that we can't try before:
- Who asks about it, and whom?

*For your trainer: this form prepares the capstone's outcome C-17, "builds a pipeline that builds, tests, scans and blocks a failing change, then adapts it to a new application". Nothing here is graded today.*
