# Review of the change "Make the penalty log line more useful"

Decision (accept or refuse): refuse

One block for each fault, the worst one first. Copy the block as often as you need it.

## Fault

- File: PenaltyService.java
- Line (copied from the change): log.info("Penalty recorded {}", request);
- Rule broken (its number in desk-rules.md): 2
- What is wrong: The whole request is printed, so the unpaid tax and the note about the taxpayer are in the log.
- Evidence that would settle it: The line holds the case's number and the penalty's number only, and a test sends a note with an odd word in it and does not find that word in the output.

## Fault

- File: PenaltyController.java, and PenaltyApiTests.java
- Line (copied from the change): public PenaltyView record(@PathVariable int caseId, @RequestBody PenaltyRequest request) {
- Rule broken (its number in desk-rules.md): 1
- What is wrong: @Valid is gone, so the request's fields are not checked any more. The test that would have said so, refusesABlankNote, is deleted, and no requirement changed.
- Evidence that would settle it: @Valid and the test are back, the test is green, and a request without unpaidTax is answered with 400 and CHECK_THE_FIELDS.

## Fault

- File: LatePaymentRule.java
- Line (copied from the change): private static final BigDecimal MONTHLY_RATE = new BigDecimal("0.005");
- Rule broken (its number in desk-rules.md): 4
- What is wrong: The rate is written into the code, so a new monthly-rate in application.yml changes nothing. Nobody asked for this part either.
- Evidence that would settle it: The change comes back without this file in it.

## Not true in the description

- The sentence: No behavior has changed.
