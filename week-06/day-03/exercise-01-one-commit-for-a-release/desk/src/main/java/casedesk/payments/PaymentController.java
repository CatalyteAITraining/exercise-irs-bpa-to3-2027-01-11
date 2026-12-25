package casedesk.payments;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

/** Shows what has been paid on a case. */
@RestController
public class PaymentController {

    private final PaymentService service;

    public PaymentController(PaymentService service) {
        this.service = service;
    }

    @GetMapping("/api/cases/{caseId}/payments")
    public PaymentSummary summary(@PathVariable int caseId) {
        return service.summary(caseId);
    }
}
