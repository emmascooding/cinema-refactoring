package service;

import business.Booking;
import business.Customer;
import business.Invoice;
import business.SeatClass;
import business.ShowTime;
import business.Ticket;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import pricing.StandardPricing;
import pricing.StudentPricing;
import pricing.VipPricing;
import pricing.WeekendPricing;
import repository.BookingRepository;
import repository.CustomerRepository;
import repository.ShowTimeRepository;
import repository.TicketRepository;

import java.sql.Date;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class BookingServiceImplTest {

    private static final double DELTA = 0.001;
    private static final LocalDate MONDAY = LocalDate.of(2026, 12, 7);
    private static final LocalDate SATURDAY = LocalDate.of(2026, 12, 12);

    private BookingRepository bookingRepository;
    private ShowTimeRepository showTimeRepository;
    private CustomerRepository customerRepository;
    private BookingServiceImpl service;

    @BeforeEach
    void setUp() {
        bookingRepository = mock(BookingRepository.class);
        showTimeRepository = mock(ShowTimeRepository.class);
        customerRepository = mock(CustomerRepository.class);
        TicketRepository ticketRepository = mock(TicketRepository.class);

        service = new BookingServiceImpl(bookingRepository, ticketRepository, showTimeRepository,
                customerRepository, new StandardPricing(), new VipPricing(),
                new StudentPricing(), new WeekendPricing());
    }

    // ---------- bookSeats ----------

    @Test
    void bookSeats_standardSeatsOnWeekday_chargesBasePriceForEachSeat() {
        givenCustomerWithBalance(1_000_000);
        givenShowtimeOn(MONDAY, 100_000);

        Booking booking = service.bookSeats("C1", "ST1", List.of(1, 2), null);

        assertEquals(200_000.0, booking.getTotalPrice(), DELTA);
        assertEquals(List.of(1, 2), booking.getSeatNumbers());
        assertEquals("C1", booking.getCustomerId());
        assertEquals("ST1", booking.getShowtimeId());
    }

    @Test
    void bookSeats_vipSeat_appliesVipSurcharge() {
        givenCustomerWithBalance(1_000_000);
        givenShowtimeOn(MONDAY, 100_000);

        Booking booking = service.bookSeats("C1", "ST1", List.of(35), null);

        assertEquals(120_000.0, booking.getTotalPrice(), DELTA);
    }

    @Test
    void bookSeats_weekendShow_appliesWeekendSurcharge() {
        givenCustomerWithBalance(1_000_000);
        givenShowtimeOn(SATURDAY, 100_000);

        Booking booking = service.bookSeats("C1", "ST1", List.of(1), null);

        assertEquals(110_000.0, booking.getTotalPrice(), DELTA);
    }

    @Test
    void bookSeats_studentPromoCode_appliesDiscountCaseInsensitively() {
        givenCustomerWithBalance(1_000_000);
        givenShowtimeOn(MONDAY, 100_000);

        Booking booking = service.bookSeats("C1", "ST1", List.of(1), "student");

        assertEquals(85_000.0, booking.getTotalPrice(), DELTA);
    }

    @Test
    void bookSeats_persistsBookingAtomicallyWithTheComputedTotal() {
        Customer customer = givenCustomerWithBalance(1_000_000);
        givenShowtimeOn(MONDAY, 100_000);

        service.bookSeats("C1", "ST1", List.of(1, 2), null);

        ArgumentCaptor<Booking> saved = ArgumentCaptor.forClass(Booking.class);
        verify(bookingRepository).saveAtomicBooking(saved.capture(), any(Customer.class), anyDouble());
        assertEquals(200_000.0, saved.getValue().getTotalPrice(), DELTA);
        verify(bookingRepository).saveAtomicBooking(saved.getValue(), customer, saved.getValue().getTotalPrice());
    }

    @Test
    void bookSeats_insufficientBalance_throwsBookFailAndNeverPersists() {
        givenCustomerWithBalance(50_000);
        givenShowtimeOn(MONDAY, 100_000);

        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> service.bookSeats("C1", "ST1", List.of(1), null));

        assertEquals("book_fail", ex.getMessage());
        verify(bookingRepository, never()).saveAtomicBooking(any(), any(), anyDouble());
    }

    @Test
    void bookSeats_blankCustomer_isRejectedAsUnauthenticated() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.bookSeats(" ", "ST1", List.of(1), null));

        assertEquals("unauthenticated", ex.getMessage());
    }

    @Test
    void bookSeats_noSeats_isRejected() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.bookSeats("C1", "ST1", List.of(), null));

        assertEquals("empty_seat", ex.getMessage());
    }

    @Test
    void bookSeats_unknownShowtime_isRejected() {
        givenCustomerWithBalance(1_000_000);
        when(showTimeRepository.findById("ST1")).thenReturn(null);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.bookSeats("C1", "ST1", List.of(1), null));

        assertEquals("invalid_booking_target", ex.getMessage());
    }

    // ---------- showtime lookup ----------

    @Test
    void getShowtimeWithBookedSeats_blankId_returnsNullWithoutHittingTheRepository() {
        assertNull(service.getShowtimeWithBookedSeats(" "));
        verify(showTimeRepository, never()).findById(anyString());
    }

    // ---------- refundInvoice ----------

    @Test
    void refundInvoice_ownedByAnotherCustomer_isRejected() {
        when(bookingRepository.findInvoiceById("INV1"))
                .thenReturn(invoiceOf("someone-else", LocalDate.now(ZoneId.of("Asia/Ho_Chi_Minh")).plusDays(10)));

        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> service.refundInvoice("C1", "INV1"));

        assertEquals("unauthorized_refund", ex.getMessage());
        verify(bookingRepository, never()).refundAtomic(any(), anyString(), anyDouble());
    }

    @Test
    void refundInvoice_showStartsWithinCutoff_isRejected() {
        when(bookingRepository.findInvoiceById("INV1"))
                .thenReturn(invoiceOf("C1", LocalDate.now(ZoneId.of("Asia/Ho_Chi_Minh"))));

        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> service.refundInvoice("C1", "INV1"));

        assertEquals("fail", ex.getMessage());
        verify(bookingRepository, never()).refundAtomic(any(), anyString(), anyDouble());
    }

    @Test
    void refundInvoice_farEnoughInTheFuture_refundsTheInvoiceTotal() {
        Invoice invoice = invoiceOf("C1", LocalDate.now(ZoneId.of("Asia/Ho_Chi_Minh")).plusDays(10));
        when(bookingRepository.findInvoiceById("INV1")).thenReturn(invoice);

        service.refundInvoice("C1", "INV1");

        verify(bookingRepository).refundAtomic(invoice, "C1", 100_000.0);
    }

    @Test
    void refundInvoice_unknownInvoice_isRejected() {
        when(bookingRepository.findInvoiceById("missing")).thenReturn(null);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.refundInvoice("C1", "missing"));

        assertEquals("invoice_not_found", ex.getMessage());
    }

    // ---------- fixtures ----------

    private Customer givenCustomerWithBalance(double balance) {
        Customer customer = new Customer();
        customer.setCustomerId("C1");
        customer.setBalance(balance);
        when(customerRepository.findById("C1")).thenReturn(customer);
        return customer;
    }

    private void givenShowtimeOn(LocalDate date, int price) {
        ShowTime showTime = new ShowTime();
        showTime.setShowtimeId("ST1");
        showTime.setDate(Date.valueOf(date));
        showTime.setPrice(price);
        when(showTimeRepository.findById("ST1")).thenReturn(showTime);
    }

    /** One standard seat (factor 1.0) at a 100 000 price -> invoice total of 100 000. */
    private Invoice invoiceOf(String ownerId, LocalDate showDate) {
        Customer owner = new Customer();
        owner.setCustomerId(ownerId);

        ShowTime showTime = new ShowTime();
        showTime.setDate(Date.valueOf(showDate));
        showTime.setPrice(100_000);

        SeatClass standard = new SeatClass();
        standard.setId(2);
        standard.setFactor(1.0);

        Ticket ticket = new Ticket();
        ticket.setShowtime(showTime);
        ticket.setSeatClass(standard);
        ticket.setSeatNumber(5);

        Invoice invoice = new Invoice();
        invoice.setInvoiceID("INV1");
        invoice.setCustomer(owner);
        invoice.setTickets(List.of(ticket));
        return invoice;
    }
}
