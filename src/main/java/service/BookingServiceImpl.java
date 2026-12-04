package service;

import business.Booking;
import business.Customer;
import business.Invoice;
import business.ShowTime;
import repository.BookingRepository;
import repository.CustomerRepository;
import repository.ShowTimeRepository;
import repository.TicketRepository;
import service.pricing.BookingContext;
import service.pricing.PricingStrategy;

import java.sql.Date;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Objects;

public class BookingServiceImpl implements BookingService {

    private static final ZoneId CINEMA_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");
    private static final int REFUND_CUTOFF_DAYS = 2;

    private final BookingRepository bookingRepository;
    private final TicketRepository ticketRepository;
    private final ShowTimeRepository showTimeRepository;
    private final CustomerRepository customerRepository;
    private final PricingStrategy standardPricing;
    private final PricingStrategy vipPricing;
    private final PricingStrategy studentPricing;
    private final PricingStrategy weekendPricing;

    public BookingServiceImpl(BookingRepository bookingRepository, TicketRepository ticketRepository, ShowTimeRepository showTimeRepository, CustomerRepository customerRepository, PricingStrategy standardPricing, PricingStrategy vipPricing, PricingStrategy studentPricing, PricingStrategy weekendPricing) {
        this.bookingRepository = Objects.requireNonNull(bookingRepository);
        this.ticketRepository = Objects.requireNonNull(ticketRepository);
        this.showTimeRepository = Objects.requireNonNull(showTimeRepository);
        this.customerRepository = Objects.requireNonNull(customerRepository);
        this.standardPricing = Objects.requireNonNull(standardPricing);
        this.vipPricing = Objects.requireNonNull(vipPricing);
        this.studentPricing = Objects.requireNonNull(studentPricing);
        this.weekendPricing = Objects.requireNonNull(weekendPricing);
    }

    @Override
    public ShowTime getShowtimeWithBookedSeats(String showtimeId) {
        if (showtimeId == null || showtimeId.isBlank()) {
            return null;
        }
        return showTimeRepository.findById(showtimeId);
    }

    @Override
    public Booking bookSeats(String customerId, String showtimeId, List<Integer> seatNumbers, String promoCode) {
        if (customerId == null || customerId.isBlank()) {
            throw new IllegalArgumentException("unauthenticated");
        }
        if (seatNumbers == null || seatNumbers.isEmpty()) {
            throw new IllegalArgumentException("empty_seat");
        }

        Customer customer = customerRepository.findById(customerId);
        ShowTime showtime = showTimeRepository.findById(showtimeId);
        if (customer == null || showtime == null) {
            throw new IllegalArgumentException("invalid_booking_target");
        }

        LocalDate today = LocalDate.now(CINEMA_ZONE);
        double totalPrice = calculateBookingTotal(showtime, seatNumbers, promoCode);

        // Build immutable Booking with invariant checks (Builder Pattern)
        Booking booking = new Booking.Builder()
                .customerId(customerId)
                .showtimeId(showtimeId)
                .seatNumbers(seatNumbers)
                .totalPrice(totalPrice)
                .bookingDate(today)
                .build();

        if (customer.getBalance() < totalPrice) {
            throw new IllegalStateException("book_fail");
        }

        // Atomic persistence & transaction rollback handled inside BookingRepository
        bookingRepository.saveAtomicBooking(booking, customer, totalPrice);

        return booking;
    }

    @Override
    public List<Invoice> getCustomerInvoices(String customerId) {
        if (customerId == null || customerId.isBlank()) {
            return List.of();
        }
        return bookingRepository.findByCustomerId(customerId);
    }

    @Override
    public void refundInvoice(String customerId, String invoiceId) {
        if (customerId == null || customerId.isBlank()) {
            throw new IllegalArgumentException("unauthenticated");
        }
        Invoice invoice = bookingRepository.findInvoiceById(invoiceId);
        if (invoice == null || invoice.getTickets() == null || invoice.getTickets().isEmpty()) {
            throw new IllegalArgumentException("invoice_not_found");
        }

        if (invoice.getCustomer() != null
                && !Objects.equals(customerId, invoice.getCustomer().getCustomerId())) {
            throw new IllegalStateException("unauthorized_refund");
        }

        Date showtimeDate = invoice.getTickets().get(0).getShowtime().getDate();
        LocalDate refundDeadline = LocalDate.now(CINEMA_ZONE).plusDays(REFUND_CUTOFF_DAYS);
        if (showtimeDate.before(Date.valueOf(refundDeadline))) {
            throw new IllegalStateException("fail");
        }

        // Atomic delete + balance refund handled inside BookingRepository
        bookingRepository.refundAtomic(invoice, customerId, invoice.getTotalPrice());
    }

    private double calculateBookingTotal(ShowTime showtime, List<Integer> seatNumbers, String promoCode) {
        double basePrice = showtime.getPrice();
        LocalDate showDate = showtime.getDate().toLocalDate();
        boolean isWeekend = showDate.getDayOfWeek() == DayOfWeek.SATURDAY
                || showDate.getDayOfWeek() == DayOfWeek.SUNDAY;

        double sum = 0.0;
        for (int seatNumber : seatNumbers) {
            boolean isVipSeat = (seatNumber >= 31 && seatNumber <= 60);
            PricingStrategy strategy = selectStrategy(isVipSeat, isWeekend, promoCode);
            BookingContext context = new BookingContext(showtime, seatNumber, promoCode);
            sum += strategy.calculatePrice(basePrice, context);
        }
        return sum;
    }

    private PricingStrategy selectStrategy(boolean isVipSeat, boolean isWeekend, String promoCode) {
        if ("STUDENT".equalsIgnoreCase(promoCode)) {
            return studentPricing;
        }
        if (isVipSeat) {
            return vipPricing;
        }
        if (isWeekend) {
            return weekendPricing;
        }
        return standardPricing;
    }
}