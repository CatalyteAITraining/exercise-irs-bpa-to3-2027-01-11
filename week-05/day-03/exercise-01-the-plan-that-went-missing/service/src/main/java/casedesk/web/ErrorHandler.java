package casedesk.web;

import java.util.List;

import casedesk.calendar.CalendarErrorException;
import casedesk.calendar.CalendarTimeoutException;
import casedesk.callbacks.CallbackNotFoundException;
import casedesk.cases.CaseNotFoundException;
import casedesk.cases.ReturnNotFoundException;
import casedesk.closing.BalanceTooHighException;
import casedesk.closing.CaseNotOpenException;
import casedesk.penalties.CaseClosedException;
import casedesk.penalties.NotLateException;
import casedesk.penalties.PenaltyExistsException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/** The one class that turns an exception into an error answer. Spring picks the method whose exception fits best. */
@RestControllerAdvice
public class ErrorHandler {

    private static final Logger log = LoggerFactory.getLogger(ErrorHandler.class);

    /** One or more fields break a rule written on the request's record. The answer names the fields. */
    @ExceptionHandler
    ProblemDetail brokenFields(MethodArgumentNotValidException e) {
        List<String> fields = e.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField())
                .distinct()
                .sorted()
                .toList();
        ProblemDetail answer = problem(HttpStatus.BAD_REQUEST, "CHECK_THE_FIELDS", "Some fields break their rules.");
        answer.setProperty("fields", fields);
        return answer;
    }

    /** The body is not JSON, a value in it has the wrong type, or the path holds words where a number belongs. */
    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    ProblemDetail unreadable() {
        return problem(HttpStatus.BAD_REQUEST, "CHECK_THE_FIELDS", "The request could not be read.");
    }

    @ExceptionHandler
    ProblemDetail caseNotFound(CaseNotFoundException e) {
        return problem(HttpStatus.NOT_FOUND, "CASE_NOT_FOUND", e.getMessage());
    }

    @ExceptionHandler
    ProblemDetail returnNotFound(ReturnNotFoundException e) {
        return problem(HttpStatus.NOT_FOUND, "RETURN_NOT_FOUND", e.getMessage());
    }

    @ExceptionHandler
    ProblemDetail callbackNotFound(CallbackNotFoundException e) {
        return problem(HttpStatus.NOT_FOUND, "CALLBACK_NOT_FOUND", e.getMessage());
    }

    @ExceptionHandler
    ProblemDetail caseClosed(CaseClosedException e) {
        return problem(HttpStatus.CONFLICT, "CASE_CLOSED", e.getMessage());
    }

    @ExceptionHandler
    ProblemDetail caseNotOpen(CaseNotOpenException e) {
        return problem(HttpStatus.CONFLICT, "CASE_NOT_OPEN", e.getMessage());
    }

    @ExceptionHandler
    ProblemDetail balanceTooHigh(BalanceTooHighException e) {
        return problem(HttpStatus.CONFLICT, "BALANCE_TOO_HIGH", e.getMessage());
    }

    @ExceptionHandler
    ProblemDetail penaltyExists(PenaltyExistsException e) {
        return problem(HttpStatus.CONFLICT, "PENALTY_EXISTS", e.getMessage());
    }

    @ExceptionHandler
    ProblemDetail notLate(NotLateException e) {
        return problem(HttpStatus.UNPROCESSABLE_CONTENT, "NOT_LATE", e.getMessage());
    }

    /** One of the database's own rules refused a row. The log names the rule; the answer does not. */
    @ExceptionHandler
    ProblemDetail databaseRule(DataIntegrityViolationException e) {
        log.warn("The database refused a row: {}", e.getMostSpecificCause().getMessage());
        return problem(HttpStatus.CONFLICT, "DATABASE_RULE", "The database refused this: it breaks one of its rules.");
    }

    @ExceptionHandler
    ProblemDetail calendarError(CalendarErrorException e) {
        log.warn("{}", e.getMessage());
        return problem(HttpStatus.BAD_GATEWAY, "CALENDAR_ERROR", "The calendar service could not answer.");
    }

    @ExceptionHandler
    ProblemDetail calendarTimeout(CalendarTimeoutException e) {
        log.warn("{}", e.getMessage());
        return problem(HttpStatus.GATEWAY_TIMEOUT, "CALENDAR_TIMEOUT", "The calendar service did not answer in time.");
    }

    /** Everything no other method here handles. The answer gives no detail; the log has it. */
    @ExceptionHandler
    ProblemDetail anythingElse(Exception e) {
        // Spring's own refusals, such as an address nobody answers, already know their status.
        if (e instanceof ErrorResponse known) {
            HttpStatus status = HttpStatus.valueOf(known.getStatusCode().value());
            return problem(status, status.name(), "The service does not answer this request.");
        }
        log.error("Unexpected failure", e);
        return problem(HttpStatus.INTERNAL_SERVER_ERROR, "UNEXPECTED", "Something went wrong in the service.");
    }

    private static ProblemDetail problem(HttpStatus status, String code, String detail) {
        ProblemDetail answer = ProblemDetail.forStatusAndDetail(status, detail);
        answer.setProperty("code", code);
        return answer;
    }
}
