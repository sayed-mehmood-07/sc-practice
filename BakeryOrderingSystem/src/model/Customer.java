package model;

import java.sql.Timestamp;

public class Customer {
    private int customerId;
    private String customerName;
    private String phone;
    private String address;
    private String email;
    private Timestamp createdAt;
    private Timestamp updatedAt;
    private boolean isActive = true;
    private int loyaltyPoints;

    public Customer() {}

    public Customer(int customerId, String customerName, String phone, String address, String email, Timestamp createdAt) {
        this.customerId = customerId;
        this.customerName = customerName;
        this.phone = phone;
        this.address = address;
        this.email = email;
        this.createdAt = createdAt;
    }

    public Customer(String customerName, String phone, String address, String email) {
        this.customerName = customerName;
        this.phone = phone;
        this.address = address;
        this.email = email;
    }

    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public String getName() { return customerName; }
    public void setName(String name) { this.customerName = name; }
    public String getFullName() { return customerName; }
    public void setFullName(String name) { this.customerName = name; }
    public boolean getIsActive() { return isActive; }
    public boolean isActive() { return isActive; }
    public void setIsActive(boolean active) { this.isActive = active; }
    public int getLoyaltyPoints() { return loyaltyPoints; }
    public void setLoyaltyPoints(int points) { this.loyaltyPoints = points; }
    public Timestamp getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Timestamp value) { this.updatedAt = value; }
    public String getCreatedDate() { return createdAt == null ? "" : createdAt.toString(); }

    @Override
    public String toString() {
        return "Customer{" +
                "customerId=" + customerId +
                ", customerName='" + customerName + '\'' +
                ", phone='" + phone + '\'' +
                ", address='" + address + '\'' +
                ", email='" + email + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}