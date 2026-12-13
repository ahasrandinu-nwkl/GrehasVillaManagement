package lk.ijse.grehasvillamanagement.model;

public class Reservation {

    private int reservationId;
    private int customerId;
    private int roomId;
    private int createdBy;

    private String customerName;
    private String roomNumber;

    private String checkInDate;
    private String checkOutDate;

    private String status;

    private double roomRate;


    // =====================================
    // DEFAULT CONSTRUCTOR
    // =====================================

    public Reservation() {
    }


    // =====================================
    // CONSTRUCTOR FOR RECENT RESERVATIONS
    // =====================================

    public Reservation(
            String customerName,
            String roomNumber,
            String checkInDate,
            String status) {

        this.customerName = customerName;
        this.roomNumber = roomNumber;
        this.checkInDate = checkInDate;
        this.status = status;
    }


    // =====================================
    // RESERVATION ID
    // =====================================

    public int getReservationId() {
        return reservationId;
    }

    public void setReservationId(int reservationId) {
        this.reservationId = reservationId;
    }


    // =====================================
    // CUSTOMER ID
    // =====================================

    public int getCustomerId() {
        return customerId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }


    // =====================================
    // ROOM ID
    // =====================================

    public int getRoomId() {
        return roomId;
    }

    public void setRoomId(int roomId) {
        this.roomId = roomId;
    }


    // =====================================
    // CREATED BY
    // =====================================

    public int getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(int createdBy) {
        this.createdBy = createdBy;
    }


    // =====================================
    // CUSTOMER NAME
    // =====================================

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }


    // =====================================
    // ROOM NUMBER
    // =====================================

    public String getRoomNumber() {
        return roomNumber;
    }

    public void setRoomNumber(String roomNumber) {
        this.roomNumber = roomNumber;
    }


    // =====================================
    // CHECK-IN DATE
    // =====================================

    public String getCheckInDate() {
        return checkInDate;
    }

    public void setCheckInDate(String checkInDate) {
        this.checkInDate = checkInDate;
    }


    // =====================================
    // CHECK-OUT DATE
    // =====================================

    public String getCheckOutDate() {
        return checkOutDate;
    }

    public void setCheckOutDate(String checkOutDate) {
        this.checkOutDate = checkOutDate;
    }


    // =====================================
    // ROOM RATE
    // =====================================

    public double getRoomRate() {
        return roomRate;
    }

    public void setRoomRate(double roomRate) {
        this.roomRate = roomRate;
    }


    // =====================================
    // STATUS
    // =====================================

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}