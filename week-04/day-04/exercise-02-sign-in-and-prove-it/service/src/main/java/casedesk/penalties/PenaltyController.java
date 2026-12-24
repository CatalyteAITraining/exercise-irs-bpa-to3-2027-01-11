package casedesk.penalties;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Reads the request, has its fields checked, calls the service, and gives back the answer. */
@RestController
public class PenaltyController {

    private final PenaltyService service;

    public PenaltyController(PenaltyService service) {
        this.service = service;
    }

    @PostMapping("/api/cases/{caseId}/penalties")
    @ResponseStatus(HttpStatus.CREATED)
    public PenaltyView record(@PathVariable int caseId, @Valid @RequestBody PenaltyRequest request) {
        return service.record(caseId, request);
    }
}
