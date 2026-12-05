package repository;

import business.Customer;

/** Lookup methods return {@code null} when nothing matches. */
public interface CustomerRepository {
    Customer findById(String customerId);
    Customer findByUsername(String username);
    Customer findByEmail(String email);
    Customer findByCredentials(String username, String password);
    void save(Customer customer);
    void update(Customer customer);
}
