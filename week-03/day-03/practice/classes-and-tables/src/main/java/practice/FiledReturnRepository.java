package practice;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

interface FiledReturnRepository extends
    JpaRepository<FiledReturn, Integer> {

    Optional<FiledReturn>
        findByReturnNo(String returnNo);

    @Query("""
        SELECT r FROM FiledReturn r
        JOIN FETCH r.taxpayer
        WHERE r.returnNo = :returnNo
        """)
    Optional<FiledReturn>
        findWithTaxpayer(String returnNo);

    @Query("""
        SELECT r FROM FiledReturn r
        JOIN FETCH r.taxpayer
        """)
    List<FiledReturn> findAllWithTaxpayer();
}
