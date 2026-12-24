package casedesk.plans;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Payment plan calculation, converted from the COBOL program CDPLN100.
 */
public class PaymentPlanRule {

    private static final BigDecimal ZERO = new BigDecimal("0.00");
    private static final BigDecimal SMALL_BALANCE = new BigDecimal("50.00");
    private static final BigDecimal LARGE_BALANCE = new BigDecimal("10000.00");
    private static final BigDecimal CHARGE_RATE = new BigDecimal("0.0125");
    private static final BigDecimal MIN_PAYMENT = new BigDecimal("25.00");
    private static final int DEFAULT_MONTHS = 12;
    private static final int MAX_MONTHS = 24;
    private static final int MAX_MONTHS_LARGE_BALANCE = 36;

    public PaymentPlan planFor(String office, BigDecimal balance, int monthsAsked) {
        // 1000-CHECK-BALANCE
        if (balance.compareTo(BigDecimal.ZERO) <= 0) {
            return new PaymentPlan(PlanStatus.NO_BALANCE, 0, ZERO, ZERO, ZERO);
        }
        if (balance.compareTo(SMALL_BALANCE) < 0) {
            return new PaymentPlan(PlanStatus.PAY_IN_FULL, 1, ZERO, balance, balance);
        }

        // 2000-SET-MONTHS
        int months = monthsAsked == 0 ? DEFAULT_MONTHS : monthsAsked;
        boolean largeBalance = balance.compareTo(LARGE_BALANCE) >= 0;
        months = Math.min(months, largeBalance ? MAX_MONTHS_LARGE_BALANCE : MAX_MONTHS);
        if ("14".equals(office) && months == 12) {
            months = 11;
        }

        // 3000-ADD-CHARGE: money is rounded to the nearest cent
        BigDecimal charge = balance.multiply(CHARGE_RATE).setScale(2, RoundingMode.HALF_UP);
        BigDecimal total = balance.add(charge);

        // 4000-SPLIT-TOTAL
        BigDecimal payment = total.divide(BigDecimal.valueOf(months), 2, RoundingMode.DOWN);
        if (payment.compareTo(MIN_PAYMENT) < 0) {
            payment = MIN_PAYMENT;
            BigDecimal[] split = total.divideAndRemainder(MIN_PAYMENT);
            months = split[0].intValue();
            if (split[1].signum() > 0) {
                months++;
            }
        }

        // 5000-LAST-PAYMENT
        BigDecimal lastPayment = total.subtract(payment.multiply(BigDecimal.valueOf(months - 1L)));
        if (lastPayment.compareTo(MIN_PAYMENT) < 0 && months > 1) {
            // Every payment must reach the minimum, the last one too: join it to the one before
            months--;
            lastPayment = lastPayment.add(payment);
        }
        return new PaymentPlan(PlanStatus.PLAN_MADE, months, charge, payment, lastPayment);
    }
}
