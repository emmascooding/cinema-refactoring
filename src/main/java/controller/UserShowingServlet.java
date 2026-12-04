package controller;

import service.MovieService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet(name = "UserShowingServlet", urlPatterns = { "/showing" })
public class UserShowingServlet extends HttpServlet {

  private MovieService movieService;

  public UserShowingServlet() {}

  public UserShowingServlet(MovieService movieService) {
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
    String movieName = request.getParameter("movieName");
    request.setAttribute("movies", movieService.getComingMovies(movieName));
    if (movieName != null) {
      request.setAttribute("movieName", movieName);
    }
    request.getRequestDispatcher("/showing.jsp").forward(request, response);
  }
}