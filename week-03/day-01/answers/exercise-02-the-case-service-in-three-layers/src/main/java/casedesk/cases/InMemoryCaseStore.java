package casedesk.cases;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Repository;

/** Keeps the cases in memory. They are gone when the service stops. */
@Repository
public class InMemoryCaseStore implements CaseStore {

    private final Map<Integer, CaseView> cases = new HashMap<>();
    private int nextCaseId = 1053;

    public InMemoryCaseStore(CaseDeskSettings settings) {
        if (settings.sampleCases()) {
            for (CaseView sample : SampleCases.all()) {
                cases.put(sample.caseId(), sample);
            }
        }
    }

    // synchronized: every request shares this one object, so only one at a time may use the map.
    @Override
    public synchronized Optional<CaseView> find(int caseId) {
        return Optional.ofNullable(cases.get(caseId));
    }

    @Override
    public synchronized CaseView open(NewCase newCase) {
        CaseView opened = new CaseView(nextCaseId, newCase.returnNo(), newCase.issue(), "open", LocalDate.now(),
                newCase.balanceDue());
        cases.put(opened.caseId(), opened);
        nextCaseId++;
        return opened;
    }
}
