package service;

import business.Customer;

public interface CustomerAccountService {
    Customer findCustomerById(String customerId);
    boolean isAdminLogin(String username, String password);
    Customer authenticate(String username, String password);
    String registerCustomer(String fullname, String username, String password, String email, String phoneNumber);
    String recoverPassword(String email);
    void addBalance(Customer customer, int amount);
    String changePassword(Customer customer, String currentPassword, String newPassword, String confirmNewPass);
}
