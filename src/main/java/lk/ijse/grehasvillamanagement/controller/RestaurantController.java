package lk.ijse.grehasvillamanagement.controller;

import java.net.URL;
import java.util.ResourceBundle;
import java.util.List;
import java.sql.SQLException;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.TableView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TextField;

import javafx.scene.control.cell.PropertyValueFactory;

import lk.ijse.grehasvillamanagement.model.FoodItem;
import lk.ijse.grehasvillamanagement.service.FoodItemService;

public class RestaurantController implements Initializable {

    @FXML
    private TextField txtFoodName;

    @FXML
    private TextField txtPrice;

    @FXML
    private TextField txtSearch;

    @FXML
    private ChoiceBox<String> cmbCategory;

    @FXML
    private ChoiceBox<String> cmbAvailability;

    @FXML
    private TableView<FoodItem> tblFoodItems;

    @FXML
    private TableColumn<FoodItem, Integer> colItemId;

    @FXML
    private TableColumn<FoodItem, String> colFoodName;

    @FXML
    private TableColumn<FoodItem, String> colCategory;

    @FXML
    private TableColumn<FoodItem, Double> colPrice;

    @FXML
    private TableColumn<FoodItem, Boolean> colAvailability;

    private final FoodItemService foodItemService = new FoodItemService();

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        colItemId.setCellValueFactory(new PropertyValueFactory<>("itemId"));
        colFoodName.setCellValueFactory(new PropertyValueFactory<>("itemName"));
        colCategory.setCellValueFactory(new PropertyValueFactory<>("category"));
        colPrice.setCellValueFactory(new PropertyValueFactory<>("price"));
        colAvailability.setCellValueFactory(new PropertyValueFactory<>("available"));

        cmbCategory.setItems(FXCollections.observableArrayList(
                "Breakfast", "Lunch", "Dinner", "Beverages", "Desserts", "Other"
        ));

        cmbAvailability.setItems(FXCollections.observableArrayList(
                "Available", "Not Available"
        ));

        cmbAvailability.setValue("Available");

        loadFoodItems();

        tblFoodItems.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> {
                    if (newValue != null) {
                        txtFoodName.setText(newValue.getItemName());
                        cmbCategory.setValue(newValue.getCategory());
                        txtPrice.setText(String.valueOf(newValue.getPrice()));

                        cmbAvailability.setValue(
                                newValue.isAvailable() ? "Available" : "Not Available"
                        );
                    }
                }
        );
    }

    // Load Food Items
    private void loadFoodItems() {

        try {
            List<FoodItem> itemList = foodItemService.getAllFoodItems();

            ObservableList<FoodItem> observableList =
                    FXCollections.observableArrayList(itemList);

            tblFoodItems.setItems(observableList);

        } catch (SQLException e) {
            showAlert("Error", e.getMessage());
        }
    }

    // Save Food Item
    @FXML
    private void btnSaveOnAction() {

        try {
            if (txtFoodName.getText().isEmpty()
                    || txtPrice.getText().isEmpty()
                    || cmbCategory.getValue() == null) {

                showAlert("Warning", "Please fill all fields.");
                return;
            }

            double price = Double.parseDouble(txtPrice.getText());

            if (price < 0) {
                showAlert("Warning", "Price cannot be negative.");
                return;
            }

            FoodItem item = new FoodItem(
                    0,
                    txtFoodName.getText(),
                    cmbCategory.getValue(),
                    price,
                    cmbAvailability.getValue().equals("Available")
            );

            if (foodItemService.saveFoodItem(item)) {
                showAlert("Success", "Food item saved successfully.");
                loadFoodItems();
                clearFields();
            }

        } catch (NumberFormatException e) {
            showAlert("Warning", "Please enter a valid price.");
        } catch (SQLException e) {
            showAlert("Error", e.getMessage());
        }
    }

    // Update Food Item
    @FXML
    private void btnUpdateOnAction() {

        FoodItem selectedItem = tblFoodItems.getSelectionModel().getSelectedItem();

        if (selectedItem == null) {
            showAlert("Warning", "Please select a food item.");
            return;
        }

        try {
            double price = Double.parseDouble(txtPrice.getText());

            if (price < 0) {
                showAlert("Warning", "Price cannot be negative.");
                return;
            }

            FoodItem item = new FoodItem(
                    selectedItem.getItemId(),
                    txtFoodName.getText(),
                    cmbCategory.getValue(),
                    price,
                    cmbAvailability.getValue().equals("Available")
            );

            if (foodItemService.updateFoodItem(item)) {
                showAlert("Success", "Food item updated successfully.");
                loadFoodItems();
                clearFields();
            }

        } catch (NumberFormatException e) {
            showAlert("Warning", "Please enter a valid price.");
        } catch (SQLException e) {
            showAlert("Error", e.getMessage());
        }
    }

    // Delete Food Item
    @FXML
    private void btnDeleteOnAction() {

        FoodItem selectedItem = tblFoodItems.getSelectionModel().getSelectedItem();

        if (selectedItem == null) {
            showAlert("Warning", "Please select a food item.");
            return;
        }

        try {
            if (foodItemService.deleteFoodItem(selectedItem.getItemId())) {
                showAlert("Success", "Food item deleted successfully.");
                loadFoodItems();
                clearFields();
            }

        } catch (SQLException e) {
            showAlert("Error", e.getMessage());
        }
    }

    // Search Food Items
    @FXML
    private void btnSearchOnAction() {

        try {
            List<FoodItem> itemList =
                    foodItemService.searchFoodItems(txtSearch.getText());

            tblFoodItems.setItems(
                    FXCollections.observableArrayList(itemList)
            );

        } catch (SQLException e) {
            showAlert("Error", e.getMessage());
        }
    }

    // Clear Fields
    @FXML
    private void btnClearOnAction() {
        clearFields();
    }

    private void clearFields() {

        txtFoodName.clear();
        txtPrice.clear();
        txtSearch.clear();

        cmbCategory.setValue(null);
        cmbAvailability.setValue("Available");

        tblFoodItems.getSelectionModel().clearSelection();

    }

    // Alert
    private void showAlert(String title, String message) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}