package casedesk.cases;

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
    public Optional<CaseView> close(int caseId) {
        Optional<TaxCase> found = cases.findWithReturn(caseId);
        found.ifPresent(taxCase -> {
            taxCase.close();
            cases.save(taxCase);
        });
        return found.map(taxCase -> view(taxCase));
    }

    private static CaseView view(TaxCase taxCase) {
        return new CaseView(taxCase.getCaseId(), taxCase.getTaxReturn().getReturnNo(), taxCase.getIssue(),
                taxCase.getStatus(), taxCase.getOpenedOn(), taxCase.getBalanceDue());
    }
}
