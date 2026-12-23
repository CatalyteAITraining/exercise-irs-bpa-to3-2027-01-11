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

    public void addWithoutTransaction(String workerNo, String name, int firstCaseId) {
        saveBoth(workerNo, name, firstCaseId);
    }

    @Transactional
    public void addInTransaction(String workerNo, String name, int firstCaseId) {
        saveBoth(workerNo, name, firstCaseId);
    }

    private void saveBoth(String workerNo, String name, int firstCaseId) {
        jdbc.sql("INSERT INTO case_worker (worker_no, worker_name, office) VALUES (:workerNo, :name, 'Dayton')")
                .param("workerNo", workerNo)
                .param("name", name)
                .update();
        if (isClosed(firstCaseId)) {
            throw new IllegalStateException("Case " + firstCaseId + " is closed.");
        }
        jdbc.sql("INSERT INTO case_assignment (case_id, worker_no, assigned_on, role) "
                + "VALUES (:caseId, :workerNo, CURRENT_DATE, 'lead')")
                .param("caseId", firstCaseId)
                .param("workerNo", workerNo)
                .update();
    }

    private boolean isClosed(int caseId) {
        return jdbc.sql("SELECT status = 'closed' FROM tax_case WHERE case_id = :caseId")
                .param("caseId", caseId)
                .query(Boolean.class)
                .single();
    }
}
