package shop;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface Refunds extends JpaRepository<Refund, Long> {

    List<Refund> findFirst50ByStateOrderById(Refund.State state);
}
