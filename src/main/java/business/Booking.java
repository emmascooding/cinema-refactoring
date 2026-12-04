package business;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class Booking {

    private final String bookingId;
    private final String customerId;
    private final String showtimeId;
    private final List<Integer> seatNumbers;
    private final double totalPrice;
    private final LocalDate bookingDate;

    private Booking(Builder builder) {
        this.bookingId = builder.bookingId;
        this.customerId = builder.customerId;
        this.showtimeId = builder.showtimeId;
        this.seatNumbers = List.copyOf(builder.seatNumbers); // Defensive unmodifiable copy
        this.totalPrice = builder.totalPrice;
        this.bookingDate = builder.bookingDate;
    }

    public String getBookingId() {
        return bookingId;
    }

    public String getCustomerId() {
        return customerId;
    }

    public String getShowtimeId() {
        return showtimeId;
    }

    public List<Integer> getSeatNumbers() {
        return Collections.unmodifiableList(seatNumbers);
    }

    public double getTotalPrice() {
        return totalPrice;
    }

    public LocalDate getBookingDate() {
        return bookingDate;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Booking booking)) return false;
        return Double.compare(booking.totalPrice, totalPrice) == 0
                && Objects.equals(bookingId, booking.bookingId)
                && Objects.equals(customerId, booking.customerId)
                && Objects.equals(showtimeId, booking.showtimeId)
                && Objects.equals(seatNumbers, booking.seatNumbers)
                && Objects.equals(bookingDate, booking.bookingDate);
    }

    @Override
    public int hashCode() {
        return Objects.hash(bookingId, customerId, showtimeId, seatNumbers, totalPrice, bookingDate);
    }

    @Override
    public String toString() {
        return "Booking{" +
                "bookingId='" + bookingId + '\'' +
                ", customerId='" + customerId + '\'' +
                ", showtimeId='" + showtimeId + '\'' +
                ", seatNumbers=" + seatNumbers +
                ", totalPrice=" + totalPrice +
                ", bookingDate=" + bookingDate +
                '}';
    }

    public static class Builder {
        private String bookingId;
        private String customerId;
        private String showtimeId;
        private List<Integer> seatNumbers = List.of();
        private double totalPrice;
        private LocalDate bookingDate = LocalDate.now();

        public Builder bookingId(String bookingId) {
            this.bookingId = bookingId;
            return this;
        }

        public Builder customerId(String customerId) {
            this.customerId = customerId;
            return this;
        }

        public Builder showtimeId(String showtimeId) {
            this.showtimeId = showtimeId;
            return this;
        }

        public Builder seatNumbers(List<Integer> seatNumbers) {
            this.seatNumbers = (seatNumbers != null) ? seatNumbers : List.of();
            return this;
        }

        public Builder totalPrice(double totalPrice) {
            this.totalPrice = totalPrice;
            return this;
        }

        public Builder bookingDate(LocalDate bookingDate) {
            this.bookingDate = bookingDate;
            return this;
        }

        public Booking build() {
            if (customerId == null || customerId.isBlank()) {
                throw new IllegalArgumentException("Customer ID must not be blank.");
            }
            if (showtimeId == null || showtimeId.isBlank()) {
                throw new IllegalArgumentException("Showtime ID must not be blank.");
            }
            if (seatNumbers == null || seatNumbers.isEmpty()) {
                throw new IllegalArgumentException("At least one seat must be selected.");
            }
            for (Integer seat : seatNumbers) {
                if (seat == null || seat <= 0) {
                    throw new IllegalArgumentException("Invalid seat number: " + seat);
                }
            }
            if (totalPrice <= 0) {
                throw new IllegalArgumentException("Total booking price must be positive.");
            }
            if (bookingDate == null) {
                throw new IllegalArgumentException("Booking date must not be null.");
            }
            return new Booking(this);
        }
    }
}
