package casedesk.payments;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Takes the payments of the day from the nightly import, one request for each. */
@RestController
public class PaymentImportController {

    private final PaymentStore payments;

    public PaymentImportController(PaymentStore payments) {
        this.payments = payments;
    }

    @PostMapping("/api/imports/payments")
    @ResponseStatus(HttpStatus.CREATED)
    public void add(@Valid @RequestBody ImportedPayment payment) {
        payments.add(payment);
    }
}
