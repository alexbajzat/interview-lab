package shop;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import java.time.*;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest
class BookingTest {
    @Autowired Bookings bookings;
    @Autowired CalendarDesk calendar;
    final ZoneId shop = ZoneId.of("America/Chicago");

    @Test
    void boardUsesLocalDateAndBay() {
        Instant start = Instant.parse("2026-07-14T01:00:00Z");
        Booking visit = bookings.save(new Booking(1, start, start.plusSeconds(1800)));
        bookings.save(new Booking(2, start, start.plusSeconds(1800)));
        assertThat(calendar.startingOn(1, LocalDate.parse("2026-07-13"), shop))
                .extracting(b -> b.id).containsExactly(visit.id);
        assertThat(calendar.startingOn(1, LocalDate.parse("2026-07-14"), shop)).isEmpty();
    }
}
