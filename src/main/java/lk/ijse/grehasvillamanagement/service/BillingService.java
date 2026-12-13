package lk.ijse.grehasvillamanagement.service;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

import lk.ijse.grehasvillamanagement.dao.BillingDAO;
import lk.ijse.grehasvillamanagement.dao.PaymentDAO;
import lk.ijse.grehasvillamanagement.model.Bill;
import lk.ijse.grehasvillamanagement.model.Payment;
import lk.ijse.grehasvillamanagement.model.Reservation;

public class BillingService {

    private final BillingDAO billingDAO = new BillingDAO();
    private final PaymentDAO paymentDAO = new PaymentDAO();

    // =====================================
    // BILL OPERATIONS
    // =====================================

    public boolean saveBill(Bill bill) throws SQLException {
        return billingDAO.saveBill(bill);
    }

    public boolean updateBill(Bill bill) throws SQLException {
        return billingDAO.updateBill(bill);
    }

    public boolean deleteBill(int billId) throws SQLException {
        return billingDAO.deleteBill(billId);
    }

    public Bill getBillById(int billId) throws SQLException {
        return billingDAO.getBillById(billId);
    }

    public List<Bill> getAllBills() throws SQLException {
        return billingDAO.getAllBills();
    }
    
    

    public double getTodayRevenue() throws SQLException {
        return billingDAO.getTodayRevenue();
    }

    // =====================================
    // PAYMENT OPERATIONS
    // =====================================

    // Get Total Paid Amount

    public BigDecimal getTotalPaidAmount(int billId)
            throws SQLException {

        return paymentDAO.getTotalPaidAmount(billId);
    }

    // Calculate Remaining Balance

    public BigDecimal getRemainingBalance(int billId)
            throws SQLException {

        Bill bill = billingDAO.getBillById(billId);

        if (bill == null) {
            throw new SQLException("Bill not found!");
        }

        BigDecimal finalAmount = bill.getFinalAmount();

        BigDecimal paidAmount =
                paymentDAO.getTotalPaidAmount(billId);

        return finalAmount.subtract(paidAmount);
    }

    // Save Payment

    public boolean savePayment(Payment payment)
            throws SQLException {

        if (payment == null) {
            throw new IllegalArgumentException(
                    "Payment details are missing!"
            );
        }

        if (payment.getBillId() == null
                || payment.getBillId() <= 0) {

            throw new IllegalArgumentException(
                    "Please enter a valid Bill ID!"
            );
        }

        if (payment.getAmount() == null
                || payment.getAmount().compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "Payment amount must be greater than zero!"
            );
        }

        // Check Bill

        Bill bill = billingDAO.getBillById(
                payment.getBillId()
        );

        if (bill == null) {
            throw new SQLException("Bill not found!");
        }

        BigDecimal finalAmount = bill.getFinalAmount();

        if (finalAmount == null
                || finalAmount.compareTo(BigDecimal.ZERO) <= 0) {

            throw new SQLException("Invalid Bill Amount!");
        }

        // Get Already Paid Amount

        BigDecimal paidAmount =
                paymentDAO.getTotalPaidAmount(
                        payment.getBillId()
                );

        // Calculate Balance

        BigDecimal balance =
                finalAmount.subtract(paidAmount);

        if (balance.compareTo(BigDecimal.ZERO) <= 0) {
            throw new SQLException(
                    "This Bill is already fully paid!"
            );
        }

        // Check Payment Amount

        BigDecimal paymentAmount = payment.getAmount();

        if (paymentAmount.compareTo(balance) > 0) {
            throw new SQLException(
                    "Payment cannot exceed remaining balance!"
            );
        }

        // Validate Payment Type

        String paymentType = payment.getPaymentType();

        if ("FULL".equalsIgnoreCase(paymentType)) {

            if (paymentAmount.compareTo(balance) != 0) {
                throw new SQLException(
                        "Full payment must equal remaining balance!"
                );
            }

        } else if ("PARTIAL".equalsIgnoreCase(paymentType)) {

            if (paymentAmount.compareTo(balance) >= 0) {
                throw new SQLException(
                        "Partial payment must be less than remaining balance!"
                );
            }

        } else {

            throw new SQLException(
                    "Invalid Payment Type!"
            );
        }

        // Validate Payment Method

        String method = payment.getPaymentMethod();

        if (method == null || method.trim().isEmpty()) {
            throw new SQLException(
                    "Please select Payment Method!"
            );
        }

        if (!method.equalsIgnoreCase("CASH")
                && !method.equalsIgnoreCase("CARD")
                && !method.equalsIgnoreCase("BANK TRANSFER")) {

            throw new SQLException(
                    "Invalid Payment Method!"
            );
        }

        // Save Payment

        boolean isSaved = paymentDAO.savePayment(payment);

        if (!isSaved) {
            return false;
        }

        // Update Bill Status

        BigDecimal newPaidAmount =
                paidAmount.add(paymentAmount);

        if (newPaidAmount.compareTo(finalAmount) >= 0) {
            bill.setStatus("PAID");
        } else {
            bill.setStatus("PARTIALLY_PAID");
        }

        return billingDAO.updateBill(bill);
    }

    // Get Payment History

    public List<Payment> getPaymentsByBillId(int billId)
            throws SQLException {

        return paymentDAO.getPaymentsByBillId(billId);
    }

    // =====================================
    // INVOICE OPERATIONS
    // =====================================

    public Reservation getReservationDetailsForInvoice(
            int reservationId) throws SQLException {

        return billingDAO.getReservationDetailsForInvoice(
                reservationId
        );
    }

    public Map<String, Object> getPaymentDetailsForInvoice(
            int billId) throws SQLException {

        return billingDAO.getPaymentDetailsForInvoice(billId);
    }

}