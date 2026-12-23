package data;

import model.Sales;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SalesDAO {
    public Sales findById(int saleId) {
        if (saleId <= 0) {
            return null;
        }
        String sql = "SELECT * FROM sales WHERE sale_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, saleId);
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

    public Sales findByOrderId(int orderId) {
        if (orderId <= 0) {
            return null;
        }
        String sql = "SELECT * FROM sales WHERE order_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, orderId);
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

    public List<Sales> findByCustomerId(int customerId) {
        if (customerId <= 0) {
            return new ArrayList<>();
        }
        String sql = "SELECT * FROM sales WHERE customer_id = ? ORDER BY sale_date DESC";
        List<Sales> salesList = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, customerId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    salesList.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return salesList;
    }

    public List<Sales> findByStaffId(int staffId) {
        if (staffId <= 0) {
            return new ArrayList<>();
        }
        String sql = "SELECT * FROM sales WHERE staff_id = ? ORDER BY sale_date DESC";
        List<Sales> salesList = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, staffId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    salesList.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return salesList;
    }

    public List<Sales> findByDateRange(Timestamp startDate, Timestamp endDate) {
        if (startDate == null || endDate == null || startDate.after(endDate)) {
            return new ArrayList<>();
        }
        String sql = "SELECT * FROM sales WHERE sale_date BETWEEN ? AND ? ORDER BY sale_date DESC";
        List<Sales> salesList = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setTimestamp(1, startDate);
            stmt.setTimestamp(2, endDate);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    salesList.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return salesList;
    }

    public List<Sales> findAll() {
        String sql = "SELECT * FROM sales ORDER BY sale_date DESC";
        List<Sales> salesList = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                salesList.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return salesList;
    }

    public boolean insert(Sales sales) {
        if (!isValidForWrite(sales, false)) {
            return false;
        }
        String sql = "INSERT INTO sales (order_id, customer_id, staff_id, sale_date, total_amount, payment_status) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, sales.getOrderId());
            stmt.setInt(2, sales.getCustomerId());
            if (sales.getStaffId() > 0) {
                stmt.setInt(3, sales.getStaffId());
            } else {
                stmt.setNull(3, Types.INTEGER);
            }
            stmt.setTimestamp(4, sales.getSaleDate());
            stmt.setBigDecimal(5, sales.getTotalAmount());
            stmt.setString(6, sales.getPaymentStatus());
            int affected = stmt.executeUpdate();
            if (affected > 0) {
                try (ResultSet keys = stmt.getGeneratedKeys()) {
                    if (keys.next()) {
                        sales.setSaleId(keys.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean update(Sales sales) {
        if (!isValidForWrite(sales, true)) {
            return false;
        }
        String sql = "UPDATE sales SET order_id = ?, customer_id = ?, staff_id = ?, sale_date = ?, total_amount = ?, payment_status = ? WHERE sale_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, sales.getOrderId());
            stmt.setInt(2, sales.getCustomerId());
            if (sales.getStaffId() > 0) {
                stmt.setInt(3, sales.getStaffId());
            } else {
                stmt.setNull(3, Types.INTEGER);
            }
            stmt.setTimestamp(4, sales.getSaleDate());
            stmt.setBigDecimal(5, sales.getTotalAmount());
            stmt.setString(6, sales.getPaymentStatus());
            stmt.setInt(7, sales.getSaleId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean delete(int saleId) {
        if (saleId <= 0) {
            return false;
        }
        String sql = "DELETE FROM sales WHERE sale_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, saleId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private Sales mapRow(ResultSet rs) throws SQLException {
        Sales sales = new Sales();
        sales.setSaleId(rs.getInt("sale_id"));
        sales.setOrderId(rs.getInt("order_id"));
        sales.setCustomerId(rs.getInt("customer_id"));
        sales.setStaffId(rs.getInt("staff_id"));
        sales.setSaleDate(rs.getTimestamp("sale_date"));
        sales.setTotalAmount(rs.getBigDecimal("total_amount"));
        sales.setPaymentStatus(rs.getString("payment_status"));
        return sales;
    }

    private boolean isValidForWrite(Sales sales, boolean requireSaleId) {
        return sales != null
                && sales.getOrderId() > 0
                && sales.getCustomerId() > 0
                && sales.getSaleDate() != null
                && sales.getTotalAmount() != null
                && sales.getTotalAmount().signum() > 0
                && sales.getPaymentStatus() != null
                && !sales.getPaymentStatus().trim().isEmpty()
                && (!requireSaleId || sales.getSaleId() > 0);
    }
}