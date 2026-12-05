package persistence;

import business.Room;
import repository.RoomRepository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class PostgresRoomRepository implements RoomRepository {

    private static final String SELECT = "SELECT r.room_number, r.max_seats, r.screen_quality FROM room r ";

    private final DataSource dataSource;

    public PostgresRoomRepository(DataSource dataSource) {
        this.dataSource = Objects.requireNonNull(dataSource);
    }

    @Override
    public List<Room> findAll() {
        List<Room> rooms = new ArrayList<>();
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT + "ORDER BY r.room_number");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                rooms.add(EntityMappers.room(rs));
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error fetching rooms", e);
        }
        return rooms;
    }

    @Override
    public Room findByNumber(int roomNumber) {
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT + "WHERE r.room_number = ?")) {
            ps.setInt(1, roomNumber);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? EntityMappers.room(rs) : null;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error finding room: " + roomNumber, e);
        }
    }

    @Override
    public void save(Room room) {
        // room_number has no default in public.sql, so the next free number is computed here.
        String sql = "INSERT INTO room (room_number, max_seats, screen_quality) "
                + "VALUES ((SELECT COALESCE(MAX(room_number), 100) + 1 FROM room), ?, ?)";
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, room.getMaxSeats());
            ps.setString(2, room.getScreenQuality());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Error saving room", e);
        }
    }

    @Override
    public void update(Room room) {
        String sql = "UPDATE room SET max_seats = ?, screen_quality = ? WHERE room_number = ?";
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, room.getMaxSeats());
            ps.setString(2, room.getScreenQuality());
            ps.setInt(3, room.getRoomNumber());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Error updating room", e);
        }
    }

    @Override
    public void delete(Room room) {
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM room WHERE room_number = ?")) {
            ps.setInt(1, room.getRoomNumber());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Error deleting room", e);
        }
    }
}
