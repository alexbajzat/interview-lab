package shop;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
public class Estimate {
    @Id Long id;
    @Version long revision;
    @Column(nullable = false, precision = 12, scale = 2)
    BigDecimal price;
    boolean approved;

    protected Estimate() {}

    public Estimate(long id, BigDecimal price) {
        this.id = id;
        this.price = price;
    }
}
