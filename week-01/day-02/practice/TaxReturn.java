import java.math.BigDecimal;

// A small made-up return for today's "Your turn" slides.
public class TaxReturn {
    String filerId;
    String filingStatus;
    BigDecimal incomeTotal = new BigDecimal("0.00");

    TaxReturn() {
    }

    TaxReturn(String filerId, String filingStatus) {
        this.filerId = filerId;
        this.filingStatus = filingStatus;
    }

    void addIncomeLine(BigDecimal amount) {
        incomeTotal = incomeTotal.add(amount);
    }

    BigDecimal getIncomeTotal() {
        return incomeTotal;
    }
}
