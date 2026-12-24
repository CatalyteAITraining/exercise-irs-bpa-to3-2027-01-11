# Test plan: a supervisor signs an order

A level is the lowest place where a test can see the fault: `rule` (the class alone), `request` (the service with its database), or `browser`.

| What could go wrong | Level | Why there |
|---|---|---|
| A worker signs an order | request | the service reads the role from the token, and a class alone has no token |
| An order of 50.01 needs no signature | | |
| The service answers `signed`, and the row still says new | | |
| A click on Sign does nothing | | |
