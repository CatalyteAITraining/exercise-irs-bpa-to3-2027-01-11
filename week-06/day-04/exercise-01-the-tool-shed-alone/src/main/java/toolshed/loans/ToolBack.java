package toolshed.loans;

import java.time.LocalDate;

import jakarta.validation.constraints.NotNull;

/** What the shed sends when a tool comes back. */
public record ToolBack(@NotNull LocalDate returnedOn) {
}
