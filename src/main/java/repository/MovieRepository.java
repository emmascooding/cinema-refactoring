package repository;

import business.Movie;

import java.util.List;

/** {@link #findById(String)} returns {@code null} when the movie does not exist. */
public interface MovieRepository {
    List<Movie> findAll();
    Movie findById(String movieId);
    List<Movie> findByName(String name);
    List<Movie> findComingMovies();
    List<Movie> findComingMoviesByName(String name);
    List<Movie> findTop8Movies();
    void save(Movie movie);
    void update(Movie movie);
    void delete(Movie movie);
    int countTotalMovies();
}
