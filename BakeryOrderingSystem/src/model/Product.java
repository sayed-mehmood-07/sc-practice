package model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class Product {
    private int productId;
    private String productName;
    private int categoryId;
    private String description;
    private BigDecimal price;
    private boolean availability;
    private int stockQuantity;
    private String imagePath;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    public Product() {}

    public Product(int productId, String productName, int categoryId, String description, BigDecimal price,
                   boolean availability, int stockQuantity, String imagePath, Timestamp createdAt, Timestamp updatedAt) {
        this.productId = productId;
        this.productName = productName;
        this.categoryId = categoryId;
        this.description = description;
        this.price = price;
        this.availability = availability;
        this.stockQuantity = stockQuantity;
        this.imagePath = imagePath;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Product(String productName, int categoryId, String description, BigDecimal price,
                   boolean availability, int stockQuantity, String imagePath) {
        this.productName = productName;
        this.categoryId = categoryId;
        this.description = description;
        this.price = price;
        this.availability = availability;
        this.stockQuantity = stockQuantity;
        this.imagePath = imagePath;
    }

    public int getProductId() { return productId; }
    public void setProductId(int productId) { this.productId = productId; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public boolean isAvailability() { return availability; }
    public void setAvailability(boolean availability) { this.availability = availability; }

    public int getStockQuantity() { return stockQuantity; }
    public void setStockQuantity(int stockQuantity) { this.stockQuantity = stockQuantity; }

    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public Timestamp getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }

    public String getName() { return productName; }
    public void setName(String name) { this.productName = name; }
    public boolean getIsAvailable() { return availability; }
    public void setIsAvailable(boolean value) { this.availability = value; }
    public String getImageUrl() { return imagePath; }
    public void setImageUrl(String value) { this.imagePath = value; }
    public String getCreatedDate() { return createdAt == null ? "" : createdAt.toString(); }

    @Override
    public String toString() {
        return "Product{" +
                "productId=" + productId +
                ", productName='" + productName + '\'' +
                ", categoryId=" + categoryId +
                ", description='" + description + '\'' +
                ", price=" + price +
                ", availability=" + availability +
                ", stockQuantity=" + stockQuantity +
                ", imagePath='" + imagePath + '\'' +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}