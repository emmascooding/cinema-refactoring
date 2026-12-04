package controller.admin;

import service.MovieService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet(name = "AdminMovieServlet", urlPatterns = { "/admin/movies" })
public class AdminMovieServlet extends HttpServlet {

  private MovieService movieService;

  public AdminMovieServlet() {}

  public AdminMovieServlet(MovieService movieService) {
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
    String url = "/admin/movies.jsp";
    String action = request.getParameter("action");

    if ("update".equals(action)) {
      request.setAttribute("movie", movieService.getMovieById(request.getParameter("movieID")));
      request.setAttribute("action", "update");
    } else if ("add".equals(action)) {
      request.setAttribute("action", "add");
    } else {
      String movieName = request.getParameter("movieName");
      if (movieName != null) {
        request.setAttribute("movies", movieService.searchMoviesByName(movieName));
        request.setAttribute("movieName", movieName);
      } else {
        request.setAttribute("movies", movieService.getAllMovies());
      }
    }
    request.getRequestDispatcher(url).forward(request, response);
  }

  @Override
  protected void doPost(HttpServletRequest request, HttpServletResponse response)
          throws ServletException, IOException {
    request.setCharacterEncoding("UTF-8");
    String action = request.getParameter("action");

    if ("add".equals(action)) {
      movieService.createMovie(
              request.getParameter("title"),
              request.getParameter("director"),
              request.getParameter("mainActor"),
              request.getParameter("genre"),
              Integer.parseInt(request.getParameter("duration")),
              request.getParameter("description"),
              request.getParameter("img")
      );
    } else if ("update".equals(action)) {
      movieService.updateMovie(
              request.getParameter("movieID"),
              request.getParameter("title"),
              request.getParameter("director"),
              request.getParameter("mainActor"),
              request.getParameter("genre"),
              Integer.parseInt(request.getParameter("duration")),
              request.getParameter("description"),
              request.getParameter("img")
      );
    } else if ("delete".equals(action)) {
      movieService.deleteMovie(request.getParameter("movieID"));
    }

    response.sendRedirect(request.getRequestURI());
  }
}