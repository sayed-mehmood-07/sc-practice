package business;

import data.ProductDAO;
import model.Product;
import java.util.List;

public class ProductService {
    private final ProductDAO productDAO = new ProductDAO();

    public List<Product> getAllProducts() {
        return productDAO.findAll();
    }

    public List<Product> getAllProductsIncludingUnavailable() {
        return productDAO.findAllIncludingUnavailable();
    }

    public List<Product> getProductsByCategory(int categoryId) {
        return productDAO.findByCategoryId(categoryId);
    }

    public Product getProductById(int productId) {
        return productDAO.findById(productId);
    }

    public boolean addProduct(Product product) {
        if (!validateProduct(product)) {
            return false;
        }
        if (productDAO.existsByName(product.getName())) {
            return false;
        }
        return productDAO.insert(product);
    }

    public boolean updateProduct(Product product) {
        if (!validateProduct(product)) {
            return false;
        }
        Product existing = productDAO.findById(product.getProductId());
        if (existing == null) {
            return false;
        }
        Product byName = productDAO.findByName(product.getName());
        if (byName != null && byName.getProductId() != product.getProductId()) {
            return false;
        }
        return productDAO.update(product);
    }

    public boolean deleteProduct(int productId) {
        Product product = productDAO.findById(productId);
        if (product == null) {
            return false;
        }
        product.setIsAvailable(false);
        return productDAO.update(product);
    }

    public boolean activateProduct(int productId) {
        Product product = productDAO.findById(productId);
        if (product == null) {
            return false;
        }
        product.setIsAvailable(true);
        return productDAO.update(product);
    }

    public boolean updateStock(int productId, int newStock) {
        if (newStock < 0) {
            return false;
        }
        return productDAO.updateStock(productId, newStock);
    }

    public boolean reduceStock(int productId, int quantity) {
        if (quantity <= 0) {
            return false;
        }
        Product product = productDAO.findById(productId);
        if (product == null) {
            return false;
        }
        int currentStock = product.getStockQuantity();
        if (currentStock < quantity) {
            return false;
        }
        return productDAO.updateStock(productId, currentStock - quantity);
    }

    public boolean increaseStock(int productId, int quantity) {
        if (quantity <= 0) {
            return false;
        }
        Product product = productDAO.findById(productId);
        if (product == null) {
            return false;
        }
        return productDAO.updateStock(productId, product.getStockQuantity() + quantity);
    }

    private boolean validateProduct(Product product) {
        if (product == null) {
            return false;
        }
        if (product.getName() == null || product.getName().trim().isEmpty()) {
            return false;
        }
        if (product.getCategoryId() <= 0) {
            return false;
        }
        if (product.getPrice() == null || product.getPrice().compareTo(java.math.BigDecimal.ZERO) <= 0) {
            return false;
        }
        if (product.getStockQuantity() < 0) {
            return false;
        }
        return true;
    }
}