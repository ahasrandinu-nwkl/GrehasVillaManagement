package lk.ijse.grehasvillamanagement.model;

public class Room {

    private int roomId;
    private String roomNumber;
    private int categoryId;
    private String categoryName;
    private double baseRate;
    private String status;

    public Room() {
    }

    public Room(int roomId, String roomNumber, int categoryId,
                String categoryName, double baseRate, String status) {
        this.roomId = roomId;
        this.roomNumber = roomNumber;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.baseRate = baseRate;
        this.status = status;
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

    public int getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public double getBaseRate() {
        return baseRate;
    }

    public void setBaseRate(double baseRate) {
        this.baseRate = baseRate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}