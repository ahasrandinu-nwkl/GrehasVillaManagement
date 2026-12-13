package lk.ijse.grehasvillamanagement.controller;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.TextField;
import javafx.scene.control.TableView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.cell.PropertyValueFactory;

import lk.ijse.grehasvillamanagement.model.Customer;
import lk.ijse.grehasvillamanagement.service.CustomerService;

public class CustomerController {

    @FXML
    private TextField txtFullName;

    @FXML
    private ChoiceBox<String> cmbIdType;

    @FXML
    private TextField txtIdNumber;

    @FXML
    private TextField txtContactNo;

    @FXML
    private TextField txtEmail;

    @FXML
    private TextField txtSearch;

    @FXML
    private TableView<Customer> tblCustomers;

    @FXML
    private TableColumn<Customer, Integer> colCustomerId;

    @FXML
    private TableColumn<Customer, String> colFullName;

    @FXML
    private TableColumn<Customer, String> colIdNumber;

    @FXML
    private TableColumn<Customer, String> colContactNo;

    @FXML
    private TableColumn<Customer, String> colEmail;

    private final CustomerService customerService = new CustomerService();

    // Store selected customer ID
    private int selectedCustomerId = -1;

    // Initialize
    @FXML
    public void initialize() {

        cmbIdType.setItems(FXCollections.observableArrayList(
                "NIC",
                "Passport"
        ));

        cmbIdType.setValue("NIC");

        // Set Table Columns
        colCustomerId.setCellValueFactory(
                new PropertyValueFactory<>("customerId"));

        colFullName.setCellValueFactory(
                new PropertyValueFactory<>("fullName"));

        colIdNumber.setCellValueFactory(
                new PropertyValueFactory<>("idNumber"));

        colContactNo.setCellValueFactory(
                new PropertyValueFactory<>("contactNo"));

        colEmail.setCellValueFactory(
                new PropertyValueFactory<>("email"));

        // Select Customer from Table
        tblCustomers.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, oldValue, newValue) -> {

                    if (newValue != null) {
                        loadCustomerToForm(newValue);
                    }
                });

        loadCustomerTable();
    }

    // Save Customer
    @FXML
    private void btnSaveOnAction() {

        if (!validateFields()) {
            return;
        }

        Customer customer = getCustomerFromForm(0);

        try {

            boolean isSaved = customerService.saveCustomer(customer);

            if (isSaved) {

                showAlert(Alert.AlertType.INFORMATION,
                        "Customer saved successfully!");

                clearFields();
                loadCustomerTable();

            } else {

                showAlert(Alert.AlertType.ERROR,
                        "Customer could not be saved.");
            }

        } catch (SQLException e) {

            showAlert(Alert.AlertType.ERROR,
                    "Database Error: " + e.getMessage());
        }
    }

    // Update Customer
    @FXML
    private void btnUpdateOnAction() {

        if (selectedCustomerId == -1) {

            showAlert(Alert.AlertType.WARNING,
                    "Please select a customer from the table.");

            return;
        }

        if (!validateFields()) {
            return;
        }

        Customer customer = getCustomerFromForm(selectedCustomerId);

        try {

            boolean isUpdated = customerService.updateCustomer(customer);

            if (isUpdated) {

                showAlert(Alert.AlertType.INFORMATION,
                        "Customer updated successfully!");

                clearFields();
                loadCustomerTable();

            } else {

                showAlert(Alert.AlertType.ERROR,
                        "Customer could not be updated.");
            }

        } catch (SQLException e) {

            showAlert(Alert.AlertType.ERROR,
                    "Database Error: " + e.getMessage());
        }
    }

    // Delete Customer
    @FXML
    private void btnDeleteOnAction() {

        if (selectedCustomerId == -1) {

            showAlert(Alert.AlertType.WARNING,
                    "Please select a customer from the table.");

            return;
        }

        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);

        confirmAlert.setTitle("Delete Customer");
        confirmAlert.setHeaderText(null);
        confirmAlert.setContentText(
                "Are you sure you want to delete this customer?");

        Optional<ButtonType> result = confirmAlert.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.OK) {

            try {

                boolean isDeleted =
                        customerService.deleteCustomer(selectedCustomerId);

                if (isDeleted) {

                    showAlert(Alert.AlertType.INFORMATION,
                            "Customer deleted successfully!");

                    clearFields();
                    loadCustomerTable();

                } else {

                   showAlert(Alert.AlertType.WARNING,
                   "This customer cannot be deleted because reservations are linked to this customer.");
                }

            } catch (SQLException e) {

                showAlert(Alert.AlertType.ERROR,
                        "Database Error: " + e.getMessage());
            }
        }
    }

    // Search Customer
    @FXML
    private void btnSearchOnAction() {

        String searchText = txtSearch.getText().trim();

        if (searchText.isEmpty()) {

            loadCustomerTable();
            return;
        }

        try {

            List<Customer> customerList =
                    customerService.searchCustomers(searchText);

            ObservableList<Customer> observableList =
                    FXCollections.observableArrayList(customerList);

            tblCustomers.setItems(observableList);

            selectedCustomerId = -1;

        } catch (SQLException e) {

            showAlert(Alert.AlertType.ERROR,
                    "Search Error: " + e.getMessage());
        }
    }

    // Clear Fields
    @FXML
    private void btnClearOnAction() {

        clearFields();

        tblCustomers.getSelectionModel().clearSelection();

        loadCustomerTable();
    }

    // Load Customer Table
    private void loadCustomerTable() {

        try {

            List<Customer> customerList =
                    customerService.getAllCustomers();

            ObservableList<Customer> observableList =
                    FXCollections.observableArrayList(customerList);

            tblCustomers.setItems(observableList);

        } catch (SQLException e) {

            showAlert(Alert.AlertType.ERROR,
                    "Unable to load customers: " + e.getMessage());
        }
    }

    // Load Selected Customer Details to Form
    private void loadCustomerToForm(Customer customer) {

        selectedCustomerId = customer.getCustomerId();

        txtFullName.setText(customer.getFullName());
        cmbIdType.setValue(customer.getIdType());
        txtIdNumber.setText(customer.getIdNumber());
        txtContactNo.setText(customer.getContactNo());
        txtEmail.setText(customer.getEmail());
    }

    // Get Customer Details from Form
    private Customer getCustomerFromForm(int customerId) {

        return new Customer(
                customerId,
                txtFullName.getText().trim(),
                cmbIdType.getValue(),
                txtIdNumber.getText().trim(),
                txtContactNo.getText().trim(),
                txtEmail.getText().trim()
        );
    }

    // Validate Input Fields
    private boolean validateFields() {

        String fullName = txtFullName.getText().trim();
        String idNumber = txtIdNumber.getText().trim();
        String contactNo = txtContactNo.getText().trim();

        if (fullName.isEmpty()
                || idNumber.isEmpty()
                || contactNo.isEmpty()) {

            showAlert(Alert.AlertType.WARNING,
                    "Please fill in all required fields.");

            return false;
        }

        if (cmbIdType.getValue() == null) {

            showAlert(Alert.AlertType.WARNING,
                    "Please select ID Type.");

            return false;
        }

        return true;
    }

    // Clear All Input Fields
    private void clearFields() {

        txtFullName.clear();
        cmbIdType.setValue("NIC");
        txtIdNumber.clear();
        txtContactNo.clear();
        txtEmail.clear();
        txtSearch.clear();

        selectedCustomerId = -1;
    }

    // Display Alert Messages
    private void showAlert(Alert.AlertType type, String message) {

        Alert alert = new Alert(type);

        alert.setTitle("Customer Management");
        alert.setHeaderText(null);
        alert.setContentText(message);

        alert.showAndWait();
    }
}