package lk.ijse.grehasvillamanagement.dao;

import lk.ijse.grehasvillamanagement.db.DBConnection;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.time.LocalDate;

public class ReportDAO {

    // ==========================================
    // 1. SUMMARY CARD METHODS
    // ==========================================

    // Get Total Revenue
    public BigDecimal getTotalRevenue() throws SQLException {

        String sql = "SELECT COALESCE(SUM(final_amount), 0) FROM bills";

        try (Connection connection = DBConnection.getInstance().getConnection();
             PreparedStatement pstm = connection.prepareStatement(sql);
             ResultSet rs = pstm.executeQuery()) {

            if (rs.next()) {
                return rs.getBigDecimal(1);
            }
        }

        return BigDecimal.ZERO;
    }

    // Get Total Reservations
    public int getTotalReservations() throws SQLException {

        String sql = "SELECT COUNT(*) FROM reservations";

        try (Connection connection = DBConnection.getInstance().getConnection();
             PreparedStatement pstm = connection.prepareStatement(sql);
             ResultSet rs = pstm.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }
        }

        return 0;
    }

    // Get Total Payments
    public BigDecimal getTotalPayments() throws SQLException {

        String sql = "SELECT COALESCE(SUM(amount), 0) FROM payments";

        try (Connection connection = DBConnection.getInstance().getConnection();
             PreparedStatement pstm = connection.prepareStatement(sql);
             ResultSet rs = pstm.executeQuery()) {

            if (rs.next()) {
                return rs.getBigDecimal(1);
            }
        }

        return BigDecimal.ZERO;
    }


    // ==========================================
    // 2. DAILY REVENUE REPORT
    // ==========================================

    // Get Revenue for Selected Date
    public BigDecimal getDailyRevenue(LocalDate date)
            throws SQLException {

        String sql = "SELECT COALESCE(SUM(final_amount), 0) " +
                     "FROM bills " +
                     "WHERE bill_date >= ? " +
                     "AND bill_date < DATE_ADD(?, INTERVAL 1 DAY)";

        try (Connection connection = DBConnection.getInstance().getConnection();
             PreparedStatement pstm = connection.prepareStatement(sql)) {

            pstm.setDate(1, Date.valueOf(date));
            pstm.setDate(2, Date.valueOf(date));

            try (ResultSet rs = pstm.executeQuery()) {
                if (rs.next()) {
                    return rs.getBigDecimal(1);
                }
            }
        }

        return BigDecimal.ZERO;
    }

    // Get Payments for Selected Date
    public BigDecimal getDailyPayments(LocalDate date)
            throws SQLException {

        String sql = "SELECT COALESCE(SUM(amount), 0) " +
                     "FROM payments " +
                     "WHERE payment_date >= ? " +
                     "AND payment_date < DATE_ADD(?, INTERVAL 1 DAY)";

        try (Connection connection = DBConnection.getInstance().getConnection();
             PreparedStatement pstm = connection.prepareStatement(sql)) {

            pstm.setDate(1, Date.valueOf(date));
            pstm.setDate(2, Date.valueOf(date));

            try (ResultSet rs = pstm.executeQuery()) {
                if (rs.next()) {
                    return rs.getBigDecimal(1);
                }
            }
        }

        return BigDecimal.ZERO;
    }

    // Get Bills for Selected Date
    public List<Map<String, Object>> getDailyBills(LocalDate date)
            throws SQLException {

        List<Map<String, Object>> billList = new ArrayList<>();

        String sql = "SELECT bill_id, bill_date, final_amount, status " +
                     "FROM bills " +
                     "WHERE bill_date >= ? " +
                     "AND bill_date < DATE_ADD(?, INTERVAL 1 DAY) " +
                     "ORDER BY bill_date DESC";

        try (Connection connection = DBConnection.getInstance().getConnection();
             PreparedStatement pstm = connection.prepareStatement(sql)) {

            pstm.setDate(1, Date.valueOf(date));
            pstm.setDate(2, Date.valueOf(date));

            try (ResultSet rs = pstm.executeQuery()) {

                while (rs.next()) {

                    Map<String, Object> bill = new LinkedHashMap<>();

                    bill.put("billId", rs.getInt("bill_id"));
                    bill.put("billDate", rs.getTimestamp("bill_date"));
                    bill.put("finalAmount", rs.getBigDecimal("final_amount"));
                    bill.put("status", rs.getString("status"));

                    billList.add(bill);
                }
            }
        }

        return billList;
    }


    // ==========================================
    // 3. RESERVATION REPORT
    // ==========================================

    public List<Map<String, Object>> getReservationReport()
            throws SQLException {

        List<Map<String, Object>> reservationList = new ArrayList<>();

        String sql = "SELECT r.reservation_id, c.full_name, " +
                     "rm.room_number, r.check_in_date, " +
                     "r.check_out_date, r.room_rate, r.status " +
                     "FROM reservations r " +
                     "LEFT JOIN customers c ON r.customer_id = c.customer_id " +
                     "LEFT JOIN rooms rm ON r.room_id = rm.room_id " +
                     "ORDER BY r.reservation_id DESC";

        try (Connection connection = DBConnection.getInstance().getConnection();
             PreparedStatement pstm = connection.prepareStatement(sql);
             ResultSet rs = pstm.executeQuery()) {

            while (rs.next()) {

                Map<String, Object> reservation = new LinkedHashMap<>();

                reservation.put("reservationId", rs.getInt("reservation_id"));
                reservation.put("customerName", rs.getString("full_name"));
                reservation.put("roomNumber", rs.getString("room_number"));
                reservation.put("checkIn", rs.getDate("check_in_date"));
                reservation.put("checkOut", rs.getDate("check_out_date"));
                reservation.put("roomRate", rs.getBigDecimal("room_rate"));
                reservation.put("status", rs.getString("status"));

                reservationList.add(reservation);
            }
        }

        return reservationList;
    }


    // ==========================================
    // 4. ROOM OCCUPANCY REPORT
    // ==========================================

    // Get Room Occupancy Summary
    public Map<String, Object> getRoomOccupancySummary()
            throws SQLException {

        Map<String, Object> summary = new LinkedHashMap<>();

        String sql = "SELECT COUNT(*) AS total_rooms, " +
                     "COALESCE(SUM(CASE WHEN UPPER(status) = 'OCCUPIED' " +
                     "THEN 1 ELSE 0 END), 0) AS occupied_rooms, " +
                     "COALESCE(SUM(CASE WHEN UPPER(status) = 'AVAILABLE' " +
                     "THEN 1 ELSE 0 END), 0) AS available_rooms " +
                     "FROM rooms";

        try (Connection connection = DBConnection.getInstance().getConnection();
             PreparedStatement pstm = connection.prepareStatement(sql);
             ResultSet rs = pstm.executeQuery()) {

            if (rs.next()) {

                int total = rs.getInt("total_rooms");
                int occupied = rs.getInt("occupied_rooms");
                int available = rs.getInt("available_rooms");

                BigDecimal percentage = BigDecimal.ZERO;

                if (total > 0) {
                    percentage = BigDecimal.valueOf(occupied)
                            .multiply(BigDecimal.valueOf(100))
                            .divide(BigDecimal.valueOf(total), 2,
                                    RoundingMode.HALF_UP);
                }

                summary.put("totalRooms", total);
                summary.put("occupiedRooms", occupied);
                summary.put("availableRooms", available);
                summary.put("occupancyPercentage", percentage);
            }
        }

        return summary;
    }

    // Get Room Occupancy Details
    public List<Map<String, Object>> getRoomOccupancyDetails()
            throws SQLException {

        List<Map<String, Object>> roomList = new ArrayList<>();

        String sql = "SELECT rm.room_id, rm.room_number, " +
                     "rc.category_name, rm.status " +
                     "FROM rooms rm " +
                     "LEFT JOIN room_categories rc " +
                     "ON rm.category_id = rc.category_id " +
                     "ORDER BY rm.room_number";

        try (Connection connection = DBConnection.getInstance().getConnection();
             PreparedStatement pstm = connection.prepareStatement(sql);
             ResultSet rs = pstm.executeQuery()) {

            while (rs.next()) {

                Map<String, Object> room = new LinkedHashMap<>();

                room.put("roomId", rs.getInt("room_id"));
                room.put("roomNumber", rs.getString("room_number"));
                room.put("categoryName", rs.getString("category_name"));
                room.put("status", rs.getString("status"));

                roomList.add(room);
            }
        }

        return roomList;
    }


    // ==========================================
    // 5. PAYMENT REPORT
    // ==========================================

    public List<Map<String, Object>> getPaymentReport()
            throws SQLException {

        List<Map<String, Object>> paymentList = new ArrayList<>();

        String sql = "SELECT p.payment_id, p.bill_id, " +
                     "c.full_name, p.amount, p.payment_method, " +
                     "p.payment_type, p.payment_date, b.status AS bill_status " +
                     "FROM payments p " +
                     "LEFT JOIN bills b ON p.bill_id = b.bill_id " +
                     "LEFT JOIN reservations r ON b.reservation_id = r.reservation_id " +
                     "LEFT JOIN customers c ON r.customer_id = c.customer_id " +
                     "ORDER BY p.payment_date DESC";

        try (Connection connection = DBConnection.getInstance().getConnection();
             PreparedStatement pstm = connection.prepareStatement(sql);
             ResultSet rs = pstm.executeQuery()) {

            while (rs.next()) {

                Map<String, Object> payment = new LinkedHashMap<>();

                payment.put("paymentId", rs.getInt("payment_id"));
                payment.put("billId", rs.getObject("bill_id"));
                payment.put("customerName", rs.getString("full_name"));
                payment.put("amount", rs.getBigDecimal("amount"));
                payment.put("paymentMethod", rs.getString("payment_method"));
                payment.put("paymentType", rs.getString("payment_type"));
                payment.put("paymentDate", rs.getTimestamp("payment_date"));
                payment.put("billStatus", rs.getString("bill_status"));

                paymentList.add(payment);
            }
        }

        return paymentList;
    }


    // ==========================================
    // 6. INVENTORY REPORT
    // ==========================================

    public List<Map<String, Object>> getInventoryReport()
            throws SQLException {

        List<Map<String, Object>> inventoryList = new ArrayList<>();

        String sql = "SELECT stock_id, item_name, stock_category, " +
                     "quantity, unit, reorder_level, " +
                     "CASE WHEN quantity <= reorder_level " +
                     "THEN 'LOW STOCK' ELSE 'AVAILABLE' END AS stock_status " +
                     "FROM inventory_stock " +
                     "ORDER BY item_name";

        try (Connection connection = DBConnection.getInstance().getConnection();
             PreparedStatement pstm = connection.prepareStatement(sql);
             ResultSet rs = pstm.executeQuery()) {

            while (rs.next()) {

                Map<String, Object> item = new LinkedHashMap<>();

                item.put("stockId", rs.getInt("stock_id"));
                item.put("itemName", rs.getString("item_name"));
                item.put("category", rs.getString("stock_category"));
                item.put("quantity", rs.getBigDecimal("quantity"));
                item.put("unit", rs.getString("unit"));
                item.put("reorderLevel", rs.getBigDecimal("reorder_level"));
                item.put("stockStatus", rs.getString("stock_status"));

                inventoryList.add(item);
            }
        }

        return inventoryList;
    }
}