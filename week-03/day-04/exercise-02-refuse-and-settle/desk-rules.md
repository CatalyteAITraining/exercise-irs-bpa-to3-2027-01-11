# The desk's rules for its service

Every change to the service keeps these rules. A review names the rule by its number.

1. **The contract holds.** `openapi.yaml` says what each request and each answer looks like. A request that breaks it is refused at the edge with `400` and the code `CHECK_THE_FIELDS`, before anything else happens.
2. **The log holds numbers that lead to a record, and nothing about a person or their money.** One line for each penalty recorded, with the case's number and the penalty's number.
3. **An error answer says what the caller can do.** It holds no SQL, no table's name and no stack trace.
4. **A value that the desk may change is a setting.** Rates, limits and addresses are read from `application.yml`.
5. **A penalty and its note are saved together,** or neither is.
6. **A migration that has run is never changed.** The next change is a new file.
7. **A test is changed or removed only when the requirement behind it has changed.** The description says which requirement.
8. **A change does what was asked, and nothing else.** A second improvement is a second change.
