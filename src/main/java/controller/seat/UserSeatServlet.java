package controller.seat;

import business.Customer;
import business.ShowTime;
import service.BookingService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

@WebServlet(name = "UserSeatServlet", urlPatterns = { "/showing/film/seat" })
public class UserSeatServlet extends HttpServlet {

  private BookingService bookingService;

  public UserSeatServlet() {}

  public UserSeatServlet(BookingService bookingService) {
    this.bookingService = bookingService;
  }

  @Override
  public void init() {
    if (this.bookingService == null) {
      this.bookingService = (BookingService) getServletContext().getAttribute("bookingService");
    }
  }

  @Override
  protected void doGet(HttpServletRequest request, HttpServletResponse response)
          throws ServletException, IOException {
    String showtimeId = request.getParameter("showtimeId");
    ShowTime showtime = bookingService.getShowtimeWithBookedSeats(showtimeId);

    if (showtime == null) {
      response.sendRedirect(request.getContextPath() + "/showing");
      return;
    }

    request.setAttribute("showtime", showtime);
    request.setAttribute("chosenSeats", showtime.getTickets());
    request.getRequestDispatcher("/seat.jsp").forward(request, response);
  }

  @Override
  protected void doPost(HttpServletRequest request, HttpServletResponse response)
          throws ServletException, IOException {
    if (!"bookingSeats".equals(request.getParameter("action"))) {
      return;
    }

    HttpSession session = request.getSession();
    Customer customer = (Customer) session.getAttribute("customer");
    String numbersString = request.getParameter("seatNumbers");

    if (numbersString == null || numbersString.isEmpty()) {
      session.setAttribute("state", "empty_seat");
      response.sendRedirect(request.getHeader("Referer"));
      return;
    }
    if (customer == null) {
      response.sendRedirect(request.getHeader("Referer"));
      return;
    }

    try {
      List<Integer> seatNumbers = Arrays.stream(numbersString.split(","))
              .map(Integer::parseInt)
              .toList();

      String showtimeId = request.getParameter("showtimeId");
      String promoCode = request.getParameter("promoCode");
      bookingService.bookSeats(customer.getCustomerId(), showtimeId, seatNumbers, promoCode);

      session.setAttribute("state", "book_success");
    } catch (IllegalStateException e) {
      session.setAttribute("state", e.getMessage());
    } catch (Exception e) {
      session.setAttribute("state", "seat_booked");
    }

    response.sendRedirect(request.getHeader("Referer"));
  }
}