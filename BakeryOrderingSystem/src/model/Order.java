package model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class Order {
    private int orderId;
    private int customerId;
    private Integer staffId;
    private Timestamp orderDate;
    private BigDecimal totalAmount;
    private String orderStatus;
    private Integer assignedSalesmanId;
    private String notes;
    private java.util.List<OrderItem> orderItems = new java.util.ArrayList<>();
    private String customerName;

    public Order() {}

    public Order(int orderId, int customerId, Integer staffId, Timestamp orderDate, BigDecimal totalAmount,
                 String orderStatus, Integer assignedSalesmanId, String notes) {
        this.orderId = orderId;
        this.customerId = customerId;
        this.staffId = staffId;
        this.orderDate = orderDate;
        this.totalAmount = totalAmount;
        this.orderStatus = orderStatus;
        this.assignedSalesmanId = assignedSalesmanId;
        this.notes = notes;
    }

    public Order(int customerId, BigDecimal totalAmount, String orderStatus, Integer staffId, Integer assignedSalesmanId, String notes) {
        this.customerId = customerId;
        this.staffId = staffId;
        this.totalAmount = totalAmount;
        this.orderStatus = orderStatus;
        this.assignedSalesmanId = assignedSalesmanId;
        this.notes = notes;
    }

    public int getOrderId() { return orderId; }
    public void setOrderId(int orderId) { this.orderId = orderId; }

    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }

    public Integer getStaffId() { return staffId; }
    public void setStaffId(Integer staffId) { this.staffId = staffId; }

    public Timestamp getOrderDate() { return orderDate; }
    public void setOrderDate(Timestamp orderDate) { this.orderDate = orderDate; }

    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }

    public String getOrderStatus() { return orderStatus; }
    public void setOrderStatus(String orderStatus) { this.orderStatus = orderStatus; }

    public Integer getAssignedSalesmanId() { return assignedSalesmanId; }
    public void setAssignedSalesmanId(Integer assignedSalesmanId) { this.assignedSalesmanId = assignedSalesmanId; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public void setItems(java.util.List<OrderItem> items) { this.orderItems = items; }
    public void setOrderItems(java.util.List<OrderItem> items) { this.orderItems = items; }
    public java.util.List<OrderItem> getOrderItems() { return orderItems; }
    public String getCustomerName() { return customerName == null ? "" : customerName; }
    public void setCustomerName(String value) { customerName = value; }

    @Override
    public String toString() {
        return "Order{" +
                "orderId=" + orderId +
                ", customerId=" + customerId +
                ", staffId=" + staffId +
                ", orderDate=" + orderDate +
                ", totalAmount=" + totalAmount +
                ", orderStatus='" + orderStatus + '\'' +
                ", assignedSalesmanId=" + assignedSalesmanId +
                ", notes='" + notes + '\'' +
                '}';
    }
}