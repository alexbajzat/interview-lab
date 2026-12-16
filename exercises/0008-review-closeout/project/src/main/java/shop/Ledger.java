package shop;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;

public interface Ledger extends JpaRepository<Tender, Long> {

    interface Breakdown {
        String getMethod();
        long getNetCents();
        long getPayments();
        long getInvoices();
    }

    @Query(value = """
        SELECT t.method AS method, SUM(t.cents) AS netCents,
               COUNT(*) AS payments, COUNT(DISTINCT a.invoice_id) AS invoices
          FROM tender t JOIN allocation a ON a.tender_id = t.id
         WHERE t.shop = :shop AND t.settled = TRUE
           AND CAST(t.posted AS DATE) = :day
         GROUP BY t.method ORDER BY t.method
        """, nativeQuery = true)
    List<Breakdown> byMethod(long shop, LocalDate day);

    @Query("""
        select coalesce(sum(t.cents), 0) from Tender t
         where t.shop = :shop and t.settled = true
           and t.posted >= :start and t.posted < :end
        """)
    long total(long shop, LocalDateTime start, LocalDateTime end);
}
