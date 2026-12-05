package persistence;

import business.Customer;
import repository.CustomerRepository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Objects;

public class PostgresCustomerRepository implements CustomerRepository {

    private static final String SELECT =
            "SELECT customer_id, fullname, username, password, email, phone_number, balance FROM customer ";

    private final DataSource dataSource;

    public PostgresCustomerRepository(DataSource dataSource) {
        this.dataSource = Objects.requireNonNull(dataSource);
    }

    @Override
    public Customer findById(String customerId) {
        return querySingle(SELECT + "WHERE customer_id = ?", customerId);
    }

    @Override
    public Customer findByUsername(String username) {
        return querySingle(SELECT + "WHERE username = ?", username);
    }

    @Override
    public Customer findByEmail(String email) {
        return querySingle(SELECT + "WHERE email = ?", email);
    }

    @Override
    public Customer findByCredentials(String username, String password) {
        return querySingle(SELECT + "WHERE username = ? AND password = ?", username, password);
    }

    @Override
    public void save(Customer customer) {
        String sql = "INSERT INTO customer (customer_id, fullname, username, password, email, phone_number, balance) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        String id = EntityMappers.newId();
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.setString(2, customer.getFullname());
            ps.setString(3, customer.getUsername());
            ps.setString(4, customer.getPassword());
            ps.setString(5, customer.getEmail());
            ps.setString(6, customer.getPhoneNumber());
            ps.setDouble(7, customer.getBalance());
            ps.executeUpdate();
            customer.setCustomerId(id);
        } catch (SQLException e) {
            throw new DataAccessException("Error registering customer", e);
        }
    }

    @Override
    public void update(Customer customer) {
        String sql = "UPDATE customer SET password = ?, balance = ?, fullname = ?, phone_number = ? "
                + "WHERE customer_id = ?";
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, customer.getPassword());
            ps.setDouble(2, customer.getBalance());
            ps.setString(3, customer.getFullname());
            ps.setString(4, customer.getPhoneNumber());
            ps.setString(5, customer.getCustomerId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Error updating customer", e);
        }
    }

    private Customer querySingle(String sql, String... params) {
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setString(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? EntityMappers.customer(rs) : null;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error querying customer", e);
        }
    }
}
