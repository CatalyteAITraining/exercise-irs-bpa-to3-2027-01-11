package toolshed.loans;

import java.util.List;

import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/loans")
public class LoanController {

    private static final Logger LOG = LoggerFactory.getLogger(LoanController.class);

    private final LoanStore loans;

    public LoanController(LoanStore loans) {
        this.loans = loans;
    }

    @GetMapping
    public List<Loan> all() {
        return loans.all();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Loan lend(@Valid @RequestBody NewLoan loan) {
        return loans.add(loan);
    }

    @PostMapping("/{id}/return")
    public Loan takeBack(@PathVariable int id, @Valid @RequestBody ToolBack back) {
        return loans.takeBack(id, back.returnedOn())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No tool is out under this number."));
    }

    /** The database refused the loan. Mostly the tool is out already, or the shed has no such tool. The log says which rule it was. */
    @ExceptionHandler
    ProblemDetail refused(DataIntegrityViolationException e) {
        LOG.warn("The database refused the loan: {}", e.getMostSpecificCause().getMessage().lines().findFirst().orElse(""));
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "This tool can't be lent now.");
    }
}
