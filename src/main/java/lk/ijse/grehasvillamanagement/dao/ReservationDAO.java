package lk.ijse.grehasvillamanagement.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.ArrayList;
import java.util.List;

import lk.ijse.grehasvillamanagement.db.DBConnection;
import lk.ijse.grehasvillamanagement.model.Reservation;

public class ReservationDAO {

    // =====================================
    // GET TODAY'S ARRIVALS
    // =====================================

    public int getTodayArrivals() throws SQLException {

        String sql = "SELECT COUNT(*) FROM reservations "
                   + "WHERE check_in_date = CURDATE() "
                   + "AND status = 'CONFIRMED'";

        Connection connection =
                DBConnection.getInstance().getConnection();

        try (PreparedStatement pstm =
                     connection.prepareStatement(sql);
             ResultSet rs = pstm.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }
        }

        return 0;
    }


    // =====================================
    // GET TODAY'S CHECK-OUTS
    // =====================================

    public int getTodayCheckouts() throws SQLException {

        String sql = "SELECT COUNT(*) FROM reservations "
                   + "WHERE check_out_date = CURDATE() "
                   + "AND status = 'CONFIRMED'";

        Connection connection =
                DBConnection.getInstance().getConnection();

        try (PreparedStatement pstm =
                     connection.prepareStatement(sql);
             ResultSet rs = pstm.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }
        }

        return 0;
    }


    // =====================================
    // GET RECENT RESERVATIONS
    // =====================================

    public List<Reservation> getRecentReservations()
            throws SQLException {

        String sql = "SELECT c.full_name, "
                   + "r.room_number, "
                   + "res.check_in_date, "
                   + "res.status "
                   + "FROM reservations res "
                   + "JOIN customers c "
                   + "ON res.customer_id = c.customer_id "
                   + "JOIN rooms r "
                   + "ON res.room_id = r.room_id "
                   + "ORDER BY res.reservation_id DESC "
                   + "LIMIT 5";

        List<Reservation> reservationList =
                new ArrayList<>();

        Connection connection =
                DBConnection.getInstance().getConnection();

        try (PreparedStatement pstm =
                     connection.prepareStatement(sql);
             ResultSet rs = pstm.executeQuery()) {

            while (rs.next()) {

                Reservation reservation = new Reservation(
                        rs.getString("full_name"),
                        rs.getString("room_number"),
                        rs.getString("check_in_date"),
                        rs.getString("status")
                );

                reservationList.add(reservation);
            }
        }

        return reservationList;
    }


    // =====================================
    // SAVE RESERVATION
    // =====================================

    public boolean saveReservation(Reservation reservation)
            throws SQLException {

        String sql = "INSERT INTO reservations "
                   + "(customer_id, room_id, created_by, "
                   + "check_in_date, check_out_date, "
                   + "room_rate, status) "
                   + "VALUES (?, ?, NULL, ?, ?, ?, ?)";

        Connection connection =
                DBConnection.getInstance().getConnection();

        try (PreparedStatement pstm =
                     connection.prepareStatement(sql)) {

            pstm.setInt(1, reservation.getCustomerId());

            pstm.setInt(2, reservation.getRoomId());

            pstm.setString(3, reservation.getCheckInDate());

            pstm.setString(4, reservation.getCheckOutDate());

            pstm.setDouble(5, reservation.getRoomRate());

            pstm.setString(6, reservation.getStatus());

            return pstm.executeUpdate() > 0;
        }
    }


    // =====================================
    // GET ALL RESERVATIONS
    // =====================================

    public List<Reservation> getAllReservations()
            throws SQLException {

        String sql = "SELECT res.reservation_id, "
                   + "res.customer_id, "
                   + "res.room_id, "
                   + "res.created_by, "
                   + "c.full_name, "
                   + "r.room_number, "
                   + "res.check_in_date, "
                   + "res.check_out_date, "
                   + "res.room_rate, "
                   + "res.status "
                   + "FROM reservations res "
                   + "JOIN customers c "
                   + "ON res.customer_id = c.customer_id "
                   + "JOIN rooms r "
                   + "ON res.room_id = r.room_id "
                   + "ORDER BY res.reservation_id DESC";

        List<Reservation> list = new ArrayList<>();

        Connection connection =
                DBConnection.getInstance().getConnection();

        try (PreparedStatement pstm =
                     connection.prepareStatement(sql);
             ResultSet rs = pstm.executeQuery()) {

            while (rs.next()) {

                Reservation reservation = new Reservation();

                reservation.setReservationId(
                        rs.getInt("reservation_id")
                );

                reservation.setCustomerId(
                        rs.getInt("customer_id")
                );

                reservation.setRoomId(
                        rs.getInt("room_id")
                );

                reservation.setCreatedBy(
                        rs.getInt("created_by")
                );

                reservation.setCustomerName(
                        rs.getString("full_name")
                );

                reservation.setRoomNumber(
                        rs.getString("room_number")
                );

                reservation.setCheckInDate(
                        rs.getString("check_in_date")
                );

                reservation.setCheckOutDate(
                        rs.getString("check_out_date")
                );

                reservation.setRoomRate(
                        rs.getDouble("room_rate")
                );

                reservation.setStatus(
                        rs.getString("status")
                );

                list.add(reservation);
            }
        }

        return list;
    }


    // =====================================
    // CHECK ROOM AVAILABILITY
    // =====================================

    public boolean isRoomAvailable(
            int roomId,
            String checkIn,
            String checkOut) throws SQLException {

        String sql = "SELECT COUNT(*) FROM reservations "
                   + "WHERE room_id = ? "
                   + "AND COALESCE(status, '') <> 'CANCELLED' "
                   + "AND check_in_date < ? "
                   + "AND check_out_date > ?";

        Connection connection =
                DBConnection.getInstance().getConnection();

        try (PreparedStatement pstm =
                     connection.prepareStatement(sql)) {

            pstm.setInt(1, roomId);

            pstm.setString(2, checkOut);

            pstm.setString(3, checkIn);

            try (ResultSet rs = pstm.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt(1) == 0;
                }
            }
        }

        return false;
    }


    // =====================================
    // CHECK ROOM AVAILABILITY FOR UPDATE
    // =====================================

    public boolean isRoomAvailableForUpdate(
            int roomId,
            String checkIn,
            String checkOut,
            int reservationId) throws SQLException {

        String sql = "SELECT COUNT(*) FROM reservations "
                   + "WHERE room_id = ? "
                   + "AND COALESCE(status, '') <> 'CANCELLED' "
                   + "AND check_in_date < ? "
                   + "AND check_out_date > ? "
                   + "AND reservation_id <> ?";

        Connection connection =
                DBConnection.getInstance().getConnection();

        try (PreparedStatement pstm =
                     connection.prepareStatement(sql)) {

            pstm.setInt(1, roomId);

            pstm.setString(2, checkOut);

            pstm.setString(3, checkIn);

            pstm.setInt(4, reservationId);

            try (ResultSet rs = pstm.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt(1) == 0;
                }
            }
        }

        return false;
    }


    // =====================================
    // UPDATE RESERVATION
    // =====================================

    public boolean updateReservation(Reservation reservation)
            throws SQLException {

        String sql = "UPDATE reservations SET "
                   + "customer_id = ?, "
                   + "room_id = ?, "
                   + "check_in_date = ?, "
                   + "check_out_date = ?, "
                   + "room_rate = ?, "
                   + "status = ? "
                   + "WHERE reservation_id = ?";

        Connection connection =
                DBConnection.getInstance().getConnection();

        try (PreparedStatement pstm =
                     connection.prepareStatement(sql)) {

            pstm.setInt(1, reservation.getCustomerId());

            pstm.setInt(2, reservation.getRoomId());

            pstm.setString(3, reservation.getCheckInDate());

            pstm.setString(4, reservation.getCheckOutDate());

            pstm.setDouble(5, reservation.getRoomRate());

            pstm.setString(6, reservation.getStatus());

            pstm.setInt(7, reservation.getReservationId());

            return pstm.executeUpdate() > 0;
        }
    }


    // =====================================
    // CANCEL RESERVATION (SOFT DELETE)
    // =====================================

    public boolean deleteReservation(int reservationId)
            throws SQLException {

        String sql = "UPDATE reservations "
                   + "SET status = 'CANCELLED' "
                   + "WHERE reservation_id = ? "
                   + "AND status <> 'CANCELLED'";

        Connection connection =
                DBConnection.getInstance().getConnection();

        try (PreparedStatement pstm =
                     connection.prepareStatement(sql)) {

            pstm.setInt(1, reservationId);

            return pstm.executeUpdate() > 0;
        }
    }
}