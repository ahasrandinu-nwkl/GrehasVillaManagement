package lk.ijse.grehasvillamanagement.controller;

import java.io.IOException;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import lk.ijse.grehasvillamanagement.GrehasVillaManagement;

public class LoginController {

    @FXML
    private PasswordField txtPassword;

    @FXML
    private TextField txtUsername;

    // Login Button
    @FXML
    void btnLoginOnAction(ActionEvent event) throws IOException {

        String username = txtUsername.getText().trim();
        String password = txtPassword.getText();

        // Validate Empty Fields
        if (username.isEmpty() || password.isEmpty()) {

            new Alert(
                    Alert.AlertType.WARNING,
                    "Please enter username and password"
            ).show();

            return;
        }

        // Login Validation
        if (username.equals("Admin") && password.equals("123")) {

            // Load Main Layout
            Parent layout = GrehasVillaManagement.loadFxml("Layout");

            // Get Current Window
            Stage stage = (Stage) txtUsername.getScene().getWindow();

            // Set Dashboard Scene
            Scene scene = new Scene(layout);

            stage.setScene(scene);
            stage.centerOnScreen();

        } else {

            new Alert(
                    Alert.AlertType.ERROR,
                    "Invalid username or password"
            ).show();

            txtPassword.clear();
            txtPassword.requestFocus();
        }
    }

    // Close Button
    @FXML
    void btnCloseOnAction(ActionEvent event) {

        Stage stage = (Stage) txtUsername.getScene().getWindow();

        stage.close();
    }
}