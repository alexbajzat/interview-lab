package shop;

import org.springframework.jdbc.core.JdbcTemplate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import java.time.LocalDateTime;
import java.util.NoSuchElementException;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest
class CloseoutTest {
    @Autowired Ledger ledger;
    @Autowired Closeout closeout;
    final LocalDateTime noon = LocalDateTime.parse("2026-05-01T12:00:00");

    @Test
    void receiptIsScopedToShopAndSettlement() {
        ledger.save(new Tender(1, 8, noon, 5000, "CARD", true));
        ledger.save(new Tender(2, 8, noon, 5000, "CASH", false));
        assertThat(closeout.receipt(8, 1)).isEqualTo(5000);
        assertThatThrownBy(() -> closeout.receipt(7, 1)).isInstanceOf(NoSuchElementException.class);
        assertThatThrownBy(() -> closeout.receipt(8, 2)).isInstanceOf(NoSuchElementException.class);
    }

    @Autowired JdbcTemplate db;

    @Test
    void reconcilesCardActivity() {
        ledger.save(new Tender(3, 9, noon, 4200, "CARD", true));
        ledger.save(new Tender(4, 9, noon, -200, "CARD", true));
        ledger.save(new Tender(5, 9, noon.plusDays(1), 900, "CASH", true));
        db.update("INSERT INTO allocation VALUES (1, 3, 55, 4200), (2, 4, 55, -200)");

        var report = closeout.daily(9, noon.toLocalDate());
        assertThat(report.netCents()).isEqualTo(4000);
        assertThat(report.methods()).singleElement().satisfies(row -> {
            assertThat(row.getMethod()).isEqualTo("CARD");
            assertThat(row.getNetCents()).isEqualTo(4000);
            assertThat(row.getPayments()).isEqualTo(2);
            assertThat(row.getInvoices()).isEqualTo(1);
        });
    }

    @Test
    void emptyShop() {
        var report = closeout.daily(10, noon.toLocalDate());
        assertThat(report.netCents()).isZero();
        assertThat(report.methods()).isEmpty();
    }
}
