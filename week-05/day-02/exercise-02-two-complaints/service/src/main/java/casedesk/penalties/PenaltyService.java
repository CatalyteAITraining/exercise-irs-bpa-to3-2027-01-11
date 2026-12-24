package casedesk.penalties;

import java.math.BigDecimal;

import casedesk.cases.CaseNotFoundException;
import casedesk.cases.CaseStore;
import casedesk.cases.CaseView;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Records a late-payment penalty on a case, or refuses to. */
@Service
public class PenaltyService {

    private static final Logger log = LoggerFactory.getLogger(PenaltyService.class);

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

    @Transactional
    public PenaltyView record(int caseId, PenaltyRequest request) {
        CaseView taxCase = cases.find(caseId).orElseThrow(() -> new CaseNotFoundException(caseId));
        if (taxCase.status().equals("closed")) {
            throw new CaseClosedException(caseId);
        }
        if (penalties.existsForCase(caseId)) {
            throw new PenaltyExistsException(caseId);
        }
        if (!request.paidOn().isAfter(request.dueOn())) {
            throw new NotLateException(request.dueOn(), request.paidOn());
        }

        int months = rule.months(request.dueOn(), request.paidOn());
        BigDecimal amount = rule.amount(request.unpaidTax(), months);
        LatePaymentPenalty penalty = new LatePaymentPenalty(caseId, request.unpaidTax(), request.dueOn(),
                request.paidOn(), months, amount);

        penalties.save(penalty);
        notes.add(caseId, request.workerNo(), request.note());

        log.info("Late-payment penalty recorded caseId={} penaltyId={}", caseId, penalty.getPenaltyId());
        return new PenaltyView(penalty.getPenaltyId(), caseId, months, amount);
    }
}
