package helpdesk;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Turns a refusal into an answer. */
@RestControllerAdvice
public class ErrorHandler {

    private static final Logger log = LoggerFactory.getLogger(ErrorHandler.class);

    @ExceptionHandler
    ProblemDetail unknown(UnknownExtensionException refused) {
        log.warn("Call refused: no such extension");
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "The phone directory doesn't have this extension.");
    }
}
