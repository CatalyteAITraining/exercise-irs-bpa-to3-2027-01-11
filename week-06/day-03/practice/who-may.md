# Who may do what

Write `yes` or `no`, and the line that decides it. If no line allows it, write `no line`.

| # | Who | Wants to | Yes or no | The line that decides |
|---|---|---|---|---|
| 1 | the account `case-desk-release` | change a Deployment | | |
| 2 | the account `case-desk-release` | delete a pod | | |
| 3 | the account `case-desk` | read a ConfigMap | | |
| 4 | the account `case-desk` | change a Deployment | | |
| 5 | the account `default` | change a Deployment | | |

For questions 6 and 7, `network.yaml` is the only policy.

| # | A call to the database's pod, on port 5432 | Yes or no | The line that decides |
|---|---|---|---|
| 6 | from a pod with the label `app: case-desk` | | |
| 7 | from a pod with the label `app: stranger` | | |

Now the real cluster. Open `access/on-a-cluster.txt`, part 3. (In part 2, nothing listens on port 5433, and the same test says `not reached`. So it can say no.) Read only the lines that say `reached` or `not reached`, and the line that begins `allow-same-namespace`.

| # | The call, after our policy was applied | Did it get through? | The policy, and the line, that decides |
|---|---|---|---|
| 8 | from the pod `stranger` | | |
