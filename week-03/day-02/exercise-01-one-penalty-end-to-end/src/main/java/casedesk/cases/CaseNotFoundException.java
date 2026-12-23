package casedesk.cases;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/** The desk has no case with this number. Until Tuesday, the annotation makes Spring answer 404. */
@ResponseStatus(HttpStatus.NOT_FOUND)
public class CaseNotFoundException extends RuntimeException {

    public CaseNotFoundException(int caseId) {
        super("The desk has no case " + caseId + ".");
    }
}
