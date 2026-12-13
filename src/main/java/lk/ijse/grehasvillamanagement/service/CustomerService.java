package lk.ijse.grehasvillamanagement.service;

import java.sql.SQLException;
import java.util.List;

import lk.ijse.grehasvillamanagement.dao.CustomerDAO;
import lk.ijse.grehasvillamanagement.model.Customer;

public class CustomerService {

    private final CustomerDAO customerDAO = new CustomerDAO();

    // Save Customer
    public boolean saveCustomer(Customer customer) throws SQLException {
        return customerDAO.saveCustomer(customer);
    }

    // Get All Customers
    public List<Customer> getAllCustomers() throws SQLException {
        return customerDAO.getAllCustomers();
    }

    // Update Customer
    public boolean updateCustomer(Customer customer) throws SQLException {
        return customerDAO.updateCustomer(customer);
    }

    // Delete Customer
    public boolean deleteCustomer(int customerId) throws SQLException {
        return customerDAO.deleteCustomer(customerId);
    }

    // Search Customers
    public List<Customer> searchCustomers(String searchText) throws SQLException {
        return customerDAO.searchCustomers(searchText);
    }
}