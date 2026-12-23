package data;

import model.Delivery;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DeliveryDAO {
    public Delivery findById(int deliveryId) {
        String sql = "SELECT * FROM delivery WHERE delivery_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, deliveryId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return mapRow(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public Delivery findByOrderId(int orderId) {
        String sql = "SELECT * FROM delivery WHERE order_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, orderId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return mapRow(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<Delivery> findByCustomerId(int customerId) {
        String sql = "SELECT * FROM delivery WHERE customer_id = ? ORDER BY delivery_date DESC";
        List<Delivery> deliveryList = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, customerId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                deliveryList.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return deliveryList;
    }

    public List<Delivery> findByAssignedStaffId(int staffId) {
        String sql = "SELECT * FROM delivery WHERE assigned_staff_id = ? ORDER BY delivery_date DESC";
        List<Delivery> deliveryList = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, staffId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                deliveryList.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return deliveryList;
    }

    public List<Delivery> findByStatus(String status) {
        String sql = "SELECT * FROM delivery WHERE delivery_status = ? ORDER BY delivery_date DESC";
        List<Delivery> deliveryList = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, status);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                deliveryList.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return deliveryList;
    }

    public List<Delivery> findByDateRange(Timestamp startDate, Timestamp endDate) {
        String sql = "SELECT * FROM delivery WHERE delivery_date BETWEEN ? AND ? ORDER BY delivery_date DESC";
        List<Delivery> deliveryList = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setTimestamp(1, startDate);
            stmt.setTimestamp(2, endDate);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                deliveryList.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return deliveryList;
    }

    public List<Delivery> findAll() {
        String sql = "SELECT * FROM delivery ORDER BY delivery_date DESC";
        List<Delivery> deliveryList = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                deliveryList.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return deliveryList;
    }

    public boolean insert(Delivery delivery) {
        String sql = "INSERT INTO delivery (order_id, customer_id, delivery_address, phone_number, delivery_details, delivery_status, delivery_date, assigned_staff_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, delivery.getOrderId());
            stmt.setInt(2, delivery.getCustomerId());
            stmt.setString(3, delivery.getDeliveryAddress());
            stmt.setString(4, delivery.getPhoneNumber());
            stmt.setString(5, delivery.getDeliveryDetails());
            stmt.setString(6, delivery.getDeliveryStatus());
            stmt.setTimestamp(7, delivery.getDeliveryDate());
            if (delivery.getAssignedStaffId() != null) {
                stmt.setInt(8, delivery.getAssignedStaffId());
            } else {
                stmt.setNull(8, Types.INTEGER);
            }
            int affected = stmt.executeUpdate();
            if (affected > 0) {
                ResultSet keys = stmt.getGeneratedKeys();
                if (keys.next()) {
                    delivery.setDeliveryId(keys.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean update(Delivery delivery) {
        String sql = "UPDATE delivery SET order_id = ?, customer_id = ?, delivery_address = ?, phone_number = ?, delivery_details = ?, delivery_status = ?, delivery_date = ?, assigned_staff_id = ? WHERE delivery_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, delivery.getOrderId());
            stmt.setInt(2, delivery.getCustomerId());
            stmt.setString(3, delivery.getDeliveryAddress());
            stmt.setString(4, delivery.getPhoneNumber());
            stmt.setString(5, delivery.getDeliveryDetails());
            stmt.setString(6, delivery.getDeliveryStatus());
            stmt.setTimestamp(7, delivery.getDeliveryDate());
            if (delivery.getAssignedStaffId() != null) {
                stmt.setInt(8, delivery.getAssignedStaffId());
            } else {
                stmt.setNull(8, Types.INTEGER);
            }
            stmt.setInt(9, delivery.getDeliveryId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean delete(int deliveryId) {
        String sql = "DELETE FROM delivery WHERE delivery_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, deliveryId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private Delivery mapRow(ResultSet rs) throws SQLException {
        Delivery delivery = new Delivery();
        delivery.setDeliveryId(rs.getInt("delivery_id"));
        delivery.setOrderId(rs.getInt("order_id"));
        delivery.setCustomerId(rs.getInt("customer_id"));
        delivery.setDeliveryAddress(rs.getString("delivery_address"));
        delivery.setPhoneNumber(rs.getString("phone_number"));
        delivery.setDeliveryDetails(rs.getString("delivery_details"));
        delivery.setDeliveryStatus(rs.getString("delivery_status"));
        delivery.setDeliveryDate(rs.getTimestamp("delivery_date"));
        int assignedStaffId = rs.getInt("assigned_staff_id");
        if (!rs.wasNull()) {
            delivery.setAssignedStaffId(assignedStaffId);
        }
        delivery.setCreatedAt(rs.getTimestamp("created_at"));
        delivery.setUpdatedAt(rs.getTimestamp("updated_at"));
        return delivery;
    }
}