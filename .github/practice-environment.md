# Practice environment: Full Stack Development (the course team's record)

- **Program:** `irs-bpa-to3`
- **Written from:** the curriculum's `programs/irs-bpa-to3/profile.md` § 5 and § 5a, and
  `programs/irs-bpa-to3/design/tier-1-decisions.md`, the row of 2026-12-11 "The learner workstation
  is assumed", as of 2026-12-11. The Program has no `design/local-setup.md` yet.

The learner's part of the practice environment is the root `README.md`: the case every exercise
shares, where learners work, the one setup and its check (`java CheckSetup.java`), getting each
day's files, the reset, and the answers. This file keeps what only the hosting team or a trainer can
answer, so the learner's README carries no question for the course team.

## The workstation, as assumed

"a Google Cloud Workstation with its VS Code editor (as Task Order 6 uses), JDK 21 (Eclipse
Temurin), Maven with the wrapper in the course project, Git and GitHub, the Java extensions'
debugger" (`profile.md` § 5). The exercises were run on JDK 21 (OpenJDK 21.0.13) and Maven 3.9.12
through each exercise's wrapper, outside a workstation; the run on the workstation is the trainer's.

## The practice kit

| Starting state | For | How you open it |
|---|---|---|
| `week-01/day-02/exercise-01-a-penalty-to-the-cent/` | week 1, day 2, exercise 1 | open the folder in VS Code; reset: `python3 reset.py exercise-01-a-penalty-to-the-cent` (restores the tracked files; nothing is built) |
| `week-01/day-02/exercise-02-keep-the-total-true/` | week 1, day 2, exercise 2 | open the folder in VS Code; reset: `python3 reset.py exercise-02-keep-the-total-true` (restores the tracked files; nothing is built) |

Each exercise folder is a Maven project with its own wrapper (`mvnw`, `.mvn/wrapper/`, Maven 3.9.12,
`distributionType=only-script`). Its check is `java Check.java`, a single-file Java program that
builds the project with the wrapper and prints `Not yet: N left.` or `Done:`. Build output
(`target/`) is ignored by Git.

## Not known yet

| Question | Who answers | Our proposed answer, and the page it came from |
|---|---|---|
| Whether each coding agent starts already signed in, so that a learner never sees a sign-in | the hosting team | Not needed for week 1: no exercise uses a coding agent or an AI tool. |
| How a learner reaches the trainer when a step says "tell your trainer" | the trainers | In the live class: raise a hand in the meeting's chat. |
| Whether the workstation reaches Maven Central (`repo.maven.apache.org`), or only a mirror | the hosting team | Maven Central, as the wrapper's `distributionUrl` names it; if a mirror, each exercise's `.mvn/wrapper/maven-wrapper.properties` and a `settings.xml` name it (https://maven.apache.org/tools/wrapper/). `CheckSetup.java` fails while it cannot reach Maven Central |
| Whether `python3` is on the workstation, for `reset.py` | the hosting team | Yes: the Cloud Workstations base images carry Python 3; `CheckSetup.java` checks it |
| Whether the home folder is kept when the workstation stops | the hosting team | Yes: a Cloud Workstation keeps its home folder on a persistent disk (https://cloud.google.com/workstations/docs/architecture) |
| Whether the Java extensions' test view and editor run each exercise's project | a trainer | Yes, once the exercise's own folder is opened (**File** > **Open Folder**), so the extension reads its `pom.xml`; not run by the course team |
