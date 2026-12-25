package casedesk.payments;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Takes the payments of the day from the nightly import, one request for each. */
@RestController
public class PaymentImportController {

    private static final Logger log = LoggerFactory.getLogger(PaymentImportController.class);

    private final PaymentStore payments;
    private final Counter imported;

    public PaymentImportController(PaymentStore payments, MeterRegistry metrics) {
        this.payments = payments;
        this.imported = Counter.builder("casedesk.payments.imported")
                .description("Payments saved by the nightly import since the service started")
                .register(metrics);
    }

    @PostMapping("/api/imports/payments")
    @ResponseStatus(HttpStatus.CREATED)
    public void add(@Valid @RequestBody ImportedPayment payment) {
        payments.add(payment);
        imported.increment();
        log.info("Payment imported caseId={}", payment.caseId());
    }
}
