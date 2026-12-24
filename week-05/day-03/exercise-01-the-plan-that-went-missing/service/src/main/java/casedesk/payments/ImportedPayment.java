package casedesk.payments;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

/** One payment, as the nightly import sends it. */
public record ImportedPayment(
        @NotNull Integer caseId,
        @NotNull LocalDate paidOn,
        @NotNull @DecimalMin("0.01") @Digits(integer = 10, fraction = 2) BigDecimal amount) {
}
