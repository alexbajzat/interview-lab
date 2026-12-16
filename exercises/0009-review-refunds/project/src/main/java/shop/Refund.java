package shop;

import jakarta.persistence.*;

@Entity
@Table(indexes = @Index(name = "work_queue", columnList = "state, id"))
public class Refund {
    enum State { PENDING, SENT, DECLINED }
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) Long id;
    @Version long revision;
    long charge;
    long cents;
    @Enumerated(EnumType.STRING) State state = State.PENDING;
    String receipt;

    protected Refund() {}

    Refund(long charge, long cents) {
        this.charge = charge;
        this.cents = cents;
    }
}
