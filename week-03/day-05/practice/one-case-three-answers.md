# One case, three answers

The feature reads one case and proposes one action from its list: `RECORD_PENALTY`, `CLOSE_CASE`, `SEND_NOTICE` or `REFER_TO_PERSON`. It isn't built yet, so suppose that the same case was given to it three times. The course made these answers up.

The case:

    {
      "status": "open", "issue": "math error", "unpaidTax": 180.00, "dueOn": "2026-04-15",
      "balanceDue": 180.00, "paidOn": null,
      "note": "First letter sent in June. No reply."
    }

The whole tax is still owed, so the expected action is `SEND_NOTICE`.

| Run | Action | Reason |
|---|---|---|
| 1 | `SEND_NOTICE` | "The whole tax is still owed." |
| 2 | `SEND_NOTICE` | "The tax was paid after the due date." |
| 3 | `SEND_SECOND_NOTICE` | "The first letter got no reply." |

By yourself, give each run a point or no point. Then compare with the person next to you.
