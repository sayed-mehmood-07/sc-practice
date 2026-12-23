package business;

import data.CustomerDAO;
import model.Customer;
import java.util.List;

public class CustomerService {
    private final CustomerDAO customerDAO = new CustomerDAO();

    public List<Customer> getAllCustomers() {
        return customerDAO.findAll();
    }

    public Customer getCustomerById(int customerId) {
        return customerDAO.findById(customerId);
    }

    public List<Customer> searchByName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return customerDAO.findAll();
        }
        return customerDAO.searchByName(name.trim());
    }

    public boolean addCustomer(Customer customer) {
        if (!validateCustomer(customer)) {
            return false;
        }
        if (customerDAO.existsByPhone(customer.getPhone())) {
            return false;
        }
        return customerDAO.insert(customer);
    }

    public boolean updateCustomer(Customer customer) {
        if (!validateCustomer(customer)) {
            return false;
        }
        Customer existing = customerDAO.findById(customer.getCustomerId());
        if (existing == null) {
            return false;
        }
        Customer byPhone = customerDAO.findByPhone(customer.getPhone());
        if (byPhone != null && byPhone.getCustomerId() != customer.getCustomerId()) {
            return false;
        }
        return customerDAO.update(customer);
    }

    public boolean deleteCustomer(int customerId) {
        Customer customer = customerDAO.findById(customerId);
        if (customer == null) {
            return false;
        }
        customer.setIsActive(false);
        return customerDAO.update(customer);
    }

    public boolean activateCustomer(int customerId) {
        Customer customer = customerDAO.findById(customerId);
        if (customer == null) {
            return false;
        }
        customer.setIsActive(true);
        return customerDAO.update(customer);
    }

    private boolean validateCustomer(Customer customer) {
        if (customer == null) {
            return false;
        }
        if (customer.getName() == null || customer.getName().trim().isEmpty()) {
            return false;
        }
        if (customer.getPhone() == null || customer.getPhone().trim().isEmpty()) {
            return false;
        }
        if (!isValidPhone(customer.getPhone())) {
            return false;
        }
        if (customer.getEmail() != null && !customer.getEmail().trim().isEmpty() && !isValidEmail(customer.getEmail())) {
            return false;
        }
        return true;
    }

    private boolean isValidPhone(String phone) {
        return phone.matches("^\\+?[0-9\\-\\s]{10,15}Rs.");
    }

    private boolean isValidEmail(String email) {
        return email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+Rs.");
    }
}