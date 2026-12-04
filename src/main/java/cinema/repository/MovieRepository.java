package cinema.repository;

import cinema.business.Movie;
import java.util.List;
import java.util.Optional;

public interface MovieRepository {
    List<Movie> findAll();
    Optional<Movie> findById(String movieId);
    List<Movie> findByName(String name);
    List<Movie> findComingMovies();
    List<Movie> findComingMoviesByName(String name);
    List<Movie> findTop8Movies();
    Movie save(Movie movie);
    Movie update(Movie movie);
    void delete(Movie movie);
    long countTotalMovies();
}