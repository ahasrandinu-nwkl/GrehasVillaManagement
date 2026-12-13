package lk.ijse.grehasvillamanagement.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Bill {

    private int billId;
    private Integer reservationId;
    private Integer orderId;

    private BigDecimal subTotal;
    private BigDecimal tax;
    private BigDecimal serviceCharge;
    private BigDecimal discount;
    private BigDecimal finalAmount;

    private LocalDateTime billDate;
    private String status;

    public Bill() {
    }

    public Bill(int billId, Integer reservationId,
                Integer orderId, BigDecimal subTotal,
                BigDecimal tax, BigDecimal serviceCharge,
                BigDecimal discount, BigDecimal finalAmount,
                LocalDateTime billDate, String status) {

        this.billId = billId;
        this.reservationId = reservationId;
        this.orderId = orderId;
        this.subTotal = subTotal;
        this.tax = tax;
        this.serviceCharge = serviceCharge;
        this.discount = discount;
        this.finalAmount = finalAmount;
        this.billDate = billDate;
        this.status = status;
    }

    public int getBillId() {
        return billId;
    }

    public void setBillId(int billId) {
        this.billId = billId;
    }

    public Integer getReservationId() {
        return reservationId;
    }

    public void setReservationId(Integer reservationId) {
        this.reservationId = reservationId;
    }

    public Integer getOrderId() {
        return orderId;
    }

    public void setOrderId(Integer orderId) {
        this.orderId = orderId;
    }

    public BigDecimal getSubTotal() {
        return subTotal;
    }

    public void setSubTotal(BigDecimal subTotal) {
        this.subTotal = subTotal;
    }

    public BigDecimal getTax() {
        return tax;
    }

    public void setTax(BigDecimal tax) {
        this.tax = tax;
    }

    public BigDecimal getServiceCharge() {
        return serviceCharge;
    }

    public void setServiceCharge(BigDecimal serviceCharge) {
        this.serviceCharge = serviceCharge;
    }

    public BigDecimal getDiscount() {
        return discount;
    }

    public void setDiscount(BigDecimal discount) {
        this.discount = discount;
    }

    public BigDecimal getFinalAmount() {
        return finalAmount;
    }

    public void setFinalAmount(BigDecimal finalAmount) {
        this.finalAmount = finalAmount;
    }

    public LocalDateTime getBillDate() {
        return billDate;
    }

    public void setBillDate(LocalDateTime billDate) {
        this.billDate = billDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}