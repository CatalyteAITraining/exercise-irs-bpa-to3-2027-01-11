package casedesk.penalties;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PenaltyRepository extends JpaRepository<LatePaymentPenalty, Integer> {

    boolean existsByCaseId(int caseId);
}
