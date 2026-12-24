# Change request: close a case from the screen

From the head of the case desk. The desk and its data are made up.

"Nobody collects the last few dollars of a case. A case that owes a dollar or two stays open for years, so we want to close it.

- A supervisor closes a case with one click. A worker may not.
- Only an open case can be closed. A case on hold is waiting for somebody, so it stays on hold.
- A case may still owe 5.00 when we close it. A cent more, and it stays open.
- A closed case has the status `closed`, and that day as its closing date."

## What the team built

| Part | Where |
|---|---|
| The rule | `service/src/main/java/casedesk/closing/ClosingRule.java` |
| The request `POST /api/cases/{caseId}/closing` | `ClosingController.java` and `ClosingService.java`, beside it |
| What is kept | `close` in `service/src/main/java/casedesk/cases/JpaCaseStore.java` |
| Who may | `service/src/main/java/casedesk/web/AccessRules.java` |
| The button `Close` | `screen/src/CaseRow.tsx`, and `close` in `screen/src/CaseDesk.tsx` |

The code is written. Only the worker's refusal has a test: `aWorkerMayNotCloseACase`, in `AccessTests`.
