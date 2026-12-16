package shop;

import org.springframework.stereotype.Service;
import java.time.*;
import java.util.List;

@Service
public class CalendarDesk {
    private final Bookings bookings;

    CalendarDesk(Bookings bookings) {
        this.bookings = bookings;
    }

    public List<Booking> startingOn(long bay, LocalDate day, ZoneId shop) {
        return bookings.findByBayAndStartsGreaterThanEqualAndStartsLessThanOrderByStarts(
                bay, day.atStartOfDay(shop).toInstant(), day.plusDays(1).atStartOfDay(shop).toInstant());
    }
}
