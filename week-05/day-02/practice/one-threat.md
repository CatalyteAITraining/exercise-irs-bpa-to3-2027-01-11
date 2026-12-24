# Threats for the case desk

One line for each. The first two are from the class. The third is yours: take a way in, and ask the STRIDE questions there.

| Who could do what | Through which way in | What is harmed | STRIDE | What stops it today |
|---|---|---|---|---|
| robin reads the office report, which is for supervisors | `GET /api/reports/offices` | the balances of every office | Information disclosure | `AccessRules.java`, the line with `reports` |
| dana records a penalty in robin's name | `POST /api/cases/{caseId}/penalties` | the record: the note names somebody who did nothing | Repudiation | nothing. The service takes the number from the body |
| | | | | |
