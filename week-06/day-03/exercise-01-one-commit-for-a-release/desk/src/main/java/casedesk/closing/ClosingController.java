package casedesk.closing;

import casedesk.cases.CaseView;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

/** Closes a case. The answer is the case as it is afterwards. */
@RestController
public class ClosingController {

    private final ClosingService service;

    public ClosingController(ClosingService service) {
        this.service = service;
    }

    @PostMapping("/api/cases/{caseId}/closing")
    public CaseView close(@PathVariable int caseId) {
        return service.close(caseId);
    }
}
