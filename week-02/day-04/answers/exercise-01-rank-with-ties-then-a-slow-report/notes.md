# Notes on the slow report

Write each answer after its colon, or on the line under it.

Costliest step before, its line from before.txt: ->  Parallel Seq Scan on payment p  (cost=0.00..10536.67 rows=416667 width=9) (actual time=0.005..11.995 rows=333333 loops=3)

Why the second plan does less work, with the number of rows each plan reads from that table: the first plan reads all 1,000,000 payments. The second follows the index to the payments of the day's 100 cases, about 17 for each, so about 1,700.
