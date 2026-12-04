package cinema.repository;

import cinema.business.ShowTime;
import java.sql.Date;
import java.util.List;
import java.util.Optional;

public interface ShowTimeRepository {
    List<ShowTime> findAll();
    Optional<ShowTime> findById(String showtimeId);
    List<ShowTime> findByMovieName(String movieName);
    List<Date> findComingDatesByMovieId(String movieId);
    List<ShowTime> findComingShowTimesByMovieId(String movieId);
    ShowTime save(ShowTime showTime);
    void delete(ShowTime showTime);
    long countTotalShowtimes();
}