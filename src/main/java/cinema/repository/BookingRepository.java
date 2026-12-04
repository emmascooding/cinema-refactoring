package cinema.repository;

import cinema.business.Booking;
import cinema.business.Customer;
import cinema.business.Invoice;
import java.util.List;
import java.util.Optional;

public interface BookingRepository {
    Invoice saveAtomicBooking(Booking booking, Customer customer, double totalAmount);
    List<Invoice> findByCustomerId(String customerId);
    Optional<Invoice> findInvoiceById(String invoiceId);
    void refundAtomic(Invoice invoice, String reason, double refundAmount);
}