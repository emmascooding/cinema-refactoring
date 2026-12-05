package persistence;

import business.Movie;
import repository.MovieRepository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class PostgresMovieRepository implements MovieRepository {

    private static final String SELECT = "SELECT " + EntityMappers.MOVIE_COLUMNS + " FROM movie m ";
    private static final String SELECT_COMING_DISTINCT = "SELECT DISTINCT " + EntityMappers.MOVIE_COLUMNS
            + " FROM showtime s JOIN movie m ON m.movie_id = s.movie_id "
            + "WHERE ((s.show_date > ? AND s.show_date < ?) OR (s.show_date = ? AND s.start_time >= ?)) ";

    private final DataSource dataSource;

    public PostgresMovieRepository(DataSource dataSource) {
        this.dataSource = Objects.requireNonNull(dataSource);
    }

    @Override
    public List<Movie> findAll() {
        return queryList(SELECT, "Failed to fetch all movies");
    }

    @Override
    public Movie findById(String movieId) {
        List<Movie> result = queryList(SELECT + "WHERE m.movie_id = ?", "Failed to find movie by id: " + movieId, movieId);
        return result.isEmpty() ? null : result.get(0);
    }

    @Override
    public List<Movie> findByName(String name) {
        return queryList(SELECT + "WHERE LOWER(m.title) LIKE LOWER(?)", "Failed to search movies", "%" + name + "%");
    }

    @Override
    public List<Movie> findComingMovies() {
        return queryComing(null);
    }

    @Override
    public List<Movie> findComingMoviesByName(String name) {
        return queryComing(name);
    }

    @Override
    public List<Movie> findTop8Movies() {
        return queryList(SELECT + "LIMIT 8", "Failed to fetch top movies");
    }

    @Override
    public void save(Movie movie) {
        String sql = "INSERT INTO movie (movie_id, title, genre, director, main_actor, duration, description, img) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        String id = EntityMappers.newId();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.setString(2, movie.getTitle());
            ps.setString(3, movie.getGenre());
            ps.setString(4, movie.getDirector());
            ps.setString(5, movie.getMainActor());
            ps.setTime(6, movie.getDuration());
            ps.setString(7, movie.getDescription());
            ps.setString(8, movie.getImg());
            ps.executeUpdate();
            movie.setMovieID(id);
        } catch (SQLException e) {
            throw new DataAccessException("Failed to save movie", e);
        }
    }

    @Override
    public void update(Movie movie) {
        String sql = "UPDATE movie SET title = ?, genre = ?, director = ?, main_actor = ?, duration = ?, "
                + "description = ?, img = ? WHERE movie_id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, movie.getTitle());
            ps.setString(2, movie.getGenre());
            ps.setString(3, movie.getDirector());
            ps.setString(4, movie.getMainActor());
            ps.setTime(5, movie.getDuration());
            ps.setString(6, movie.getDescription());
            ps.setString(7, movie.getImg());
            ps.setString(8, movie.getMovieID());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Failed to update movie " + movie.getMovieID(), e);
        }
    }

    @Override
    public void delete(Movie movie) {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM movie WHERE movie_id = ?")) {
            ps.setString(1, movie.getMovieID());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Failed to delete movie " + movie.getMovieID(), e);
        }
    }

    @Override
    public int countTotalMovies() {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM movie");
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to count total movies", e);
        }
    }

    /** "Coming" = showing within the next 7 days, or later today (same rule as the legacy JPQL). */
    private List<Movie> queryComing(String nameFilter) {
        LocalDate today = LocalDate.now();
        String sql = SELECT_COMING_DISTINCT;
        if (nameFilter != null) {
            sql += "AND LOWER(m.title) LIKE LOWER(?)";
        }
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(today));
            ps.setDate(2, Date.valueOf(today.plusWeeks(1)));
            ps.setDate(3, Date.valueOf(today));
            ps.setTime(4, Time.valueOf(LocalTime.now()));
            if (nameFilter != null) {
                ps.setString(5, "%" + nameFilter + "%");
            }
            return readMovies(ps);
        } catch (SQLException e) {
            throw new DataAccessException("Failed to fetch coming movies", e);
        }
    }

    private List<Movie> queryList(String sql, String errorMessage, String... params) {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setString(i + 1, params[i]);
            }
            return readMovies(ps);
        } catch (SQLException e) {
            throw new DataAccessException(errorMessage, e);
        }
    }

    private List<Movie> readMovies(PreparedStatement ps) throws SQLException {
        List<Movie> movies = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                movies.add(EntityMappers.movie(rs));
            }
        }
        return movies;
    }
}
