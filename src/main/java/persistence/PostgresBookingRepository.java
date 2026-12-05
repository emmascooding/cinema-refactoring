package persistence;

import business.Booking;
import business.Customer;
import business.Invoice;
import business.SeatClass;
import business.SeatLayout;
import business.ShowTime;
import business.Ticket;
import repository.BookingRepository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class PostgresBookingRepository implements BookingRepository {

    private static final String SELECT_INVOICES = "SELECT i.invoice_id, i.boughtdate, i.customer_id, "
            + "t.ticket_id, t.seat_number, sc.id AS seatclass_id, sc.category, sc.factor, "
            + EntityMappers.SHOWTIME_COLUMNS + ", " + EntityMappers.MOVIE_COLUMNS + ", " + EntityMappers.ROOM_COLUMNS
            + " FROM invoice i "
            + "LEFT JOIN ticket t ON t.invoice_id = i.invoice_id "
            + "LEFT JOIN seatclass sc ON sc.id = t.seatclass_id "
            + "LEFT JOIN showtime s ON s.showtime_id = t.showtime_id "
            + "LEFT JOIN movie m ON m.movie_id = s.movie_id "
            + "LEFT JOIN room r ON r.room_number = s.room_number ";
    private static final String ORDER_INVOICES = " ORDER BY i.boughtdate DESC, i.invoice_id, t.seat_number";

    private final DataSource dataSource;

    public PostgresBookingRepository(DataSource dataSource) {
        this.dataSource = Objects.requireNonNull(dataSource);
    }

    @Override
    public Invoice saveAtomicBooking(Booking booking, Customer customer, double totalAmount) {
        String invoiceId = EntityMappers.newId();
        try (Connection conn = dataSource.getConnection()) {
            boolean previousAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                lockShowtime(conn, booking.getShowtimeId());
                assertSeatsAvailable(conn, booking);
                debitCustomer(conn, customer.getCustomerId(), totalAmount);
                insertInvoice(conn, invoiceId, customer.getCustomerId(), booking);
                insertTickets(conn, invoiceId, booking);
                conn.commit();
            } catch (RuntimeException ex) {
                rollbackQuietly(conn, ex);
                throw ex;
            } catch (SQLException ex) {
                rollbackQuietly(conn, ex);
                throw new DataAccessException("Atomic booking failed; transaction rolled back", ex);
            } finally {
                conn.setAutoCommit(previousAutoCommit);
            }
            return buildSavedInvoice(invoiceId, customer, booking);
        } catch (SQLException e) {
            throw new DataAccessException("Database connection error during atomic booking", e);
        }
    }

    @Override
    public List<Invoice> findByCustomerId(String customerId) {
        return loadInvoices("WHERE i.customer_id = ?", customerId);
    }

    @Override
    public Invoice findInvoiceById(String invoiceId) {
        List<Invoice> invoices = loadInvoices("WHERE i.invoice_id = ?", invoiceId);
        return invoices.isEmpty() ? null : invoices.get(0);
    }

    @Override
    public void refundAtomic(Invoice invoice, String customerId, double refundAmount) {
        try (Connection conn = dataSource.getConnection()) {
            boolean previousAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                execute(conn, "DELETE FROM ticket WHERE invoice_id = ?", invoice.getInvoiceID());
                int deleted = execute(conn, "DELETE FROM invoice WHERE invoice_id = ?", invoice.getInvoiceID());
                if (deleted == 0) {
                    throw new IllegalStateException("fail");
                }
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE customer SET balance = balance + ? WHERE customer_id = ?")) {
                    ps.setDouble(1, refundAmount);
                    ps.setString(2, customerId);
                    ps.executeUpdate();
                }
                conn.commit();
            } catch (RuntimeException ex) {
                rollbackQuietly(conn, ex);
                throw ex;
            } catch (SQLException ex) {
                rollbackQuietly(conn, ex);
                throw new DataAccessException("Atomic refund failed; transaction rolled back", ex);
            } finally {
                conn.setAutoCommit(previousAutoCommit);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Database connection error during atomic refund", e);
        }
    }

    // ---------- booking steps (all run inside the caller's transaction) ----------

    /** Serialises concurrent bookings of the same showtime so the seat check below cannot race. */
    private void lockShowtime(Connection conn, String showtimeId) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT 1 FROM showtime WHERE showtime_id = ? FOR UPDATE")) {
            ps.setString(1, showtimeId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new IllegalArgumentException("invalid_booking_target");
                }
            }
        }
    }

    private void assertSeatsAvailable(Connection conn, Booking booking) throws SQLException {
        String sql = "SELECT 1 FROM ticket WHERE showtime_id = ? AND seat_number = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int seat : booking.getSeatNumbers()) {
                ps.setString(1, booking.getShowtimeId());
                ps.setInt(2, seat);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        throw new IllegalArgumentException("seat_booked");
                    }
                }
            }
        }
    }

    private void debitCustomer(Connection conn, String customerId, double amount) throws SQLException {
        // The balance guard in the WHERE clause prevents a negative balance under concurrency.
        String sql = "UPDATE customer SET balance = balance - ? WHERE customer_id = ? AND balance >= ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, amount);
            ps.setString(2, customerId);
            ps.setDouble(3, amount);
            if (ps.executeUpdate() == 0) {
                throw new IllegalStateException("book_fail");
            }
        }
    }

    private void insertInvoice(Connection conn, String invoiceId, String customerId, Booking booking)
            throws SQLException {
        String sql = "INSERT INTO invoice (invoice_id, boughtdate, customer_id) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, invoiceId);
            ps.setDate(2, Date.valueOf(booking.getBookingDate()));
            ps.setString(3, customerId);
            ps.executeUpdate();
        }
    }

    private void insertTickets(Connection conn, String invoiceId, Booking booking) throws SQLException {
        String sql = "INSERT INTO ticket (ticket_id, seat_number, invoice_id, seatclass_id, showtime_id) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int seat : booking.getSeatNumbers()) {
                ps.setString(1, EntityMappers.newId());
                ps.setInt(2, seat);
                ps.setString(3, invoiceId);
                ps.setInt(4, SeatLayout.seatClassIdFor(seat));
                ps.setString(5, booking.getShowtimeId());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private Invoice buildSavedInvoice(String invoiceId, Customer customer, Booking booking) {
        Invoice invoice = new Invoice();
        invoice.setInvoiceID(invoiceId);
        invoice.setCustomer(customer);
        invoice.setboughtDate(Date.valueOf(booking.getBookingDate()));
        invoice.setTickets(new ArrayList<>());
        return invoice;
    }

    // ---------- reading ----------

    private List<Invoice> loadInvoices(String whereClause, String param) {
        Map<String, Invoice> invoices = new LinkedHashMap<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_INVOICES + whereClause + ORDER_INVOICES)) {
            ps.setString(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                Map<String, ShowTime> showTimeCache = new HashMap<>();
                while (rs.next()) {
                    Invoice invoice = invoices.computeIfAbsent(rs.getString("invoice_id"), id -> newInvoice(rs));
                    if (rs.getString("ticket_id") != null) {
                        invoice.getTickets().add(mapTicket(rs, invoice, showTimeCache));
                    }
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error loading invoices", e);
        }
        return new ArrayList<>(invoices.values());
    }

    private Invoice newInvoice(ResultSet rs) {
        try {
            Invoice invoice = new Invoice();
            invoice.setInvoiceID(rs.getString("invoice_id"));
            invoice.setboughtDate(rs.getDate("boughtdate"));
            Customer owner = new Customer();
            owner.setCustomerId(rs.getString("customer_id"));
            invoice.setCustomer(owner);
            invoice.setTickets(new ArrayList<>());
            return invoice;
        } catch (SQLException e) {
            throw new DataAccessException("Error mapping invoice", e);
        }
    }

    private Ticket mapTicket(ResultSet rs, Invoice invoice, Map<String, ShowTime> showTimeCache) throws SQLException {
        Ticket ticket = new Ticket();
        ticket.setTicketID(rs.getString("ticket_id"));
        ticket.setSeatNumber(rs.getInt("seat_number"));
        ticket.setInvoice(invoice);

        SeatClass seatClass = new SeatClass();
        seatClass.setId(rs.getInt("seatclass_id"));
        seatClass.setCategory(rs.getString("category"));
        seatClass.setFactor(rs.getDouble("factor"));
        ticket.setSeatClass(seatClass);

        String showtimeId = rs.getString("showtime_id");
        ShowTime showTime = showTimeCache.get(showtimeId);
        if (showTime == null) {
            showTime = EntityMappers.showTime(rs);
            showTimeCache.put(showtimeId, showTime);
        }
        ticket.setShowtime(showTime);
        return ticket;
    }

    // ---------- small helpers ----------

    private int execute(Connection conn, String sql, String param) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, param);
            return ps.executeUpdate();
        }
    }

    private void rollbackQuietly(Connection conn, Exception cause) {
        try {
            conn.rollback();
        } catch (SQLException rollbackFailure) {
            cause.addSuppressed(rollbackFailure);
        }
    }
}
