package shop;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(indexes = @Index(name = "shop_time", columnList = "shop, posted"))
public class Tender {
    @Id Long id;
    long shop;
    LocalDateTime posted;
    long cents;
    String method;
    boolean settled;

    protected Tender() {}

    public Tender(long id, long shop, LocalDateTime posted, long cents, String method, boolean settled) {
        this.id = id;
        this.shop = shop;
        this.posted = posted;
        this.cents = cents;
        this.method = method;
        this.settled = settled;
    }
}
