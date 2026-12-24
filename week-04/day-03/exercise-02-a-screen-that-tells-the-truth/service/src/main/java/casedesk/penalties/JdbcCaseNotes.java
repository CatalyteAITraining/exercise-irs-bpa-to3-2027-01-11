package casedesk.penalties;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** Keeps the notes in the table case_note. The database adds the number and the date. */
@Repository
public class JdbcCaseNotes implements CaseNotes {

    private final JdbcClient jdbc;

    public JdbcCaseNotes(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void add(int caseId, String workerNo, String note) {
        jdbc.sql("INSERT INTO case_note (case_id, worker_no, note) VALUES (:caseId, :workerNo, :note)")
                .param("caseId", caseId)
                .param("workerNo", workerNo)
                .param("note", note)
                .update();
    }
}
