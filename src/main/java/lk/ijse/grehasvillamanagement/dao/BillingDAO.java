package lk.ijse.grehasvillamanagement.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import lk.ijse.grehasvillamanagement.db.DBConnection;
import lk.ijse.grehasvillamanagement.model.Bill;
import lk.ijse.grehasvillamanagement.model.Reservation;

public class BillingDAO {

    // Save Bill
    public boolean saveBill(Bill bill) throws SQLException {

        String sql = "INSERT INTO bills "
                + "(reservation_id, order_id, sub_total, tax, "
                + "service_charge, discount, final_amount, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        Connection connection =
                DBConnection.getInstance().getConnection();

        try (PreparedStatement pstm =
                     connection.prepareStatement(sql)) {

            if (bill.getReservationId() == null) {
                pstm.setNull(1, java.sql.Types.INTEGER);
            } else {
                pstm.setInt(1, bill.getReservationId());
            }

            if (bill.getOrderId() == null) {
                pstm.setNull(2, java.sql.Types.INTEGER);
            } else {
                pstm.setInt(2, bill.getOrderId());
            }

            pstm.setBigDecimal(3, bill.getSubTotal());
            pstm.setBigDecimal(4, bill.getTax());
            pstm.setBigDecimal(5, bill.getServiceCharge());
            pstm.setBigDecimal(6, bill.getDiscount());
            pstm.setBigDecimal(7, bill.getFinalAmount());
            pstm.setString(8, bill.getStatus());

            return pstm.executeUpdate() > 0;
        }
    }


    // Update Bill
    public boolean updateBill(Bill bill) throws SQLException {

        String sql = "UPDATE bills SET "
                + "reservation_id = ?, "
                + "order_id = ?, "
                + "sub_total = ?, "
                + "tax = ?, "
                + "service_charge = ?, "
                + "discount = ?, "
                + "final_amount = ?, "
                + "status = ? "
                + "WHERE bill_id = ?";

        Connection connection =
                DBConnection.getInstance().getConnection();

        try (PreparedStatement pstm =
                     connection.prepareStatement(sql)) {

            if (bill.getReservationId() == null) {
                pstm.setNull(1, java.sql.Types.INTEGER);
            } else {
                pstm.setInt(1, bill.getReservationId());
            }

            if (bill.getOrderId() == null) {
                pstm.setNull(2, java.sql.Types.INTEGER);
            } else {
                pstm.setInt(2, bill.getOrderId());
            }

            pstm.setBigDecimal(3, bill.getSubTotal());
            pstm.setBigDecimal(4, bill.getTax());
            pstm.setBigDecimal(5, bill.getServiceCharge());
            pstm.setBigDecimal(6, bill.getDiscount());
            pstm.setBigDecimal(7, bill.getFinalAmount());
            pstm.setString(8, bill.getStatus());
            pstm.setInt(9, bill.getBillId());

            return pstm.executeUpdate() > 0;
        }
    }


    // Delete Bill
    public boolean deleteBill(int billId) throws SQLException {

        String sql = "DELETE FROM bills WHERE bill_id = ?";

        Connection connection =
                DBConnection.getInstance().getConnection();

        try (PreparedStatement pstm =
                     connection.prepareStatement(sql)) {

            pstm.setInt(1, billId);

            return pstm.executeUpdate() > 0;
        }
    }


    // Get Bill by ID
    public Bill getBillById(int billId) throws SQLException {

        String sql = "SELECT * FROM bills WHERE bill_id = ?";

        Connection connection =
                DBConnection.getInstance().getConnection();

        try (PreparedStatement pstm =
                     connection.prepareStatement(sql)) {

            pstm.setInt(1, billId);

            try (ResultSet rs = pstm.executeQuery()) {

                if (rs.next()) {

                    Bill bill = new Bill();

                    bill.setBillId(rs.getInt("bill_id"));

                    int reservationId = rs.getInt("reservation_id");
                    bill.setReservationId(
                            rs.wasNull() ? null : reservationId
                    );

                    int orderId = rs.getInt("order_id");
                    bill.setOrderId(
                            rs.wasNull() ? null : orderId
                    );

                    bill.setSubTotal(rs.getBigDecimal("sub_total"));
                    bill.setTax(rs.getBigDecimal("tax"));
                    bill.setServiceCharge(rs.getBigDecimal("service_charge"));
                    bill.setDiscount(rs.getBigDecimal("discount"));
                    bill.setFinalAmount(rs.getBigDecimal("final_amount"));

                    if (rs.getTimestamp("bill_date") != null) {
                        bill.setBillDate(
                                rs.getTimestamp("bill_date").toLocalDateTime()
                        );
                    }

                    bill.setStatus(rs.getString("status"));

                    return bill;
                }
            }
        }

        return null;
    }


    // Get All Bills
    public List<Bill> getAllBills() throws SQLException {

        List<Bill> billList = new ArrayList<>();

        String sql = "SELECT * FROM bills ORDER BY bill_id DESC";

        Connection connection =
                DBConnection.getInstance().getConnection();

        try (PreparedStatement pstm =
                     connection.prepareStatement(sql);
             ResultSet rs = pstm.executeQuery()) {

            while (rs.next()) {

                Bill bill = new Bill();

                bill.setBillId(rs.getInt("bill_id"));

                int reservationId = rs.getInt("reservation_id");
                bill.setReservationId(
                        rs.wasNull() ? null : reservationId
                );

                int orderId = rs.getInt("order_id");
                bill.setOrderId(
                        rs.wasNull() ? null : orderId
                );

                bill.setSubTotal(rs.getBigDecimal("sub_total"));
                bill.setTax(rs.getBigDecimal("tax"));
                bill.setServiceCharge(rs.getBigDecimal("service_charge"));
                bill.setDiscount(rs.getBigDecimal("discount"));
                bill.setFinalAmount(rs.getBigDecimal("final_amount"));
                bill.setStatus(rs.getString("status"));

                if (rs.getTimestamp("bill_date") != null) {
                    bill.setBillDate(
                            rs.getTimestamp("bill_date").toLocalDateTime()
                    );
                }

                billList.add(bill);
            }
        }

        return billList;
    }


    // Get Today's Revenue
    public double getTodayRevenue() throws SQLException {

        String sql = "SELECT COALESCE(SUM(amount), 0) "
                + "FROM payments "
                + "WHERE DATE(payment_date) = CURDATE()";

        Connection connection =
                DBConnection.getInstance().getConnection();

        try (PreparedStatement pstm =
                     connection.prepareStatement(sql);
             ResultSet rs = pstm.executeQuery()) {

            if (rs.next()) {
                return rs.getDouble(1);
            }
        }

        return 0.0;
    }


    // Get Reservation Details for Invoice
    public Reservation getReservationDetailsForInvoice(
            int reservationId) throws SQLException {

        String sql = "SELECT "
                + "c.full_name, "
                + "r.room_number, "
                + "res.check_in_date, "
                + "res.check_out_date "
                + "FROM reservations res "
                + "LEFT JOIN customers c "
                + "ON res.customer_id = c.customer_id "
                + "LEFT JOIN rooms r "
                + "ON res.room_id = r.room_id "
                + "WHERE res.reservation_id = ?";

        Connection connection =
                DBConnection.getInstance().getConnection();

        try (PreparedStatement pstm =
                     connection.prepareStatement(sql)) {

            pstm.setInt(1, reservationId);

            try (ResultSet rs = pstm.executeQuery()) {

                if (rs.next()) {

                    Reservation reservation = new Reservation();

                    reservation.setCustomerName(rs.getString("full_name"));
                    reservation.setRoomNumber(rs.getString("room_number"));
                    reservation.setCheckInDate(rs.getString("check_in_date"));
                    reservation.setCheckOutDate(rs.getString("check_out_date"));

                    return reservation;
                }
            }
        }

        return null;
    }


    // Get Payment Details for Invoice
    public Map<String, Object> getPaymentDetailsForInvoice(
            int billId) throws SQLException {

        String sql = "SELECT "
                + "COALESCE(SUM(amount), 0) AS paid_amount, "
                + "COALESCE(GROUP_CONCAT(DISTINCT payment_method "
                + "ORDER BY payment_method SEPARATOR ', '), "
                + "'Not Paid') AS payment_method "
                + "FROM payments "
                + "WHERE bill_id = ?";

        Connection connection =
                DBConnection.getInstance().getConnection();

        Map<String, Object> paymentDetails = new HashMap<>();

        try (PreparedStatement pstm =
                     connection.prepareStatement(sql)) {

            pstm.setInt(1, billId);

            try (ResultSet rs = pstm.executeQuery()) {

                if (rs.next()) {

                    paymentDetails.put(
                            "paidAmount",
                            rs.getBigDecimal("paid_amount")
                    );

                    paymentDetails.put(
                            "paymentMethod",
                            rs.getString("payment_method")
                    );
                }
            }
        }

        return paymentDetails;
    }

}