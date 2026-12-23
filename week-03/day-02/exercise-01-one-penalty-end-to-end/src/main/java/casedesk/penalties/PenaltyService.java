package casedesk.penalties;

import casedesk.cases.CaseStore;
import org.springframework.stereotype.Service;

/** Records a late-payment penalty on a case, or refuses to. */
@Service
public class PenaltyService {

    private final CaseStore cases;
    private final LatePaymentRule rule;
    private final PenaltyStore penalties;
    private final CaseNotes notes;

    public PenaltyService(CaseStore cases, LatePaymentRule rule, PenaltyStore penalties, CaseNotes notes) {
        this.cases = cases;
        this.rule = rule;
        this.penalties = penalties;
        this.notes = notes;
    }

    public PenaltyView record(int caseId, PenaltyRequest request) {
        throw new UnsupportedOperationException("Not written yet.");
    }
}
