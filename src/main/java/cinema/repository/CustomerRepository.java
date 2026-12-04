package cinema.repository;

import business.Customer;
import java.util.Optional;

public interface CustomerRepository {
    Optional<Customer> findById(String customerId);
    Optional<Customer> findByUsername(String username);
    Optional<Customer> findByEmail(String email);
    Optional<Customer> findByCredentials(String usernameOrEmail, String password);
    Customer save(Customer customer);
    Customer update(Customer customer);
}