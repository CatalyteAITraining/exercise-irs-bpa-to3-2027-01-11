package casedesk.penalties;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** What a caller sends to record a late-payment penalty on a case. */
public record PenaltyRequest(
        @NotNull @DecimalMin("1.00") @Digits(integer = 10, fraction = 2) BigDecimal unpaidTax,
        @NotNull LocalDate dueOn,
        @NotNull @PastOrPresent LocalDate paidOn,
        @NotNull @Pattern(regexp = "W[0-9]{2}") String workerNo,
        @NotBlank @Size(max = 200) String note) {
}
