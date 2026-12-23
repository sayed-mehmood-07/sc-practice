package model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class Payment {
    private int paymentId;
    private int orderId;
    private Timestamp paymentDate;
    private BigDecimal amount;
    private String paymentMethod;
    private String paymentStatus;
    private String transactionId;
    private String notes;

    public Payment() {}

    public Payment(int paymentId, int orderId, Timestamp paymentDate, BigDecimal amount,
                   String paymentMethod, String paymentStatus, String transactionId, String notes) {
        this.paymentId = paymentId;
        this.orderId = orderId;
        this.paymentDate = paymentDate;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
        this.paymentStatus = paymentStatus;
        this.transactionId = transactionId;
        this.notes = notes;
    }

    public Payment(int orderId, BigDecimal amount, String paymentMethod, String paymentStatus,
                   String transactionId, String notes) {
        this.orderId = orderId;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
        this.paymentStatus = paymentStatus;
        this.transactionId = transactionId;
        this.notes = notes;
    }

    public int getPaymentId() { return paymentId; }
    public void setPaymentId(int paymentId) { this.paymentId = paymentId; }

    public int getOrderId() { return orderId; }
    public void setOrderId(int orderId) { this.orderId = orderId; }

    public Timestamp getPaymentDate() { return paymentDate; }
    public void setPaymentDate(Timestamp paymentDate) { this.paymentDate = paymentDate; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }

    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public String getMethod() { return paymentMethod; }
    public void setMethod(String value) { paymentMethod = value; }
    public String getStatus() { return paymentStatus; }
    public void setStatus(String value) { paymentStatus = value; }
    public String getDate() { return paymentDate == null ? "" : paymentDate.toString(); }
    public void setDate(String value) { try { paymentDate = value != null && value.length() == 10 ? Timestamp.valueOf(value + " 00:00:00") : Timestamp.valueOf(value); } catch (Exception ignored) { paymentDate = new Timestamp(System.currentTimeMillis()); } }
    public void setAmount(String value) { amount = new BigDecimal(value); }

    @Override
    public String toString() {
        return "Payment{" +
                "paymentId=" + paymentId +
                ", orderId=" + orderId +
                ", paymentDate=" + paymentDate +
                ", amount=" + amount +
                ", paymentMethod='" + paymentMethod + '\'' +
                ", paymentStatus='" + paymentStatus + '\'' +
                ", transactionId='" + transactionId + '\'' +
                ", notes='" + notes + '\'' +
                '}';
    }
}