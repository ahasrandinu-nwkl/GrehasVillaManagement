package lk.ijse.grehasvillamanagement.controller;

import java.net.URL;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;

import javafx.fxml.Initializable;
import javafx.fxml.FXML;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;

import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import lk.ijse.grehasvillamanagement.model.Reservation;
import lk.ijse.grehasvillamanagement.model.Customer;
import lk.ijse.grehasvillamanagement.model.Room;

import lk.ijse.grehasvillamanagement.service.ReservationService;
import lk.ijse.grehasvillamanagement.service.CustomerService;
import lk.ijse.grehasvillamanagement.service.RoomService;
import lk.ijse.grehasvillamanagement.service.SeasonalRateService;

public class ReservationController implements Initializable {

    // FXML COMPONENTS

    @FXML private TextField txtCustomerSearch;
    @FXML private ListView<Customer> lstCustomerResults;
    @FXML private Label lblCustomerSelection;

    @FXML private ChoiceBox<String> cmbRoom;

    @FXML private DatePicker dpCheckIn;
    @FXML private DatePicker dpCheckOut;

    @FXML private TextField txtRoomRate;
    @FXML private TextField txtSearch;

    @FXML private ChoiceBox<String> cmbStatus;

    @FXML private TableView<Reservation> tblReservations;

    @FXML private TableColumn<Reservation, Integer> colReservationId;
    @FXML private TableColumn<Reservation, String> colCustomerName;
    @FXML private TableColumn<Reservation, String> colRoomNumber;
    @FXML private TableColumn<Reservation, String> colCheckIn;
    @FXML private TableColumn<Reservation, String> colCheckOut;
    @FXML private TableColumn<Reservation, Double> colRoomRate;
    @FXML private TableColumn<Reservation, String> colStatus;


    // SERVICES

    private final ReservationService reservationService =
            new ReservationService();

    private final CustomerService customerService =
            new CustomerService();

    private final RoomService roomService =
            new RoomService();

    private final SeasonalRateService seasonalRateService =
            new SeasonalRateService();


    // DATA

    private List<Customer> customerList = new ArrayList<>();

    private List<Room> roomList;

    private ObservableList<Reservation> reservationData;

    private ObservableList<Customer> customerSearchResults =
            FXCollections.observableArrayList();

    private FilteredList<Reservation> filteredReservations;

    private Reservation selectedReservation;

    private Customer selectedCustomer;

    // Prevent rate recalculation while loading selected reservation
    private boolean loadingReservation = false;

    // Prevent search listener while selecting a customer
    private boolean selectingCustomer = false;


    // INITIALIZE

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        setupTableColumns();

        setupStatus();

        txtRoomRate.setEditable(false);

        loadCustomers();

        setupCustomerSearch();

        loadRooms();

        setupRoomRateListeners();

        loadReservations();

        setupSearch();

        setupTableSelection();
    }


    // TABLE COLUMN SETUP

    private void setupTableColumns() {

        colReservationId.setCellValueFactory(
                new PropertyValueFactory<>("reservationId")
        );

        colCustomerName.setCellValueFactory(
                new PropertyValueFactory<>("customerName")
        );

        colRoomNumber.setCellValueFactory(
                new PropertyValueFactory<>("roomNumber")
        );

        colCheckIn.setCellValueFactory(
                new PropertyValueFactory<>("checkInDate")
        );

        colCheckOut.setCellValueFactory(
                new PropertyValueFactory<>("checkOutDate")
        );

        colRoomRate.setCellValueFactory(
                new PropertyValueFactory<>("roomRate")
        );

        colStatus.setCellValueFactory(
                new PropertyValueFactory<>("status")
        );
    }


    // STATUS SETUP

    private void setupStatus() {

        cmbStatus.setItems(
                FXCollections.observableArrayList(
                        "CONFIRMED",
                        "CANCELLED",
                        "COMPLETED"
                )
        );

        cmbStatus.setValue("CONFIRMED");
    }


    // LOAD CUSTOMERS

    private void loadCustomers() {

        try {

            customerList = customerService.getAllCustomers();

            if (customerList == null) {
                customerList = new ArrayList<>();
            }

        } catch (Exception e) {

            customerList = new ArrayList<>();

            showError(
                    "Unable to load customers: " + e.getMessage()
            );
        }
    }


    // CUSTOMER SEARCH SETUP

    private void setupCustomerSearch() {

        lstCustomerResults.setItems(customerSearchResults);

        // Display customer name and phone number

        lstCustomerResults.setCellFactory(list ->
                new ListCell<Customer>() {

            @Override
            protected void updateItem(Customer customer, boolean empty) {

                super.updateItem(customer, empty);

                if (empty || customer == null) {

                    setText(null);

                } else {

                    setText(
                            customer.getFullName()
                            + "  |  "
                            + customer.getContactNo()
                    );
                }
            }
        });


        // Search by customer name or phone number

        txtCustomerSearch.textProperty().addListener(
                (observable, oldValue, newValue) -> {

                    if (selectingCustomer) {
                        return;
                    }

                    selectedCustomer = null;

                    lblCustomerSelection.setText(
                            "No customer selected"
                    );

                    lstCustomerResults.getSelectionModel()
                            .clearSelection();

                    customerSearchResults.clear();

                    String keyword = newValue == null
                            ? ""
                            : newValue.toLowerCase(Locale.ROOT).trim();

                    if (keyword.isEmpty()) {

                        hideCustomerResults();
                        return;
                    }

                    for (Customer customer : customerList) {

                        boolean nameMatch =
                                customer.getFullName() != null &&
                                customer.getFullName()
                                        .toLowerCase(Locale.ROOT)
                                        .contains(keyword);

                        boolean phoneMatch =
                                customer.getContactNo() != null &&
                                customer.getContactNo()
                                        .toLowerCase(Locale.ROOT)
                                        .contains(keyword);

                        if (nameMatch || phoneMatch) {

                            customerSearchResults.add(customer);
                        }
                    }

                    if (customerSearchResults.isEmpty()) {

                        lblCustomerSelection.setText(
                                "No matching customers found"
                        );

                        hideCustomerResults();

                    } else {

                        lblCustomerSelection.setText(
                                "Select a customer from the results"
                        );

                        showCustomerResults();
                    }
                }
        );


        // Select customer from search results

        lstCustomerResults.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, oldValue, newValue) -> {

                    if (newValue != null) {

                        selectCustomer(newValue);
                    }
                });
    }


    // SHOW CUSTOMER SEARCH RESULTS

    private void showCustomerResults() {

        lstCustomerResults.setVisible(
                !customerSearchResults.isEmpty()
        );

        lstCustomerResults.setManaged(
                !customerSearchResults.isEmpty()
        );
    }


    // HIDE CUSTOMER SEARCH RESULTS

    private void hideCustomerResults() {

        lstCustomerResults.setVisible(false);

        lstCustomerResults.setManaged(false);
    }


    // SELECT CUSTOMER

    private void selectCustomer(Customer customer) {

        selectedCustomer = customer;

        selectingCustomer = true;

        try {

            txtCustomerSearch.setText(
                    customer.getFullName()
                    + " - "
                    + customer.getContactNo()
            );

            lblCustomerSelection.setText(
                    "Selected: " + customer.getFullName()
            );

            hideCustomerResults();

        } finally {

            selectingCustomer = false;
        }
    }


    // LOAD ROOMS

    private void loadRooms() {

        try {

            roomList = roomService.getAllRooms();

            ObservableList<String> numbers =
                    FXCollections.observableArrayList();

            for (Room room : roomList) {

                numbers.add(room.getRoomNumber());
            }

            cmbRoom.setItems(numbers);

        } catch (Exception e) {

            showError(
                    "Unable to load rooms: " + e.getMessage()
            );
        }
    }


    // ROOM RATE LISTENERS

    private void setupRoomRateListeners() {

        cmbRoom.setOnAction(event -> setRoomRate());

        dpCheckIn.setOnAction(event -> setRoomRate());
    }


    // CALCULATE SEASONAL ROOM RATE

    private void setRoomRate() {

        if (loadingReservation) {
            return;
        }

        int roomIndex =
                cmbRoom.getSelectionModel().getSelectedIndex();

        if (roomIndex == -1 || roomList == null) {

            txtRoomRate.clear();
            return;
        }

        try {

            Room room = roomList.get(roomIndex);

            double baseRate = room.getBaseRate();

            double adjustmentPercent = 0.0;

            LocalDate checkInDate = dpCheckIn.getValue();

            if (checkInDate != null) {

                adjustmentPercent =
                        seasonalRateService.getAdjustmentPercent(
                                room.getCategoryId(),
                                checkInDate
                        );
            }

            double finalRate =
                    baseRate + (baseRate * adjustmentPercent / 100);

            txtRoomRate.setText(
                    String.format(Locale.US, "%.2f", finalRate)
            );

        } catch (Exception e) {

            txtRoomRate.clear();

            showError(
                    "Unable to calculate room rate: "
                            + e.getMessage()
            );
        }
    }


    // LOAD RESERVATIONS

    private void loadReservations() {

        try {

            reservationData =
                    FXCollections.observableArrayList(
                            reservationService.getAllReservations()
                    );

            filteredReservations =
                    new FilteredList<>(reservationData, reservation -> true);

            tblReservations.setItems(filteredReservations);

            applySearch(txtSearch.getText());

        } catch (Exception e) {

            showError(
                    "Unable to load reservations: " + e.getMessage()
            );
        }
    }


    // SEARCH SETUP

    private void setupSearch() {

        txtSearch.textProperty().addListener(
                (observable, oldValue, newValue) -> {

                    applySearch(newValue);
                }
        );
    }


    // APPLY SEARCH

    private void applySearch(String searchText) {

        if (filteredReservations == null) {
            return;
        }

        String keyword = searchText == null
                ? ""
                : searchText.toLowerCase(Locale.ROOT).trim();

        filteredReservations.setPredicate(reservation -> {

            if (keyword.isEmpty()) {
                return true;
            }

            if (String.valueOf(
                    reservation.getReservationId()
            ).contains(keyword)) {

                return true;
            }

            if (containsText(
                    reservation.getCustomerName(), keyword)) {

                return true;
            }

            if (containsText(
                    reservation.getRoomNumber(), keyword)) {

                return true;
            }

            if (containsText(
                    reservation.getStatus(), keyword)) {

                return true;
            }

            if (containsText(
                    reservation.getCheckInDate(), keyword)) {

                return true;
            }

            return containsText(
                    reservation.getCheckOutDate(), keyword);
        });
    }


    // TEXT SEARCH HELPER

    private boolean containsText(
            String value,
            String keyword) {

        return value != null &&
                value.toLowerCase(Locale.ROOT).contains(keyword);
    }


    // TABLE ROW SELECTION

    private void setupTableSelection() {

        tblReservations.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, oldValue, newValue) -> {

                    selectedReservation = newValue;

                    if (newValue != null) {

                        fillForm(newValue);
                    }
                });
    }


    // FILL FORM WITH SELECTED RESERVATION

    private void fillForm(Reservation reservation) {

        if (customerList == null || roomList == null) {

            showError("Customer or room data is not loaded.");
            return;
        }

        loadingReservation = true;

        try {

            // Select customer

            Customer customer = null;

            for (Customer c : customerList) {

                if (c.getCustomerId() == reservation.getCustomerId()) {

                    customer = c;
                    break;
                }
            }

            if (customer != null) {

                selectCustomer(customer);

            } else {

                selectedCustomer = null;

                txtCustomerSearch.clear();

                lblCustomerSelection.setText(
                        "Customer not found"
                );
            }


            // Select room

            cmbRoom.getSelectionModel().clearSelection();

            for (int i = 0; i < roomList.size(); i++) {

                if (roomList.get(i).getRoomId()
                        == reservation.getRoomId()) {

                    cmbRoom.getSelectionModel().select(i);
                    break;
                }
            }


            // Set check-in date

            dpCheckIn.setValue(
                    LocalDate.parse(reservation.getCheckInDate())
            );


            // Set check-out date

            dpCheckOut.setValue(
                    LocalDate.parse(reservation.getCheckOutDate())
            );


            // Preserve original saved room rate

            txtRoomRate.setText(
                    String.format(
                            Locale.US,
                            "%.2f",
                            reservation.getRoomRate()
                    )
            );


            // Set reservation status

            cmbStatus.setValue(reservation.getStatus());

        } catch (Exception e) {

            showError(
                    "Unable to display reservation details: "
                            + e.getMessage()
            );

        } finally {

            loadingReservation = false;
        }
    }


    // VALIDATION

    private boolean validateFields() {

        // Customer validation

        if (selectedCustomer == null) {

            showWarning(
                    "Please search and select a customer."
            );

            return false;
        }


        // Room validation

        if (cmbRoom.getSelectionModel()
                .getSelectedIndex() == -1) {

            showWarning("Please select a room.");
            return false;
        }


        // Date validation

        if (dpCheckIn.getValue() == null ||
                dpCheckOut.getValue() == null) {

            showWarning(
                    "Please select check-in and check-out dates."
            );

            return false;
        }


        // Checkout must be after check-in

        if (!dpCheckOut.getValue().isAfter(dpCheckIn.getValue())) {

            showWarning(
                    "Check-out date must be after check-in date."
            );

            return false;
        }


        // Room rate validation

        if (txtRoomRate.getText() == null ||
                txtRoomRate.getText().trim().isEmpty()) {

            showWarning("Room rate is not available.");
            return false;
        }


        // Validate room rate number

        try {

            double rate = Double.parseDouble(
                    txtRoomRate.getText().trim()
            );

            if (!Double.isFinite(rate) || rate <= 0) {

                showWarning(
                        "Room rate must be greater than zero."
                );

                return false;
            }

        } catch (NumberFormatException e) {

            showWarning("Invalid room rate.");
            return false;
        }


        // Status validation

        if (cmbStatus.getValue() == null) {

            showWarning("Please select reservation status.");
            return false;
        }

        return true;
    }


    // CREATE RESERVATION

    @FXML
    private void btnSaveOnAction() {

        if (!validateFields()) {
            return;
        }

        try {

            Customer customer = selectedCustomer;

            Room room = roomList.get(
                    cmbRoom.getSelectionModel().getSelectedIndex()
            );

            String checkIn = dpCheckIn.getValue().toString();

            String checkOut = dpCheckOut.getValue().toString();

            String status = cmbStatus.getValue();


            // Check room availability only for active bookings

            if (!"CANCELLED".equalsIgnoreCase(status)) {

                boolean available =
                        reservationService.isRoomAvailable(
                                room.getRoomId(),
                                checkIn,
                                checkOut
                        );

                if (!available) {

                    showWarning(
                            "This room is already reserved "
                                    + "for the selected dates."
                    );

                    return;
                }
            }


            // Create Reservation object

            Reservation reservation = new Reservation();

            reservation.setCustomerId(customer.getCustomerId());

            reservation.setRoomId(room.getRoomId());

            reservation.setCheckInDate(checkIn);

            reservation.setCheckOutDate(checkOut);

            reservation.setRoomRate(
                    Double.parseDouble(txtRoomRate.getText())
            );

            reservation.setStatus(status);


            // Save to database

            boolean saved =
                    reservationService.saveReservation(reservation);

            if (saved) {

                showSuccess("Reservation saved successfully!");

                refreshReservations();

                btnClearOnAction();

            } else {

                showError("Reservation could not be saved.");
            }

        } catch (Exception e) {

            showError(
                    "Database Error: " + e.getMessage()
            );
        }
    }


    // UPDATE RESERVATION

    @FXML
    private void btnUpdateOnAction() {

        if (selectedReservation == null) {

            showWarning("Please select a reservation to update.");
            return;
        }


        // Prevent editing cancelled reservation

        if ("CANCELLED".equalsIgnoreCase(
                selectedReservation.getStatus())) {

            showWarning(
                    "Cancelled reservations cannot be updated."
            );

            return;
        }


        if (!validateFields()) {
            return;
        }

        try {

            Customer customer = selectedCustomer;

            Room room = roomList.get(
                    cmbRoom.getSelectionModel().getSelectedIndex()
            );

            String checkIn = dpCheckIn.getValue().toString();

            String checkOut = dpCheckOut.getValue().toString();

            String status = cmbStatus.getValue();


            // Check availability for update

            if (!"CANCELLED".equalsIgnoreCase(status)) {

                boolean available =
                        reservationService.isRoomAvailableForUpdate(
                                room.getRoomId(),
                                checkIn,
                                checkOut,
                                selectedReservation.getReservationId()
                        );

                if (!available) {

                    showWarning(
                            "This room is already reserved "
                                    + "for the selected dates."
                    );

                    return;
                }
            }


            // Create updated Reservation object

            Reservation updatedReservation = new Reservation();

            updatedReservation.setReservationId(
                    selectedReservation.getReservationId()
            );

            updatedReservation.setCustomerId(
                    customer.getCustomerId()
            );

            updatedReservation.setRoomId(
                    room.getRoomId()
            );

            updatedReservation.setCheckInDate(checkIn);

            updatedReservation.setCheckOutDate(checkOut);

            updatedReservation.setRoomRate(
                    Double.parseDouble(txtRoomRate.getText())
            );

            updatedReservation.setStatus(status);


            // Update database

            boolean updated =
                    reservationService.updateReservation(
                            updatedReservation
                    );

            if (updated) {

                showSuccess("Reservation updated successfully!");

                refreshReservations();

                btnClearOnAction();

            } else {

                showError("Reservation could not be updated.");
            }

        } catch (Exception e) {

            showError(
                    "Update Error: " + e.getMessage()
            );
        }
    }


    // CANCEL RESERVATION (SOFT DELETE)

    @FXML
    private void btnDeleteOnAction() {

        if (selectedReservation == null) {

            showWarning("Please select a reservation to cancel.");
            return;
        }


        if ("CANCELLED".equalsIgnoreCase(
                selectedReservation.getStatus())) {

            showWarning("This reservation is already cancelled.");
            return;
        }


        // Confirmation dialog

        Alert confirmation =
                new Alert(Alert.AlertType.CONFIRMATION);

        confirmation.setTitle("Cancel Reservation");

        confirmation.setHeaderText(
                "Confirm Reservation Cancellation"
        );

        confirmation.setContentText(
                "Are you sure you want to cancel Reservation ID: "
                        + selectedReservation.getReservationId() + "?"
        );


        ButtonType result = confirmation.showAndWait()
                .orElse(ButtonType.CANCEL);


        if (result != ButtonType.OK) {
            return;
        }


        try {

            boolean cancelled =
                    reservationService.deleteReservation(
                            selectedReservation.getReservationId()
                    );

            if (cancelled) {

                showSuccess("Reservation cancelled successfully!");

                refreshReservations();

                btnClearOnAction();

            } else {

                showError("Reservation could not be cancelled.");
            }

        } catch (Exception e) {

            showError(
                    "Cancellation Error: " + e.getMessage()
            );
        }
    }


    // REFRESH TABLE

    private void refreshReservations() {

        selectedReservation = null;

        loadReservations();
    }


    // CLEAR FORM

    @FXML
    private void btnClearOnAction() {

        loadingReservation = true;

        try {

            selectedReservation = null;

            selectedCustomer = null;

            tblReservations.getSelectionModel().clearSelection();

            txtCustomerSearch.clear();

            customerSearchResults.clear();

            hideCustomerResults();

            lblCustomerSelection.setText(
                    "No customer selected"
            );

            cmbRoom.getSelectionModel().clearSelection();

            dpCheckIn.setValue(null);

            dpCheckOut.setValue(null);

            txtRoomRate.clear();

            cmbStatus.setValue("CONFIRMED");

        } finally {

            loadingReservation = false;
        }


        // Clear search and show all reservations

        txtSearch.clear();

        if (filteredReservations != null) {

            filteredReservations.setPredicate(
                    reservation -> true
            );
        }
    }


    // ALERT METHODS

    private void showSuccess(String message) {

        showAlert(
                Alert.AlertType.INFORMATION,
                "Success",
                message
        );
    }


    private void showWarning(String message) {

        showAlert(
                Alert.AlertType.WARNING,
                "Warning",
                message
        );
    }


    private void showError(String message) {

        showAlert(
                Alert.AlertType.ERROR,
                "Error",
                message
        );
    }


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