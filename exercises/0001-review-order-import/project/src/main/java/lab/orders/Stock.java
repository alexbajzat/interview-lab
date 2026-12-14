package lab.orders;

import jakarta.persistence.*;

@Entity
public class Stock {
    @Id
    private String sku;
    @Column(nullable = false)
    private int available;

    protected Stock() {}
    public Stock(String sku, int available) {
        this.sku = sku;
        this.available = available;
    }
    public int getAvailable() { return available; }
    public void reserve(int quantity) { available -= quantity; }
}
