# Which test notices?

For each break, write the second column before you run anything. "Nothing" is a possible answer.
The tests are the Java tests in `service`, and the browser tests in `screen`.

| Break | I expect this test to notice | What happened |
|---|---|---|
| 3. A worker may record a penalty (we do it together) | AccessTests, the worker | It failed: 201 in place of 403 |
| 2. The service answers, and keeps nothing | The browser test, after its reload | It failed at the last line. All Java tests passed |
| 4. The list's failure is lost | Nothing | Every test passed, and the page said Loading for ever |
| 4 again, after step 3 | list-fails.spec.ts | It failed with the break, and passed after the file was back |
| 1. The service has lost its upper limit (Finished early) | CaseApiTests, the balance above the limit | It failed: 409 in place of 400. The database still refused the case |
