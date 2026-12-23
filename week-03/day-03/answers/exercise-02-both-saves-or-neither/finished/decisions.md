# Decisions

What I expect after the first try, before I send it: penalties = 1, notes = 0
Rows for case 1050 after the first try: penalties = 1, notes = 0
Rows for case 1050 after the second try: penalties = 0, notes = 0
The penalty_id of the good penalty in step 6 = 7

My two looks in the tables show that without the transaction the penalty stayed and its note did not, and with it round PenaltyService.record neither stayed.
On the store's save alone it would not help, because that transaction commits when save returns, before the note is tried.
