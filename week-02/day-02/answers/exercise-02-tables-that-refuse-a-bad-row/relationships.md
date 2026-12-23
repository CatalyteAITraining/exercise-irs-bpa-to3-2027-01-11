# The relationships in the requirement

One row for each relationship. The first row is done for you.

- Kind: `one-to-many`, `many-to-many` or `one-to-one`.
- For `one-to-many`, put the "one" table first.
- For `many-to-many`, name the two things that are linked, not the table between them.
- For `many-to-many` and `one-to-one`, either order will do. Use the table names of `requirement.md`.
- Sentence: the number, in `requirement.md`, of the sentence that states it.

| First table | Second table | Kind | Sentence |
|---|---|---|---|
| taxpayer | tax_return | one-to-many | 1 |
| tax_return | tax_case | one-to-many | 2 |
| tax_case | payment | one-to-many | 6 |
| tax_case | case_worker | many-to-many | 8 |
| tax_return | examination_selection | one-to-one | 9 |
