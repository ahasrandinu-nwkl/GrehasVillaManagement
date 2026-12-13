package lk.ijse.grehasvillamanagement.controller;

import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.ResourceBundle;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import javafx.scene.control.cell.PropertyValueFactory;

import lk.ijse.grehasvillamanagement.model.Bill;
import lk.ijse.grehasvillamanagement.model.Payment;
import lk.ijse.grehasvillamanagement.model.Reservation;

import lk.ijse.grehasvillamanagement.service.BillingService;
import lk.ijse.grehasvillamanagement.service.ReportService;

import net.sf.jasperreports.engine.JRException;

public class BillingController implements Initializable {

    // =====================================
    // BILL TEXT FIELDS
    // =====================================

    @FXML
    private TextField txtBillId;

    @FXML
    private TextField txtReservationId;

    @FXML
    private TextField txtOrderId;

    @FXML
    private TextField txtSubTotal;

    @FXML
    private TextField txtTax;

    @FXML
    private TextField txtServiceCharge;

    @FXML
    private TextField txtDiscount;

    @FXML
    private TextField txtFinalAmount;

    @FXML
    private TextField txtSearchBill;

    @FXML
    private DatePicker dpBillDate;

    @FXML
    private ComboBox<String> cmbBillStatus;

    // =====================================
    // BILL TABLE
    // =====================================

    @FXML
    private TableView<Bill> tblBills;

    @FXML
    private TableColumn<Bill, Integer> colBillId;

    @FXML
    private TableColumn<Bill, Integer> colReservationId;

    @FXML
    private TableColumn<Bill, BigDecimal> colSubTotal;

    @FXML
    private TableColumn<Bill, BigDecimal> colTax;

    @FXML
    private TableColumn<Bill, BigDecimal> colFinalAmount;

    @FXML
    private TableColumn<Bill, String> colBillStatus;

    // =====================================
    // PAYMENT FIELDS
    // =====================================

    @FXML
    private TextField txtPaymentId;

    @FXML
    private TextField txtPaymentBillId;

    @FXML
    private TextField txtPaymentAmount;

    @FXML
    private ComboBox<String> cmbPaymentMethod;

    @FXML
    private ComboBox<String> cmbPaymentType;

    @FXML
    private DatePicker dpPaymentDate;

    // =====================================
    // PAYMENT TABLE
    // =====================================

    @FXML
    private TableView<Payment> tblPayments;

    @FXML
    private TableColumn<Payment, Integer> colPaymentId;

    @FXML
    private TableColumn<Payment, Integer> colPaymentBillId;

    @FXML
    private TableColumn<Payment, BigDecimal> colPaymentAmount;

    @FXML
    private TableColumn<Payment, String> colPaymentMethod;

    @FXML
    private TableColumn<Payment, String> colPaymentType;

    @FXML
    private TableColumn<Payment, LocalDateTime> colPaymentDate;

    // =====================================
    // SERVICES
    // =====================================

    private final BillingService billingService =
            new BillingService();

    private final ReportService reportService =
            new ReportService();

    // =====================================
    // INITIALIZE
    // =====================================

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        cmbBillStatus.setItems(
                FXCollections.observableArrayList(
                        "UNPAID",
                        "PARTIALLY_PAID",
                        "PAID"
                )
        );

        cmbBillStatus.setValue("UNPAID");

        cmbPaymentMethod.setItems(
                FXCollections.observableArrayList(
                        "CASH",
                        "CARD",
                        "BANK TRANSFER"
                )
        );

        cmbPaymentType.setItems(
                FXCollections.observableArrayList(
                        "FULL",
                        "PARTIAL"
                )
        );

        dpBillDate.setValue(
                java.time.LocalDate.now()
        );

        dpPaymentDate.setValue(
                java.time.LocalDate.now()
        );

        setBillTableColumns();

        setPaymentTableColumns();

        loadAllBills();

        calculateFinalAmount();
    }

    // =====================================
    // SET BILL TABLE COLUMNS
    // =====================================

    private void setBillTableColumns() {

        colBillId.setCellValueFactory(
                new PropertyValueFactory<>("billId")
        );

        colReservationId.setCellValueFactory(
                new PropertyValueFactory<>("reservationId")
        );

        colSubTotal.setCellValueFactory(
                new PropertyValueFactory<>("subTotal")
        );

        colTax.setCellValueFactory(
                new PropertyValueFactory<>("tax")
        );

        colFinalAmount.setCellValueFactory(
                new PropertyValueFactory<>("finalAmount")
        );

        colBillStatus.setCellValueFactory(
                new PropertyValueFactory<>("status")
        );

        // Select Bill
        tblBills.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, oldValue, newValue) -> {

                    if (newValue != null) {

                        fillBillFields(newValue);

                        // Auto Fill Payment Bill ID
                        txtPaymentBillId.setText(
                                String.valueOf(newValue.getBillId())
                        );

                        // Load Payment History
                        loadPaymentHistory(
                                newValue.getBillId()
                        );

                    } else {

                        tblPayments.getItems().clear();
                    }
                });
    }

    // =====================================
    // SET PAYMENT TABLE COLUMNS
    // =====================================

    private void setPaymentTableColumns() {

        colPaymentId.setCellValueFactory(
                new PropertyValueFactory<>("paymentId")
        );

        colPaymentBillId.setCellValueFactory(
                new PropertyValueFactory<>("billId")
        );

        colPaymentAmount.setCellValueFactory(
                new PropertyValueFactory<>("amount")
        );

        colPaymentMethod.setCellValueFactory(
                new PropertyValueFactory<>("paymentMethod")
        );

        colPaymentType.setCellValueFactory(
                new PropertyValueFactory<>("paymentType")
        );

        colPaymentDate.setCellValueFactory(
                new PropertyValueFactory<>("paymentDate")
        );
    }

    // =====================================
    // LOAD ALL BILLS
    // =====================================

    private void loadAllBills() {

        try {

            tblBills.setItems(
                    FXCollections.observableArrayList(
                            billingService.getAllBills()
                    )
            );

        } catch (SQLException e) {

            showAlert(
                    Alert.AlertType.ERROR,
                    "Database Error",
                    e.getMessage()
            );
        }
    }

    // =====================================
    // LOAD PAYMENT HISTORY
    // =====================================

    private void loadPaymentHistory(int billId) {

        try {

            tblPayments.setItems(
                    FXCollections.observableArrayList(
                            billingService.getPaymentsByBillId(billId)
                    )
            );

        } catch (SQLException e) {

            showAlert(
                    Alert.AlertType.ERROR,
                    "Payment History Error",
                    e.getMessage()
            );
        }
    }

    // =====================================
    // SAVE BILL
    // =====================================

    @FXML
    private void saveBill() {

        try {

            Bill bill = getBillFromFields();

            boolean result = billingService.saveBill(bill);

            if (result) {

                showAlert(
                        Alert.AlertType.INFORMATION,
                        "Success",
                        "Bill Saved Successfully!"
                );

                loadAllBills();

                clearBillFields();
            }

        } catch (NumberFormatException e) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Invalid Input",
                    "Please enter valid numbers."
            );

        } catch (IllegalArgumentException e) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Validation Error",
                    e.getMessage()
            );

        } catch (SQLException e) {

            showAlert(
                    Alert.AlertType.ERROR,
                    "Database Error",
                    e.getMessage()
            );
        }
    }

    // =====================================
    // UPDATE BILL
    // =====================================

    @FXML
    private void updateBill() {

        try {

            if (txtBillId.getText().isEmpty()) {

                showAlert(
                        Alert.AlertType.WARNING,
                        "Warning",
                        "Please select a Bill first."
                );

                return;
            }

            Bill bill = getBillFromFields();

            bill.setBillId(
                    Integer.parseInt(txtBillId.getText())
            );

            boolean result = billingService.updateBill(bill);

            if (result) {

                showAlert(
                        Alert.AlertType.INFORMATION,
                        "Success",
                        "Bill Updated Successfully!"
                );

                loadAllBills();

                clearBillFields();

            } else {

                showAlert(
                        Alert.AlertType.WARNING,
                        "Warning",
                        "Bill Not Found."
                );
            }

        } catch (NumberFormatException e) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Invalid Input",
                    "Please enter valid numbers."
            );

        } catch (IllegalArgumentException e) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Validation Error",
                    e.getMessage()
            );

        } catch (SQLException e) {

            showAlert(
                    Alert.AlertType.ERROR,
                    "Database Error",
                    e.getMessage()
            );
        }
    }

    // =====================================
    // DELETE BILL
    // =====================================

    @FXML
    private void deleteBill() {

        if (txtBillId.getText().isEmpty()) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Warning",
                    "Please select a Bill first."
            );

            return;
        }

        Alert confirmation = new Alert(
                Alert.AlertType.CONFIRMATION
        );

        confirmation.setTitle("Confirm Delete");

        confirmation.setHeaderText("Delete Bill");

        confirmation.setContentText(
                "Are you sure you want to delete this Bill?"
        );

        if (confirmation.showAndWait().orElse(ButtonType.CANCEL)
                == ButtonType.OK) {

            try {

                int billId = Integer.parseInt(
                        txtBillId.getText()
                );

                boolean result =
                        billingService.deleteBill(billId);

                if (result) {

                    showAlert(
                            Alert.AlertType.INFORMATION,
                            "Success",
                            "Bill Deleted Successfully!"
                    );

                    loadAllBills();

                    clearBillFields();
                }

            } catch (SQLException e) {

                showAlert(
                        Alert.AlertType.ERROR,
                        "Delete Error",
                        "This Bill may have related Payments.\n"
                        + e.getMessage()
                );
            }
        }
    }

    // =====================================
    // SEARCH BILL
    // =====================================

    @FXML
    private void searchBill() {

        try {

            if (txtSearchBill.getText().trim().isEmpty()) {

                showAlert(
                        Alert.AlertType.WARNING,
                        "Warning",
                        "Please enter Bill ID."
                );

                return;
            }

            int billId = Integer.parseInt(
                    txtSearchBill.getText().trim()
            );

            Bill bill = billingService.getBillById(billId);

            if (bill != null) {

                tblBills.setItems(
                        FXCollections.observableArrayList(bill)
                );

                tblBills.getSelectionModel().selectFirst();

            } else {

                showAlert(
                        Alert.AlertType.INFORMATION,
                        "Not Found",
                        "Bill Not Found."
                );
            }

        } catch (NumberFormatException e) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Invalid Input",
                    "Please enter a valid Bill ID."
            );

        } catch (SQLException e) {

            showAlert(
                    Alert.AlertType.ERROR,
                    "Database Error",
                    e.getMessage()
            );
        }
    }

    // =====================================
    // GET BILL DATA FROM TEXT FIELDS
    // =====================================

    private Bill getBillFromFields() {

        String reservationText =
                txtReservationId.getText().trim();

        String orderText =
                txtOrderId.getText().trim();

        if (reservationText.isEmpty() && orderText.isEmpty()) {

            throw new IllegalArgumentException(
                    "Enter a Reservation ID or Order ID."
            );
        }

        Integer reservationId = reservationText.isEmpty()
                ? null : Integer.parseInt(reservationText);

        Integer orderId = orderText.isEmpty()
                ? null : Integer.parseInt(orderText);

        BigDecimal subTotal =
                new BigDecimal(txtSubTotal.getText().trim());

        BigDecimal tax = getAmount(txtTax);

        BigDecimal serviceCharge =
                getAmount(txtServiceCharge);

        BigDecimal discount =
                getAmount(txtDiscount);

        if (subTotal.compareTo(BigDecimal.ZERO) <= 0
                || tax.compareTo(BigDecimal.ZERO) < 0
                || serviceCharge.compareTo(BigDecimal.ZERO) < 0
                || discount.compareTo(BigDecimal.ZERO) < 0) {

            throw new IllegalArgumentException(
                    "Please enter valid positive amounts."
            );
        }

        BigDecimal finalAmount = subTotal
                .add(tax)
                .add(serviceCharge)
                .subtract(discount);

        if (finalAmount.compareTo(BigDecimal.ZERO) < 0) {

            throw new IllegalArgumentException(
                    "Final Amount cannot be negative."
            );
        }

        if (cmbBillStatus.getValue() == null) {

            throw new IllegalArgumentException(
                    "Please select Bill Status."
            );
        }

        Bill bill = new Bill();

        bill.setReservationId(reservationId);
        bill.setOrderId(orderId);
        bill.setSubTotal(subTotal);
        bill.setTax(tax);
        bill.setServiceCharge(serviceCharge);
        bill.setDiscount(discount);
        bill.setFinalAmount(finalAmount);
        bill.setStatus(cmbBillStatus.getValue());

        return bill;
    }

    // =====================================
    // GET AMOUNT
    // =====================================

    private BigDecimal getAmount(TextField textField) {

        if (textField.getText().trim().isEmpty()) {
            return BigDecimal.ZERO;
        }

        return new BigDecimal(
                textField.getText().trim()
        );
    }

    // =====================================
    // CALCULATE FINAL AMOUNT
    // =====================================

    private void calculateFinalAmount() {

        try {

            BigDecimal subTotal = getAmount(txtSubTotal);

            BigDecimal tax = getAmount(txtTax);

            BigDecimal service = getAmount(txtServiceCharge);

            BigDecimal discount = getAmount(txtDiscount);

            BigDecimal total = subTotal
                    .add(tax)
                    .add(service)
                    .subtract(discount);

            txtFinalAmount.setText(
                    total.toPlainString()
            );

        } catch (NumberFormatException e) {

            txtFinalAmount.clear();
        }
    }

    // =====================================
    // FILL TEXT FIELDS FROM TABLE
    // =====================================

    private void fillBillFields(Bill bill) {

        txtBillId.setText(
                String.valueOf(bill.getBillId())
        );

        txtReservationId.setText(
                bill.getReservationId() == null
                        ? "" : String.valueOf(bill.getReservationId())
        );

        txtOrderId.setText(
                bill.getOrderId() == null
                        ? "" : String.valueOf(bill.getOrderId())
        );

        txtSubTotal.setText(
                bill.getSubTotal().toPlainString()
        );

        txtTax.setText(
                bill.getTax().toPlainString()
        );

        txtServiceCharge.setText(
                bill.getServiceCharge().toPlainString()
        );

        txtDiscount.setText(
                bill.getDiscount().toPlainString()
        );

        txtFinalAmount.setText(
                bill.getFinalAmount().toPlainString()
        );

        cmbBillStatus.setValue(
                bill.getStatus()
        );

        if (bill.getBillDate() != null) {

            dpBillDate.setValue(
                    bill.getBillDate().toLocalDate()
            );
        }
    }

    // =====================================
    // CLEAR BILL FIELDS
    // =====================================

    @FXML
    private void clearBillFields() {

        txtBillId.clear();
        txtReservationId.clear();
        txtOrderId.clear();
        txtSubTotal.clear();
        txtTax.clear();
        txtServiceCharge.clear();
        txtDiscount.clear();
        txtFinalAmount.clear();
        txtSearchBill.clear();

        cmbBillStatus.setValue("UNPAID");

        dpBillDate.setValue(
                java.time.LocalDate.now()
        );

        tblBills.getSelectionModel().clearSelection();

        tblPayments.getItems().clear();

        txtPaymentBillId.clear();

        loadAllBills();
    }

    // =====================================
    // PRINT INVOICE PDF
    // =====================================

    @FXML
    private void printInvoice() {

        try {

            Bill bill = tblBills.getSelectionModel()
                    .getSelectedItem();

            if (bill == null) {

                showAlert(
                        Alert.AlertType.WARNING,
                        "Select Bill",
                        "Please select a Bill from the table first."
                );

                return;
            }

            Reservation reservation = null;

            if (bill.getReservationId() != null) {

                reservation =
                        billingService.getReservationDetailsForInvoice(
                                bill.getReservationId()
                        );

                if (reservation == null) {

                    showAlert(
                            Alert.AlertType.WARNING,
                            "Reservation Not Found",
                            "Reservation details could not be found."
                    );

                    return;
                }
            }

            Map<String, Object> paymentDetails =
                    billingService.getPaymentDetailsForInvoice(
                            bill.getBillId()
                    );

            if (paymentDetails == null) {
                paymentDetails = new HashMap<>();
            }

            BigDecimal paidAmount = BigDecimal.ZERO;

            Object paidAmountValue =
                    paymentDetails.get("paidAmount");

            if (paidAmountValue != null) {

                if (paidAmountValue instanceof BigDecimal) {

                    paidAmount = (BigDecimal) paidAmountValue;

                } else {

                    paidAmount = new BigDecimal(
                            paidAmountValue.toString()
                    );
                }
            }

            Object paymentMethodValue =
                    paymentDetails.get("paymentMethod");

            String paymentMethod = safeText(
                    paymentMethodValue,
                    "Not Paid"
            );

            Map<String, Object> parameters = new HashMap<>();

            parameters.put(
                    "P_BILL_ID",
                    "INV-" + bill.getBillId()
            );

            parameters.put(
                    "P_BILL_DATE",
                    reportService.formatDateTime(
                            bill.getBillDate()
                    )
            );

            parameters.put(
                    "P_GUEST_NAME",
                    reservation == null
                            ? "N/A"
                            : safeText(
                                    reservation.getCustomerName(),
                                    "N/A"
                            )
            );

            parameters.put(
                    "P_RESERVATION_ID",
                    bill.getReservationId() == null
                            ? "N/A"
                            : String.valueOf(
                                    bill.getReservationId()
                            )
            );

            parameters.put(
                    "P_ROOM_DETAILS",
                    reservation == null
                            ? "N/A"
                            : "Room " + safeText(
                                    reservation.getRoomNumber(),
                                    "N/A"
                            )
            );

            parameters.put(
                    "P_CHECK_IN",
                    reservation == null
                            ? "-"
                            : safeText(
                                    reservation.getCheckInDate(),
                                    "-"
                            )
            );

            parameters.put(
                    "P_CHECK_OUT",
                    reservation == null
                            ? "-"
                            : safeText(
                                    reservation.getCheckOutDate(),
                                    "-"
                            )
            );

            parameters.put(
                    "P_SUB_TOTAL",
                    reportService.formatMoney(
                            bill.getSubTotal()
                    )
            );

            parameters.put(
                    "P_TAX",
                    reportService.formatMoney(
                            bill.getTax()
                    )
            );

            parameters.put(
                    "P_SERVICE_CHARGE",
                    reportService.formatMoney(
                            bill.getServiceCharge()
                    )
            );

            parameters.put(
                    "P_DISCOUNT",
                    reportService.formatMoney(
                            bill.getDiscount()
                    )
            );

            parameters.put(
                    "P_FINAL_AMOUNT",
                    reportService.formatMoney(
                            bill.getFinalAmount()
                    )
            );

            parameters.put(
                    "P_PAYMENT_METHOD",
                    paymentMethod
            );

            parameters.put(
                    "P_PAID_AMOUNT",
                    reportService.formatMoney(
                            paidAmount
                    )
            );

            parameters.put(
                    "P_BALANCE",
                    reportService.formatMoney(
                            reportService.calculateBalance(
                                    bill.getFinalAmount(),
                                    paidAmount
                            )
                    )
            );

            parameters.put(
                    "P_STATUS",
                    safeText(
                            bill.getStatus(),
                            "UNKNOWN"
                    )
            );

            String outputPath =
                    System.getProperty("user.home")
                    + File.separator
                    + "GrehasVillaInvoices"
                    + File.separator
                    + "Invoice_"
                    + bill.getBillId()
                    + ".pdf";

            String generatedPdf =
                    reportService.generateInvoicePdf(
                            parameters,
                            outputPath
                    );

            File pdfFile = new File(generatedPdf);

            if (Desktop.isDesktopSupported()
                    && Desktop.getDesktop().isSupported(
                            Desktop.Action.OPEN
                    )) {

                Desktop.getDesktop().open(pdfFile);

                showAlert(
                        Alert.AlertType.INFORMATION,
                        "Invoice Generated",
                        "Invoice PDF generated and opened successfully!\n\n"
                        + generatedPdf
                );

            } else {

                showAlert(
                        Alert.AlertType.INFORMATION,
                        "Invoice Generated",
                        "Invoice PDF generated successfully!\n\n"
                        + "Automatic opening is not supported on this computer.\n\n"
                        + generatedPdf
                );
            }

        } catch (SQLException e) {

            showAlert(
                    Alert.AlertType.ERROR,
                    "Database Error",
                    "Unable to retrieve invoice details.\n\n"
                    + e.getMessage()
            );

        } catch (JRException e) {

            showAlert(
                    Alert.AlertType.ERROR,
                    "Report Error",
                    "Unable to generate Invoice PDF.\n\n"
                    + e.getMessage()
            );

        } catch (IOException e) {

            showAlert(
                    Alert.AlertType.ERROR,
                    "PDF Opening Error",
                    "PDF was generated, but could not be opened.\n\n"
                    + e.getMessage()
            );

        } catch (SecurityException | UnsupportedOperationException e) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "PDF Opening Error",
                    "PDF was generated, but automatic opening was blocked.\n\n"
                    + e.getMessage()
            );
        }
    }

    // =====================================
    // SAFE TEXT VALUE
    // =====================================

    private String safeText(Object value, String defaultValue) {

        if (value == null) {
            return defaultValue;
        }

        String text = value.toString().trim();

        if (text.isEmpty()) {
            return defaultValue;
        }

        return text;
    }

    // =====================================
    // SAVE PAYMENT
    // =====================================

    @FXML
    private void savePayment() {

        try {

            if (txtPaymentBillId.getText().trim().isEmpty()) {

                showAlert(
                        Alert.AlertType.WARNING,
                        "Payment",
                        "Please enter Bill ID."
                );

                return;
            }

            if (txtPaymentAmount.getText().trim().isEmpty()) {

                showAlert(
                        Alert.AlertType.WARNING,
                        "Payment",
                        "Please enter Payment Amount."
                );

                return;
            }

            if (cmbPaymentMethod.getValue() == null) {

                showAlert(
                        Alert.AlertType.WARNING,
                        "Payment",
                        "Please select Payment Method."
                );

                return;
            }

            if (cmbPaymentType.getValue() == null) {

                showAlert(
                        Alert.AlertType.WARNING,
                        "Payment",
                        "Please select Payment Type."
                );

                return;
            }

            int billId = Integer.parseInt(
                    txtPaymentBillId.getText().trim()
            );

            BigDecimal amount = new BigDecimal(
                    txtPaymentAmount.getText().trim()
            );

            Payment payment = new Payment();

            payment.setBillId(billId);

            payment.setAmount(amount);

            payment.setPaymentMethod(
                    cmbPaymentMethod.getValue()
            );

            payment.setPaymentType(
                    cmbPaymentType.getValue()
            );

            if (dpPaymentDate.getValue() != null) {

                payment.setPaymentDate(
                        dpPaymentDate.getValue().atStartOfDay()
                );

            } else {

                payment.setPaymentDate(
                        LocalDateTime.now()
                );
            }

            boolean result =
                    billingService.savePayment(payment);

            if (result) {

                BigDecimal totalPaid =
                        billingService.getTotalPaidAmount(billId);

                BigDecimal balance =
                        billingService.getRemainingBalance(billId);

                // Refresh Bill Table
                loadAllBills();

                // Refresh Payment History
                loadPaymentHistory(billId);

                showAlert(
                        Alert.AlertType.INFORMATION,
                        "Payment Success",
                        "Payment Saved Successfully!\n\n"
                        + "Bill ID : " + billId + "\n"
                        + "Payment Amount : Rs. " + amount + "\n"
                        + "Total Paid : Rs. " + totalPaid + "\n"
                        + "Remaining Balance : Rs. " + balance
                );

                txtPaymentId.clear();

                txtPaymentAmount.clear();

                cmbPaymentMethod.setValue(null);

                cmbPaymentType.setValue(null);

                dpPaymentDate.setValue(
                        java.time.LocalDate.now()
                );
            }

        } catch (NumberFormatException e) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Invalid Input",
                    "Please enter valid Bill ID and Payment Amount."
            );

        } catch (IllegalArgumentException e) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Payment Validation",
                    e.getMessage()
            );

        } catch (SQLException e) {

            showAlert(
                    Alert.AlertType.ERROR,
                    "Payment Error",
                    e.getMessage()
            );
        }
    }

    // =====================================
    // CLEAR PAYMENT FIELDS
    // =====================================

    @FXML
    private void clearPaymentFields() {

        txtPaymentId.clear();

        txtPaymentBillId.clear();

        txtPaymentAmount.clear();

        cmbPaymentMethod.setValue(null);

        cmbPaymentType.setValue(null);

        dpPaymentDate.setValue(
                java.time.LocalDate.now()
        );

        tblPayments.getItems().clear();
    }

    // =====================================
    // ALERT MESSAGE
    // =====================================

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