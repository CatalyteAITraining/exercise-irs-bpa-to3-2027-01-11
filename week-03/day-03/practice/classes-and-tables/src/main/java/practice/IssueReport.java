package practice;

import java.util.List;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** One count, in SQL we write ourselves. */
@Repository
public class IssueReport {

    private final JdbcClient jdbc;

    public IssueReport(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public List<IssueCount> casesByIssue(String status) {
        return jdbc.sql("""
                SELECT issue, COUNT(*) AS cases
                FROM tax_case
                WHERE status = :status
                GROUP BY issue
                ORDER BY issue
                """)
                .param("status", status)
                .query(IssueCount.class)
                .list();
    }
}
