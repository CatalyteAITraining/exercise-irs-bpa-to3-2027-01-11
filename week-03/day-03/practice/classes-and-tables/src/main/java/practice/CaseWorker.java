package practice;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** One row of case_worker. Its key is a number that people type. That is the trap this class shows. */
@Entity
@Table(name = "case_worker")
public class CaseWorker {

    @Id
    private String workerNo;

    private String workerName;
    private String office;

    protected CaseWorker() {
    }

    public CaseWorker(String workerNo, String workerName, String office) {
        this.workerNo = workerNo;
        this.workerName = workerName;
        this.office = office;
    }

    public String getWorkerNo() {
        return workerNo;
    }

    public String getWorkerName() {
        return workerName;
    }

    public String getOffice() {
        return office;
    }
}
