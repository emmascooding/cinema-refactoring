package controller;

import business.Customer;
import service.BookingService;
import service.CustomerAccountService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Arrays;

@WebServlet(name = "UserTicketServlet", urlPatterns = { "/ticket" })
public class UserTicketServlet extends HttpServlet {

  private BookingService bookingService;
  private CustomerAccountService accountService;

  public UserTicketServlet() {}

  public UserTicketServlet(BookingService bookingService, CustomerAccountService accountService) {
    this.bookingService = bookingService;
    this.accountService = accountService;
  }

  @Override
  public void init() {
    if (this.bookingService == null) {
      this.bookingService = (BookingService) getServletContext().getAttribute("bookingService");
    }
    if (this.accountService == null) {
      this.accountService = (CustomerAccountService) getServletContext().getAttribute("accountService");
    }
  }

  @Override
  protected void doGet(HttpServletRequest request, HttpServletResponse response)
          throws ServletException, IOException {
    HttpSession session = request.getSession();
    Customer customer = (Customer) session.getAttribute("customer");

    if (customer == null) {
      String cookieCustomerId = extractCookie(request.getCookies(), "customerId");
      if (cookieCustomerId == null || cookieCustomerId.isEmpty()) {
        response.sendRedirect(request.getContextPath() + "/login");
        return;
      }
      customer = accountService.findCustomerById(cookieCustomerId);
      session.setAttribute("customer", customer);
    }

    request.setAttribute("invoices", bookingService.getCustomerInvoices(customer.getCustomerId()));
    request.getRequestDispatcher("/ticket.jsp").forward(request, response);
  }

  @Override
  protected void doPost(HttpServletRequest request, HttpServletResponse response)
          throws ServletException, IOException {
    Customer customer = (Customer) request.getSession().getAttribute("customer");
    String invoiceId = request.getParameter("InvoiceID");

    try {
      bookingService.refundInvoice(customer.getCustomerId(), invoiceId);
      request.setAttribute("state", "success");
    } catch (IllegalArgumentException e) {
      response.sendRedirect(request.getContextPath() + "/ticket");
      return;
    } catch (IllegalStateException e) {
      request.setAttribute("state", e.getMessage());
    }

    request.setAttribute("invoices", bookingService.getCustomerInvoices(customer.getCustomerId()));
    request.getRequestDispatcher("/ticket.jsp").forward(request, response);
  }

  private String extractCookie(Cookie[] cookies, String name) {
    if (cookies == null) return null;
    return Arrays.stream(cookies)
            .filter(c -> name.equals(c.getName()))
            .map(Cookie::getValue)
            .findFirst()
            .orElse(null);
  }
}