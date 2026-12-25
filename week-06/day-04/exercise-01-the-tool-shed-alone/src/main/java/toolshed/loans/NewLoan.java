package toolshed.loans;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/** What the shed sends when a member takes a tool. */
public record NewLoan(
        @NotBlank String tool,
        @NotNull @Pattern(regexp = "M-[0-9]{3}") String member,
        @NotNull LocalDate lentOn) {
}
