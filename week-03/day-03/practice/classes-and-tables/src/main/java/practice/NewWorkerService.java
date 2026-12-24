package practice;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Adds a case worker and that worker's first case. Two saves, one piece of the desk's work. */
@Service
public class NewWorkerService {

    private final JdbcClient jdbc;

    public NewWorkerService(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    // Supplied without a transaction. In "Your turn", you type @Transactional on the line above the method.
    public void add(String workerNo,
            String name, int firstCaseId) {
        insertWorker(workerNo, name);
        if (isClosed(firstCaseId)) {
            throw new IllegalStateException(
                "The first case is closed.");
        }
        assign(firstCaseId, workerNo);
    }

    private void insertWorker(String workerNo, String name) {
        jdbc.sql("INSERT INTO case_worker (worker_no, worker_name, office) VALUES (:workerNo, :name, 'Dayton')")
                .param("workerNo", workerNo)
                .param("name", name)
                .update();
    }

    private boolean isClosed(int caseId) {
        return jdbc.sql("SELECT status = 'closed' FROM tax_case WHERE case_id = :caseId")
                .param("caseId", caseId)
                .query(Boolean.class)
                .single();
    }

    private void assign(int caseId, String workerNo) {
        jdbc.sql("INSERT INTO case_assignment (case_id, worker_no, assigned_on, role) "
                + "VALUES (:caseId, :workerNo, CURRENT_DATE, 'lead')")
                .param("caseId", caseId)
                .param("workerNo", workerNo)
                .update();
    }
}
