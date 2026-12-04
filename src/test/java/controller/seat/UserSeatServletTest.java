package controller.seat;

import business.Booking;
import business.Customer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import service.BookingService;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.time.LocalDate;
import java.util.List;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserSeatServletTest {

    @Mock private BookingService bookingService;
    @Mock private HttpServletRequest request;
    @Mock private HttpServletResponse response;
    @Mock private HttpSession session;

    private UserSeatServlet servlet;

    @BeforeEach
    void setUp() {
        servlet = new UserSeatServlet(bookingService);
    }

    @Test
    void doPost_withEmptySeatNumbers_setsEmptySeatStateWithoutCallingService() throws Exception {
        when(request.getParameter("action")).thenReturn("bookingSeats");
        when(request.getSession()).thenReturn(session);
        when(request.getParameter("seatNumbers")).thenReturn("");
        when(request.getHeader("Referer")).thenReturn("/showing/film/seat?showtimeId=1");

        servlet.doPost(request, response);

        verify(session).setAttribute("state", "empty_seat");
        verifyNoInteractions(bookingService);
        verify(response).sendRedirect("/showing/film/seat?showtimeId=1");
    }

    @Test
    void doPost_withValidBooking_delegatesToServiceAndSetsSuccessState() throws Exception {
        Customer customer = new Customer();
        customer.setCustomerId("C01");

        Booking createdBooking = new Booking.Builder()
                .customerId("C01")
                .showtimeId("ST05")
                .seatNumbers(List.of(10, 35))
                .totalPrice(200.0)
                .bookingDate(LocalDate.now())
                .build();

        when(request.getParameter("action")).thenReturn("bookingSeats");
        when(request.getSession()).thenReturn(session);
        when(session.getAttribute("customer")).thenReturn(customer);
        when(request.getParameter("seatNumbers")).thenReturn("10,35");
        when(request.getParameter("showtimeId")).thenReturn("ST05");
        when(request.getParameter("promoCode")).thenReturn("STUDENT");
        when(request.getHeader("Referer")).thenReturn("/showing/film/seat?showtimeId=ST05");

        when(bookingService.bookSeats("C01", "ST05", List.of(10, 35), "STUDENT"))
                .thenReturn(createdBooking);

        servlet.doPost(request, response);

        verify(bookingService).bookSeats("C01", "ST05", List.of(10, 35), "STUDENT");
        verify(session).setAttribute("state", "book_success");
        verify(response).sendRedirect("/showing/film/seat?showtimeId=ST05");
    }
}
