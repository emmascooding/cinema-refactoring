package business;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BookingBuilderTest {

    @Test
    void build_withValidFields_createsImmutableBooking() {
        List<Integer> mutableSeats = new ArrayList<>(List.of(12, 13, 35));
        LocalDate date = LocalDate.of(2026, 11, 29);

        Booking booking = new Booking.Builder()
                .bookingId("B-100")
                .customerId("C-42")
                .showtimeId("ST-9")
                .seatNumbers(mutableSeats)
                .totalPrice(270.0)
                .bookingDate(date)
                .build();

        assertEquals("B-100", booking.getBookingId());
        assertEquals("C-42", booking.getCustomerId());
        assertEquals("ST-9", booking.getShowtimeId());
        assertEquals(List.of(12, 13, 35), booking.getSeatNumbers());
        assertEquals(270.0, booking.getTotalPrice());
        assertEquals(date, booking.getBookingDate());

        // Mutating original list must not affect Booking
        mutableSeats.add(99);
        assertEquals(3, booking.getSeatNumbers().size());

        // Returned seat list must be unmodifiable
        assertThrows(UnsupportedOperationException.class, () -> booking.getSeatNumbers().add(14));
    }

    @Test
    void build_withBlankCustomerId_throwsIllegalArgumentException() {
        Booking.Builder builder = new Booking.Builder()
                .customerId("   ")
                .showtimeId("ST-9")
                .seatNumbers(List.of(10))
                .totalPrice(90.0);

        assertThrows(IllegalArgumentException.class, builder::build);
    }

    @Test
    void build_withEmptySeats_throwsIllegalArgumentException() {
        Booking.Builder builder = new Booking.Builder()
                .customerId("C-42")
                .showtimeId("ST-9")
                .seatNumbers(List.of())
                .totalPrice(90.0);

        assertThrows(IllegalArgumentException.class, builder::build);
    }

    @Test
    void build_withZeroOrNegativePrice_throwsIllegalArgumentException() {
        Booking.Builder builder = new Booking.Builder()
                .customerId("C-42")
                .showtimeId("ST-9")
                .seatNumbers(List.of(10))
                .totalPrice(0.0);

        assertThrows(IllegalArgumentException.class, builder::build);
    }
}
