package data;

import model.Payment;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PaymentDAO {
    public Payment findById(int paymentId) {
        if (paymentId <= 0) {
            return null;
        }
        String sql = "SELECT * FROM payment WHERE payment_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, paymentId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<Payment> findByOrderId(int orderId) {
        if (orderId <= 0) {
            return new ArrayList<>();
        }
        String sql = "SELECT * FROM payment WHERE order_id = ? ORDER BY payment_date DESC";
        List<Payment> paymentList = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, orderId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    paymentList.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return paymentList;
    }

    public List<Payment> findAll() {
        String sql = "SELECT * FROM payment ORDER BY payment_date DESC";
        List<Payment> paymentList = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                paymentList.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return paymentList;
    }

    public boolean insert(Payment payment) {
        if (!isValidForWrite(payment, false)) {
            return false;
        }
        String sql = "INSERT INTO payment (order_id, payment_date, amount, payment_method, payment_status, transaction_id, notes) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, payment.getOrderId());
            stmt.setTimestamp(2, payment.getPaymentDate() != null
                    ? payment.getPaymentDate()
                    : new Timestamp(System.currentTimeMillis()));
            stmt.setBigDecimal(3, payment.getAmount());
            stmt.setString(4, payment.getPaymentMethod());
            stmt.setString(5, payment.getPaymentStatus());
            stmt.setString(6, payment.getTransactionId());
            stmt.setString(7, payment.getNotes());
            int affected = stmt.executeUpdate();
            if (affected > 0) {
                try (ResultSet keys = stmt.getGeneratedKeys()) {
                    if (keys.next()) {
                        payment.setPaymentId(keys.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean update(Payment payment) {
        if (!isValidForWrite(payment, true)) {
            return false;
        }
        String sql = "UPDATE payment SET order_id = ?, payment_date = ?, amount = ?, payment_method = ?, payment_status = ?, transaction_id = ?, notes = ? WHERE payment_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, payment.getOrderId());
            stmt.setTimestamp(2, payment.getPaymentDate() != null
                    ? payment.getPaymentDate()
                    : new Timestamp(System.currentTimeMillis()));
            stmt.setBigDecimal(3, payment.getAmount());
            stmt.setString(4, payment.getPaymentMethod());
            stmt.setString(5, payment.getPaymentStatus());
            stmt.setString(6, payment.getTransactionId());
            stmt.setString(7, payment.getNotes());
            stmt.setInt(8, payment.getPaymentId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean delete(int paymentId) {
        if (paymentId <= 0) {
            return false;
        }
        String sql = "DELETE FROM payment WHERE payment_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, paymentId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private Payment mapRow(ResultSet rs) throws SQLException {
        Payment payment = new Payment();
        payment.setPaymentId(rs.getInt("payment_id"));
        payment.setOrderId(rs.getInt("order_id"));
        payment.setPaymentDate(rs.getTimestamp("payment_date"));
        payment.setAmount(rs.getBigDecimal("amount"));
        payment.setPaymentMethod(rs.getString("payment_method"));
        payment.setPaymentStatus(rs.getString("payment_status"));
        payment.setTransactionId(rs.getString("transaction_id"));
        payment.setNotes(rs.getString("notes"));
        return payment;
    }

    private boolean isValidForWrite(Payment payment, boolean requirePaymentId) {
        return payment != null
                && payment.getOrderId() > 0
                && payment.getAmount() != null
                && payment.getAmount().signum() > 0
                && (!requirePaymentId || payment.getPaymentId() > 0);
    }
}