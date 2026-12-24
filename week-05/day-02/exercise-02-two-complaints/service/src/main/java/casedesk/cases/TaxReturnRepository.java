package casedesk.cases;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface TaxReturnRepository extends JpaRepository<TaxReturn, Integer> {

    Optional<TaxReturn> findByReturnNo(String returnNo);
}
