package lab.orders;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface OrderRepository extends JpaRepository<PurchaseOrder, Long> {
    @Query(value = "select distinct o from PurchaseOrder o left join fetch o.lines order by o.id desc",
           countQuery = "select count(o) from PurchaseOrder o")
    Page<PurchaseOrder> history(Pageable pageable);
}
