package repository;

import business.Booking;
import business.Customer;
import business.Invoice;

import java.util.List;

public interface BookingRepository {

    /**
     * Inserts the invoice and its tickets and debits the customer in a single transaction.
     *
     * @throws IllegalStateException    if the customer balance is insufficient ("book_fail")
     * @throws IllegalArgumentException if a requested seat is already taken ("seat_booked")
     */
    Invoice saveAtomicBooking(Booking booking, Customer customer, double totalAmount);

    /** Fully hydrated invoices (tickets, showtime, movie, room, seat class) of one customer. */
    List<Invoice> findByCustomerId(String customerId);

    /** Fully hydrated invoice, or {@code null} when it does not exist. */
    Invoice findInvoiceById(String invoiceId);

    /** Deletes the invoice and its tickets and credits {@code refundAmount} back, atomically. */
    void refundAtomic(Invoice invoice, String customerId, double refundAmount);
}
