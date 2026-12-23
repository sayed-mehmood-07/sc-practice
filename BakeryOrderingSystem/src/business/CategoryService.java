package business;

import data.CategoryDAO;
import model.Category;
import java.util.List;

public class CategoryService {
    private final CategoryDAO categoryDAO = new CategoryDAO();

    public List<Category> getAllCategories() {
        return categoryDAO.findAll();
    }

    public List<Category> getAllCategoriesIncludingInactive() {
        return categoryDAO.findAllIncludingInactive();
    }

    public Category getCategoryById(int categoryId) {
        return categoryDAO.findById(categoryId);
    }

    public boolean addCategory(Category category) {
        if (!validateCategory(category)) {
            return false;
        }
        if (categoryDAO.existsByName(category.getName())) {
            return false;
        }
        return categoryDAO.insert(category);
    }

    public boolean updateCategory(Category category) {
        if (!validateCategory(category)) {
            return false;
        }
        Category existing = categoryDAO.findById(category.getCategoryId());
        if (existing == null) {
            return false;
        }
        Category byName = categoryDAO.findByName(category.getName());
        if (byName != null && byName.getCategoryId() != category.getCategoryId()) {
            return false;
        }
        return categoryDAO.update(category);
    }

    public boolean deleteCategory(int categoryId) {
        Category category = categoryDAO.findById(categoryId);
        if (category == null) {
            return false;
        }
        category.setIsActive(false);
        return categoryDAO.update(category);
    }

    public boolean activateCategory(int categoryId) {
        Category category = categoryDAO.findById(categoryId);
        if (category == null) {
            return false;
        }
        category.setIsActive(true);
        return categoryDAO.update(category);
    }

    private boolean validateCategory(Category category) {
        if (category == null) {
            return false;
        }
        if (category.getName() == null || category.getName().trim().isEmpty()) {
            return false;
        }
        return true;
    }
}