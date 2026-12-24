package casedesk.cases;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** What a caller sends to open a case. */
public record NewCase(
        @NotBlank String returnNo,
        @NotBlank String issue,
        @NotNull @DecimalMin("0.00") @DecimalMax("500000.00") @Digits(integer = 10, fraction = 2) BigDecimal balanceDue) {
}
