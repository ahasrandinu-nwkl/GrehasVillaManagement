package lk.ijse.grehasvillamanagement.service;

import java.sql.SQLException;
import java.util.List;

import lk.ijse.grehasvillamanagement.dao.ReservationDAO;
import lk.ijse.grehasvillamanagement.model.Reservation;

public class ReservationService {

    private final ReservationDAO reservationDAO =
            new ReservationDAO();


    // =====================================
    // GET TODAY'S ARRIVALS
    // =====================================

    public int getTodayArrivals() throws SQLException {

        return reservationDAO.getTodayArrivals();
    }


    // =====================================
    // GET TODAY'S CHECK-OUTS
    // =====================================

    public int getTodayCheckouts() throws SQLException {

        return reservationDAO.getTodayCheckouts();
    }


    // =====================================
    // GET RECENT RESERVATIONS
    // =====================================

    public List<Reservation> getRecentReservations()
            throws SQLException {

        return reservationDAO.getRecentReservations();
    }


    // =====================================
    // SAVE RESERVATION
    // =====================================

    public boolean saveReservation(Reservation reservation)
            throws SQLException {

        return reservationDAO.saveReservation(reservation);
    }


    // =====================================
    // GET ALL RESERVATIONS
    // =====================================

    public List<Reservation> getAllReservations()
            throws SQLException {

        return reservationDAO.getAllReservations();
    }


    // =====================================
    // CHECK ROOM AVAILABILITY
    // =====================================

    public boolean isRoomAvailable(
            int roomId,
            String checkIn,
            String checkOut) throws SQLException {

        return reservationDAO.isRoomAvailable(
                roomId,
                checkIn,
                checkOut
        );
    }


    // =====================================
    // CHECK AVAILABILITY FOR UPDATE
    // =====================================

    public boolean isRoomAvailableForUpdate(
            int roomId,
            String checkIn,
            String checkOut,
            int reservationId) throws SQLException {

        return reservationDAO.isRoomAvailableForUpdate(
                roomId,
                checkIn,
                checkOut,
                reservationId
        );
    }


    // =====================================
    // UPDATE RESERVATION
    // =====================================

    public boolean updateReservation(Reservation reservation)
            throws SQLException {

        return reservationDAO.updateReservation(reservation);
    }


    // =====================================
    // CANCEL RESERVATION
    // =====================================

    public boolean deleteReservation(int reservationId)
            throws SQLException {

        return reservationDAO.deleteReservation(reservationId);
    }
}