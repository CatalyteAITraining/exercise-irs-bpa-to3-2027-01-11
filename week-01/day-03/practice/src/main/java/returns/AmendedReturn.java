package returns;

import java.math.BigDecimal;
import java.time.LocalDate;

/** A return with a change: it owes additional tax on top of the original balance. */
public class AmendedReturn extends TaxReturn {
    private final BigDecimal additionalTax;

    public AmendedReturn(String returnId, String filingStatusCode, BigDecimal totalIncome,
                         BigDecimal taxAssessed, BigDecimal paymentsMade,
                         LocalDate dueDate, LocalDate receivedDate,
                         BigDecimal additionalTax) {
        super(returnId, filingStatusCode, totalIncome, taxAssessed, paymentsMade,
              dueDate, receivedDate);
        if (additionalTax == null) {
            throw new IllegalArgumentException("additional tax is required");
        }
        this.additionalTax = additionalTax;
    }

    @Override
    public BigDecimal balanceDue() {
        return super.balanceDue().add(additionalTax);
    }
}
