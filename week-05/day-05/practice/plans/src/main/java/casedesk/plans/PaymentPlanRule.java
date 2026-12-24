package casedesk.plans;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** The case desk's payment plan, moved from CDPLN100. The method months is tidied, as an assistant might do it. */
public class PaymentPlanRule {

    private static final BigDecimal ZERO = new BigDecimal("0.00");
    private static final BigDecimal SMALL_BALANCE = new BigDecimal("50.00");
    private static final BigDecimal LARGE_BALANCE = new BigDecimal("10000.00");
    private static final BigDecimal CHARGE_RATE = new BigDecimal("0.0125");
    private static final BigDecimal MIN_PAYMENT = new BigDecimal("25.00");

    public PaymentPlan planFor(String office, BigDecimal balance, int monthsAsked) {
        if (balance.signum() <= 0) {
            return new PaymentPlan(PlanStatus.NO_BALANCE, 0, ZERO, ZERO, ZERO);
        }
        if (balance.compareTo(SMALL_BALANCE) < 0) {
            return new PaymentPlan(PlanStatus.PAY_IN_FULL, 1, ZERO, balance, balance);
        }

        int months = months(office, balance, monthsAsked);
        // No ROUNDED in the routine: the digits after the cent are cut off.
        BigDecimal charge = balance.multiply(CHARGE_RATE).setScale(2, RoundingMode.DOWN);
        BigDecimal total = balance.add(charge);

        BigDecimal payment = total.divide(BigDecimal.valueOf(months), 2, RoundingMode.DOWN);
        if (payment.compareTo(MIN_PAYMENT) < 0) {
            payment = MIN_PAYMENT;
            // A part of a payment needs one more month.
            months = total.divide(MIN_PAYMENT, 0, RoundingMode.UP).intValueExact();
        }

        // The last payment has no minimum. It can be one cent.
        BigDecimal lastPayment = total.subtract(payment.multiply(BigDecimal.valueOf(months - 1)));
        return new PaymentPlan(PlanStatus.PLAN_MADE, months, charge, payment, lastPayment);
    }

    private int months(String office, BigDecimal balance, int monthsAsked) {
        // Large balances are paid in 36 months (REQ0731).
        if (balance.compareTo(LARGE_BALANCE) > 0) {
            return 36;
        }
        int months = Math.min(monthsAsked == 0 ? 12 : monthsAsked, 24);
        // Request REQ0902. Nobody knows why. An open question, kept as found.
        return office.equals("14") && months == 12 ? 11 : months;
    }
}
