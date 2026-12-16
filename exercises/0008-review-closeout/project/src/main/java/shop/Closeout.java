package shop;

import java.time.LocalDate;
import java.util.List;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

@Service
public class Closeout {
    private final Ledger ledger;

    Closeout(Ledger ledger) {
        this.ledger = ledger;
    }

    public long receipt(long shop, long id) {
        return ledger.findById(id).filter(t -> t.shop == shop && t.settled).orElseThrow().cents;
    }

    public record Report(long netCents, List<Ledger.Breakdown> methods) {}

    @Transactional(readOnly = true)
    public Report daily(long shop, LocalDate day) {
        var rows = ledger.byMethod(shop, day);
        long net = ledger.total(shop, day.atStartOfDay(), day.plusDays(1).atStartOfDay());
        return new Report(net, rows);
    }
}
