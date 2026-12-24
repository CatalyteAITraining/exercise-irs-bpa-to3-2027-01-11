# Review: a search, and a colleague's change

Short sentences are enough.

## 1. The search by issue

- File and line of the weakness: `CaseSearch.java`, line 22: `LIKE '%" + issue.toLowerCase() + "%'"`
- Its category in the OWASP Top 10: A05 Injection
- One harmless request that shows it: `GET /api/cases` with the issue `zzz%' or 'a' like 'a`
- What came back, before my fix: all 12 cases, and none of them holds that text
- My test, and the line that said why it failed on the old code: `aQuoteInTheSearchIsOnlyText`: `JSON path "$.length()" expected:<0> but was:<12>`

## 2. The change "Correct the balance of a case"

It is in `proposed-change.diff`.

- Decision (accept or refuse): refuse
- File, and the line copied from the change: `BalanceService.java`: `if (!leads(change.workerNo(), caseId)) {`
- Its category in the OWASP Top 10: A01 Broken Access Control
- What a person could do: Anybody who is signed in types the number of the worker who leads the case, and sets its balance to 0.00.
- Why the change's own tests are green: They send another number for another worker. No test signs in as one person and sends the number of somebody else.
- What would make it acceptable: The service takes the person from the token, and never from the body. A test in which Robin sends the number of the lead and gets 403.
