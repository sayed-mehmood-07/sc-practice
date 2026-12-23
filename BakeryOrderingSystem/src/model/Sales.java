package model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class Sales {
    private int saleId;
    private int orderId;
    private int customerId;
    private int staffId;
    private Timestamp saleDate;
    private BigDecimal totalAmount;
    private String paymentStatus;

    public Sales() {}

    public Sales(int saleId, int orderId, int customerId, int staffId, Timestamp saleDate,
                 BigDecimal totalAmount, String paymentStatus) {
        this.saleId = saleId;
        this.orderId = orderId;
        this.customerId = customerId;
        this.staffId = staffId;
        this.saleDate = saleDate;
        this.totalAmount = totalAmount;
        this.paymentStatus = paymentStatus;
    }

    public Sales(int orderId, int customerId, int staffId, BigDecimal totalAmount, String paymentStatus) {
        this.orderId = orderId;
        this.customerId = customerId;
        this.staffId = staffId;
        this.totalAmount = totalAmount;
        this.paymentStatus = paymentStatus;
    }

    public int getSaleId() { return saleId; }
    public void setSaleId(int saleId) { this.saleId = saleId; }

    public int getOrderId() { return orderId; }
    public void setOrderId(int orderId) { this.orderId = orderId; }

    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }

    public int getStaffId() { return staffId; }
    public void setStaffId(int staffId) { this.staffId = staffId; }

    public Timestamp getSaleDate() { return saleDate; }
    public void setSaleDate(Timestamp saleDate) { this.saleDate = saleDate; }

    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }

    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }

    @Override
    public String toString() {
        return "Sales{" +
                "saleId=" + saleId +
                ", orderId=" + orderId +
                ", customerId=" + customerId +
                ", staffId=" + staffId +
                ", saleDate=" + saleDate +
                ", totalAmount=" + totalAmount +
                ", paymentStatus='" + paymentStatus + '\'' +
                '}';
    }
}