package lk.ijse.grehasvillamanagement.model;

import java.time.LocalDateTime;

public class RestaurantOrder {

    private int orderId;
    private int customerId;
    private int reservationId;
    private String tableNo;
    private LocalDateTime orderDate;
    private String status;

    public RestaurantOrder() {
    }

    public RestaurantOrder(int orderId, int customerId, int reservationId,
                           String tableNo, LocalDateTime orderDate, String status) {
        this.orderId = orderId;
        this.customerId = customerId;
        this.reservationId = reservationId;
        this.tableNo = tableNo;
        this.orderDate = orderDate;
        this.status = status;
    }

    public int getOrderId() {
        return orderId;
    }

    public void setOrderId(int orderId) {
        this.orderId = orderId;
    }

    public int getCustomerId() {
        return customerId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public int getReservationId() {
        return reservationId;
    }

    public void setReservationId(int reservationId) {
        this.reservationId = reservationId;
    }

    public String getTableNo() {
        return tableNo;
    }

    public void setTableNo(String tableNo) {
        this.tableNo = tableNo;
    }

    public LocalDateTime getOrderDate() {
        return orderDate;
    }

    public void setOrderDate(LocalDateTime orderDate) {
        this.orderDate = orderDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}