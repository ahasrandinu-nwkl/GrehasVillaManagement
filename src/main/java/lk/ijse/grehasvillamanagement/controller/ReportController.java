package lk.ijse.grehasvillamanagement.controller;

import lk.ijse.grehasvillamanagement.service.ReportService;

import java.math.BigDecimal;
import java.net.URL;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;

import java.util.stream.Collectors;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import javafx.fxml.Initializable;
import javafx.fxml.FXML;

import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.DatePicker;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Alert;

import javafx.beans.property.ReadOnlyStringWrapper;

import javafx.scene.control.cell.PropertyValueFactory;

public class ReportController implements Initializable {

    // ==========================================
    // 1. REPORT SERVICE
    // ==========================================

    private final ReportService reportService =
            new ReportService();


    // ==========================================
    // 2. SUMMARY CARD LABELS
    // ==========================================

    @FXML
    private Label lblTotalRevenue;

    @FXML
    private Label lblTotalReservations;

    @FXML
    private Label lblTotalPayments;


    // ==========================================
    // 3. DAILY REVENUE REPORT
    // ==========================================

    @FXML
    private DatePicker dpRevenueDate;

    @FXML
    private Label lblDailyRevenue;

    @FXML
    private Label lblDailyPayments;

    @FXML
    private TableView<Map<String, Object>> tblDailyBills;


    // ==========================================
    // 4. RESERVATION REPORT
    // ==========================================

    @FXML
    private ComboBox<String> cmbReservationStatus;

    @FXML
    private TableView<Map<String, Object>> tblReservations;


    // ==========================================
    // 5. ROOM OCCUPANCY REPORT
    // ==========================================

    @FXML
    private Label lblTotalRooms;

    @FXML
    private Label lblOccupiedRooms;

    @FXML
    private Label lblAvailableRooms;

    @FXML
    private Label lblOccupancyPercentage;

    @FXML
    private TableView<Map<String, Object>> tblRooms;


    // ==========================================
    // 6. PAYMENT REPORT
    // ==========================================

    @FXML
    private TableView<Map<String, Object>> tblPayments;


    // ==========================================
    // 7. INVENTORY REPORT
    // ==========================================

    @FXML
    private ComboBox<String> cmbInventoryStatus;

    @FXML
    private TableView<Map<String, Object>> tblInventory;


    // ==========================================
    // 8. INITIALIZE
    // ==========================================

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        configureDailyBillTable();

        configureReservationTable();

        configureRoomTable();

        configurePaymentTable();

        configureInventoryTable();

        // Set today's date
        if (dpRevenueDate != null) {
            dpRevenueDate.setValue(
                    java.time.LocalDate.now()
            );
        }

        // Reservation status filter
        if (cmbReservationStatus != null) {

            cmbReservationStatus.setItems(
                    FXCollections.observableArrayList(
                            "ALL",
                            "CONFIRMED",
                            "CANCELLED",
                            "COMPLETED"
                    )
            );

            cmbReservationStatus.setValue("ALL");

            cmbReservationStatus.setOnAction(e ->
                    loadReservationReport()
            );
        }

        // Inventory status filter
        if (cmbInventoryStatus != null) {

            cmbInventoryStatus.setItems(
                    FXCollections.observableArrayList(
                            "ALL",
                            "LOW STOCK",
                            "AVAILABLE"
                    )
            );

            cmbInventoryStatus.setValue("ALL");

            cmbInventoryStatus.setOnAction(e ->
                    loadInventoryReport()
            );
        }

        // Load initial data
        loadReportSummary();

        loadDailyRevenueReport();

        loadReservationReport();

        loadRoomOccupancyReport();

        loadPaymentReport();

        loadInventoryReport();
    }


    // ==========================================
    // 9. SUMMARY REPORT
    // ==========================================

    private void loadReportSummary() {

        try {

            BigDecimal revenue =
                    reportService.getTotalRevenue();

            int reservations =
                    reportService.getTotalReservations();

            BigDecimal payments =
                    reportService.getTotalPayments();

            if (lblTotalRevenue != null) {

                lblTotalRevenue.setText(
                        "Rs. " + reportService.formatMoney(revenue)
                );
            }

            if (lblTotalReservations != null) {

                lblTotalReservations.setText(
                        String.valueOf(reservations)
                );
            }

            if (lblTotalPayments != null) {

                lblTotalPayments.setText(
                        "Rs. " + reportService.formatMoney(payments)
                );
            }

        } catch (SQLException e) {

            e.printStackTrace();

            showError("Unable to load report summary: "
                    + e.getMessage());

            if (lblTotalRevenue != null) {
                lblTotalRevenue.setText("Rs. 0.00");
            }

            if (lblTotalReservations != null) {
                lblTotalReservations.setText("0");
            }

            if (lblTotalPayments != null) {
                lblTotalPayments.setText("Rs. 0.00");
            }
        }
    }


    // ==========================================
    // 10. DAILY REVENUE REPORT
    // ==========================================

    @FXML
    private void loadDailyRevenueReport() {

        try {

            if (dpRevenueDate == null ||
                    dpRevenueDate.getValue() == null) {

                showError("Please select a date.");

                return;
            }

            java.time.LocalDate selectedDate =
                    dpRevenueDate.getValue();

            BigDecimal revenue =
                    reportService.getDailyRevenue(selectedDate);

            BigDecimal payments =
                    reportService.getDailyPayments(selectedDate);

            List<Map<String, Object>> bills =
                    reportService.getDailyBills(selectedDate);

            lblDailyRevenue.setText(
                    "Rs. " + reportService.formatMoney(revenue)
            );

            lblDailyPayments.setText(
                    "Rs. " + reportService.formatMoney(payments)
            );

            tblDailyBills.setItems(
                    FXCollections.observableArrayList(bills)
            );

        } catch (SQLException e) {

            e.printStackTrace();

            showError("Unable to load daily revenue report: "
                    + e.getMessage());
        }
    }


    // ==========================================
    // 11. RESERVATION REPORT
    // ==========================================

    @FXML
    private void loadReservationReport() {

        try {

            List<Map<String, Object>> reservations =
                    reportService.getReservationReport();

            String selectedStatus =
                    cmbReservationStatus.getValue();

            if (selectedStatus != null &&
                    !selectedStatus.equals("ALL")) {

                reservations = reservations.stream()
                        .filter(r -> selectedStatus.equalsIgnoreCase(
                                String.valueOf(r.get("status"))
                        ))
                        .collect(Collectors.toList());
            }

            tblReservations.setItems(
                    FXCollections.observableArrayList(reservations)
            );

        } catch (SQLException e) {

            e.printStackTrace();

            showError("Unable to load reservation report: "
                    + e.getMessage());
        }
    }


    // ==========================================
    // 12. ROOM OCCUPANCY REPORT
    // ==========================================

    @FXML
    private void loadRoomOccupancyReport() {

        try {

            Map<String, Object> summary =
                    reportService.getRoomOccupancySummary();

            int total = (int) summary.get("totalRooms");

            int occupied = (int) summary.get("occupiedRooms");

            int available = (int) summary.get("availableRooms");

            BigDecimal percentage =
                    (BigDecimal) summary.get("occupancyPercentage");

            lblTotalRooms.setText(String.valueOf(total));

            lblOccupiedRooms.setText(String.valueOf(occupied));

            lblAvailableRooms.setText(String.valueOf(available));

            lblOccupancyPercentage.setText(
                    percentage.toPlainString() + "%"
            );

            List<Map<String, Object>> rooms =
                    reportService.getRoomOccupancyDetails();

            tblRooms.setItems(
                    FXCollections.observableArrayList(rooms)
            );

        } catch (SQLException e) {

            e.printStackTrace();

            showError("Unable to load room occupancy report: "
                    + e.getMessage());
        }
    }


    // ==========================================
    // 13. PAYMENT REPORT
    // ==========================================

    @FXML
    private void loadPaymentReport() {

        try {

            List<Map<String, Object>> payments =
                    reportService.getPaymentReport();

            tblPayments.setItems(
                    FXCollections.observableArrayList(payments)
            );

        } catch (SQLException e) {

            e.printStackTrace();

            showError("Unable to load payment report: "
                    + e.getMessage());
        }
    }


    // ==========================================
    // 14. INVENTORY REPORT
    // ==========================================

    @FXML
    private void loadInventoryReport() {

        try {

            List<Map<String, Object>> inventory =
                    reportService.getInventoryReport();

            String selectedStatus =
                    cmbInventoryStatus.getValue();

            if (selectedStatus != null &&
                    !selectedStatus.equals("ALL")) {

                inventory = inventory.stream()
                        .filter(item -> selectedStatus.equalsIgnoreCase(
                                String.valueOf(item.get("stockStatus"))
                        ))
                        .collect(Collectors.toList());
            }

            tblInventory.setItems(
                    FXCollections.observableArrayList(inventory)
            );

        } catch (SQLException e) {

            e.printStackTrace();

            showError("Unable to load inventory report: "
                    + e.getMessage());
        }
    }


    // ==========================================
    // 15. TABLE COLUMN CONFIGURATION
    // ==========================================

    private void addColumn(
            TableView<Map<String, Object>> table,
            String title,
            String key) {

        TableColumn<Map<String, Object>, String> column =
                new TableColumn<>(title);

        column.setCellValueFactory(cellData -> {

            Object value =
                    cellData.getValue().get(key);

            return new ReadOnlyStringWrapper(
                    value == null ? "-" : value.toString()
            );
        });

        column.setPrefWidth(130);

        table.getColumns().add(column);
    }


    // ==========================================
    // 16. DAILY BILL TABLE
    // ==========================================

    private void configureDailyBillTable() {

        addColumn(tblDailyBills, "Bill ID", "billId");

        addColumn(tblDailyBills, "Bill Date", "billDate");

        addColumn(tblDailyBills, "Final Amount", "finalAmount");

        addColumn(tblDailyBills, "Status", "status");
    }


    // ==========================================
    // 17. RESERVATION TABLE
    // ==========================================

    private void configureReservationTable() {

        addColumn(tblReservations, "Reservation ID",
                "reservationId");

        addColumn(tblReservations, "Customer Name",
                "customerName");

        addColumn(tblReservations, "Room Number",
                "roomNumber");

        addColumn(tblReservations, "Check In",
                "checkIn");

        addColumn(tblReservations, "Check Out",
                "checkOut");

        addColumn(tblReservations, "Room Rate",
                "roomRate");

        addColumn(tblReservations, "Status",
                "status");
    }


    // ==========================================
    // 18. ROOM TABLE
    // ==========================================

    private void configureRoomTable() {

        addColumn(tblRooms, "Room ID", "roomId");

        addColumn(tblRooms, "Room Number", "roomNumber");

        addColumn(tblRooms, "Category", "categoryName");

        addColumn(tblRooms, "Status", "status");
    }


    // ==========================================
    // 19. PAYMENT TABLE
    // ==========================================

    private void configurePaymentTable() {

        addColumn(tblPayments, "Payment ID", "paymentId");

        addColumn(tblPayments, "Bill ID", "billId");

        addColumn(tblPayments, "Customer", "customerName");

        addColumn(tblPayments, "Amount", "amount");

        addColumn(tblPayments, "Method", "paymentMethod");

        addColumn(tblPayments, "Type", "paymentType");

        addColumn(tblPayments, "Payment Date", "paymentDate");

        addColumn(tblPayments, "Bill Status", "billStatus");
    }


    // ==========================================
    // 20. INVENTORY TABLE
    // ==========================================

    private void configureInventoryTable() {

        addColumn(tblInventory, "Stock ID", "stockId");

        addColumn(tblInventory, "Item Name", "itemName");

        addColumn(tblInventory, "Category", "category");

        addColumn(tblInventory, "Quantity", "quantity");

        addColumn(tblInventory, "Unit", "unit");

        addColumn(tblInventory, "Reorder Level", "reorderLevel");

        addColumn(tblInventory, "Stock Status", "stockStatus");
    }


    // ==========================================
    // 21. REFRESH ALL REPORTS
    // ==========================================

    @FXML
    private void refreshReportSummary() {

        loadReportSummary();

        loadDailyRevenueReport();

        loadReservationReport();

        loadRoomOccupancyReport();

        loadPaymentReport();

        loadInventoryReport();
    }


    // ==========================================
    // 22. ERROR ALERT
    // ==========================================

    private void showError(String message) {

        Alert alert = new Alert(Alert.AlertType.ERROR);

        alert.setTitle("Report Error");

        alert.setHeaderText("Report Loading Failed");

        alert.setContentText(message);

        alert.showAndWait();
    }

}