package toolshed.loans;

import java.time.LocalDate;

/** One tool lent to one member. returnedOn is empty while the tool is out. */
public record Loan(int id, String tool, String member, LocalDate lentOn, LocalDate dueOn, LocalDate returnedOn) {
}
