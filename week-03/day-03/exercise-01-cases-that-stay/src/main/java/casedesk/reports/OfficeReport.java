package casedesk.reports;

import java.util.List;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** The open cases of each office, counted once for the office of the case's lead. */
@Repository
public class OfficeReport {

    private static final String OPEN_CASES_BY_OFFICE = """
            """;

    private final JdbcClient jdbc;

    public OfficeReport(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public List<OfficeRow> openCasesByOffice() {
        return jdbc.sql(OPEN_CASES_BY_OFFICE).query(OfficeRow.class).list();
    }
}
