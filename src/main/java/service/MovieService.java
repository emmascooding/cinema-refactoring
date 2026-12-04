package service;

import business.Movie;
import business.Room;
import business.ShowTime;
import service.port.MovieRecommendation;

import java.sql.Date;
import java.sql.Time;
import java.util.List;

public interface MovieService {
    List<Movie> getAllMovies();
    List<Movie> searchMoviesByName(String name);
    List<Movie> getComingMovies(String optionalNameFilter);
    List<Movie> getTop8Movies();
    Movie getMovieById(String movieId);
    void createMovie(String title, String director, String mainActor, String genre, int durationMinutes, String description, String img);
    void updateMovie(String movieId, String title, String director, String mainActor, String genre, int durationMinutes, String description, String img);
    void deleteMovie(String movieId);

    List<ShowTime> getAllShowTimes();
    List<ShowTime> searchShowTimesByMovieName(String movieName);
    List<Date> getComingDatesByMovie(String movieId);
    List<ShowTime> getComingShowTimesByMovie(String movieId);
    List<Room> getAllRooms();
    void createShowTime(String movieId, int roomNumber, Date date, Time startTime, int price);
    void deleteShowTime(String showTimeId);

    // FastAPI integration via RecommendationProvider port
    List<MovieRecommendation> getRecommendationsForUser(int userId);
}