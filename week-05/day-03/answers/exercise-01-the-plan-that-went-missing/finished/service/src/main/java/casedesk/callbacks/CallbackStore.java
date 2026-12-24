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

    /** Changes the row that is there. When there was none, it adds one. */
    public void save(Callback callback) {
        int changed = jdbc.sql("""
                UPDATE callback SET worker_no = :workerNo, call_on = :callOn, note = :note
                WHERE case_id = :caseId
                """)
                .param("workerNo", callback.workerNo())
                .param("callOn", callback.callOn())
                .param("note", callback.note())
                .param("caseId", callback.caseId())
                .update();
        if (changed == 0) {
            jdbc.sql("INSERT INTO callback (case_id, worker_no, call_on, note) VALUES (:caseId, :workerNo, :callOn, :note)")
                    .param("caseId", callback.caseId())
                    .param("workerNo", callback.workerNo())
                    .param("callOn", callback.callOn())
                    .param("note", callback.note())
                    .update();
        }
    }
}
