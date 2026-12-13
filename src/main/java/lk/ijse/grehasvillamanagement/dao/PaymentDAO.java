package lk.ijse.grehasvillamanagement.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import lk.ijse.grehasvillamanagement.db.DBConnection;
import lk.ijse.grehasvillamanagement.model.Payment;

public class PaymentDAO {

    // =====================================
    // SAVE PAYMENT
    // =====================================

    public boolean savePayment(Payment payment)
            throws SQLException {

        String sql = "INSERT INTO payments "
                + "(bill_id, amount, payment_method, "
                + "payment_type, payment_date) "
                + "VALUES (?, ?, ?, ?, COALESCE(?, CURRENT_TIMESTAMP))";

        Connection connection =
                DBConnection.getInstance().getConnection();

        try (PreparedStatement pstm =
                connection.prepareStatement(sql)) {

            pstm.setInt(1, payment.getBillId());
            pstm.setBigDecimal(2, payment.getAmount());
            pstm.setString(3, payment.getPaymentMethod());
            pstm.setString(4, payment.getPaymentType());

            if (payment.getPaymentDate() == null) {
                pstm.setTimestamp(5, null);
            } else {
                pstm.setTimestamp(
                        5,
                        java.sql.Timestamp.valueOf(
                                payment.getPaymentDate()
                        )
                );
            }

            return pstm.executeUpdate() > 0;
        }
    }

    // =====================================
    // GET TOTAL PAID AMOUNT
    // =====================================

    public BigDecimal getTotalPaidAmount(int billId)
            throws SQLException {

        String sql = "SELECT COALESCE(SUM(amount), 0) "
                + "FROM payments WHERE bill_id = ?";

        Connection connection =
                DBConnection.getInstance().getConnection();

        try (PreparedStatement pstm =
                connection.prepareStatement(sql)) {

            pstm.setInt(1, billId);

            try (ResultSet rs = pstm.executeQuery()) {

                if (rs.next()) {
                    return rs.getBigDecimal(1);
                }
            }
        }

        return BigDecimal.ZERO;
    }

    // =====================================
    // GET PAYMENTS BY BILL ID
    // =====================================

    public List<Payment> getPaymentsByBillId(int billId)
            throws SQLException {

        String sql = "SELECT payment_id, bill_id, amount, "
                + "payment_method, payment_type, payment_date "
                + "FROM payments "
                + "WHERE bill_id = ? "
                + "ORDER BY payment_date";

        List<Payment> paymentList = new ArrayList<>();

        Connection connection =
                DBConnection.getInstance().getConnection();

        try (PreparedStatement pstm =
                connection.prepareStatement(sql)) {

            pstm.setInt(1, billId);

            try (ResultSet rs = pstm.executeQuery()) {

                while (rs.next()) {

                    Payment payment = new Payment();

                    payment.setPaymentId(
                            rs.getInt("payment_id")
                    );

                    payment.setBillId(
                            rs.getInt("bill_id")
                    );

                    payment.setAmount(
                            rs.getBigDecimal("amount")
                    );

                    payment.setPaymentMethod(
                            rs.getString("payment_method")
                    );

                    payment.setPaymentType(
                            rs.getString("payment_type")
                    );

                    if (rs.getTimestamp("payment_date") != null) {
                        payment.setPaymentDate(
                                rs.getTimestamp("payment_date")
                                        .toLocalDateTime()
                        );
                    }

                    paymentList.add(payment);
                }
            }
        }

        return paymentList;
    }
}