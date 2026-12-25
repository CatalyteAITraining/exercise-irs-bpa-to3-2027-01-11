package toolshed.loans;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** Keeps the loans. Each statement gives back the columns that a Loan needs. */
@Repository
public class LoanStore {

    private static final String COLUMNS = "loan_id AS id, tool_code AS tool, member, lent_on, due_on, returned_on";

    /** How long a member may keep a tool. */
    private static final int DAYS = 14;

    private final JdbcClient jdbc;

    public LoanStore(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public List<Loan> all() {
        return jdbc.sql("SELECT " + COLUMNS + " FROM loan ORDER BY loan_id").query(Loan.class).list();
    }

    public Loan add(NewLoan loan) {
        return jdbc.sql("INSERT INTO loan (tool_code, member, lent_on, due_on) VALUES (:tool, :member, :lentOn, :dueOn) RETURNING " + COLUMNS)
                .param("tool", loan.tool())
                .param("member", loan.member())
                .param("lentOn", loan.lentOn())
                .param("dueOn", loan.lentOn().plusDays(DAYS))
                .query(Loan.class).single();
    }

    /** Empty when there is no such loan, or when the tool is back already. */
    public Optional<Loan> takeBack(int id, LocalDate day) {
        return jdbc.sql("UPDATE loan SET returned_on = :day WHERE loan_id = :id AND returned_on IS NULL RETURNING " + COLUMNS)
                .param("day", day)
                .param("id", id)
                .query(Loan.class).optional();
    }
}
