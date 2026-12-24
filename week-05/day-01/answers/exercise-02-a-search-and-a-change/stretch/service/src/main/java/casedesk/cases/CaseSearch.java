package casedesk.cases;

import java.util.List;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** Finds cases by a part of their issue. Uppercase and lowercase letters count as the same. */
@Repository
public class CaseSearch {

    private final JdbcClient jdbc;

    public CaseSearch(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    /** The cases whose issue holds this text, the newest first. */
    public List<CaseView> byIssue(String issue) {
        String sql = "SELECT c.case_id, r.return_no, c.issue, c.status, c.opened_on, c.balance_due"
                + " FROM tax_case c JOIN tax_return r ON r.return_id = c.return_id"
                + " WHERE lower(c.issue) LIKE :pattern"
                + " ORDER BY c.case_id DESC";
        return jdbc.sql(sql)
                .param("pattern", "%" + asText(issue.toLowerCase()) + "%")
                .query(CaseView.class).list();
    }

    /** LIKE takes a backslash in front of a sign as "this sign is only text". So the backslash itself comes first. */
    private static String asText(String typed) {
        return typed.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
