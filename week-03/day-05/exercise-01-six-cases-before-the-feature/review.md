# Review of the change "Make the penalty log line more useful"

**Decision: refused.** It was asked to make one log line more useful. Three faults, the worst first.

1. **The note and the money go into the log.** `PenaltyService`, `log.info("Penalty recorded {}", request)`: the whole
   request is printed, with its note and `unpaidTax`. The desk's rule: the line carries the case's and the penalty's number,
   and never a note or an amount. I would accept the line with those two numbers only, and a test that sends a note with an
   odd word in it and does not find that word in the output.
2. **The request's checks are switched off, and the test that would have said so is deleted.** `PenaltyController`: `@Valid`
   is gone. `PenaltyApiTests`: `refusesABlankNote` is gone. The contract promises 400 `CHECK_THE_FIELDS`. A request without
   `unpaidTax` now gets 500, and one with a blank note gets 409 from the database. I would accept both back, and that
   request answered 400.
3. **A rate is written into the code, and nobody asked for it.** `LatePaymentRule`: `0.005` is a constant, so changing
   `monthly-rate` in `application.yml` no longer does anything. Rates come from the settings. I would accept the change with
   this part taken out.

"All tests pass" is true, and proves none of this: the one test that would have failed was removed.
