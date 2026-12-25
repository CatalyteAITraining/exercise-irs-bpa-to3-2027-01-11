package casedesk.cases;

import java.util.List;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Reads the request, calls the service, and gives back the answer. */
@RestController
public class CaseController {

    private final CaseService service;

    public CaseController(CaseService service) {
        this.service = service;
    }

    /** Every case, the newest first. With an issue, only the cases whose issue holds that text. */
    @GetMapping("/api/cases")
    public List<CaseView> list(@RequestParam(required = false) String issue) {
        return issue == null ? service.all() : service.byIssue(issue);
    }

    @GetMapping("/api/cases/{caseId}")
    public CaseView find(@PathVariable int caseId) {
        return service.find(caseId);
    }

    @PostMapping("/api/cases")
    @ResponseStatus(HttpStatus.CREATED)
    public CaseView open(@Valid @RequestBody NewCase newCase) {
        return service.open(newCase);
    }
}
