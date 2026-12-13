package lk.ijse.grehasvillamanagement.controller;

import java.sql.SQLException;
import java.util.List;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.KeyEvent;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.beans.property.ReadOnlyStringWrapper;

import lk.ijse.grehasvillamanagement.model.User;
import lk.ijse.grehasvillamanagement.service.UserService;

public class AdminController {

    @FXML
    private TextField txtUsername;

    @FXML
    private PasswordField txtPassword;

    @FXML
    private ComboBox<String> cmbRole;

    @FXML
    private TextField txtSearch;

    @FXML
    private TableView<User> tblUsers;

    @FXML
    private TableColumn<User, Integer> colUserId;

    @FXML
    private TableColumn<User, String> colUsername;

    @FXML
    private TableColumn<User, String> colRole;

    @FXML
    private TableColumn<User, String> colStatus;

    private final UserService userService = new UserService();

    private final ObservableList<User> userList =
            FXCollections.observableArrayList();


    // Initialize
    @FXML
    public void initialize() {

        cmbRole.getItems().addAll("ADMIN", "STAFF");

        colUserId.setCellValueFactory(
                new PropertyValueFactory<>("userId"));

        colUsername.setCellValueFactory(
                new PropertyValueFactory<>("username"));

        colRole.setCellValueFactory(
                new PropertyValueFactory<>("role"));

        colStatus.setCellValueFactory(cellData ->
                new ReadOnlyStringWrapper(
                        cellData.getValue().isActive()
                                ? "ACTIVE" : "INACTIVE"
                ));

        tblUsers.setItems(userList);

        // Select table row
        tblUsers.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, oldValue, newValue) -> {

                    if (newValue != null) {

                        txtUsername.setText(newValue.getUsername());

                        cmbRole.setValue(
                                newValue.getRole().toUpperCase()
                        );

                        txtPassword.clear();
                    }
                });

        loadUsers();
    }


    // Load all users
    private void loadUsers() {

        try {

            List<User> users = userService.getAllUsers();

            userList.setAll(users);

        } catch (SQLException e) {

            showAlert(
                    Alert.AlertType.ERROR,
                    "Database Error",
                    "Unable to load users.\n" + e.getMessage()
            );
        }
    }


    // Save User
    @FXML
    private void btnSaveOnAction(ActionEvent event) {

        String username = txtUsername.getText().trim();
        String password = txtPassword.getText();
        String role = cmbRole.getValue();

        if (username.isEmpty() || password.isEmpty() || role == null) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Validation Error",
                    "Please fill all required fields."
            );

            return;
        }

        try {

            boolean result = userService.createUser(
                    username, password, role
            );

            if (result) {

                showAlert(
                        Alert.AlertType.INFORMATION,
                        "Success",
                        "User saved successfully!"
                );

                loadUsers();
                clearFields();

            } else {

                showAlert(
                        Alert.AlertType.WARNING,
                        "Save Failed",
                        "Username already exists or invalid details.\n"
                        + "Password must contain at least 8 characters."
                );
            }

        } catch (Exception e) {

            showAlert(
                    Alert.AlertType.ERROR,
                    "Error",
                    e.getMessage()
            );
        }
    }


    // Update User
    @FXML
    private void btnUpdateOnAction(ActionEvent event) {

        User selectedUser =
                tblUsers.getSelectionModel().getSelectedItem();

        if (selectedUser == null) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Select User",
                    "Please select a user from the table."
            );

            return;
        }

        String username = txtUsername.getText().trim();
        String role = cmbRole.getValue();
        String password = txtPassword.getText();

        if (username.isEmpty() || role == null) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Validation Error",
                    "Username and Role are required."
            );

            return;
        }

        try {

            selectedUser.setUsername(username);
            selectedUser.setRole(role);

            boolean result =
                    userService.updateUser(selectedUser);

            if (!result) {

                showAlert(
                        Alert.AlertType.WARNING,
                        "Update Failed",
                        "Unable to update user."
                );

                return;
            }

            // Update password only if entered
            if (!password.isEmpty()) {

                boolean passwordUpdated =
                        userService.changePassword(
                                selectedUser.getUserId(),
                                password
                        );

                if (!passwordUpdated) {

                    showAlert(
                            Alert.AlertType.WARNING,
                            "Password Error",
                            "User details updated, but password "
                            + "was not changed. Password must contain "
                            + "at least 8 characters."
                    );

                    loadUsers();
                    return;
                }
            }

            showAlert(
                    Alert.AlertType.INFORMATION,
                    "Success",
                    "User updated successfully!"
            );

            loadUsers();
            clearFields();

        } catch (Exception e) {

            showAlert(
                    Alert.AlertType.ERROR,
                    "Update Error",
                    e.getMessage()
            );
        }
    }


    // Deactivate User
    @FXML
    private void btnDeactivateOnAction(ActionEvent event) {

        User selectedUser =
                tblUsers.getSelectionModel().getSelectedItem();

        if (selectedUser == null) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Select User",
                    "Please select a user to deactivate."
            );

            return;
        }

        Alert confirmation = new Alert(
                Alert.AlertType.CONFIRMATION
        );

        confirmation.setTitle("Confirm Deactivation");
        confirmation.setHeaderText("Deactivate User");
        confirmation.setContentText(
                "Are you sure you want to deactivate "
                + selectedUser.getUsername() + "?"
        );

        confirmation.showAndWait().ifPresent(response -> {

            if (response == ButtonType.OK) {

                try {

                    boolean result =
                            userService.deactivateUser(
                                    selectedUser.getUserId()
                            );

                    if (result) {

                        showAlert(
                                Alert.AlertType.INFORMATION,
                                "Success",
                                "User deactivated successfully!"
                        );

                        loadUsers();
                        clearFields();

                    } else {

                        showAlert(
                                Alert.AlertType.WARNING,
                                "Failed",
                                "Unable to deactivate user."
                        );
                    }

                } catch (SQLException e) {

                    showAlert(
                            Alert.AlertType.ERROR,
                            "Database Error",
                            e.getMessage()
                    );
                }
            }
        });
    }


    // Clear Fields
    @FXML
    private void btnClearOnAction(ActionEvent event) {

        clearFields();
    }


    private void clearFields() {

        txtUsername.clear();
        txtPassword.clear();

        cmbRole.getSelectionModel().clearSelection();

        tblUsers.getSelectionModel().clearSelection();
    }


    // Refresh Table
    @FXML
    private void btnRefreshOnAction(ActionEvent event) {

        txtSearch.clear();

        loadUsers();
    }


    // Search Users
    @FXML
    private void txtSearchOnKeyReleased(KeyEvent event) {

        String keyword = txtSearch.getText().trim();

        try {

            if (keyword.isEmpty()) {

                loadUsers();

            } else {

                List<User> searchResults =
                        userService.searchUsers(keyword);

                userList.setAll(searchResults);
            }

        } catch (SQLException e) {

            showAlert(
                    Alert.AlertType.ERROR,
                    "Search Error",
                    e.getMessage()
            );
        }
    }


    // Display Alert
    private void showAlert(
            Alert.AlertType type,
            String title,
            String message) {

        Alert alert = new Alert(type);

        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);

        alert.showAndWait();
    }
}