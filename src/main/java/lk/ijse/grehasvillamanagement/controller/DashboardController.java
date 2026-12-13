package lk.ijse.grehasvillamanagement.controller;

import java.net.URL;
import java.sql.SQLException;
import java.util.List;
import java.util.ResourceBundle;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import lk.ijse.grehasvillamanagement.model.Reservation;
import lk.ijse.grehasvillamanagement.service.RoomService;
import lk.ijse.grehasvillamanagement.service.BillingService;
import lk.ijse.grehasvillamanagement.service.ReservationService;
import lk.ijse.grehasvillamanagement.service.InventoryService;

public class DashboardController implements Initializable {

    // Dashboard Labels

    @FXML
    private Label lblTotalRooms;

    @FXML
    private Label lblAvailableRooms;

    @FXML
    private Label lblOccupiedRooms;

    @FXML
    private Label lblRevenue;

    @FXML
    private Label lblArrivals;

    @FXML
    private Label lblCheckouts;

    @FXML
    private Label lblLowStock;


    // Recent Reservations Table

    @FXML
    private TableView<Reservation> tblRecentReservations;

    @FXML
    private TableColumn<Reservation, String> colGuest;

    @FXML
    private TableColumn<Reservation, String> colRoom;

    @FXML
    private TableColumn<Reservation, String> colCheckIn;

    @FXML
    private TableColumn<Reservation, String> colStatus;


    // Service Objects

    private final RoomService roomService = new RoomService();

    private final BillingService billingService = new BillingService();

    private final ReservationService reservationService = new ReservationService();

    private final InventoryService inventoryService = new InventoryService();


    // Initialize Dashboard

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        loadRoomSummary();

        loadRevenue();

        loadReservationSummary();

        loadLowStock();

        loadRecentReservations();
    }


    // Load Room Summary

    private void loadRoomSummary() {

        try {

            int totalRooms = roomService.getTotalRoomCount();

            int availableRooms = roomService.getAvailableRoomCount();

            int occupiedRooms = roomService.getOccupiedRoomCount();

            lblTotalRooms.setText(String.valueOf(totalRooms));

            lblAvailableRooms.setText(String.valueOf(availableRooms));

            lblOccupiedRooms.setText(String.valueOf(occupiedRooms));

        } catch (SQLException e) {

            e.printStackTrace();

            lblTotalRooms.setText("Error");

            lblAvailableRooms.setText("Error");

            lblOccupiedRooms.setText("Error");
        }
    }


    // Load Today's Revenue

    private void loadRevenue() {

        try {

            double revenue = billingService.getTodayRevenue();

            lblRevenue.setText(String.format("LKR %.2f", revenue));

        } catch (SQLException e) {

            e.printStackTrace();

            lblRevenue.setText("Error");
        }
    }


    // Load Today's Arrivals and Check-outs

    private void loadReservationSummary() {

        try {

            int arrivals = reservationService.getTodayArrivals();

            int checkouts = reservationService.getTodayCheckouts();

            lblArrivals.setText(String.valueOf(arrivals));

            lblCheckouts.setText(String.valueOf(checkouts));

        } catch (SQLException e) {

            e.printStackTrace();

            lblArrivals.setText("Error");

            lblCheckouts.setText("Error");
        }
    }


    // Load Low Stock Alerts

    private void loadLowStock() {

        try {

            int lowStockCount = inventoryService.getLowStockCount();

            lblLowStock.setText(String.valueOf(lowStockCount));

        } catch (SQLException e) {

            e.printStackTrace();

            lblLowStock.setText("Error");
        }
    }


    // Load Recent Reservations

    private void loadRecentReservations() {

        try {

            List<Reservation> reservations =
                    reservationService.getRecentReservations();

            ObservableList<Reservation> reservationList =
                    FXCollections.observableArrayList(reservations);


            colGuest.setCellValueFactory(
                    new PropertyValueFactory<>("customerName"));

            colRoom.setCellValueFactory(
                    new PropertyValueFactory<>("roomNumber"));

            colCheckIn.setCellValueFactory(
                    new PropertyValueFactory<>("checkInDate"));

            colStatus.setCellValueFactory(
                    new PropertyValueFactory<>("status"));


            tblRecentReservations.setItems(reservationList);

        } catch (SQLException e) {

            e.printStackTrace();
        }
    }

}