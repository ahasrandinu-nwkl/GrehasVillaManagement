package lk.ijse.grehasvillamanagement.controller;

import java.io.IOException;
import java.net.URL;
import java.util.Optional;
import java.util.ResourceBundle;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;

public class LayoutController implements Initializable {

    @FXML
    private AnchorPane mainAnchorPane;

    @FXML
    private Label showMenu;

    // Dashboard Button
    @FXML
    void clickdashboardbtn(ActionEvent event) throws IOException {
        showMenu.setText("Dashboard");
        loadPage("Dashboard");
    }

    // Customers Button
    @FXML
    void clickcustomerbtn(ActionEvent event) throws IOException {
        showMenu.setText("Customers");
        loadPage("Customer");
    }

    // Rooms Button
    @FXML
    void clickroombtn(ActionEvent event) throws IOException {
        showMenu.setText("Rooms");
        loadPage("Room");
    }

    // Restaurant Button
    @FXML
    void clickrestaurantbtn(ActionEvent event) throws IOException {
        showMenu.setText("Restaurant");
        loadPage("Restaurant");
    }

    // Restaurant Orders Button
    @FXML
    void clickrestaurantordersbtn(ActionEvent event) throws IOException {
        showMenu.setText("Restaurant Orders");
        loadPage("RestaurantOrders");
    }

    // Reservations Button
    @FXML
    void clickreservationbtn(ActionEvent event) throws IOException {
        showMenu.setText("Reservations");
        loadPage("Reservation");
    }

    // Inventory Button
    @FXML
    void clickinventorybtn(ActionEvent event) throws IOException {
        showMenu.setText("Inventory");
        loadPage("Inventory");
    }

    // Excursions Button
    @FXML
    void clickexcursionsbtn(ActionEvent event) throws IOException {
        showMenu.setText("Excursions");
        loadPage("Excursion");
    }

    // Housekeeping Button
    @FXML
    void clickhousekeepingbtn(ActionEvent event) throws IOException {
        showMenu.setText("Housekeeping");
        loadPage("Housekeeping");
    }

    // Billing Button
    @FXML
    void clickbillingbtn(ActionEvent event) throws IOException {
        showMenu.setText("Billing");
        loadPage("Bill");
    }

    // Reports Button
    @FXML
    void clickreportsbtn(ActionEvent event) throws IOException {
        showMenu.setText("Reports");
        loadPage("Report");
    }

    // Admin Button
    @FXML
    void clickadminbtn(ActionEvent event) throws IOException {
        showMenu.setText("Admin");
        loadPage("Admin");
    }

    // Logout Button
    @FXML
    void clicklogoutbtn(ActionEvent event) throws IOException {

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);

        alert.setTitle("Logout Confirmation");
        alert.setHeaderText("Are you sure you want to logout?");
        alert.setContentText("Do you want to return to the Login Screen?");

        Optional<ButtonType> result = alert.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.OK) {

            // Load Login Screen
            Parent loginRoot = FXMLLoader.load(
                    getClass().getResource("/views/Login.fxml")
            );

            // Get Current Window
            Stage stage = (Stage) mainAnchorPane.getScene().getWindow();

            // Get Current Scene
            Scene currentScene = stage.getScene();

            // Change to Login Screen
            Scene loginScene = new Scene(
                    loginRoot,
                    currentScene.getWidth(),
                    currentScene.getHeight()
            );

            stage.setScene(loginScene);
            stage.setTitle("Grehas Villa Management System - Login");
            stage.centerOnScreen();
        }
    }

    // Load Dashboard Automatically
    @Override
    public void initialize(URL url, ResourceBundle rb) {

        try {
            showMenu.setText("Dashboard");
            loadPage("Dashboard");

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Common Page Loading Method
    private void loadPage(String page) throws IOException {

        Parent view = FXMLLoader.load(
                getClass().getResource("/views/" + page + ".fxml")
        );

        mainAnchorPane.getChildren().setAll(view);

        AnchorPane.setTopAnchor(view, 0.0);
        AnchorPane.setBottomAnchor(view, 0.0);
        AnchorPane.setLeftAnchor(view, 0.0);
        AnchorPane.setRightAnchor(view, 0.0);
    }
}