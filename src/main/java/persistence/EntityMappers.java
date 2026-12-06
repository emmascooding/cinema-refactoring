package persistence;

import business.Customer;
import business.Movie;
import business.Room;
import business.ShowTime;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Locale;
import java.util.UUID;

/** Row-to-entity mapping and id generation shared by the JDBC repositories. */
final class EntityMappers {

    static final String MOVIE_COLUMNS =
            "m.movie_id, m.title, m.genre, m.director, m.main_actor, m.duration, m.description, m.img";
    static final String ROOM_COLUMNS = "r.room_number, r.max_seats, r.screen_quality";
    static final String SHOWTIME_COLUMNS = "s.showtime_id, s.show_date, s.start_time, s.price";

    private EntityMappers() {
    }

    /** Same upper-case UUID format as the rows already present in public.sql. */
    static String newId() {
        return UUID.randomUUID().toString().toUpperCase(Locale.ROOT);
    }

    static Movie movie(ResultSet rs) throws SQLException {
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

    static Room room(ResultSet rs) throws SQLException {
        Room room = new Room();
        room.setRoomNumber(rs.getInt("room_number"));
        room.setMaxSeats(rs.getInt("max_seats"));
        room.setScreenQuality(rs.getString("screen_quality"));
        return room;
    }

    /** Expects {@link #SHOWTIME_COLUMNS}, {@link #MOVIE_COLUMNS} and {@link #ROOM_COLUMNS} in the row. */
    static ShowTime showTime(ResultSet rs) throws SQLException {
        ShowTime showTime = new ShowTime();
        showTime.setShowtimeId(rs.getString("showtime_id"));
        showTime.setDate(rs.getDate("show_date"));
        showTime.setStartTime(rs.getTime("start_time"));
        showTime.setPrice(rs.getInt("price"));
        showTime.setMovie(movie(rs));
        showTime.setRoom(room(rs));
        showTime.setTickets(new ArrayList<>());
        return showTime;
    }

    static Customer customer(ResultSet rs) throws SQLException {
        Customer customer = new Customer();
        customer.setCustomerId(rs.getString("customer_id"));
        customer.setFullname(rs.getString("fullname"));
        customer.setUsername(rs.getString("username"));
        customer.setPassword(rs.getString("password"));
        customer.setEmail(rs.getString("email"));
        customer.setPhoneNumber(rs.getString("phone_number"));
        customer.setBalance(rs.getDouble("balance"));
        return customer;
    }
}
