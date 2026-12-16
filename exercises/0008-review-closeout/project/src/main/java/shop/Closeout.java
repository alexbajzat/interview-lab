package shop;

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
}
