package persistence;

import repository.TicketRepository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Objects;

public class PostgresTicketRepository implements TicketRepository {

    private final DataSource dataSource;

    public PostgresTicketRepository(DataSource dataSource) {
        this.dataSource = Objects.requireNonNull(dataSource);
    }

    @Override
    public int countTotalTickets() {
        return queryInt("SELECT COUNT(*) FROM ticket", "Error counting total tickets");
    }

    @Override
    public int countTotalRevenue() {
        // Same formula as Invoice#getTotalPrice(): showtime price x seat-class factor.
        String sql = "SELECT COALESCE(SUM(s.price * sc.factor), 0) FROM ticket t "
                + "JOIN showtime s ON s.showtime_id = t.showtime_id "
                + "JOIN seatclass sc ON sc.id = t.seatclass_id";
        return queryInt(sql, "Error calculating total revenue");
    }

    private int queryInt(String sql, String errorMessage) {
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? (int) rs.getLong(1) : 0;
        } catch (SQLException e) {
            throw new DataAccessException(errorMessage, e);
        }
    }
}
