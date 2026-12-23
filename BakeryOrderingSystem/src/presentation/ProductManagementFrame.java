package presentation;

import business.CategoryService;
import business.ProductService;
import model.Category;
import model.Product;
import model.Staff;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.util.List;

public class ProductManagementFrame extends JFrame {
    private final Staff currentStaff;
    private final ProductService productService = new ProductService();
    private final CategoryService categoryService = new CategoryService();

    private JTable productTable;
    private DefaultTableModel tableModel;
    private JTextField nameField;
    private JComboBox<Category> categoryComboBox;
    private JTextField priceField;
    private JSpinner stockSpinner;
    private JTextArea descriptionArea;
    private JCheckBox availableCheckBox;
    private JButton addButton;
    private JButton updateButton;
    private JButton deleteButton;
    private JButton clearButton;
    private int selectedProductId = -1;

    public ProductManagementFrame(Staff staff) {
        this.currentStaff = staff;
        initializeComponents();
        setupLayout();
        setupEventHandlers();
        configureFrame();
        loadCategories();
        loadProducts();
    }

    private void initializeComponents() {
        String[] columns = {"ID", "Name", "Category", "Price", "Stock", "Available", "Created Date"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        productTable = new JTable(tableModel);
        productTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        productTable.getTableHeader().setReorderingAllowed(false);
        productTable.setRowHeight(25);
        productTable.setFont(new Font("SansSerif", Font.PLAIN, 13));
        productTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));

        nameField = new JTextField(20);
        nameField.setFont(new Font("SansSerif", Font.PLAIN, 14));

        categoryComboBox = new JComboBox<>();
        categoryComboBox.setFont(new Font("SansSerif", Font.PLAIN, 14));
        categoryComboBox.setPreferredSize(new Dimension(200, 30));

        priceField = new JTextField(20);
        priceField.setFont(new Font("SansSerif", Font.PLAIN, 14));

        stockSpinner = new JSpinner(new SpinnerNumberModel(0, 0, 9999, 1));
        stockSpinner.setFont(new Font("SansSerif", Font.PLAIN, 14));

        descriptionArea = new JTextArea(3, 20);
        descriptionArea.setFont(new Font("SansSerif", Font.PLAIN, 14));
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(180, 180, 180)),
            BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));

        availableCheckBox = new JCheckBox("Available");
        availableCheckBox.setFont(new Font("SansSerif", Font.PLAIN, 14));
        availableCheckBox.setSelected(true);
        availableCheckBox.setBackground(Color.WHITE);

        addButton = createStyledButton("Add Product", new Color(34, 139, 34));
        updateButton = createStyledButton("Update Product", new Color(70, 130, 180));
        deleteButton = createStyledButton("Delete Product", new Color(220, 20, 60));
        clearButton = createStyledButton("Clear Form", new Color(128, 128, 128));

        updateButton.setEnabled(false);
        deleteButton.setEnabled(false);
    }

    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("SansSerif", Font.BOLD, 13));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setPreferredSize(new Dimension(140, 35));
        button.setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 15));
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(bgColor.darker());
            }
            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(bgColor);
            }
        });
        return button;
    }

    private void setupLayout() {
        setLayout(new BorderLayout(10, 10));

        // Title panel
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 10, 20));
        JLabel titleLabel = new JLabel("Product Management", SwingConstants.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        titleLabel.setForeground(new Color(139, 69, 19));
        titlePanel.add(titleLabel, BorderLayout.CENTER);

        // Form panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(180, 180, 180)),
            "Product Details",
            0, 0,
            new Font("SansSerif", Font.BOLD, 14),
            new Color(139, 69, 19)
        ));
        formPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Name field
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        formPanel.add(new JLabel("Name *:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        formPanel.add(nameField, gbc);

        // Category field
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        formPanel.add(new JLabel("Category *:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        formPanel.add(categoryComboBox, gbc);

        // Price field
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        formPanel.add(new JLabel("Price *:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        formPanel.add(priceField, gbc);

        // Stock field
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0;
        formPanel.add(new JLabel("Stock *:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        formPanel.add(stockSpinner, gbc);

        // Description field
        gbc.gridx = 0; gbc.gridy = 4; gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        formPanel.add(new JLabel("Description:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        formPanel.add(new JScrollPane(descriptionArea), gbc);

        // Available checkbox
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        formPanel.add(availableCheckBox, gbc);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);

        gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        formPanel.add(buttonPanel, gbc);

        // Table panel
        JPanel tablePanel = new JPanel(new BorderLayout(5, 5));
        tablePanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(180, 180, 180)),
            "Products List",
            0, 0,
            new Font("SansSerif", Font.BOLD, 14),
            new Color(139, 69, 19)
        ));

        JScrollPane scrollPane = new JScrollPane(productTable);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        // Center panel with form and table
        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(0, 20, 20, 20));
        centerPanel.add(formPanel, BorderLayout.NORTH);
        centerPanel.add(tablePanel, BorderLayout.CENTER);

        add(titlePanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
    }

    private void setupEventHandlers() {
        // Table row selection
        productTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = productTable.getSelectedRow();
                if (row >= 0) {
                    selectedProductId = (int) tableModel.getValueAt(row, 0);
                    nameField.setText((String) tableModel.getValueAt(row, 1));

                    // Select category in combo box
                    String categoryName = (String) tableModel.getValueAt(row, 2);
                    for (int i = 0; i < categoryComboBox.getItemCount(); i++) {
                        Category cat = categoryComboBox.getItemAt(i);
                        if (cat.getName().equals(categoryName)) {
                            categoryComboBox.setSelectedIndex(i);
                            break;
                        }
                    }

                    priceField.setText(tableModel.getValueAt(row, 3).toString());
                    stockSpinner.setValue(tableModel.getValueAt(row, 4));
                    availableCheckBox.setSelected((Boolean) tableModel.getValueAt(row, 5));

                    addButton.setEnabled(false);
                    updateButton.setEnabled(true);
                    deleteButton.setEnabled(true);
                }
            }
        });

        // Add button
        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addProduct();
            }
        });

        // Update button
        updateButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                updateProduct();
            }
        });

        // Delete button
        deleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deleteProduct();
            }
        });

        // Clear button
        clearButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                clearForm();
            }
        });

        // Window closing
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    }

    private void loadCategories() {
        SwingWorker<List<Category>, Void> worker = new SwingWorker<List<Category>, Void>() {
            @Override
            protected List<Category> doInBackground() {
                return categoryService.getAllCategories();
            }

            @Override
            protected void done() {
                try {
                    List<Category> categories = get();
                    categoryComboBox.removeAllItems();
                    for (Category c : categories) {
                        categoryComboBox.addItem(c);
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(ProductManagementFrame.this,
                        "Error loading categories: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
                    ex.printStackTrace();
                }
            }
        };
        worker.execute();
    }

    private void loadProducts() {
        SwingWorker<List<Product>, Void> worker = new SwingWorker<List<Product>, Void>() {
            @Override
            protected List<Product> doInBackground() {
                return productService.getAllProducts();
            }

            @Override
            protected void done() {
                try {
                    List<Product> products = get();
                    tableModel.setRowCount(0);
                    for (Product p : products) {
                        Category cat = categoryService.getCategoryById(p.getCategoryId());
                        String categoryName = cat != null ? cat.getName() : "Unknown";
                        tableModel.addRow(new Object[]{
                            p.getProductId(),
                            p.getName(),
                            categoryName,
                            p.getPrice(),
                            p.getStockQuantity(),
                            p.getIsAvailable(),
                            p.getCreatedDate()
                        });
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(ProductManagementFrame.this,
                        "Error loading products: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
                    ex.printStackTrace();
                }
            }
        };
        worker.execute();
    }

    private void addProduct() {
        String name = nameField.getText().trim();
        Category selectedCategory = (Category) categoryComboBox.getSelectedItem();
        String priceText = priceField.getText().trim();
        int stock = (Integer) stockSpinner.getValue();
        String description = descriptionArea.getText().trim();
        boolean available = availableCheckBox.isSelected();

        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Product name is required!", "Validation Error", JOptionPane.WARNING_MESSAGE);
            nameField.requestFocusInWindow();
            return;
        }
        if (selectedCategory == null) {
            JOptionPane.showMessageDialog(this, "Please select a category!", "Validation Error", JOptionPane.WARNING_MESSAGE);
            categoryComboBox.requestFocusInWindow();
            return;
        }
        if (priceText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Price is required!", "Validation Error", JOptionPane.WARNING_MESSAGE);
            priceField.requestFocusInWindow();
            return;
        }

        BigDecimal price;
        try {
            price = new BigDecimal(priceText);
            if (price.compareTo(BigDecimal.ZERO) <= 0) {
                JOptionPane.showMessageDialog(this, "Price must be greater than zero!", "Validation Error", JOptionPane.WARNING_MESSAGE);
                priceField.requestFocusInWindow();
                return;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid price format!", "Validation Error", JOptionPane.WARNING_MESSAGE);
            priceField.requestFocusInWindow();
            return;
        }

        Product product = new Product();
        product.setName(name);
        product.setCategoryId(selectedCategory.getCategoryId());
        product.setPrice(price);
        product.setStockQuantity(stock);
        product.setDescription(description.isEmpty() ? null : description);
        product.setIsAvailable(available);

        SwingWorker<Boolean, Void> worker = new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() {
                return productService.addProduct(product);
            }

            @Override
            protected void done() {
                try {
                    boolean success = get();
                    if (success) {
                        JOptionPane.showMessageDialog(ProductManagementFrame.this,
                            "Product added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                        clearForm();
                        loadProducts();
                    } else {
                        JOptionPane.showMessageDialog(ProductManagementFrame.this,
                            "Failed to add product. Name may already exist.", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(ProductManagementFrame.this,
                        "Error adding product: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    ex.printStackTrace();
                }
            }
        };
        worker.execute();
    }

    private void updateProduct() {
        if (selectedProductId == -1) {
            JOptionPane.showMessageDialog(this, "Please select a product to update!", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String name = nameField.getText().trim();
        Category selectedCategory = (Category) categoryComboBox.getSelectedItem();
        String priceText = priceField.getText().trim();
        int stock = (Integer) stockSpinner.getValue();
        String description = descriptionArea.getText().trim();
        boolean available = availableCheckBox.isSelected();

        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Product name is required!", "Validation Error", JOptionPane.WARNING_MESSAGE);
            nameField.requestFocusInWindow();
            return;
        }
        if (selectedCategory == null) {
            JOptionPane.showMessageDialog(this, "Please select a category!", "Validation Error", JOptionPane.WARNING_MESSAGE);
            categoryComboBox.requestFocusInWindow();
            return;
        }
        if (priceText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Price is required!", "Validation Error", JOptionPane.WARNING_MESSAGE);
            priceField.requestFocusInWindow();
            return;
        }

        BigDecimal price;
        try {
            price = new BigDecimal(priceText);
            if (price.compareTo(BigDecimal.ZERO) <= 0) {
                JOptionPane.showMessageDialog(this, "Price must be greater than zero!", "Validation Error", JOptionPane.WARNING_MESSAGE);
                priceField.requestFocusInWindow();
                return;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid price format!", "Validation Error", JOptionPane.WARNING_MESSAGE);
            priceField.requestFocusInWindow();
            return;
        }

        Product product = new Product();
        product.setProductId(selectedProductId);
        product.setName(name);
        product.setCategoryId(selectedCategory.getCategoryId());
        product.setPrice(price);
        product.setStockQuantity(stock);
        product.setDescription(description.isEmpty() ? null : description);
        product.setIsAvailable(available);

        SwingWorker<Boolean, Void> worker = new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() {
                return productService.updateProduct(product);
            }

            @Override
            protected void done() {
                try {
                    boolean success = get();
                    if (success) {
                        JOptionPane.showMessageDialog(ProductManagementFrame.this,
                            "Product updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                        clearForm();
                        loadProducts();
                    } else {
                        JOptionPane.showMessageDialog(ProductManagementFrame.this,
                            "Failed to update product.", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(ProductManagementFrame.this,
                        "Error updating product: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    ex.printStackTrace();
                }
            }
        };
        worker.execute();
    }

    private void deleteProduct() {
        if (selectedProductId == -1) {
            JOptionPane.showMessageDialog(this, "Please select a product to delete!", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to deactivate this product?\nThis will make it unavailable for orders.",
            "Confirm Deactivate", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            SwingWorker<Boolean, Void> worker = new SwingWorker<Boolean, Void>() {
                @Override
                protected Boolean doInBackground() {
                    return productService.deleteProduct(selectedProductId);
                }

                @Override
                protected void done() {
                    try {
                        boolean success = get();
                        if (success) {
                            JOptionPane.showMessageDialog(ProductManagementFrame.this,
                                "Product deactivated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                            clearForm();
                            loadProducts();
                        } else {
                            JOptionPane.showMessageDialog(ProductManagementFrame.this,
                                "Failed to deactivate product.", "Error", JOptionPane.ERROR_MESSAGE);
                        }
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(ProductManagementFrame.this,
                            "Error deactivating product: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                        ex.printStackTrace();
                    }
                }
            };
            worker.execute();
        }
    }

    private void clearForm() {
        nameField.setText("");
        if (categoryComboBox.getItemCount() > 0) {
            categoryComboBox.setSelectedIndex(0);
        }
        priceField.setText("");
        stockSpinner.setValue(0);
        descriptionArea.setText("");
        availableCheckBox.setSelected(true);
        selectedProductId = -1;
        productTable.clearSelection();
        addButton.setEnabled(true);
        updateButton.setEnabled(false);
        deleteButton.setEnabled(false);
        nameField.requestFocusInWindow();
    }

    private void configureFrame() {
        setTitle("Bakery Ordering System - Product Management");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(true);
        setMinimumSize(new Dimension(900, 700));
        pack();
        setLocationRelativeTo(null);
    }
}