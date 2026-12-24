package casedesk.callbacks;

import java.util.Optional;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** Keeps the planned calls in the table callback. */
@Repository
public class CallbackStore {

    private final JdbcClient jdbc;

    public CallbackStore(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public Optional<Callback> find(int caseId) {
        return jdbc.sql("SELECT case_id, worker_no, call_on, note FROM callback WHERE case_id = :caseId")
                .param("caseId", caseId)
                .query(Callback.class).optional();
    }

    /** Adds the row of the case. When the case has one already, it changes that row. */
    public void save(Callback callback) {
        jdbc.sql("""
                INSERT INTO callback (case_id, worker_no, call_on, note) VALUES (:caseId, :workerNo, :callOn, :note)
                ON CONFLICT (case_id) DO UPDATE
                SET worker_no = EXCLUDED.worker_no, call_on = EXCLUDED.call_on, note = EXCLUDED.note
                """)
                .param("caseId", callback.caseId())
                .param("workerNo", callback.workerNo())
                .param("callOn", callback.callOn())
                .param("note", callback.note())
                .update();
    }
}
