package casedesk.callbacks;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/** The planned call of a case. A case has one at most. */
@RestController
public class CallbackController {

    private final CallbackService service;

    public CallbackController(CallbackService service) {
        this.service = service;
    }

    @GetMapping("/api/cases/{caseId}/callback")
    public Callback find(@PathVariable int caseId) {
        return service.find(caseId);
    }

    @PutMapping("/api/cases/{caseId}/callback")
    public Callback plan(@PathVariable int caseId, @Valid @RequestBody CallbackRequest request) {
        return service.plan(caseId, request);
    }
}
