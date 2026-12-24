package casedesk.reports;

import java.util.List;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** The open cases of each office, counted once for the office of the case's lead. */
@Repository
public class OfficeReport {

    private static final String OPEN_CASES_BY_OFFICE = """
            SELECT w.office, COUNT(c.case_id) AS open_cases, COALESCE(SUM(c.balance_due), 0) AS balance_due,
                   RANK() OVER (ORDER BY COALESCE(SUM(c.balance_due), 0) DESC) AS place
            FROM case_worker w
            LEFT JOIN case_assignment a ON a.worker_no = w.worker_no AND a.role = 'lead'
            LEFT JOIN tax_case c ON c.case_id = a.case_id AND c.status = 'open'
            GROUP BY w.office
            ORDER BY place, w.office
            """;

    private final JdbcClient jdbc;

    public OfficeReport(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public List<OfficeRow> openCasesByOffice() {
        return jdbc.sql(OPEN_CASES_BY_OFFICE).query(OfficeRow.class).list();
    }
}
