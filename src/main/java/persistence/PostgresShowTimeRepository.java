package persistence;

import business.SeatClass;
import business.ShowTime;
import business.Ticket;
import repository.ShowTimeRepository;

import javax.sql.DataSource;
import java.sql.Array;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class PostgresShowTimeRepository implements ShowTimeRepository {

    private static final String SELECT = "SELECT " + EntityMappers.SHOWTIME_COLUMNS + ", "
            + EntityMappers.MOVIE_COLUMNS + ", " + EntityMappers.ROOM_COLUMNS
            + " FROM showtime s JOIN movie m ON m.movie_id = s.movie_id "
            + "JOIN room r ON r.room_number = s.room_number ";

    /** Showing within the next 7 days, or later today (same rule as the legacy JPQL). */
    private static final String COMING_CONDITION =
            "((s.show_date > ? AND s.show_date < ?) OR (s.show_date = ? AND s.start_time >= ?))";

    private final DataSource dataSource;

    public PostgresShowTimeRepository(DataSource dataSource) {
        this.dataSource = Objects.requireNonNull(dataSource);
    }

    @Override
    public List<ShowTime> findAll() {
        return query(SELECT + "ORDER BY s.show_date, s.start_time", "Error fetching all showtimes");
    }

    @Override
    public ShowTime findById(String showtimeId) {
        List<ShowTime> result = query(SELECT + "WHERE s.showtime_id = ?",
                "Error finding showtime by ID: " + showtimeId, showtimeId);
        return result.isEmpty() ? null : result.get(0);
    }

    @Override
    public List<ShowTime> findByMovieName(String movieName) {
        return query(SELECT + "WHERE LOWER(m.title) LIKE LOWER(?) ORDER BY s.show_date, s.start_time",
                "Error searching showtimes by movie name", "%" + movieName + "%");
    }

    @Override
    public List<Date> findComingDatesByMovieId(String movieId) {
        String sql = "SELECT DISTINCT s.show_date FROM showtime s WHERE s.movie_id = ? AND "
                + COMING_CONDITION + " ORDER BY s.show_date";
        List<Date> dates = new ArrayList<>();
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, movieId);
            bindComingWindow(ps, 2);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    dates.add(rs.getDate("show_date"));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error fetching coming dates for movie: " + movieId, e);
        }
        return dates;
    }

    @Override
    public List<ShowTime> findComingShowTimesByMovieId(String movieId) {
        String sql = SELECT + "WHERE s.movie_id = ? AND " + COMING_CONDITION + " ORDER BY s.show_date, s.start_time";
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, movieId);
            bindComingWindow(ps, 2);
            return readWithTickets(con, ps);
        } catch (SQLException e) {
            throw new DataAccessException("Error fetching coming showtimes for movie: " + movieId, e);
        }
    }

    @Override
    public void save(ShowTime showTime) {
        String sql = "INSERT INTO showtime (showtime_id, show_date, price, start_time, movie_id, room_number) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        String id = EntityMappers.newId();
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.setDate(2, showTime.getDate());
            ps.setInt(3, showTime.getPrice());
            ps.setTime(4, showTime.getStartTime());
            ps.setString(5, showTime.getMovie().getMovieID());
            ps.setInt(6, showTime.getRoom().getRoomNumber());
            ps.executeUpdate();
            showTime.setShowtimeId(id);
        } catch (SQLException e) {
            throw new DataAccessException("Error saving showtime", e);
        }
    }

    @Override
    public void delete(ShowTime showTime) {
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM showtime WHERE showtime_id = ?")) {
            ps.setString(1, showTime.getShowtimeId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Error deleting showtime", e);
        }
    }

    @Override
    public int countTotalShowtimes() {
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM showtime");
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            throw new DataAccessException("Error counting showtimes", e);
        }
    }

    private void bindComingWindow(PreparedStatement ps, int firstIndex) throws SQLException {
        LocalDate today = LocalDate.now();
        ps.setDate(firstIndex, Date.valueOf(today));
        ps.setDate(firstIndex + 1, Date.valueOf(today.plusWeeks(1)));
        ps.setDate(firstIndex + 2, Date.valueOf(today));
        ps.setTime(firstIndex + 3, Time.valueOf(LocalTime.now()));
    }

    private List<ShowTime> query(String sql, String errorMessage, String... params) {
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setString(i + 1, params[i]);
            }
            return readWithTickets(con, ps);
        } catch (SQLException e) {
            throw new DataAccessException(errorMessage, e);
        }
    }

    private List<ShowTime> readWithTickets(Connection con, PreparedStatement ps) throws SQLException {
        List<ShowTime> showTimes = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                showTimes.add(EntityMappers.showTime(rs));
            }
        }
        attachTickets(con, showTimes);
        return showTimes;
    }

    /** Loads the booked seats of all given showtimes with a single query (no N+1). */
    private void attachTickets(Connection con, List<ShowTime> showTimes) throws SQLException {
        if (showTimes.isEmpty()) {
            return;
        }
        Map<String, ShowTime> byId = new HashMap<>();
        for (ShowTime showTime : showTimes) {
            byId.put(showTime.getShowtimeId(), showTime);
        }

        String sql = "SELECT t.showtime_id, t.ticket_id, t.seat_number, t.seatclass_id FROM ticket t "
                + "WHERE t.showtime_id = ANY (?)";
        Array ids = con.createArrayOf("varchar", byId.keySet().toArray());
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setArray(1, ids);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ShowTime owner = byId.get(rs.getString("showtime_id"));
                    Ticket ticket = new Ticket();
                    ticket.setTicketID(rs.getString("ticket_id"));
                    ticket.setSeatNumber(rs.getInt("seat_number"));
                    SeatClass seatClass = new SeatClass();
                    seatClass.setId(rs.getInt("seatclass_id"));
                    ticket.setSeatClass(seatClass);
                    ticket.setShowtime(owner);
                    owner.getTickets().add(ticket);
                }
            }
        } finally {
            ids.free();
        }
    }
}
