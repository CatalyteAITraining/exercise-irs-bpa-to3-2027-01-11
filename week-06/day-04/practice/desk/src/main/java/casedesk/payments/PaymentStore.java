package casedesk.payments;

import java.util.List;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** Keeps the payments. A payment has no posting date until the bank has confirmed it. */
@Repository
public class PaymentStore {

    private final JdbcClient jdbc;

    public PaymentStore(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    /** The payments of one case, the oldest first. */
    public List<Payment> ofCase(int caseId) {
        return jdbc.sql("SELECT paid_on, posted_on, amount FROM payment WHERE case_id = :caseId ORDER BY paid_on, payment_id")
                .param("caseId", caseId)
                .query(Payment.class).list();
    }

    public void add(ImportedPayment payment) {
        jdbc.sql("INSERT INTO payment (case_id, paid_on, amount) VALUES (:caseId, :paidOn, :amount)")
                .param("caseId", payment.caseId())
                .param("paidOn", payment.paidOn())
                .param("amount", payment.amount())
                .update();
    }
}
