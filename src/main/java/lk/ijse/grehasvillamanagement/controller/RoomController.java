package lk.ijse.grehasvillamanagement.controller;

import java.net.URL;
import java.sql.SQLException;
import java.util.List;
import java.util.ResourceBundle;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import lk.ijse.grehasvillamanagement.model.Room;
import lk.ijse.grehasvillamanagement.model.RoomCategory;
import lk.ijse.grehasvillamanagement.service.RoomService;
import lk.ijse.grehasvillamanagement.service.RoomCategoryService;

public class RoomController implements Initializable {

    @FXML
    private TextField txtRoomNumber;

    @FXML
    private ChoiceBox<RoomCategory> cmbCategory;

    @FXML
    private TextField txtBaseRate;

    @FXML
    private ChoiceBox<String> cmbStatus;

    @FXML
    private TextField txtSearch;

    @FXML
    private TableView<Room> tblRooms;

    @FXML
    private TableColumn<Room, Integer> colRoomId;

    @FXML
    private TableColumn<Room, String> colRoomNumber;

    @FXML
    private TableColumn<Room, String> colCategory;

    @FXML
    private TableColumn<Room, Double> colBaseRate;

    @FXML
    private TableColumn<Room, String> colStatus;

    private final RoomService roomService = new RoomService();

    private final RoomCategoryService categoryService =
            new RoomCategoryService();

    // Initialize
    @Override
    public void initialize(URL url, ResourceBundle rb) {

        setTableColumns();

        loadCategories();

        loadRoomStatuses();

        loadAllRooms();

        cmbCategory.setOnAction(event -> showBaseRate());

        tblRooms.setOnMouseClicked(event -> selectRoom());
    }

    // Set Table Columns
    private void setTableColumns() {

        colRoomId.setCellValueFactory(
                new PropertyValueFactory<>("roomId"));

        colRoomNumber.setCellValueFactory(
                new PropertyValueFactory<>("roomNumber"));

        colCategory.setCellValueFactory(
                new PropertyValueFactory<>("categoryName"));

        colBaseRate.setCellValueFactory(
                new PropertyValueFactory<>("baseRate"));

        colStatus.setCellValueFactory(
                new PropertyValueFactory<>("status"));
    }

    // Load Room Categories
    private void loadCategories() {

        try {

            List<RoomCategory> categories =
                    categoryService.getAllCategories();

            ObservableList<RoomCategory> categoryList =
                    FXCollections.observableArrayList(categories);

            cmbCategory.setItems(categoryList);

        } catch (SQLException e) {

            showAlert(Alert.AlertType.ERROR,
                    "Database Error",
                    e.getMessage());
        }
    }

    // Load Room Statuses
    private void loadRoomStatuses() {

        ObservableList<String> statuses =
                FXCollections.observableArrayList(
                        "AVAILABLE",
                        "OCCUPIED",
                        "MAINTENANCE"
                );

        cmbStatus.setItems(statuses);

        cmbStatus.setValue("AVAILABLE");
    }

    // Show Base Rate
    private void showBaseRate() {

        RoomCategory category = cmbCategory.getValue();

        if (category != null) {

            txtBaseRate.setText(
                    String.valueOf(category.getBaseRate()));

        } else {

            txtBaseRate.clear();
        }
    }

    // Load All Rooms
    private void loadAllRooms() {

        try {

            List<Room> rooms = roomService.getAllRooms();

            ObservableList<Room> roomList =
                    FXCollections.observableArrayList(rooms);

            tblRooms.setItems(roomList);

        } catch (SQLException e) {

            showAlert(Alert.AlertType.ERROR,
                    "Database Error",
                    e.getMessage());
        }
    }

    // Save Room
    @FXML
    void btnSaveOnAction(ActionEvent event) {

        if (!validateFields()) {
            return;
        }

        try {

            RoomCategory category = cmbCategory.getValue();

            Room room = new Room(
                    0,
                    txtRoomNumber.getText().trim(),
                    category.getCategoryId(),
                    category.getCategoryName(),
                    category.getBaseRate(),
                    cmbStatus.getValue()
            );

            boolean saved = roomService.saveRoom(room);

            if (saved) {

                showAlert(Alert.AlertType.INFORMATION,
                        "Success",
                        "Room saved successfully!");

                clearFields();

                loadAllRooms();
            }

        } catch (SQLException e) {

            showAlert(Alert.AlertType.ERROR,
                    "Database Error",
                    e.getMessage());
        }
    }

    // Update Room
    @FXML
    void btnUpdateOnAction(ActionEvent event) {

        Room selectedRoom =
                tblRooms.getSelectionModel().getSelectedItem();

        if (selectedRoom == null) {

            showAlert(Alert.AlertType.WARNING,
                    "Warning",
                    "Please select a room to update.");

            return;
        }

        if (!validateFields()) {
            return;
        }

        try {

            RoomCategory category = cmbCategory.getValue();

            Room room = new Room(
                    selectedRoom.getRoomId(),
                    txtRoomNumber.getText().trim(),
                    category.getCategoryId(),
                    category.getCategoryName(),
                    category.getBaseRate(),
                    cmbStatus.getValue()
            );

            boolean updated = roomService.updateRoom(room);

            if (updated) {

                showAlert(Alert.AlertType.INFORMATION,
                        "Success",
                        "Room updated successfully!");

                clearFields();

                loadAllRooms();
            }

        } catch (SQLException e) {

            showAlert(Alert.AlertType.ERROR,
                    "Database Error",
                    e.getMessage());
        }
    }

    // Delete Room
    @FXML
    void btnDeleteOnAction(ActionEvent event) {

        Room selectedRoom =
                tblRooms.getSelectionModel().getSelectedItem();

        if (selectedRoom == null) {

            showAlert(Alert.AlertType.WARNING,
                    "Warning",
                    "Please select a room to delete.");

            return;
        }

        try {

            boolean deleted =
                    roomService.deleteRoom(selectedRoom.getRoomId());

            if (deleted) {

                showAlert(Alert.AlertType.INFORMATION,
                        "Success",
                        "Room deleted successfully!");

                clearFields();

                loadAllRooms();
            }

        } catch (SQLException e) {

            showAlert(Alert.AlertType.ERROR,
                    "Database Error",
                    e.getMessage());
        }
    }

    // Search Room
    @FXML
    void btnSearchOnAction(ActionEvent event) {

        String searchText = txtSearch.getText().trim();

        try {

            List<Room> rooms =
                    roomService.searchRooms(searchText);

            ObservableList<Room> roomList =
                    FXCollections.observableArrayList(rooms);

            tblRooms.setItems(roomList);

        } catch (SQLException e) {

            showAlert(Alert.AlertType.ERROR,
                    "Database Error",
                    e.getMessage());
        }
    }

    // Select Room from Table
    private void selectRoom() {

        Room selectedRoom =
                tblRooms.getSelectionModel().getSelectedItem();

        if (selectedRoom == null) {
            return;
        }

        txtRoomNumber.setText(selectedRoom.getRoomNumber());

        txtBaseRate.setText(
                String.valueOf(selectedRoom.getBaseRate()));

        cmbStatus.setValue(selectedRoom.getStatus());

        for (RoomCategory category : cmbCategory.getItems()) {

            if (category.getCategoryId() ==
                    selectedRoom.getCategoryId()) {

                cmbCategory.setValue(category);

                break;
            }
        }
    }

    // Clear Button
    @FXML
    void btnClearOnAction(ActionEvent event) {

        clearFields();
    }

    // Clear All Fields
    private void clearFields() {

        txtRoomNumber.clear();

        txtBaseRate.clear();

        txtSearch.clear();

        cmbCategory.setValue(null);

        cmbStatus.setValue("AVAILABLE");

        tblRooms.getSelectionModel().clearSelection();

        loadAllRooms();
    }

    // Validate Fields
    private boolean validateFields() {

        if (txtRoomNumber.getText().trim().isEmpty()) {

            showAlert(Alert.AlertType.WARNING,
                    "Validation Error",
                    "Please enter room number.");

            return false;
        }

        if (cmbCategory.getValue() == null) {

            showAlert(Alert.AlertType.WARNING,
                    "Validation Error",
                    "Please select room category.");

            return false;
        }

        if (cmbStatus.getValue() == null) {

            showAlert(Alert.AlertType.WARNING,
                    "Validation Error",
                    "Please select room status.");

            return false;
        }

        return true;
    }

    // Show Alert
    private void showAlert(Alert.AlertType type,
                           String title,
                           String message) {

        Alert alert = new Alert(type);

        alert.setTitle(title);

        alert.setHeaderText(null);

        alert.setContentText(message);

        alert.showAndWait();
    }
}