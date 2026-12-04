package controller.admin;

import service.MovieService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Date;
import java.sql.Time;

@WebServlet(name = "AdminShowTimeServlet", urlPatterns = { "/admin/showtimes" })
public class AdminShowTimeServlet extends HttpServlet {

  private MovieService movieService;

  public AdminShowTimeServlet() {}

  public AdminShowTimeServlet(MovieService movieService) {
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
    String url = "/admin/showtimes.jsp";
    String action = request.getParameter("action");

    if ("update".equals(action)) {
      request.setAttribute("action", "update");
    } else if ("add".equals(action)) {
      request.setAttribute("movies", movieService.getAllMovies());
      request.setAttribute("rooms", movieService.getAllRooms());
      request.setAttribute("action", "add");
    } else {
      String movieName = request.getParameter("movieName");
      if (movieName != null) {
        request.setAttribute("showTimes", movieService.searchShowTimesByMovieName(movieName));
        request.setAttribute("movieName", movieName);
      } else {
        request.setAttribute("showTimes", movieService.getAllShowTimes());
      }
    }
    request.getRequestDispatcher(url).forward(request, response);
  }

  @Override
  protected void doPost(HttpServletRequest request, HttpServletResponse response)
          throws ServletException, IOException {
    request.setCharacterEncoding("UTF-8");
    String action = request.getParameter("action");

    try {
      if ("add".equals(action)) {
        movieService.createShowTime(
                request.getParameter("movieID"),
                Integer.parseInt(request.getParameter("roomNumber")),
                Date.valueOf(request.getParameter("date")),
                Time.valueOf(request.getParameter("time") + ":00"),
                Integer.parseInt(request.getParameter("price"))
        );
      } else if ("delete".equals(action)) {
        movieService.deleteShowTime(request.getParameter("showTimeID"));
      }
      response.sendRedirect(request.getRequestURI());
    } catch (Exception e) {
      request.setAttribute("state", "fail");
      request.setAttribute("showTimes", movieService.getAllShowTimes());
      request.getRequestDispatcher("/admin/showtimes.jsp").forward(request, response);
    }
  }
}