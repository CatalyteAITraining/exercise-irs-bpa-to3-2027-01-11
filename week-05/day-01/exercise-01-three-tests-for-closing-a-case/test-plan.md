# Test plan: closing a case

A level is the lowest place where a test can see the fault: `rule` (the class alone), `request` (the service with its database), or `browser`.

| What could go wrong | Level | The test that would notice it | How I broke the code, and the line that said why the test failed |
|---|---|---|---|
| A worker closes a case | request | `AccessTests.aWorkerMayNotCloseACase` | not broken today |
| | | | |
| | | | |
| | | | |
