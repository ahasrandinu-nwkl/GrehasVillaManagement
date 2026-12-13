package lk.ijse.grehasvillamanagement.model;

public class RoomGuest {

    private int reservationId;
    private int customerId;
    private int roomId;
    private String roomNumber;
    private String guestName;

    public RoomGuest() {
    }

    public RoomGuest(int reservationId, int customerId, int roomId,
                     String roomNumber, String guestName) {
        this.reservationId = reservationId;
        this.customerId = customerId;
        this.roomId = roomId;
        this.roomNumber = roomNumber;
        this.guestName = guestName;
    }

    public int getReservationId() {
        return reservationId;
    }

    public void setReservationId(int reservationId) {
        this.reservationId = reservationId;
    }

    public int getCustomerId() {
        return customerId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public int getRoomId() {
        return roomId;
    }

    public void setRoomId(int roomId) {
        this.roomId = roomId;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public void setRoomNumber(String roomNumber) {
        this.roomNumber = roomNumber;
    }

    public String getGuestName() {
        return guestName;
    }

    public void setGuestName(String guestName) {
        this.guestName = guestName;
    }

    @Override
    public String toString() {
        return roomNumber + " - " + guestName;
    }
}