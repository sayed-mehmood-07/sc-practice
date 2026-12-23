package data;

import model.Product;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO {
    public Product findById(int productId) {
        if (productId <= 0) {
            return null;
        }
        String sql = "SELECT * FROM product WHERE product_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, productId);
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

    public List<Product> findAll() {
        String sql = "SELECT * FROM product WHERE is_available = TRUE ORDER BY product_id";
        List<Product> productList = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                productList.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return productList;
    }

    public List<Product> findAllIncludingUnavailable() {
        String sql = "SELECT * FROM product ORDER BY product_id";
        List<Product> productList = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                productList.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return productList;
    }

    public List<Product> findByCategoryId(int categoryId) {
        if (categoryId <= 0) {
            return new ArrayList<>();
        }
        String sql = "SELECT * FROM product WHERE category_id = ? AND is_available = TRUE ORDER BY product_id";
        List<Product> productList = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, categoryId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    productList.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return productList;
    }

    public boolean insert(Product product) {
        if (!isValidForWrite(product, false)) {
            return false;
        }
        String sql = "INSERT INTO product (category_id, product_name, description, price, image_url, stock_quantity, is_available) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, product.getCategoryId());
            stmt.setString(2, product.getProductName());
            stmt.setString(3, product.getDescription());
            stmt.setBigDecimal(4, product.getPrice());
            stmt.setString(5, product.getImageUrl());
            stmt.setInt(6, product.getStockQuantity());
            stmt.setBoolean(7, product.getIsAvailable());
            int affected = stmt.executeUpdate();
            if (affected > 0) {
                try (ResultSet keys = stmt.getGeneratedKeys()) {
                    if (keys.next()) {
                        product.setProductId(keys.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean update(Product product) {
        if (!isValidForWrite(product, true)) {
            return false;
        }
        String sql = "UPDATE product SET category_id = ?, product_name = ?, description = ?, price = ?, image_url = ?, stock_quantity = ?, is_available = ? WHERE product_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, product.getCategoryId());
            stmt.setString(2, product.getProductName());
            stmt.setString(3, product.getDescription());
            stmt.setBigDecimal(4, product.getPrice());
            stmt.setString(5, product.getImageUrl());
            stmt.setInt(6, product.getStockQuantity());
            stmt.setBoolean(7, product.getIsAvailable());
            stmt.setInt(8, product.getProductId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateStock(int productId, int newStockQuantity) {
        if (productId <= 0 || newStockQuantity < 0) {
            return false;
        }
        String sql = "UPDATE product SET stock_quantity = ? WHERE product_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, newStockQuantity);
            stmt.setInt(2, productId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean delete(int productId) {
        if (productId <= 0) {
            return false;
        }
        String sql = "UPDATE product SET is_available = FALSE WHERE product_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, productId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public Product findByName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return null;
        }
        for (Product p : findAllIncludingUnavailable()) {
            if (p.getProductName() != null && p.getProductName().equalsIgnoreCase(name.trim())) {
                return p;
            }
        }
        return null;
    }
    public boolean existsByName(String productName) { return existsByName(productName, -1); }
    public boolean existsByName(String productName, int excludeId) {
        if (productName == null || productName.trim().isEmpty()) {
            return false;
        }
        String sql = "SELECT COUNT(*) FROM product WHERE product_name = ? AND product_id != ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, productName.trim());
            stmt.setInt(2, excludeId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private Product mapRow(ResultSet rs) throws SQLException {
        Product product = new Product();
        product.setProductId(rs.getInt("product_id"));
        product.setCategoryId(rs.getInt("category_id"));
        product.setProductName(rs.getString("product_name"));
        product.setDescription(rs.getString("description"));
        product.setPrice(rs.getBigDecimal("price"));
        product.setImageUrl(rs.getString("image_url"));
        product.setStockQuantity(rs.getInt("stock_quantity"));
        product.setIsAvailable(rs.getBoolean("is_available"));
        product.setCreatedAt(rs.getTimestamp("created_at"));
        product.setUpdatedAt(rs.getTimestamp("updated_at"));
        return product;
    }

    private boolean isValidForWrite(Product product, boolean requireProductId) {
        return product != null
                && product.getCategoryId() > 0
                && product.getName() != null
                && !product.getName().trim().isEmpty()
                && product.getPrice() != null
                && product.getPrice().signum() > 0
                && product.getStockQuantity() >= 0
                && (!requireProductId || product.getProductId() > 0);
    }
}