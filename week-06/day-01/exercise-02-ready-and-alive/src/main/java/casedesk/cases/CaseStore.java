package casedesk.cases;

import java.util.List;
import java.util.Optional;

/** Where the desk's cases are kept. The service knows only this, never which store it has. */
public interface CaseStore {

    /** Every case, the newest first. */
    List<CaseView> all();

    Optional<CaseView> find(int caseId);

    /** Keeps a new case. The store gives it the next number, the status "open" and today's date. */
    CaseView open(NewCase newCase);

    /** Closes a case, with today as its closing date. */
    CaseView close(int caseId);
}
