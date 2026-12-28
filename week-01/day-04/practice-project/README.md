# Practice project: today's "Your turn" slides on tests and JSON

Not an exercise, and nothing checks it. The slides tell you what to type, and when. Every return, amount and rule here is made up.

- `src/main/java/returns`: the six returns (`Sample`), the rule that refuses R-1007 (`Rules`, `InvalidReturnException`) and `ReturnJson`, a return as JSON reads it.
- `src/test/java/returns`: `RulesTest`, which pins the refusal, and `JsonTest`, which writes R-1004 as JSON and reads it back. You add a record that holds a list to it.
- `pom.xml` names JUnit 5 and Jackson 3, the JSON library.

Run every test with `./mvnw test`; run one class with `./mvnw -q test -Dtest=JsonTest`. The first run downloads Maven and the libraries (about a minute).

To put the folder back as it was: `git restore .` in this folder.
