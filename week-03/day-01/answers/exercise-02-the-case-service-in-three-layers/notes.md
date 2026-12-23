# Notes on five starts

Before each start, write what you expect: `it starts`, or `it stops`, and why.

Start 1, the supplied service: it starts, because nothing in it asks for a missing part

Start 2, with CaseService and no store: it stops, because no class provides the CaseStore

The type that Spring could not find, from its error: casedesk.cases.CaseStore

Start 3, with the store: it starts, because the service gets its store now

Start 4, with the controller: it starts

The status for case 1042 in start 4: 404

The class that gives a new case its number, and what would make that line change: the store, InMemoryCaseStore; another way to keep cases, such as a database that numbers them itself

The class that answers 201, and what would make that line change: the controller, CaseController; a change in the contract for the callers

The class that says there is no such case, and what would make that line change: the service, CaseService; a new rule of the desk for cases it does not have

Start 5, with the profile dev: it starts, and holds the sample cases

The status for case 1042 in start 5: 200

What changed between start 4 and start 5, and in which file: the setting casedesk.sample-cases is true in application-dev.yml, and no Java file changed
