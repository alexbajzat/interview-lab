package shop;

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
}
