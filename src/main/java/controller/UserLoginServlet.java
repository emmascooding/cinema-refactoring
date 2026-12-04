package controller;

import business.Customer;
import service.CustomerAccountService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet(name = "UserLoginServlet", urlPatterns = { "/login" })
public class UserLoginServlet extends HttpServlet {

  private CustomerAccountService accountService;

  public UserLoginServlet() {}

  public UserLoginServlet(CustomerAccountService accountService) {
    this.accountService = accountService;
  }

  @Override
  public void init() {
    if (this.accountService == null) {
      this.accountService = (CustomerAccountService) getServletContext().getAttribute("accountService");
    }
  }

  @Override
  protected void doGet(HttpServletRequest request, HttpServletResponse response)
          throws ServletException, IOException {
    request.getRequestDispatcher("/login.jsp").forward(request, response);
  }

  @Override
  protected void doPost(HttpServletRequest request, HttpServletResponse response)
          throws ServletException, IOException {
    request.setCharacterEncoding("UTF-8");
    String action = request.getParameter("action");

    if ("register".equals(action)) {
      String state = accountService.registerCustomer(
              request.getParameter("fullname"),
              request.getParameter("username"),
              request.getParameter("password"),
              request.getParameter("email"),
              request.getParameter("phoneNumber")
      );
      request.setAttribute("state", state);
      request.getRequestDispatcher("/login.jsp").forward(request, response);
    } else if ("login".equals(action)) {
      String username = request.getParameter("username");
      String password = request.getParameter("password");

      if (accountService.isAdminLogin(username, password)) {
        response.sendRedirect(request.getContextPath() + "/admin/movies");
        return;
      }

      Customer customer = accountService.authenticate(username, password);
      if (customer != null) {
        HttpSession session = request.getSession();
        session.setAttribute("customer", customer);

        if ("on".equals(request.getParameter("remember"))) {
          Cookie c = new Cookie("customerId", customer.getCustomerId());
          c.setMaxAge(60 * 60 * 24);
          c.setPath(request.getContextPath());
          response.addCookie(c);
        }
        response.sendRedirect(request.getContextPath() + "/");
      } else {
        request.setAttribute("state", "fail");
        request.getRequestDispatcher("/login.jsp").forward(request, response);
      }
    } else if ("recoverPassword".equals(action)) {
      String emailForgot = request.getParameter("emailForgot");
      request.setAttribute("emailForgot", emailForgot);
      request.setAttribute("state", accountService.recoverPassword(emailForgot));
      request.getRequestDispatcher("/login.jsp").forward(request, response);
    }
  }
}