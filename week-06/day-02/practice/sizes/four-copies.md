# Four copies of made-up programs

| Copy | Request: processor | Request: memory | Limit: memory | What it does now |
|---|---|---|---|---|
| A | 100m | 320Mi | 640Mi | Uses 300Mi. Nothing special |
| B | 100m | 320Mi | 640Mi | Reads one very big file, and asks for 700Mi |
| C | 100m | 320Mi | 640Mi | Wants a whole processor. The machine is busy, and has none to spare |
| D | 100m | 9000Mi | 9000Mi | Has not started. The largest machine has 8000Mi to give |

The case desk of the class asks for the same as A. Its limit for memory is the same too.
