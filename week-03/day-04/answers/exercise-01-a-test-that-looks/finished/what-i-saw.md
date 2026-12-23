# What I saw

With the note's save taken out (step 3):

- the status in the answer = 201
- rows the look found in case_note = 0

With the penalty's save taken out (step 4):

- the status in the answer = 201
- rows the look found in late_payment_penalty = 0

Before each test of a request that opens a case and adds a note to it, the clean-up must delete the note first, and then the case, because the note points to the case.

So a test that reads only the answer stays green when a save is lost: the service says 201 before anybody has looked in the tables.
