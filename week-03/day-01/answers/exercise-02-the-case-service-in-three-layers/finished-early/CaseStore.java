package casedesk.cases;

import java.util.List;
import java.util.Optional;

/** Where the desk's cases are kept. The service knows only this, never which store it has. */
public interface CaseStore {

    Optional<CaseView> find(int caseId);

    /** The cases with this status, in the order of their numbers. */
    List<CaseView> withStatus(String status);

    /** Keeps a new case. The store gives it the next number, the status "open" and today's date. */
    CaseView open(NewCase newCase);
}
