package casedesk.cases;

import java.util.List;

import org.springframework.stereotype.Service;

/** Decides, by the desk's rules. It knows nothing about the web or about how cases are kept. */
@Service
public class CaseService {

    private final CaseStore cases;
    private final CaseSearch search;

    public CaseService(CaseStore cases, CaseSearch search) {
        this.cases = cases;
        this.search = search;
    }

    public List<CaseView> all() {
        return cases.all();
    }

    public List<CaseView> byIssue(String issue) {
        return search.byIssue(issue);
    }

    public CaseView find(int caseId) {
        return cases.find(caseId).orElseThrow(() -> new CaseNotFoundException(caseId));
    }

    public CaseView open(NewCase newCase) {
        return cases.open(newCase);
    }
}
