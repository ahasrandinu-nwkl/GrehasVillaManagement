package lk.ijse.grehasvillamanagement.controller;

import java.net.URL;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.StringConverter;

import lk.ijse.grehasvillamanagement.model.FoodItem;
import lk.ijse.grehasvillamanagement.model.OrderItem;
import lk.ijse.grehasvillamanagement.model.RestaurantOrder;
import lk.ijse.grehasvillamanagement.model.RoomGuest;
import lk.ijse.grehasvillamanagement.service.FoodItemService;
import lk.ijse.grehasvillamanagement.service.RestaurantOrderService;

public class RestaurantOrdersController implements Initializable {

    @FXML
    private ComboBox<RoomGuest> cmbRoom;

    @FXML
    private TextField txtGuestName;

    @FXML
    private ChoiceBox<String> cmbFoodItem;

    @FXML
    private TextField txtQuantity;

    @FXML
    private TableView<OrderItem> tblOrderItems;

    @FXML
    private TableColumn<OrderItem, String> colItemName;

    @FXML
    private TableColumn<OrderItem, Integer> colQuantity;

    @FXML
    private TableColumn<OrderItem, Double> colUnitPrice;

    @FXML
    private TableColumn<OrderItem, Double> colTotal;

    @FXML
    private Label lblTotal;

    private final RestaurantOrderService orderService =
            new RestaurantOrderService();

    private final FoodItemService foodService =
            new FoodItemService();

    private final ObservableList<OrderItem> orderItems =
            FXCollections.observableArrayList();

    private List<FoodItem> foodList = new ArrayList<>();

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        colItemName.setCellValueFactory(
                new PropertyValueFactory<>("itemName"));

        colQuantity.setCellValueFactory(
                new PropertyValueFactory<>("quantity"));

        colUnitPrice.setCellValueFactory(
                new PropertyValueFactory<>("unitPrice"));

        colTotal.setCellValueFactory(
                new PropertyValueFactory<>("total"));

        tblOrderItems.setItems(orderItems);

        // Room Number Display

        cmbRoom.setConverter(new StringConverter<RoomGuest>() {

            @Override
            public String toString(RoomGuest guest) {

                if (guest == null) {
                    return "";
                }

                return guest.getRoomNumber();
            }

            @Override
            public RoomGuest fromString(String text) {

                if (text == null) {
                    return null;
                }

                for (RoomGuest guest : cmbRoom.getItems()) {

                    if (guest.getRoomNumber().equalsIgnoreCase(text.trim())) {
                        return guest;
                    }
                }

                return null;
            }
        });

        loadGuests();
        loadFoodItems();

        cmbRoom.setOnAction(event -> showGuestName());

        cmbRoom.getEditor().textProperty().addListener(
                (observable, oldValue, newValue) -> showGuestName()
        );
    }

    // Load Current Guests

    private void loadGuests() {

        try {

            cmbRoom.setItems(
                    FXCollections.observableArrayList(
                            orderService.getCurrentGuests()));

        } catch (Exception e) {

            showAlert("Error", "Unable to load guests.");
        }
    }

    // Show Guest Name

    private void showGuestName() {

        String roomNumber = cmbRoom.getEditor().getText().trim();

        for (RoomGuest guest : cmbRoom.getItems()) {

            if (guest.getRoomNumber().equalsIgnoreCase(roomNumber)) {

                cmbRoom.setValue(guest);
                txtGuestName.setText(guest.getGuestName());

                return;
            }
        }

        txtGuestName.clear();
        cmbRoom.setValue(null);
    }

    // Load Food Items

    private void loadFoodItems() {

        try {

            foodList = foodService.getAllFoodItems();

            cmbFoodItem.getItems().clear();

            for (FoodItem item : foodList) {

                cmbFoodItem.getItems().add(item.getItemName());
            }

        } catch (Exception e) {

            showAlert("Error", "Unable to load food items.");
        }
    }

    // Add Food Item

    @FXML
    private void btnAddItemOnAction(ActionEvent event) {

        String selectedFood = cmbFoodItem.getValue();
        String quantityText = txtQuantity.getText().trim();

        if (selectedFood == null || quantityText.isEmpty()) {

            showAlert("Warning", "Select a food item and enter quantity.");
            return;
        }

        try {

            int quantity = Integer.parseInt(quantityText);

            if (quantity <= 0) {

                showAlert("Warning", "Quantity must be greater than zero.");
                return;
            }

            for (FoodItem food : foodList) {

                if (food.getItemName().equals(selectedFood)) {

                    OrderItem item = new OrderItem(
                            0,
                            0,
                            food.getItemId(),
                            food.getItemName(),
                            quantity,
                            food.getPrice()
                    );

                    orderItems.add(item);

                    calculateTotal();

                    txtQuantity.clear();
                    cmbFoodItem.setValue(null);

                    return;
                }
            }

        } catch (NumberFormatException e) {

            showAlert("Warning", "Please enter a valid quantity.");
        }
    }

    // Calculate Total

    private void calculateTotal() {

        double total = 0;

        for (OrderItem item : orderItems) {

            total += item.getTotal();
        }

        lblTotal.setText(String.format("%.2f", total));
    }

    // Save Order

    @FXML
    private void btnSaveOrderOnAction(ActionEvent event) {

        String roomNumber = cmbRoom.getEditor().getText().trim();

        RoomGuest guest = null;

        for (RoomGuest roomGuest : cmbRoom.getItems()) {

            if (roomGuest.getRoomNumber().equalsIgnoreCase(roomNumber)) {

                guest = roomGuest;
                break;
            }
        }

        if (guest == null) {

            showAlert("Warning", "Please select a valid room number.");
            return;
        }

        if (orderItems.isEmpty()) {

            showAlert("Warning", "Please add food items.");
            return;
        }

        try {

            RestaurantOrder order = new RestaurantOrder(
                    0,
                    guest.getCustomerId(),
                    guest.getReservationId(),
                    null,
                    LocalDateTime.now(),
                    "PENDING"
            );

            boolean saved = orderService.saveOrder(order, orderItems);

            if (saved) {

                showAlert("Success", "Restaurant order saved successfully.");

                clearForm();
            }

        } catch (Exception e) {

            showAlert("Error", "Unable to save order: " + e.getMessage());
        }
    }

    // Clear Form

    @FXML
    private void btnClearOnAction(ActionEvent event) {

        clearForm();
    }

    private void clearForm() {

        cmbRoom.setValue(null);
        cmbRoom.getEditor().clear();

        cmbFoodItem.setValue(null);

        txtGuestName.clear();
        txtQuantity.clear();

        orderItems.clear();

        calculateTotal();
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