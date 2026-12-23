package casedesk.cases;

import org.springframework.stereotype.Service;

/** Decides, by the desk's rules. It knows nothing about the web or about how cases are kept. */
@Service
public class CaseService {

    private final CaseStore cases;

    public CaseService(CaseStore cases) {
        this.cases = cases;
    }

    public CaseView find(int caseId) {
        return cases.find(caseId).orElseThrow(() -> new CaseNotFoundException(caseId));
    }

    public CaseView open(NewCase newCase) {
        return cases.open(newCase);
    }

    public CaseView close(int caseId) {
        return cases.close(caseId).orElseThrow(() -> new CaseNotFoundException(caseId));
    }
}
