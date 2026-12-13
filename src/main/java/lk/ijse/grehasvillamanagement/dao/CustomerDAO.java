package lk.ijse.grehasvillamanagement.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import lk.ijse.grehasvillamanagement.db.DBConnection;
import lk.ijse.grehasvillamanagement.model.Customer;

public class CustomerDAO {

    // Save Customer
    public boolean saveCustomer(Customer customer) throws SQLException {

        String sql = "INSERT INTO customers "
                + "(full_name, id_type, id_number, contact_no, email) "
                + "VALUES (?, ?, ?, ?, ?)";

        Connection connection = DBConnection.getInstance().getConnection();

        try (PreparedStatement pstm = connection.prepareStatement(sql)) {

            pstm.setString(1, customer.getFullName());
            pstm.setString(2, customer.getIdType());
            pstm.setString(3, customer.getIdNumber());
            pstm.setString(4, customer.getContactNo());
            pstm.setString(5, customer.getEmail());

            return pstm.executeUpdate() > 0;
        }
    }

    // Get All Customers
    public List<Customer> getAllCustomers() throws SQLException {

        List<Customer> customerList = new ArrayList<>();

        String sql = "SELECT * FROM customers";

        Connection connection = DBConnection.getInstance().getConnection();

        try (PreparedStatement pstm = connection.prepareStatement(sql);
             ResultSet resultSet = pstm.executeQuery()) {

            while (resultSet.next()) {

                Customer customer = new Customer(
                        resultSet.getInt("customer_id"),
                        resultSet.getString("full_name"),
                        resultSet.getString("id_type"),
                        resultSet.getString("id_number"),
                        resultSet.getString("contact_no"),
                        resultSet.getString("email")
                );

                customerList.add(customer);
            }
        }

        return customerList;
    }

    // Update Customer
    public boolean updateCustomer(Customer customer) throws SQLException {

        String sql = "UPDATE customers SET full_name=?, id_type=?, "
                + "id_number=?, contact_no=?, email=? "
                + "WHERE customer_id=?";

        Connection connection = DBConnection.getInstance().getConnection();

        try (PreparedStatement pstm = connection.prepareStatement(sql)) {

            pstm.setString(1, customer.getFullName());
            pstm.setString(2, customer.getIdType());
            pstm.setString(3, customer.getIdNumber());
            pstm.setString(4, customer.getContactNo());
            pstm.setString(5, customer.getEmail());
            pstm.setInt(6, customer.getCustomerId());

            return pstm.executeUpdate() > 0;
        }
    }

   // Delete Customer
    public boolean deleteCustomer(int customerId) throws SQLException {

    String checkSql = "SELECT COUNT(*) FROM reservations WHERE customer_id=?";

    Connection connection = DBConnection.getInstance().getConnection();

    try (PreparedStatement checkPstm = connection.prepareStatement(checkSql)) {

        checkPstm.setInt(1, customerId);

        try (ResultSet resultSet = checkPstm.executeQuery()) {

            resultSet.next();

            if (resultSet.getInt(1) > 0) {
                return false;
            }
        }
    }

    String deleteSql = "DELETE FROM customers WHERE customer_id=?";

    try (PreparedStatement deletePstm = connection.prepareStatement(deleteSql)) {

        deletePstm.setInt(1, customerId);

        return deletePstm.executeUpdate() > 0;
    }
}

    // Search Customers
    public List<Customer> searchCustomers(String searchText) throws SQLException {

        List<Customer> customerList = new ArrayList<>();

        String sql = "SELECT * FROM customers "
                + "WHERE full_name LIKE ? "
                + "OR id_number LIKE ? "
                + "OR contact_no LIKE ?";

        Connection connection = DBConnection.getInstance().getConnection();

        try (PreparedStatement pstm = connection.prepareStatement(sql)) {

            String searchValue = "%" + searchText + "%";

            pstm.setString(1, searchValue);
            pstm.setString(2, searchValue);
            pstm.setString(3, searchValue);

            try (ResultSet resultSet = pstm.executeQuery()) {

                while (resultSet.next()) {

                    Customer customer = new Customer(
                            resultSet.getInt("customer_id"),
                            resultSet.getString("full_name"),
                            resultSet.getString("id_type"),
                            resultSet.getString("id_number"),
                            resultSet.getString("contact_no"),
                            resultSet.getString("email")
                    );

                    customerList.add(customer);
                }
            }
        }

        return customerList;
    }
}