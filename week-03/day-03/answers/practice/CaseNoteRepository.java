package practice;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

interface CaseNoteRepository extends JpaRepository<CaseNote, Integer> {

    @Query("""
        SELECT n FROM CaseNote n
        JOIN FETCH n.worker
        WHERE n.noteId = :noteId
        """)
    Optional<CaseNote> findWithWorker(Integer noteId);
}
