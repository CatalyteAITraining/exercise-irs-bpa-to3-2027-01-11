package casedesk.penalties;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Repository;

/** Keeps the notes in memory. They are gone when the service stops. */
@Repository
public class InMemoryCaseNotes implements CaseNotes {

    private record CaseNote(int caseId, String workerNo, String note) {
    }

    private final List<CaseNote> notes = new ArrayList<>();

    @Override
    public synchronized void add(int caseId, String workerNo, String note) {
        notes.add(new CaseNote(caseId, workerNo, note));
    }
}
