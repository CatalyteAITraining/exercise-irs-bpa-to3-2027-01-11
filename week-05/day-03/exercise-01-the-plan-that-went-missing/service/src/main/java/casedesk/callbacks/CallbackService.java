package casedesk.callbacks;

import casedesk.cases.CaseNotFoundException;
import casedesk.cases.CaseStore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Plans the call for a case. A new plan takes the place of the old one. */
@Service
public class CallbackService {

    private static final Logger log = LoggerFactory.getLogger(CallbackService.class);

    private final CaseStore cases;
    private final CallbackStore callbacks;

    public CallbackService(CaseStore cases, CallbackStore callbacks) {
        this.cases = cases;
        this.callbacks = callbacks;
    }

    public Callback find(int caseId) {
        return callbacks.find(caseId).orElseThrow(() -> new CallbackNotFoundException(caseId));
    }

    @Transactional
    public Callback plan(int caseId, CallbackRequest request) {
        cases.find(caseId).orElseThrow(() -> new CaseNotFoundException(caseId));
        Callback callback = new Callback(caseId, request.workerNo(), request.callOn(), request.note());
        callbacks.save(callback);
        log.info("Callback saved caseId={} workerNo={} callOn={}", caseId, request.workerNo(), request.callOn());
        return callback;
    }
}
