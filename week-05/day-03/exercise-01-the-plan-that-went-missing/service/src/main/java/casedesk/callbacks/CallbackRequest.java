package casedesk.callbacks;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** What a worker sends to plan a call. */
public record CallbackRequest(
        @NotNull @Pattern(regexp = "W[0-9]{2}") String workerNo,
        @NotNull LocalDate callOn,
        @NotBlank @Size(max = 200) String note) {
}
