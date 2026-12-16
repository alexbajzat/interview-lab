package shop;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;

public interface Estimates extends JpaRepository<Estimate, Long> {

    @Modifying
    @Query("""
        update Estimate e
           set e.approved = true, e.revision = e.revision + 1
         where e.id = :id and e.approved = false
        """)
    int authorize(long id);
}
