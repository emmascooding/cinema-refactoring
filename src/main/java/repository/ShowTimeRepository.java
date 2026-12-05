package repository;

import business.ShowTime;

import java.sql.Date;
import java.util.List;

/**
 * Showtimes are returned with their movie, room and booked tickets populated.
 * {@link #findById(String)} returns {@code null} when the showtime does not exist.
 */
public interface ShowTimeRepository {
    List<ShowTime> findAll();
    ShowTime findById(String showtimeId);
    List<ShowTime> findByMovieName(String movieName);
    List<Date> findComingDatesByMovieId(String movieId);
    List<ShowTime> findComingShowTimesByMovieId(String movieId);
    void save(ShowTime showTime);
    void delete(ShowTime showTime);
    int countTotalShowtimes();
}
