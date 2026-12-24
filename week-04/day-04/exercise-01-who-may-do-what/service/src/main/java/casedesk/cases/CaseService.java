package casedesk.cases;

import java.util.List;

import org.springframework.stereotype.Service;

/** Decides, by the desk's rules. It knows nothing about the web or about how cases are kept. */
@Service
public class CaseService {

    private final CaseStore cases;

    public CaseService(CaseStore cases) {
        this.cases = cases;
    }

    public List<CaseView> all() {
        return cases.all();
    }

    public CaseView find(int caseId) {
        return cases.find(caseId).orElseThrow(() -> new CaseNotFoundException(caseId));
    }

    public CaseView open(NewCase newCase) {
        return cases.open(newCase);
    }
}
