package casedesk.penalties;

import java.time.LocalDate;

/** The tax was paid by its due date, so there is no penalty to record. */
public class NotLateException extends RuntimeException {

    public NotLateException(LocalDate dueOn, LocalDate paidOn) {
        super("The tax was due on " + dueOn + " and paid on " + paidOn + ", so it was not late.");
    }
}
