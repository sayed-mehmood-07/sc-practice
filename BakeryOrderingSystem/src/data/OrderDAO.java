package data;

import model.Order;
import model.OrderItem;
import java.sql.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class OrderDAO {
    public Order findById(int orderId) {
        String sql = "SELECT * FROM `orders` WHERE order_id = ?";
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

    public List<Order> findAll() {
        String sql = "SELECT * FROM `orders` ORDER BY order_id DESC";
        List<Order> orderList = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                orderList.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return orderList;
    }

    public List<Order> findByCustomerId(int customerId) {
        String sql = "SELECT * FROM `orders` WHERE customer_id = ? ORDER BY order_id DESC";
        List<Order> orderList = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, customerId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                orderList.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return orderList;
    }

    public List<Order> findByStaffId(int staffId) {
        String sql = "SELECT * FROM `orders` WHERE staff_id = ? ORDER BY order_id DESC";
        List<Order> orderList = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, staffId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                orderList.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return orderList;
    }

    public List<Order> findByAssignedSalesmanId(int assignedSalesmanId) {
        String sql = "SELECT * FROM `orders` WHERE assigned_salesman_id = ? ORDER BY order_id DESC";
        List<Order> orderList = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, assignedSalesmanId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                orderList.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return orderList;
    }

    public List<Order> findByDateRange(Timestamp startDate, Timestamp endDate) {
        String sql = "SELECT * FROM `orders` WHERE order_date BETWEEN ? AND ? ORDER BY order_id DESC";
        List<Order> orderList = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setTimestamp(1, startDate);
            stmt.setTimestamp(2, endDate);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                orderList.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return orderList;
    }

    public List<Order> findByStatus(String status) {
        String sql = "SELECT * FROM `orders` WHERE order_status = ? ORDER BY order_id DESC";
        List<Order> orderList = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, status);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                orderList.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return orderList;
    }

    public boolean createOrderWithItems(Order order, List<OrderItem> orderItems) {
        String orderSql = "INSERT INTO `orders` (customer_id, staff_id, assigned_salesman_id, order_date, order_status, total_amount, notes) VALUES (?, ?, ?, ?, ?, ?, ?)";
        String itemSql = "INSERT INTO order_item (order_id, product_id, quantity, unit_price, subtotal) VALUES (?, ?, ?, ?, ?)";
        String stockSql = "UPDATE product SET stock_quantity = stock_quantity - ? WHERE product_id = ? AND stock_quantity >= ?";

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement orderStmt = conn.prepareStatement(orderSql, Statement.RETURN_GENERATED_KEYS)) {
                orderStmt.setInt(1, order.getCustomerId());
                if (order.getStaffId() != null) {
                    orderStmt.setInt(2, order.getStaffId());
                } else {
                    orderStmt.setNull(2, Types.INTEGER);
                }
                if (order.getAssignedSalesmanId() != null) {
                    orderStmt.setInt(3, order.getAssignedSalesmanId());
                } else {
                    orderStmt.setNull(3, Types.INTEGER);
                }
                orderStmt.setTimestamp(4, order.getOrderDate());
                orderStmt.setString(5, order.getOrderStatus());
                orderStmt.setBigDecimal(6, order.getTotalAmount());
                orderStmt.setString(7, order.getNotes());

                int affected = orderStmt.executeUpdate();
                if (affected == 0) {
                    conn.rollback();
                    return false;
                }

                ResultSet keys = orderStmt.getGeneratedKeys();
                int orderId = 0;
                if (keys.next()) {
                    orderId = keys.getInt(1);
                }
                order.setOrderId(orderId);

                try (PreparedStatement itemStmt = conn.prepareStatement(itemSql)) {
                    for (OrderItem item : orderItems) {
                        itemStmt.setInt(1, orderId);
                        itemStmt.setInt(2, item.getProductId());
                        itemStmt.setInt(3, item.getQuantity());
                        itemStmt.setBigDecimal(4, item.getUnitPrice());
                        itemStmt.setBigDecimal(5, item.getSubtotal());
                        itemStmt.addBatch();
                    }
                    itemStmt.executeBatch();
                }

                try (PreparedStatement stockStmt = conn.prepareStatement(stockSql)) {
                    for (OrderItem item : orderItems) {
                        stockStmt.setInt(1, item.getQuantity());
                        stockStmt.setInt(2, item.getProductId());
                        stockStmt.setInt(3, item.getQuantity());
                        stockStmt.addBatch();
                    }
                    int[] stockResults = stockStmt.executeBatch();
                    for (int result : stockResults) {
                        if (result == Statement.EXECUTE_FAILED || result == 0) {
                            conn.rollback();
                            return false;
                        }
                    }
                }

                conn.commit();
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            return false;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    public boolean updateOrderDetails(int orderId, int customerId, String status, BigDecimal total) {
        String sql = "UPDATE `orders` SET customer_id = ?, order_status = ?, total_amount = ? WHERE order_id = ?";
        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, customerId); stmt.setString(2, status); stmt.setBigDecimal(3, total); stmt.setInt(4, orderId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean updatePaymentStatus(int orderId, String status) { return updateStatus(orderId, status); }

    public boolean updateStatus(int orderId, String status) {
        String sql = "UPDATE `orders` SET order_status = ? WHERE order_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, status);
            stmt.setInt(2, orderId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateAssignedSalesman(int orderId, Integer assignedSalesmanId) {
        String sql = "UPDATE `orders` SET assigned_salesman_id = ? WHERE order_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            if (assignedSalesmanId != null) {
                stmt.setInt(1, assignedSalesmanId);
            } else {
                stmt.setNull(1, Types.INTEGER);
            }
            stmt.setInt(2, orderId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private Order mapRow(ResultSet rs) throws SQLException {
        Order order = new Order();
        order.setOrderId(rs.getInt("order_id"));
        order.setCustomerId(rs.getInt("customer_id"));
        int staffId = rs.getInt("staff_id");
        if (!rs.wasNull()) {
            order.setStaffId(staffId);
        }
        int assignedSalesmanId = rs.getInt("assigned_salesman_id");
        if (!rs.wasNull()) {
            order.setAssignedSalesmanId(assignedSalesmanId);
        }
        order.setOrderDate(rs.getTimestamp("order_date"));
        order.setOrderStatus(rs.getString("order_status"));
        order.setTotalAmount(rs.getBigDecimal("total_amount"));
        order.setNotes(rs.getString("notes"));
        model.Customer customer = new data.CustomerDAO().findById(order.getCustomerId());
        if (customer != null) order.setCustomerName(customer.getName());
        return order;
    }
}