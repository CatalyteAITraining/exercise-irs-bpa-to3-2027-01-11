package casedesk.cases;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;

/** Keeps the cases in PostgreSQL. */
@Repository
public class JpaCaseStore implements CaseStore {

    private final TaxCaseRepository cases;
    private final TaxReturnRepository returns;

    public JpaCaseStore(TaxCaseRepository cases, TaxReturnRepository returns) {
        this.cases = cases;
        this.returns = returns;
    }

    @Override
    public List<CaseView> all() {
        return cases.findAllWithReturns().stream().map(found -> view(found)).toList();
    }

    @Override
    public Optional<CaseView> find(int caseId) {
        return cases.findWithReturn(caseId).map(found -> view(found));
    }

    @Override
    public CaseView open(NewCase newCase) {
        TaxReturn taxReturn = returns.findByReturnNo(newCase.returnNo())
                .orElseThrow(() -> new ReturnNotFoundException(newCase.returnNo()));
        TaxCase opened = cases.save(new TaxCase(taxReturn, newCase.issue(), newCase.balanceDue()));
        return view(opened);
    }

    @Override
    public CaseView close(int caseId) {
        TaxCase found = cases.findWithReturn(caseId).orElseThrow(() -> new CaseNotFoundException(caseId));
        found.close(LocalDate.now());
        cases.save(found);
        return view(found);
    }

    private static CaseView view(TaxCase taxCase) {
        return new CaseView(taxCase.getCaseId(), taxCase.getTaxReturn().getReturnNo(), taxCase.getIssue(),
                taxCase.getStatus(), taxCase.getOpenedOn(), taxCase.getBalanceDue());
    }
}
