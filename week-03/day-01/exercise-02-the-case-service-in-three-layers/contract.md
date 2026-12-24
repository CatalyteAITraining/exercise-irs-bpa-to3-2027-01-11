# The case desk's service: what it answers

The programs that call the service go by this page. The desk and its data are made up.

| Request | Answer when it works | Answer when it doesn't |
|---|---|---|
| `GET /api/cases/{caseId}` | `200`, with the case | `404` when the desk has no case with this number |
| `POST /api/cases`, with a new case as JSON | `201`, with the case as the desk keeps it | |

**A case**, as the service shows it:

```json
{"caseId": 1042, "returnNo": "R-1001", "issue": "income mismatch", "status": "open", "openedOn": "2026-06-02", "balanceDue": 1250.00}
```

**A new case**, as a caller sends it:

```json
{"returnNo": "R-1006", "issue": "math error", "balanceDue": 45.00}
```

- The caller does not choose the number, the status or the date. The desk gives the next number, the status `open`, and today's date.
- The first new case is 1053, the next is 1054, and so on. No two cases ever have the same number.
- A new case can be looked up straight away, until the service stops.
- An amount is a JSON number, such as `45.00`. In weeks 1 and 2 it was a string, in quotation marks.
- The service starts with no cases. Started with the profile `dev`, it has the desk's 12 sample cases, 1041 to 1052.
