package controller;

import business.Customer;
import service.CustomerAccountService;
import service.MovieService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Arrays;

@WebServlet(name = "UserServlet", urlPatterns = { "" })
public class UserServlet extends HttpServlet {

  private CustomerAccountService accountService;
  private MovieService movieService;

  public UserServlet() {}

  public UserServlet(CustomerAccountService accountService, MovieService movieService) {
    this.accountService = accountService;
    this.movieService = movieService;
  }

  @Override
  public void init() {
    if (this.accountService == null) {
      this.accountService = (CustomerAccountService) getServletContext().getAttribute("accountService");
    }
    if (this.movieService == null) {
      this.movieService = (MovieService) getServletContext().getAttribute("movieService");
    }
  }

  @Override
  protected void doGet(HttpServletRequest request, HttpServletResponse response)
          throws ServletException, IOException {
    String action = request.getParameter("action");
    HttpSession session = request.getSession();

    if ("out".equals(action)) {
      Cookie c = new Cookie("customerId", "");
      c.setMaxAge(0);
      response.addCookie(c);
      session.invalidate();
      response.sendRedirect(request.getContextPath() + "/");
      return;
    }

    String cookieCustomerId = extractCookie(request.getCookies(), "customerId");
    if (cookieCustomerId != null && !cookieCustomerId.isEmpty()) {
      session.setAttribute("customer", accountService.findCustomerById(cookieCustomerId));
    }

    request.setAttribute("movies", movieService.getTop8Movies());
    request.getRequestDispatcher("/index.jsp").forward(request, response);
  }

  @Override
  protected void doPost(HttpServletRequest request, HttpServletResponse response)
          throws ServletException, IOException {
    String action = request.getParameter("action");
    HttpSession session = request.getSession();
    Customer customer = (Customer) session.getAttribute("customer");

    if ("addBalance".equals(action)) {
      int addedBalance = Integer.parseInt(request.getParameter("balance"));
      accountService.addBalance(customer, addedBalance);
      response.sendRedirect(request.getContextPath() + "/");
    } else if ("changePassword".equals(action)) {
      String resultState = accountService.changePassword(
              customer,
              request.getParameter("currentPassword"),
              request.getParameter("newPassword"),
              request.getParameter("confirmNewPass")
      );
      session.setAttribute("state", resultState);
      response.sendRedirect(request.getHeader("Referer"));
    }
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