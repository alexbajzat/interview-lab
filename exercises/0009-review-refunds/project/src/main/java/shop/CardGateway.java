package shop;

import java.util.UUID;
import java.util.concurrent.TimeoutException;

public interface CardGateway {
    class Declined extends Exception {}

    String refund(long charge, long cents, UUID key) throws Declined, TimeoutException;
}
