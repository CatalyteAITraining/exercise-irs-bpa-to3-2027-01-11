# Decisions

The cases use JPA because the service saves and changes them one at a time, and JPA writes that SQL for us.
The report uses JDBC because it is one query over many rows, with a rank, and we want to write and read that SQL ourselves.
To list the ten oldest open cases with their return numbers, we would use JPA with a JOIN FETCH, because both classes are mapped already and one query brings the ten.
