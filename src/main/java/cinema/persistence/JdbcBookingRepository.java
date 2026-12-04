package cinema.persistence;

import cinema.business.Booking;
import cinema.business.Customer;
import cinema.business.Invoice;
import cinema.business.Ticket;
import cinema.repository.BookingRepository;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import javax.sql.DataSource;

public class JdbcBookingRepository implements BookingRepository {
    private final DataSource dataSource;

    public JdbcBookingRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public Invoice saveAtomicBooking(Booking booking, Customer customer, double totalAmount) {
        String insertInvoiceSql = "INSERT INTO invoices (invoice_id, customer_id, showtime_id, bought_date, total_amount) "
                + "VALUES (?, ?, ?, ?, ?)";
        String insertTicketSql  = "INSERT INTO tickets (ticket_id, invoice_id, showtime_id, seat_number, seat_class_id, price) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        String updateBalanceSql = "UPDATE customers SET balance = balance - ? WHERE customer_id = ? AND balance >= ?";

        try (Connection conn = dataSource.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // 1. Deduct balance atomically (prevents negative balance race conditions)
                try (PreparedStatement psBalance = conn.prepareStatement(updateBalanceSql)) {
                    psBalance.setDouble(1, totalAmount);
                    psBalance.setString(2, customer.getCustomerID());
                    psBalance.setDouble(3, totalAmount);
                    int updated = psBalance.executeUpdate();
                    if (updated == 0) {
                        throw new IllegalStateException("Insufficient customer balance for booking");
                    }
                }

                // 2. Insert invoice record
                String invoiceId = booking.getInvoiceId(); // adapt to your Booking/Invoice field getter
                try (PreparedStatement psInvoice = conn.prepareStatement(insertInvoiceSql)) {
                    psInvoice.setString(1, invoiceId);
                    psInvoice.setString(2, customer.getCustomerID());
                    psInvoice.setString(3, booking.getShowtimeId());
                    psInvoice.setTimestamp(4, Timestamp.from(Instant.now()));
                    psInvoice.setDouble(5, totalAmount);
                    psInvoice.executeUpdate();
                }

                // 3. Batch-insert tickets composed in this booking/invoice
                List<Ticket> tickets = booking.getTickets(); // adapt to your Booking getter
                if (tickets != null && !tickets.isEmpty()) {
                    try (PreparedStatement psTicket = conn.prepareStatement(insertTicketSql)) {
                        for (Ticket t : tickets) {
                            psTicket.setString(1, t.getTicketID());
                            psTicket.setString(2, invoiceId);
                            psTicket.setString(3, booking.getShowtimeId());
                            psTicket.setInt(4, t.getSeatNumber());
                            psTicket.setInt(5, t.getSeatClassId());
                            psTicket.setDouble(6, t.getPrice());
                            psTicket.addBatch();
                        }
                        psTicket.executeBatch();
                    }
                }

                conn.commit();
                return buildSavedInvoice(booking, customer, totalAmount);
            } catch (Exception ex) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    ex.addSuppressed(rollbackEx);
                }
                if (ex instanceof RuntimeException re) {
                    throw re;
                }
                throw new DataAccessException("Atomic booking failed; transaction rolled back", ex);
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Database connection error during atomic booking", e);
        }
    }

    @Override
    public void refundAtomic(Invoice invoice, String reason, double refundAmount) {
        String creditBalanceSql = "UPDATE customers SET balance = balance + ? WHERE customer_id = ?";
        String deleteTicketsSql = "DELETE FROM tickets WHERE invoice_id = ?";
        String logRefundSql     = "INSERT INTO refunds (invoice_id, reason, amount, refunded_at) VALUES (?, ?, ?, ?)";

        try (Connection conn = dataSource.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement psTickets = conn.prepareStatement(deleteTicketsSql)) {
                    psTickets.setString(1, invoice.getInvoiceID());
                    psTickets.executeUpdate();
                }
                try (PreparedStatement psRefund = conn.prepareStatement(logRefundSql)) {
                    psRefund.setString(1, invoice.getInvoiceID());
                    psRefund.setString(2, reason);
                    psRefund.setDouble(3, refundAmount);
                    psRefund.setTimestamp(4, Timestamp.from(Instant.now()));
                    psRefund.executeUpdate();
                }
                try (PreparedStatement psCredit = conn.prepareStatement(creditBalanceSql)) {
                    psCredit.setDouble(1, refundAmount);
                    psCredit.setString(2, invoice.getCustomerID());
                    psCredit.executeUpdate();
                }
                conn.commit();
            } catch (Exception ex) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    ex.addSuppressed(rollbackEx);
                }
                if (ex instanceof RuntimeException re) {
                    throw re;
                }
                throw new DataAccessException("Atomic refund failed; transaction rolled back", ex);
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Database connection error during atomic refund", e);
        }
    }

    @Override
    public List<Invoice> findByCustomerId(String customerId) {
        // Query invoices by customer_id with PreparedStatement + try-with-resources
        return List.of();
    }

    @Override
    public Optional<Invoice> findInvoiceById(String invoiceId) {
        // Query invoice by invoice_id with PreparedStatement + try-with-resources
        return Optional.empty();
    }

    private Invoice buildSavedInvoice(Booking booking, Customer customer, double totalAmount) {
        Invoice invoice = new Invoice();
        invoice.setInvoiceID(booking.getInvoiceId());
        invoice.setCustomerID(customer.getCustomerID());
        invoice.setTotalAmount(totalAmount);
        return invoice;
    }
}