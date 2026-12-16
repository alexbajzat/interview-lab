package shop;

import org.springframework.data.jpa.repository.JpaRepository;

public interface Ledger extends JpaRepository<Tender, Long> {}
