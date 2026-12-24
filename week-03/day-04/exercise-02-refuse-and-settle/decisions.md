# Decisions

The cases use JPA because the service saves and changes them one at a time, and JPA writes that SQL for us.
The report uses JDBC because it is one query over many rows, with a rank, and we want to write and read that SQL ourselves.

The transaction starts when PenaltyService.record is called and ends when it returns, or when it throws.
It is there because the penalty and the note that explains it are one piece of the desk's work: both are kept, or neither.
