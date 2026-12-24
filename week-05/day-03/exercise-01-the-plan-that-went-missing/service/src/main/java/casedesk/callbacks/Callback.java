package casedesk.callbacks;

import java.time.LocalDate;

/** The planned call for a case, as the desk keeps it. */
public record Callback(int caseId, String workerNo, LocalDate callOn, String note) {
}
