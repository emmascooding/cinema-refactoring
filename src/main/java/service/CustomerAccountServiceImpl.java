package service;

import business.Customer;
import adapter.MailUtilGmailDB;
import repository.CustomerRepository;

import java.util.Objects;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;

public class CustomerAccountServiceImpl implements CustomerAccountService {

    private static final Logger LOGGER = Logger.getLogger(CustomerAccountServiceImpl.class.getName());
    private final CustomerRepository customerRepository;

    public CustomerAccountServiceImpl(CustomerRepository customerRepository) {
        this.customerRepository = Objects.requireNonNull(customerRepository);
    }

    @Override
    public Customer findCustomerById(String customerId) {
        if (customerId == null || customerId.isBlank()) {
            return null;
        }
        return customerRepository.findById(customerId);
    }

    @Override
    public boolean isAdminLogin(String username, String password) {
        String adminUser = System.getenv().getOrDefault("CINEMA_ADMIN_USER", "admin");
        String adminPass = System.getenv().getOrDefault("CINEMA_ADMIN_PASS", "admin");
        return Objects.equals(adminUser, username) && Objects.equals(adminPass, password);
    }

    @Override
    public Customer authenticate(String username, String password) {
        if (username == null || password == null) {
            return null;
        }
        return customerRepository.findByCredentials(username, password);
    }

    @Override
    public String registerCustomer(String fullname, String username, String password,
                                   String email, String phoneNumber) {
        if (customerRepository.findByEmail(email) != null
                || customerRepository.findByUsername(username) != null) {
            return "existCustomer";
        }

        Customer customer = new Customer();
        customer.setBalance(0);
        customer.setEmail(email);
        customer.setFullname(fullname);
        customer.setPassword(password);
        customer.setPhoneNumber(phoneNumber);
        customer.setUsername(username);

        customerRepository.save(customer);
        sendWelcomeEmail(email, fullname, username);

        return "register_success";
    }

    @Override
    public String recoverPassword(String email) {
        Customer customer = customerRepository.findByEmail(email);
        if (customer == null) {
            return "emailNotFound";
        }

        String newPassword = UUID.randomUUID().toString();
        customer.setPassword(newPassword);
        customerRepository.update(customer);

        sendRecoveryEmail(email, customer.getFullname(), customer.getUsername(), newPassword);
        return "emailFound";
    }

    @Override
    public void addBalance(Customer customer, int amount) {
        if (customer == null) {
            throw new IllegalArgumentException("Customer session is required.");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException("Added balance must be positive.");
        }
        customer.setBalance(customer.getBalance() + amount);
        customerRepository.update(customer);
    }

    @Override
    public String changePassword(Customer customer, String currentPassword,
                                 String newPassword, String confirmNewPass) {
        if (customer == null) {
            return "fail";
        }
        if (!Objects.equals(currentPassword, customer.getPassword())) {
            return "inCorrectCurrentPassword";
        }
        if (!Objects.equals(newPassword, confirmNewPass)) {
            return "inCorrectConfirmPassword";
        }
        if (Objects.equals(newPassword, currentPassword)) {
            return "samePassword";
        }

        customer.setPassword(newPassword);
        customerRepository.update(customer);
        return "successChangedPassword";
    }

    private void sendWelcomeEmail(String to, String fullname, String username) {
        String subject = "Thanks for creating an account with us! NTV Cinema";
        String body = "Hi " + fullname + ",\n\n"
                + "Your username is " + username + ".\n\n"
                + "Thank you for registering and booking cinema online with us.\n"
                + "Best regards, NTV Cinema\n";
        try {
            MailUtilGmailDB.sendMail(to, subject, body);
        } catch (Exception ex) {
            LOGGER.log(Level.WARNING, "Failed to send welcome email to " + to, ex);
        }
    }

    private void sendRecoveryEmail(String to, String fullname, String username, String newPassword) {
        String subject = "Password Recovery for Your NTV Cinema Account";
        String body = "Hi " + fullname + ",\n\n"
                + "Your username is " + username + ".\n"
                + "Your new password is: " + newPassword + "\n"
                + "Please change this password after logging in.\n";
        try {
            MailUtilGmailDB.sendMail(to, subject, body);
        } catch (Exception ex) {
            LOGGER.log(Level.WARNING, "Failed to send recovery email to " + to, ex);
        }
    }
}
