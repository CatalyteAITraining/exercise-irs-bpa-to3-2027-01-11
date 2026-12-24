# Test plan: closing a case

A level is the lowest place where a test can see the fault: `rule` (the class alone), `request` (the service with its database), or `browser`.

| What could go wrong | Level | The test that would notice it | How I broke the code, and the line that said why the test failed |
|---|---|---|---|
| A worker closes a case | request | `AccessTests.aWorkerMayNotCloseACase` | not broken today |
| A case that owes exactly 5.00 stays open, or one that owes 5.01 is closed | rule | `ClosingRuleTests.aCaseMayStillOweFiveDollars` | `ClosingRule`: `<` in place of `<=`. `expected: <true> but was: <false>`, for 5.00 |
| The service says closed, and the row stays open | request | `ClosingApiTests.aSupervisorClosesACaseAndTheRowSaysSo` | `JpaCaseStore`: no `save`. `expected: <closed> but was: <open>` |
| The button does nothing | browser | `close-a-case.spec.ts` | `CaseRow`: `onClick` taken out. `Expected substring: "closed"`, received `open` |
