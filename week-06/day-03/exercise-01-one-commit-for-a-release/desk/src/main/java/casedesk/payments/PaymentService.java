package casedesk.payments;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

import casedesk.cases.CaseNotFoundException;
import casedesk.cases.CaseStore;
import org.springframework.stereotype.Service;

/** Adds up the payments of a case. */
@Service
public class PaymentService {

    private final CaseStore cases;
    private final PaymentStore payments;

    public PaymentService(CaseStore cases, PaymentStore payments) {
        this.cases = cases;
        this.payments = payments;
    }

    public PaymentSummary summary(int caseId) {
        cases.find(caseId).orElseThrow(() -> new CaseNotFoundException(caseId));
        List<Payment> found = payments.ofCase(caseId);
        return new PaymentSummary(caseId, found.size(), total(found), lastPostedOn(found));
    }

    private static BigDecimal total(List<Payment> payments) {
        return payments.stream().map(payment -> payment.amount()).reduce(BigDecimal.ZERO, (a, b) -> a.add(b));
    }

    private static LocalDate lastPostedOn(List<Payment> payments) {
        return payments.stream()
                .map(payment -> payment.postedOn())
                // A payment that the bank has not confirmed yet has no posting date.
                .filter(day -> day != null)
                .max(Comparator.naturalOrder())
                .orElse(null);
    }
}
