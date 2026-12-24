package casedesk.payments;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** Keeps the payments. A payment has no posting date until the bank has confirmed it. */
@Repository
public class PaymentStore {

    private final JdbcClient jdbc;

    public PaymentStore(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public void add(ImportedPayment payment) {
        jdbc.sql("INSERT INTO payment (case_id, paid_on, amount) VALUES (:caseId, :paidOn, :amount)")
                .param("caseId", payment.caseId())
                .param("paidOn", payment.paidOn())
                .param("amount", payment.amount())
                .update();
    }
}
