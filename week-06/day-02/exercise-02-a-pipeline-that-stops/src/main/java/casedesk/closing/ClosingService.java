package casedesk.closing;

import casedesk.cases.CaseNotFoundException;
import casedesk.cases.CaseStore;
import casedesk.cases.CaseView;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/** Closes a case, or refuses to. */
@Service
public class ClosingService {

    private static final Logger log = LoggerFactory.getLogger(ClosingService.class);

    private final CaseStore cases;
    private final ClosingRule rule;

    public ClosingService(CaseStore cases, ClosingRule rule) {
        this.cases = cases;
        this.rule = rule;
    }

    public CaseView close(int caseId) {
        CaseView taxCase = cases.find(caseId).orElseThrow(() -> new CaseNotFoundException(caseId));
        if (!taxCase.status().equals("open")) {
            throw new CaseNotOpenException(caseId, taxCase.status());
        }
        if (!rule.mayClose(taxCase.balanceDue())) {
            throw new BalanceTooHighException(caseId);
        }
        CaseView closed = cases.close(caseId);
        log.info("Case closed caseId={}", caseId);
        return closed;
    }
}
