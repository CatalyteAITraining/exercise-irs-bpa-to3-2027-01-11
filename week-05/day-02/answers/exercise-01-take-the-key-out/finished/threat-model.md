# Threat model of the case desk

One page. Short lines are enough. Never write a key here.

## The import key, after today's change

- Where the old key can still be read: in every older commit, in each clone, and in the import's own settings
- What the desk must do, first, next and last: first the service gets a new key and refuses the old one, then look for misuse, and the history last, or not at all. The import gets the new key at the same moment

## Ways in

Every place where a request, or a person, can reach the service or its data.

| Way in | Who uses it | What it asks for |
|---|---|---|
| `POST /api/cases/{caseId}/closing` | the screen, for a supervisor | a sign-in with the role SUPERVISOR |
| `POST /api/imports/payments` | the nightly import | the import key |
| The database's port, 5432 | the service, and whoever has the password | the database user and its password |

## What could go wrong

One of yours is stopped today: name the file and the line. One is not: write "nothing", and what would stop it.

| Who could do what | Through which way in | What is harmed | STRIDE | What stops it today |
|---|---|---|---|---|
| Robin closes a case that Robin may not close | `POST /api/cases/{caseId}/closing` | the cases: one is dropped too early | Elevation of privilege | `AccessRules.java`, the line with `closing` |
| A stranger with the old key adds a payment that nobody made | `POST /api/imports/payments` | the payments: a debt looks paid | Spoofing | `ImportKeyFilter.java`, the line with `isTheKey` |
| A supervisor closes a case and later denies it | `POST /api/cases/{caseId}/closing` | the trust in the record: the log names the case, and not the person | Repudiation | nothing. The log line and the row must name who closed it |
