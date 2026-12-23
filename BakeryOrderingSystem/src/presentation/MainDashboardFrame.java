package presentation;

import business.CategoryService;
import business.CustomerService;
import business.DeliveryService;
import business.OrderService;
import business.ProductService;
import business.SalesService;
import model.Category;
import model.Customer;
import model.Delivery;
import model.Order;
import model.Product;
import model.Staff;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.math.BigDecimal;
import java.util.List;

public class MainDashboardFrame extends JFrame {
    private final Staff currentStaff;
    private final CategoryService categoryService = new CategoryService();
    private final CustomerService customerService = new CustomerService();
    private final DeliveryService deliveryService = new DeliveryService();
    private final OrderService orderService = new OrderService();
    private final ProductService productService = new ProductService();
    private final SalesService salesService = new SalesService();

    private JLabel welcomeLabel;
    private JLabel statsLabel;
    private JPanel statsPanel;
    private JPanel buttonPanel;

    public MainDashboardFrame(Staff staff) {
        this.currentStaff = staff;
        initializeComponents();
        setupLayout();
        setupEventHandlers();
        configureFrame();
        loadStatistics();
    }

    private void initializeComponents() {
        welcomeLabel = new JLabel("Welcome, " + currentStaff.getName() + " (" + currentStaff.getRole() + ")", SwingConstants.CENTER);
        welcomeLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        welcomeLabel.setForeground(new Color(139, 69, 19));

        statsLabel = new JLabel("Loading statistics...", SwingConstants.CENTER);
        statsLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));

        statsPanel = new JPanel(new GridLayout(0, 4, 10, 10));
        statsPanel.setBorder(BorderFactory.createTitledBorder("Quick Statistics"));

        buttonPanel = new JPanel(new GridLayout(0, 3, 15, 15));
        buttonPanel.setBorder(BorderFactory.createTitledBorder("Management Modules"));

        createNavigationButtons();
    }

    private void createNavigationButtons() {
        String role = currentStaff.getRole().toLowerCase();
        boolean isAdmin = "admin".equals(role);
        boolean isSalesman = "salesman".equals(role);
        boolean isManager = "manager".equals(role);

        // Category Management - Admin & Manager
        if (isAdmin || isManager) {
            addButton("Category Management", "Manage product categories", e -> openCategoryManagement());
        }

        // Product Management - All roles
        addButton("Product Management", "Manage products and inventory", e -> openProductManagement());

        // Order Management - All roles
        addButton("Order Management", "Process and track orders", e -> openOrderManagement());

        // Customer Management - Admin, Manager, Salesman
        if (isAdmin || isManager || isSalesman) {
            addButton("Customer Management", "Manage customer profiles", e -> openCustomerManagement());
        }

        // Delivery Management - Admin, Manager
        if (isAdmin || isManager) {
            addButton("Delivery Management", "Track and assign deliveries", e -> openDeliveryManagement());
        }

        // Sales Reports - Admin, Manager
        if (isAdmin || isManager) {
            addButton("Sales Reports", "View sales analytics", e -> openSalesReports());
        }

        // Staff Management - Admin only
        if (isAdmin) {
            addButton("Staff Management", "Manage staff accounts", e -> openStaffManagement());
        }

        // Payment Management - Admin, Manager
        if (isAdmin || isManager) {
            addButton("Payment Management", "Process payments", e -> openPaymentManagement());
        }

        // Logout button - All roles
        addButton("Logout", "Return to login screen", e -> logout());
    }

    private void addButton(String title, String tooltip, ActionListener listener) {
        JButton button = new JButton("<html><center>" + title + "</center></html>");
        button.setToolTipText(tooltip);
        button.setFont(new Font("SansSerif", Font.PLAIN, 13));
        button.setPreferredSize(new Dimension(180, 80));
        button.setBackground(new Color(245, 245, 245));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(180, 180, 180)),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        button.addActionListener(listener);
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(230, 230, 250));
            }
            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(245, 245, 245));
            }
        });
        buttonPanel.add(button);
    }

    private void setupLayout() {
        setLayout(new BorderLayout(10, 10));

        // Top panel with welcome message
        JPanel topPanel = new JPanel(new BorderLayout(5, 5));
        topPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 10, 20));
        topPanel.add(welcomeLabel, BorderLayout.NORTH);
        topPanel.add(statsLabel, BorderLayout.CENTER);

        // Center panel with statistics cards
        JScrollPane statsScroll = new JScrollPane(statsPanel);
        statsScroll.setBorder(null);
        statsScroll.getVerticalScrollBar().setUnitIncrement(16);

        // Bottom panel with navigation buttons
        JScrollPane buttonScroll = new JScrollPane(buttonPanel);
        buttonScroll.setBorder(null);
        buttonScroll.getVerticalScrollBar().setUnitIncrement(16);
        buttonScroll.setPreferredSize(new Dimension(600, 350));

        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(0, 20, 20, 20));
        centerPanel.add(statsScroll, BorderLayout.NORTH);
        centerPanel.add(buttonScroll, BorderLayout.CENTER);

        add(topPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
    }

    private void setupEventHandlers() {
        // Window closing handler
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                logout();
            }
        });
    }

    private void loadStatistics() {
        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            private int totalCategories = 0;
            private int totalProducts = 0;
            private int lowStockProducts = 0;
            private int pendingOrders = 0;
            private int totalCustomers = 0;
            private int pendingDeliveries = 0;
            private BigDecimal todaySales = BigDecimal.ZERO;

            @Override
            protected Void doInBackground() {
                try {
                    List<Category> categories = categoryService.getAllCategories();
                    totalCategories = categories.size();

                    List<Product> products = productService.getAllProducts();
                    totalProducts = products.size();
                    for (Product p : products) {
                        if (p.getStockQuantity() <= 10 && p.getStockQuantity() > 0) {
                            lowStockProducts++;
                        }
                    }

                    List<Order> orders = orderService.getAllOrders();
                    for (Order o : orders) {
                        if ("pending".equals(o.getOrderStatus()) || "confirmed".equals(o.getOrderStatus())) {
                            pendingOrders++;
                        }
                    }

                    List<Customer> customers = customerService.getAllCustomers();
                    totalCustomers = (int) customers.stream().filter(Customer::getIsActive).count();

                    List<Delivery> deliveries = deliveryService.getAllDeliveries();
                    for (Delivery d : deliveries) {
                        if ("pending".equals(d.getDeliveryStatus()) || "assigned".equals(d.getDeliveryStatus())) {
                            pendingDeliveries++;
                        }
                    }

                    // Today's sales - simplified to last 24 hours
                    java.sql.Timestamp now = new java.sql.Timestamp(System.currentTimeMillis());
                    java.sql.Timestamp dayAgo = new java.sql.Timestamp(System.currentTimeMillis() - 86400000);
                    todaySales = salesService.getTotalSalesByDateRange(dayAgo, now);

                } catch (Exception e) {
                    e.printStackTrace();
                }
                return null;
            }

            @Override
            protected void done() {
                StringBuilder sb = new StringBuilder("<html><center>");
                sb.append("Categories: ").append(totalCategories).append(" | ");
                sb.append("Products: ").append(totalProducts).append(" | ");
                sb.append("Low Stock: ").append(lowStockProducts).append(" | ");
                sb.append("<br>Pending Orders: ").append(pendingOrders).append(" | ");
                sb.append("Active Customers: ").append(totalCustomers).append(" | ");
                sb.append("Pending Deliveries: ").append(pendingDeliveries).append(" | ");
                sb.append("Today's Sales: Rs.").append(todaySales.setScale(2, java.math.RoundingMode.HALF_UP));
                sb.append("</center></html>");
                statsLabel.setText(sb.toString());

                // Create stat cards
                statsPanel.removeAll();
                addStatCard("Categories", String.valueOf(totalCategories), new Color(139, 69, 19));
                addStatCard("Products", String.valueOf(totalProducts), new Color(34, 139, 34));
                addStatCard("Low Stock", String.valueOf(lowStockProducts), lowStockProducts > 0 ? Color.RED : new Color(34, 139, 34));
                addStatCard("Pending Orders", String.valueOf(pendingOrders), new Color(255, 140, 0));
                addStatCard("Active Customers", String.valueOf(totalCustomers), new Color(70, 130, 180));
                addStatCard("Pending Deliveries", String.valueOf(pendingDeliveries), new Color(255, 140, 0));
                addStatCard("Today's Sales", "Rs." + todaySales.setScale(2, java.math.RoundingMode.HALF_UP), new Color(34, 139, 34));
                statsPanel.revalidate();
                statsPanel.repaint();
            }
        };
        worker.execute();
    }

    private void addStatCard(String title, String value, Color color) {
        JPanel card = new JPanel(new BorderLayout(5, 5));
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(color, 2),
            BorderFactory.createEmptyBorder(15, 10, 15, 10)
        ));
        card.setBackground(Color.WHITE);

        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        titleLabel.setForeground(Color.GRAY);

        JLabel valueLabel = new JLabel(value, SwingConstants.CENTER);
        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 24));
        valueLabel.setForeground(color);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        statsPanel.add(card);
    }

    private void configureFrame() {
        setTitle("Bakery Ordering System - Main Dashboard");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setResizable(true);
        setMinimumSize(new Dimension(800, 650));
        pack();
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
    }

    // Navigation methods
    private void openCategoryManagement() {
        new CategoryManagementFrame(currentStaff).setVisible(true);
    }

    private void openProductManagement() {
        new ProductManagementFrame(currentStaff).setVisible(true);
    }

    private void openOrderManagement() {
        new OrderManagementFrame(currentStaff).setVisible(true);
    }

    private void openCustomerManagement() {
        new CustomerManagementFrame(currentStaff).setVisible(true);
    }

    private void openDeliveryManagement() {
        new DeliveryManagementFrame(currentStaff).setVisible(true);
    }

    private void openSalesReports() {
        new SalesReportFrame(currentStaff).setVisible(true);
    }

    private void openStaffManagement() {
        new StaffManagementFrame(currentStaff).setVisible(true);
    }

    private void openPaymentManagement() {
        new PaymentManagementFrame(currentStaff).setVisible(true);
    }

    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to logout?",
            "Confirm Logout",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            SwingUtilities.invokeLater(() -> {
                new LoginFrame().setVisible(true);
                dispose();
            });
        }
    }
}