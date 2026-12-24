# A saved answer from an assistant

It was asked: "Explain this COBOL routine to me." It got `CDTRP030.cbl`, and it never saw `trips.csv`. The answer was written for this training.

1. A trip with a desk car pays nothing. That is a car with the code `G` or `L`.
2. The first 10 miles of a trip are not paid.
3. `1500-MANY-STOPS` never runs, because no `PERFORM` names it.
4. Each further mile pays 12.5 cents.
