package practice;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CaseWorkerRepository extends JpaRepository<CaseWorker, String> {

    List<CaseWorker> findByOfficeOrderByWorkerNo(String office);
}
