# What the two build logs say

The number of a line is the one that VS Code shows at the left edge.

## build-1.txt: a build that worked

| What happened | Its line in build-1.txt | The line of my Containerfile that asks for it |
|---|---|---|
| The first stage starts from its image | 2 | 2 |
| Maven makes the jar | 47 | 7 |
| The jar moves into the image that will run | 59 | 11 |

## build-2.txt: a build that stopped

- The line of build-2.txt that says why it stopped (its number): 28
- What the build could not do: Maven could not make the folder /build/target/classes, so the RUN line failed.
- Why it could not do that: WORKDIR made /build as root, and this stage works as user 185, who may not write there.
- One way to mend it: say USER root in the build stage, which is thrown away.
- Another way to mend it: build in /home/default, which belongs to user 185.
