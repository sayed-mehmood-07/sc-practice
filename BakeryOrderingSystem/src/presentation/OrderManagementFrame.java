package presentation;

import business.CustomerService;
import business.OrderService;
import business.ProductService;
import model.Customer;
import model.Order;
import model.OrderItem;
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
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;

public class OrderManagementFrame extends JFrame {
    private final Staff currentStaff;
    private final OrderService orderService = new OrderService();
    private final CustomerService customerService = new CustomerService();
    private final ProductService productService = new ProductService();

    private JTable orderTable;
    private DefaultTableModel orderTableModel;
    private JTable orderItemTable;
    private DefaultTableModel orderItemTableModel;

    private JComboBox<Customer> customerCombo;
    private JComboBox<Product> productCombo;
    private JSpinner quantitySpinner;
    private JComboBox<String> orderStatusCombo;
    private JButton addOrderButton;
    private JButton updateOrderButton;
    private JButton deleteOrderButton;
    private JButton addItemButton;
    private JButton removeItemButton;
    private JButton clearButton;
    private JLabel totalLabel;

    private List<OrderItem> currentOrderItems = new ArrayList<>();
    private int selectedOrderId = -1;

    public OrderManagementFrame(Staff staff) {
        this.currentStaff = staff;
        initializeComponents();
        setupLayout();
        setupEventHandlers();
        configureFrame();
        loadOrders();
        loadCustomers();
        loadProducts();
    }

    private void initializeComponents() {
        String[] orderColumns = {"ID", "Customer", "Order Date", "Status", "Total Amount"};
        orderTableModel = new DefaultTableModel(orderColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        orderTable = new JTable(orderTableModel);
        orderTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        orderTable.getTableHeader().setReorderingAllowed(false);
        orderTable.setRowHeight(25);
        orderTable.setFont(new Font("SansSerif", Font.PLAIN, 13));
        orderTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));

        String[] itemColumns = {"Product", "Quantity", "Unit Price", "Subtotal"};
        orderItemTableModel = new DefaultTableModel(itemColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        orderItemTable = new JTable(orderItemTableModel);
        orderItemTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        orderItemTable.getTableHeader().setReorderingAllowed(false);
        orderItemTable.setRowHeight(25);
        orderItemTable.setFont(new Font("SansSerif", Font.PLAIN, 13));
        orderItemTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));

        customerCombo = new JComboBox<>();
        customerCombo.setFont(new Font("SansSerif", Font.PLAIN, 14));
        customerCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Customer) {
                    setText(((Customer) value).getName() + " (" + ((Customer) value).getPhone() + ")");
                }
                return this;
            }
        });

        productCombo = new JComboBox<>();
        productCombo.setFont(new Font("SansSerif", Font.PLAIN, 14));
        productCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Product) {
                    Product p = (Product) value;
                    setText(p.getName() + " - Rs." + p.getPrice() + " (Stock: " + p.getStockQuantity() + ")");
                }
                return this;
            }
        });

        quantitySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 999, 1));
        quantitySpinner.setFont(new Font("SansSerif", Font.PLAIN, 14));

        orderStatusCombo = new JComboBox<>(new String[]{"pending", "confirmed", "preparing", "ready", "delivered", "cancelled"});
        orderStatusCombo.setFont(new Font("SansSerif", Font.PLAIN, 14));

        addOrderButton = createStyledButton("Add Order", new Color(34, 139, 34));
        updateOrderButton = createStyledButton("Update Order", new Color(70, 130, 180));
        deleteOrderButton = createStyledButton("Delete Order", new Color(220, 20, 60));
        addItemButton = createStyledButton("Add Item", new Color(100, 149, 237));
        removeItemButton = createStyledButton("Remove Item", new Color(255, 140, 0));
        clearButton = createStyledButton("Clear Form", new Color(128, 128, 128));

        totalLabel = new JLabel("Total: Rs.0.00", SwingConstants.RIGHT);
        totalLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        totalLabel.setForeground(new Color(139, 69, 19));

        updateOrderButton.setEnabled(false);
        deleteOrderButton.setEnabled(false);
        removeItemButton.setEnabled(false);
    }

    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("SansSerif", Font.BOLD, 13));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setPreferredSize(new Dimension(130, 35));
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
        JLabel titleLabel = new JLabel("Order Management", SwingConstants.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        titleLabel.setForeground(new Color(139, 69, 19));
        titlePanel.add(titleLabel, BorderLayout.CENTER);

        // Left panel - Order Form
        JPanel leftPanel = new JPanel(new BorderLayout(10, 10));
        leftPanel.setBorder(BorderFactory.createEmptyBorder(0, 20, 20, 0));
        leftPanel.setPreferredSize(new Dimension(450, 0));

        // Order Details Form
        JPanel orderFormPanel = new JPanel(new GridBagLayout());
        orderFormPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(180, 180, 180)),
            "Order Details",
            0, 0,
            new Font("SansSerif", Font.BOLD, 14),
            new Color(139, 69, 19)
        ));
        orderFormPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        orderFormPanel.add(new JLabel("Customer *:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        orderFormPanel.add(customerCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        orderFormPanel.add(new JLabel("Status *:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        orderFormPanel.add(orderStatusCombo, gbc);

        JPanel orderButtonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        orderButtonPanel.setBackground(Color.WHITE);
        orderButtonPanel.add(addOrderButton);
        orderButtonPanel.add(updateOrderButton);
        orderButtonPanel.add(deleteOrderButton);
        orderButtonPanel.add(clearButton);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        orderFormPanel.add(orderButtonPanel, gbc);

        // Order Items Form
        JPanel itemFormPanel = new JPanel(new GridBagLayout());
        itemFormPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(180, 180, 180)),
            "Order Items",
            0, 0,
            new Font("SansSerif", Font.BOLD, 14),
            new Color(139, 69, 19)
        ));
        itemFormPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc2 = new GridBagConstraints();
        gbc2.insets = new Insets(8, 10, 8, 10);
        gbc2.anchor = GridBagConstraints.WEST;
        gbc2.fill = GridBagConstraints.HORIZONTAL;

        gbc2.gridx = 0; gbc2.gridy = 0; gbc2.weightx = 0;
        itemFormPanel.add(new JLabel("Product *:"), gbc2);
        gbc2.gridx = 1; gbc2.weightx = 1.0;
        itemFormPanel.add(productCombo, gbc2);

        gbc2.gridx = 0; gbc2.gridy = 1; gbc2.weightx = 0;
        itemFormPanel.add(new JLabel("Quantity *:"), gbc2);
        gbc2.gridx = 1; gbc2.weightx = 1.0;
        itemFormPanel.add(quantitySpinner, gbc2);

        JPanel itemButtonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        itemButtonPanel.setBackground(Color.WHITE);
        itemButtonPanel.add(addItemButton);
        itemButtonPanel.add(removeItemButton);

        gbc2.gridx = 0; gbc2.gridy = 2; gbc2.gridwidth = 2;
        gbc2.fill = GridBagConstraints.HORIZONTAL;
        gbc2.weightx = 1.0;
        itemFormPanel.add(itemButtonPanel, gbc2);

        // Order Items Table
        JPanel itemTablePanel = new JPanel(new BorderLayout(5, 5));
        itemTablePanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(180, 180, 180)),
            "Items in Current Order",
            0, 0,
            new Font("SansSerif", Font.BOLD, 14),
            new Color(139, 69, 19)
        ));

        JScrollPane itemScrollPane = new JScrollPane(orderItemTable);
        itemScrollPane.setBorder(null);
        itemScrollPane.getVerticalScrollBar().setUnitIncrement(16);
        itemTablePanel.add(itemScrollPane, BorderLayout.CENTER);

        JPanel totalPanel = new JPanel(new BorderLayout());
        totalPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        totalPanel.add(totalLabel, BorderLayout.EAST);
        itemTablePanel.add(totalPanel, BorderLayout.SOUTH);

        JPanel formContainer = new JPanel(new GridLayout(2, 1, 10, 10));
        formContainer.add(orderFormPanel);
        formContainer.add(itemFormPanel);

        leftPanel.add(formContainer, BorderLayout.NORTH);
        leftPanel.add(itemTablePanel, BorderLayout.CENTER);

        // Right panel - Orders List
        JPanel rightPanel = new JPanel(new BorderLayout(5, 5));
        rightPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(180, 180, 180)),
            "Orders List",
            0, 0,
            new Font("SansSerif", Font.BOLD, 14),
            new Color(139, 69, 19)
        ));
        rightPanel.setPreferredSize(new Dimension(550, 0));

        JScrollPane orderScrollPane = new JScrollPane(orderTable);
        orderScrollPane.setBorder(null);
        orderScrollPane.getVerticalScrollBar().setUnitIncrement(16);
        rightPanel.add(orderScrollPane, BorderLayout.CENTER);

        // Center panel with left and right
        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.add(leftPanel, BorderLayout.WEST);
        centerPanel.add(rightPanel, BorderLayout.CENTER);

        add(titlePanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
    }

    private void setupEventHandlers() {
        // Order table row selection
        orderTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = orderTable.getSelectedRow();
                if (row >= 0) {
                    selectedOrderId = (int) orderTableModel.getValueAt(row, 0);
                    loadOrderDetails(selectedOrderId);
                }
            }
        });

        // Order item table row selection
        orderItemTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = orderItemTable.getSelectedRow();
                removeItemButton.setEnabled(row >= 0);
            }
        });

        // Add Order button
        addOrderButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addOrder();
            }
        });

        // Update Order button
        updateOrderButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                updateOrder();
            }
        });

        // Delete Order button
        deleteOrderButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deleteOrder();
            }
        });

        // Add Item button
        addItemButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addOrderItem();
            }
        });

        // Remove Item button
        removeItemButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                removeOrderItem();
            }
        });

        // Clear button
        clearButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                clearForm();
            }
        });

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    }

    private void loadOrders() {
        SwingWorker<List<Order>, Void> worker = new SwingWorker<List<Order>, Void>() {
            @Override
            protected List<Order> doInBackground() {
                return orderService.getAllOrders();
            }

            @Override
            protected void done() {
                try {
                    List<Order> orders = get();
                    orderTableModel.setRowCount(0);
                    for (Order o : orders) {
                        String customerName = "";
                        if (o.getCustomerId() > 0) {
                            Customer c = customerService.getCustomerById(o.getCustomerId());
                            if (c != null) customerName = c.getName();
                        }
                        orderTableModel.addRow(new Object[]{
                            o.getOrderId(),
                            customerName,
                            o.getOrderDate(),
                            o.getOrderStatus(),
                            o.getTotalAmount()
                        });
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(OrderManagementFrame.this,
                        "Error loading orders: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
                    ex.printStackTrace();
                }
            }
        };
        worker.execute();
    }

    private void loadCustomers() {
        SwingWorker<List<Customer>, Void> worker = new SwingWorker<List<Customer>, Void>() {
            @Override
            protected List<Customer> doInBackground() {
                return customerService.getAllCustomers();
            }

            @Override
            protected void done() {
                try {
                    List<Customer> customers = get();
                    customerCombo.removeAllItems();
                    customerCombo.addItem(null);
                    for (Customer c : customers) {
                        if (c.getIsActive()) {
                            customerCombo.addItem(c);
                        }
                    }
                } catch (Exception ex) {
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
                    productCombo.removeAllItems();
                    productCombo.addItem(null);
                    for (Product p : products) {
                        if (p.getIsAvailable() && p.getStockQuantity() > 0) {
                            productCombo.addItem(p);
                        }
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        };
        worker.execute();
    }

    private void loadOrderDetails(int orderId) {
        SwingWorker<Order, Void> worker = new SwingWorker<Order, Void>() {
            @Override
            protected Order doInBackground() {
                Order order = orderService.getOrderById(orderId);
                if (order != null) {
                    order.setOrderItems(orderService.getOrderItems(orderId));
                }
                return order;
            }

            @Override
            protected void done() {
                try {
                    Order order = get();
                    if (order != null) {
                        currentOrderItems.clear();
                        currentOrderItems.addAll(order.getOrderItems());

                        customerCombo.setSelectedItem(null);
                        if (order.getCustomerId() > 0) {
                            Customer c = customerService.getCustomerById(order.getCustomerId());
                            if (c != null) {
                                for (int i = 0; i < customerCombo.getItemCount(); i++) {
                                    Customer item = customerCombo.getItemAt(i);
                                    if (item != null && item.getCustomerId() == c.getCustomerId()) {
                                        customerCombo.setSelectedItem(item);
                                        break;
                                    }
                                }
                            }
                        }

                        orderStatusCombo.setSelectedItem(order.getOrderStatus());
                        updateOrderButton.setEnabled(true);
                        deleteOrderButton.setEnabled(true);

                        refreshOrderItemTable();
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(OrderManagementFrame.this,
                        "Error loading order details: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
                    ex.printStackTrace();
                }
            }
        };
        worker.execute();
    }

    private void refreshOrderItemTable() {
        orderItemTableModel.setRowCount(0);
        BigDecimal total = BigDecimal.ZERO;
        for (OrderItem item : currentOrderItems) {
            Product p = productService.getProductById(item.getProductId());
            String productName = p != null ? p.getName() : "Unknown Product";
            BigDecimal subtotal = item.getUnitPrice().multiply(new BigDecimal(item.getQuantity()));
            total = total.add(subtotal);
            orderItemTableModel.addRow(new Object[]{
                productName,
                item.getQuantity(),
                item.getUnitPrice(),
                subtotal
            });
        }
        totalLabel.setText("Total: Rs." + total.setScale(2, java.math.RoundingMode.HALF_UP));
    }

    private void addOrder() {
        Customer customer = (Customer) customerCombo.getSelectedItem();
        if (customer == null) {
            JOptionPane.showMessageDialog(this, "Please select a customer!", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (currentOrderItems.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please add at least one item to the order!", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String status = (String) orderStatusCombo.getSelectedItem();

        Order order = new Order();
        order.setCustomerId(customer.getCustomerId());
        order.setStaffId(currentStaff.getStaffId());
        order.setOrderDate(new Timestamp(System.currentTimeMillis()));
        order.setOrderStatus(status);
        order.setOrderItems(new ArrayList<>(currentOrderItems));

        SwingWorker<Integer, Void> worker = new SwingWorker<Integer, Void>() {
            @Override
            protected Integer doInBackground() {
                return orderService.createOrderWithItems(order);
            }

            @Override
            protected void done() {
                try {
                    int orderId = get();
                    if (orderId > 0) {
                        JOptionPane.showMessageDialog(OrderManagementFrame.this,
                            "Order created successfully! Order ID: " + orderId, "Success", JOptionPane.INFORMATION_MESSAGE);
                        clearForm();
                        loadOrders();
                    } else {
                        JOptionPane.showMessageDialog(OrderManagementFrame.this,
                            "Failed to create order. Check stock availability.", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(OrderManagementFrame.this,
                        "Error creating order: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    ex.printStackTrace();
                }
            }
        };
        worker.execute();
    }

    private void updateOrder() {
        if (selectedOrderId == -1) {
            JOptionPane.showMessageDialog(this, "Please select an order to update!", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Customer customer = (Customer) customerCombo.getSelectedItem();
        if (customer == null) {
            JOptionPane.showMessageDialog(this, "Please select a customer!", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String status = (String) orderStatusCombo.getSelectedItem();

        Order order = new Order();
        order.setOrderId(selectedOrderId);
        order.setCustomerId(customer.getCustomerId());
        order.setOrderStatus(status);
        order.setOrderItems(new ArrayList<>(currentOrderItems));

        SwingWorker<Boolean, Void> worker = new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() {
                return orderService.updateOrderWithItems(order);
            }

            @Override
            protected void done() {
                try {
                    boolean success = get();
                    if (success) {
                        JOptionPane.showMessageDialog(OrderManagementFrame.this,
                            "Order updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                        clearForm();
                        loadOrders();
                    } else {
                        JOptionPane.showMessageDialog(OrderManagementFrame.this,
                            "Failed to update order.", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(OrderManagementFrame.this,
                        "Error updating order: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    ex.printStackTrace();
                }
            }
        };
        worker.execute();
    }

    private void deleteOrder() {
        if (selectedOrderId == -1) {
            JOptionPane.showMessageDialog(this, "Please select an order to delete!", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete this order?\nThis action cannot be undone.",
            "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            SwingWorker<Boolean, Void> worker = new SwingWorker<Boolean, Void>() {
                @Override
                protected Boolean doInBackground() {
                    return orderService.deleteOrder(selectedOrderId);
                }

                @Override
                protected void done() {
                    try {
                        boolean success = get();
                        if (success) {
                            JOptionPane.showMessageDialog(OrderManagementFrame.this,
                                "Order deleted successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                            clearForm();
                            loadOrders();
                        } else {
                            JOptionPane.showMessageDialog(OrderManagementFrame.this,
                                "Failed to delete order.", "Error", JOptionPane.ERROR_MESSAGE);
                        }
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(OrderManagementFrame.this,
                            "Error deleting order: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                        ex.printStackTrace();
                    }
                }
            };
            worker.execute();
        }
    }

    private void addOrderItem() {
        Product product = (Product) productCombo.getSelectedItem();
        if (product == null) {
            JOptionPane.showMessageDialog(this, "Please select a product!", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int quantity = (Integer) quantitySpinner.getValue();
        if (quantity <= 0) {
            JOptionPane.showMessageDialog(this, "Quantity must be greater than 0!", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (quantity > product.getStockQuantity()) {
            JOptionPane.showMessageDialog(this, "Not enough stock! Available: " + product.getStockQuantity(), "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Check if product already in order items
        for (OrderItem item : currentOrderItems) {
            if (item.getProductId() == product.getProductId()) {
                int newQty = item.getQuantity() + quantity;
                if (newQty > product.getStockQuantity()) {
                    JOptionPane.showMessageDialog(this, "Total quantity would exceed stock! Available: " + product.getStockQuantity(), "Validation Error", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                item.setQuantity(newQty);
                refreshOrderItemTable();
                return;
            }
        }

        OrderItem item = new OrderItem();
        item.setProductId(product.getProductId());
        item.setQuantity(quantity);
        item.setUnitPrice(product.getPrice());
        currentOrderItems.add(item);
        refreshOrderItemTable();
    }

    private void removeOrderItem() {
        int row = orderItemTable.getSelectedRow();
        if (row >= 0 && row < currentOrderItems.size()) {
            currentOrderItems.remove(row);
            refreshOrderItemTable();
            removeItemButton.setEnabled(false);
        }
    }

    private void clearForm() {
        customerCombo.setSelectedIndex(0);
        orderStatusCombo.setSelectedIndex(0);
        currentOrderItems.clear();
        refreshOrderItemTable();
        selectedOrderId = -1;
        orderTable.clearSelection();
        orderItemTable.clearSelection();
        addOrderButton.setEnabled(true);
        updateOrderButton.setEnabled(false);
        deleteOrderButton.setEnabled(false);
        removeItemButton.setEnabled(false);
        quantitySpinner.setValue(1);
        productCombo.setSelectedIndex(0);
    }

    private void configureFrame() {
        setTitle("Bakery Ordering System - Order Management");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(true);
        setMinimumSize(new Dimension(1000, 700));
        pack();
        setLocationRelativeTo(null);
    }
}