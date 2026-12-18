# Practice: report each bad line

For Friday's "Your turn" in section 5.1. Nothing here is checked. Every return is made up.

- `ReturnBatch.java` reads `returns.txt`, reports each line it cannot turn into a return in `rejects.txt`, and prints three counts.
- `returns.txt` holds four lines. Line 2 is cut short, and line 3 has an `x` in its income.

In the terminal, in this folder:

```sh
javac -d out ReturnBatch.java
java -cp out returns.ReturnBatch
```

You should see `read 4, accepted 2, rejected 2`. `rejects.txt` then holds:

```text
line 2: expected 6 fields, found 4
line 3: income is not an amount: '39x50.00'
```

Then add a fifth line, `R-2005|Sky Park|J|61000.00|0.00|2027-02-30`, and run `java -cp out returns.ReturnBatch` again. You should see `read 5, accepted 2, rejected 3`, and `line 5: received is not a date: '2027-02-30'` in `rejects.txt`.

To start again: in the course folder, `python3 reset.py practice-batch`.
