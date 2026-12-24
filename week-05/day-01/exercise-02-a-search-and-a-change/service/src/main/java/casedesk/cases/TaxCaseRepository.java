package casedesk.cases;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface TaxCaseRepository extends JpaRepository<TaxCase, Integer> {

    // One query brings the case and its return. The names are the classes and their fields, not the tables.
    @Query("SELECT c FROM TaxCase c JOIN FETCH c.taxReturn WHERE c.caseId = :caseId")
    Optional<TaxCase> findWithReturn(int caseId);

    @Query("SELECT c FROM TaxCase c JOIN FETCH c.taxReturn ORDER BY c.caseId DESC")
    List<TaxCase> findAllWithReturns();
}
