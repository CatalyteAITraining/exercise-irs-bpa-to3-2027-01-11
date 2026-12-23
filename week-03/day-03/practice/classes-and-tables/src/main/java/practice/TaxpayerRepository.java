package practice;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface TaxpayerRepository extends JpaRepository<Taxpayer, Integer> {

    Optional<Taxpayer> findByTaxpayerRef(String taxpayerRef);
}
