package controller.showing;

import business.Customer;
import service.MovieService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet(name = "UserFilmServlet", urlPatterns = { "/showing/film" })
public class UserFilmServlet extends HttpServlet {

  private MovieService movieService;

  public UserFilmServlet() {}

  public UserFilmServlet(MovieService movieService) {
    this.movieService = movieService;
  }

  @Override
  public void init() {
    if (this.movieService == null) {
      this.movieService = (MovieService) getServletContext().getAttribute("movieService");
    }
  }

  @Override
  protected void doGet(HttpServletRequest request, HttpServletResponse response)
          throws ServletException, IOException {
    String movieID = request.getParameter("movieID");

    request.setAttribute("movie", movieService.getMovieById(movieID));
    request.setAttribute("comingDates", movieService.getComingDatesByMovie(movieID));
    request.setAttribute("comingShowTimes", movieService.getComingShowTimesByMovie(movieID));

    Customer customer = (Customer) request.getSession().getAttribute("customer");
    int userId = toRecommendationUserId(customer);
    request.setAttribute("recommendations", movieService.getRecommendationsForUser(userId));

    request.getRequestDispatcher("/film.jsp").forward(request, response);
  }

  private static int toRecommendationUserId(Customer customer) {
    if (customer == null || customer.getCustomerId() == null) {
      return 0;
    }
    return customer.getCustomerId().hashCode() & Integer.MAX_VALUE;
  }
}