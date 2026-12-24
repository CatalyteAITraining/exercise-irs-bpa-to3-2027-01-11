package casedesk.penalties;

/** Where the notes that explain a case's changes are kept. */
public interface CaseNotes {

    void add(int caseId, String workerNo, String note);
}
