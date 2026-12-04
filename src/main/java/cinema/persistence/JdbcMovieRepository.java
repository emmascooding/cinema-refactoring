package cinema.persistence;

import cinema.business.Movie;
import cinema.repository.MovieRepository;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javax.sql.DataSource;

public class JdbcMovieRepository implements MovieRepository {
    private final DataSource dataSource;

    public JdbcMovieRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public Optional<Movie> findById(String movieId) {
        String sql = "SELECT movie_id, title, genre, director, main_actor, duration, description, img "
                + "FROM movies WHERE movie_id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, movieId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to find movie by id: " + movieId, e);
        }
    }

    @Override
    public List<Movie> findByName(String name) {
        return List.of();
    }

    @Override
    public List<Movie> findComingMovies() {
        return List.of();
    }

    @Override
    public List<Movie> findComingMoviesByName(String name) {
        return List.of();
    }

    @Override
    public List<Movie> findTop8Movies() {
        return List.of();
    }

    @Override
    public Movie save(Movie movie) {
        return null;
    }

    @Override
    public Movie update(Movie movie) {
        return null;
    }

    @Override
    public void delete(Movie movie) {

    }

    @Override
    public List<Movie> findAll() {
        String sql = "SELECT movie_id, title, genre, director, main_actor, duration, description, img FROM movies";
        List<Movie> results = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                results.add(mapRow(rs));
            }
            return results;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to fetch all movies", e);
        }
    }

    @Override
    public long countTotalMovies() {
        String sql = "SELECT COUNT(*) FROM movies";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getLong(1) : 0L;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to count total movies", e);
        }
    }

    // Implement findByName, findComingMovies, findComingMoviesByName, findTop8Movies, save, update, delete
    // following the same PreparedStatement + try-with-resources pattern.

    private Movie mapRow(ResultSet rs) throws SQLException {
        Movie movie = new Movie();
        movie.setMovieID(rs.getString("movie_id"));
        movie.setTitle(rs.getString("title"));
        movie.setGenre(rs.getString("genre"));
        movie.setDirector(rs.getString("director"));
        movie.setMainActor(rs.getString("main_actor"));
        movie.setDuration(rs.getTime("duration"));
        movie.setDescription(rs.getString("description"));
        movie.setImg(rs.getString("img"));
        return movie;
    }
}