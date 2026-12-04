package service;

import business.Booking;
import business.Invoice;
import business.ShowTime;
import java.util.List;

public interface BookingService {
    ShowTime getShowtimeWithBookedSeats(String showtimeId);
    Booking bookSeats(String customerId, String showtimeId, List<Integer> seatNumbers, String promoCode);
    List<Invoice> getCustomerInvoices(String customerId);
    void refundInvoice(String customerId, String invoiceId);
}
