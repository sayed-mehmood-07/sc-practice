package model;

import java.sql.Timestamp;

public class Delivery {
    private int deliveryId;
    private int orderId;
    private int customerId;
    private String deliveryAddress;
    private String phoneNumber;
    private String deliveryDetails;
    private String deliveryStatus;
    private Timestamp deliveryDate;
    private Integer assignedStaffId;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    public Delivery() {}

    public Delivery(int deliveryId, int orderId, int customerId, String deliveryAddress,
                    String phoneNumber, String deliveryDetails, String deliveryStatus,
                    Timestamp deliveryDate, Integer assignedStaffId, Timestamp createdAt, Timestamp updatedAt) {
        this.deliveryId = deliveryId;
        this.orderId = orderId;
        this.customerId = customerId;
        this.deliveryAddress = deliveryAddress;
        this.phoneNumber = phoneNumber;
        this.deliveryDetails = deliveryDetails;
        this.deliveryStatus = deliveryStatus;
        this.deliveryDate = deliveryDate;
        this.assignedStaffId = assignedStaffId;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Delivery(int orderId, int customerId, String deliveryAddress, String phoneNumber,
                    String deliveryDetails, String deliveryStatus, Timestamp deliveryDate, Integer assignedStaffId) {
        this.orderId = orderId;
        this.customerId = customerId;
        this.deliveryAddress = deliveryAddress;
        this.phoneNumber = phoneNumber;
        this.deliveryDetails = deliveryDetails;
        this.deliveryStatus = deliveryStatus;
        this.deliveryDate = deliveryDate;
        this.assignedStaffId = assignedStaffId;
    }

    public int getDeliveryId() { return deliveryId; }
    public void setDeliveryId(int deliveryId) { this.deliveryId = deliveryId; }

    public int getOrderId() { return orderId; }
    public void setOrderId(int orderId) { this.orderId = orderId; }

    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }

    public String getDeliveryAddress() { return deliveryAddress; }
    public void setDeliveryAddress(String deliveryAddress) { this.deliveryAddress = deliveryAddress; }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    public String getDeliveryDetails() { return deliveryDetails; }
    public void setDeliveryDetails(String deliveryDetails) { this.deliveryDetails = deliveryDetails; }

    public String getDeliveryStatus() { return deliveryStatus; }
    public void setDeliveryStatus(String deliveryStatus) { this.deliveryStatus = deliveryStatus; }

    public Timestamp getDeliveryDate() { return deliveryDate; }
    public void setDeliveryDate(Timestamp deliveryDate) { this.deliveryDate = deliveryDate; }

    public Integer getAssignedStaffId() { return assignedStaffId; }
    public void setAssignedStaffId(Integer assignedStaffId) { this.assignedStaffId = assignedStaffId; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public Timestamp getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }

    public int getStaffId() { return assignedStaffId == null ? 0 : assignedStaffId; }
    public void setStaffId(int value) { assignedStaffId = value; }
    public String getNotes() { return deliveryDetails; }
    public void setNotes(String value) { deliveryDetails = value; }
    public String getCreatedDate() { return createdAt == null ? "" : createdAt.toString(); }

    @Override
    public String toString() {
        return "Delivery{" +
                "deliveryId=" + deliveryId +
                ", orderId=" + orderId +
                ", customerId=" + customerId +
                ", deliveryAddress='" + deliveryAddress + '\'' +
                ", phoneNumber='" + phoneNumber + '\'' +
                ", deliveryDetails='" + deliveryDetails + '\'' +
                ", deliveryStatus='" + deliveryStatus + '\'' +
                ", deliveryDate=" + deliveryDate +
                ", assignedStaffId=" + assignedStaffId +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}