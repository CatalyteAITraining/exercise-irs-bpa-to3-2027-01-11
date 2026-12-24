package phoneduty;

import java.time.LocalDate;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** Keeps the duties in the table phone_duty. */
@Repository
public class DutyStore {

    private final JdbcClient jdbc;

    public DutyStore(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    /** Changes the row of the day. When there was none, it adds one. */
    public void save(LocalDate day, Duty duty) {
        int changed = jdbc.sql("""
                UPDATE phone_duty SET worker_no = :workerNo
                WHERE duty_day = :day
                """)
                .param("workerNo", duty.workerNo())
                .param("day", day)
                .update();
        if (changed == 0) {
            jdbc.sql("INSERT INTO phone_duty (duty_day, worker_no, extension) VALUES (:day, :workerNo, :extension)")
                    .param("day", day)
                    .param("workerNo", duty.workerNo())
                    .param("extension", duty.extension())
                    .update();
        }
    }
}
