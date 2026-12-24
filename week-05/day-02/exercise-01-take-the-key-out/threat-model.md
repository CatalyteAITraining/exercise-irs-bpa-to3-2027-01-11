# Threat model of the case desk

One page. Short lines are enough. Never write a key here.

## The import key, after today's change

- Where the old key can still be read:
- What the desk must do, first, next and last:

## Ways in

Every place where a request, or a person, can reach the service or its data.

| Way in | Who uses it | What it asks for |
|---|---|---|
| `POST /api/cases/{caseId}/closing` | the screen, for a supervisor | a sign-in with the role SUPERVISOR |
| | | |
| | | |

## What could go wrong

One of yours is stopped today: name the file and the line. One is not: write "nothing", and what would stop it.

| Who could do what | Through which way in | What is harmed | STRIDE | What stops it today |
|---|---|---|---|---|
| robin closes a case that robin may not close | `POST /api/cases/{caseId}/closing` | the cases: one is dropped too early | Elevation of privilege | `AccessRules.java`, the line with `closing` |
| | | | | |
| | | | | |
