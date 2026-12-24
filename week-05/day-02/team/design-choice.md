# Three design choices, defended

One form for each team. Choose things that the case desk does today, or that your team wants to do in the capstone. Share the three parts out in the team. Short lines are enough.

## Scale: what happens when ten times as many people use it?

- Our choice, in one sentence:
- The other way that we could have taken:
- Why we chose ours:
- What our choice costs us:

## Reliability: what happens when a part fails, or two things happen at the same moment?

- Our choice, in one sentence:
- The other way that we could have taken:
- Why we chose ours:
- What our choice costs us:

## Security: who could do something that they must not do?

- Our choice, in one sentence:
- The other way that we could have taken:
- Why we chose ours:
- What our choice costs us:

## One question for all three

- Which of the three would we change first, and what would have to happen for that?

## Choices to start from, if you have none

- Scale: the service keeps no session. It could remember who is signed in.
- Scale: the screen loads the whole list of cases. It could ask for one page at a time.
- Reliability: the database refuses a second penalty on one case. The Java code could be the only one that looks.
- Reliability: the team changes the database with numbered files. Somebody could change it by hand.
- Security: the service checks every rule itself. The screen could do it alone.
