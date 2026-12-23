package presentation;

import business.SalesService;
import business.CategoryService;
import business.ProductService;
import model.Sales;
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
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.Date;
import java.util.List;

public class SalesReportFrame extends JFrame {
    private final SalesService salesService = new SalesService();
    private final CategoryService categoryService = new CategoryService();
    private final ProductService productService = new ProductService();

    private JTable summaryTable;
    private DefaultTableModel summaryTableModel;
    private JTable dailyTable;
    private DefaultTableModel dailyTableModel;
    private JTable categoryTable;
    private DefaultTableModel categoryTableModel;
    private JTable productTable;
    private DefaultTableModel productTableModel;

    private JSpinner startDateSpinner;
    private JSpinner endDateSpinner;
    private JComboBox<String> periodComboBox;
    private JButton generateButton;
    private JButton refreshButton;

    private JLabel totalRevenueLabel;
    private JLabel totalOrdersLabel;
    private JLabel avgOrderValueLabel;
    private JLabel totalItemsLabel;

    private static final DecimalFormat CURRENCY_FORMAT = new DecimalFormat("#,##0.00");
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd");

    public SalesReportFrame() {
        initializeComponents();
        setupLayout();
        setupEventHandlers();
        configureFrame();
        setDefaultDates();
        generateReport();
    }

    public SalesReportFrame(Staff staff) {
        this();
    }

    private void initializeComponents() {
        // Summary table
        String[] summaryColumns = {"Metric", "Value"};
        summaryTableModel = new DefaultTableModel(summaryColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        summaryTable = new JTable(summaryTableModel);
        summaryTable.setRowHeight(28);
        summaryTable.setFont(new Font("SansSerif", Font.PLAIN, 13));
        summaryTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));

        // Daily sales table
        String[] dailyColumns = {"Date", "Orders", "Items Sold", "Revenue"};
        dailyTableModel = new DefaultTableModel(dailyColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        dailyTable = new JTable(dailyTableModel);
        dailyTable.setRowHeight(25);
        dailyTable.setFont(new Font("SansSerif", Font.PLAIN, 13));
        dailyTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));

        // Category sales table
        String[] categoryColumns = {"Category", "Orders", "Items Sold", "Revenue", "% of Total"};
        categoryTableModel = new DefaultTableModel(categoryColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        categoryTable = new JTable(categoryTableModel);
        categoryTable.setRowHeight(25);
        categoryTable.setFont(new Font("SansSerif", Font.PLAIN, 13));
        categoryTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));

        // Product sales table
        String[] productColumns = {"Product", "Category", "Quantity Sold", "Revenue"};
        productTableModel = new DefaultTableModel(productColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        productTable = new JTable(productTableModel);
        productTable.setRowHeight(25);
        productTable.setFont(new Font("SansSerif", Font.PLAIN, 13));
        productTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));

        // Date spinners
        SpinnerDateModel startModel = new SpinnerDateModel();
        startDateSpinner = new JSpinner(startModel);
        startDateSpinner.setEditor(new JSpinner.DateEditor(startDateSpinner, "yyyy-MM-dd"));
        startDateSpinner.setFont(new Font("SansSerif", Font.PLAIN, 14));

        SpinnerDateModel endModel = new SpinnerDateModel();
        endDateSpinner = new JSpinner(endModel);
        endDateSpinner.setEditor(new JSpinner.DateEditor(endDateSpinner, "yyyy-MM-dd"));
        endDateSpinner.setFont(new Font("SansSerif", Font.PLAIN, 14));

        // Period combo box
        periodComboBox = new JComboBox<>(new String[]{"Daily", "Weekly", "Monthly"});
        periodComboBox.setFont(new Font("SansSerif", Font.PLAIN, 14));
        periodComboBox.setPreferredSize(new Dimension(120, 30));

        // Buttons
        generateButton = createStyledButton("Generate Report", new Color(34, 139, 34));
        refreshButton = createStyledButton("Refresh", new Color(70, 130, 180));

        // Summary labels
        totalRevenueLabel = createStatLabel("₱0.00", new Color(34, 139, 34));
        totalOrdersLabel = createStatLabel("0", new Color(70, 130, 180));
        avgOrderValueLabel = createStatLabel("₱0.00", new Color(255, 140, 0));
        totalItemsLabel = createStatLabel("0", new Color(138, 43, 226));
    }

    private JLabel createStatLabel(String text, Color color) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(new Font("SansSerif", Font.BOLD, 24));
        label.setForeground(color);
        label.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(color.darker(), 2),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        label.setBackground(Color.WHITE);
        label.setOpaque(true);
        return label;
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
        JLabel titleLabel = new JLabel("Sales Reports & Analytics", SwingConstants.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        titleLabel.setForeground(new Color(139, 69, 19));
        titlePanel.add(titleLabel, BorderLayout.CENTER);

        // Filter panel
        JPanel filterPanel = new JPanel(new GridBagLayout());
        filterPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(180, 180, 180)),
            "Report Filters",
            0, 0,
            new Font("SansSerif", Font.BOLD, 14),
            new Color(139, 69, 19)
        ));
        filterPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0;
        filterPanel.add(new JLabel("Start Date:"), gbc);
        gbc.gridx = 1;
        filterPanel.add(startDateSpinner, gbc);

        gbc.gridx = 2;
        filterPanel.add(new JLabel("End Date:"), gbc);
        gbc.gridx = 3;
        filterPanel.add(endDateSpinner, gbc);

        gbc.gridx = 4;
        filterPanel.add(new JLabel("Period:"), gbc);
        gbc.gridx = 5;
        filterPanel.add(periodComboBox, gbc);

        gbc.gridx = 6; gbc.gridy = 0; gbc.weightx = 1.0;
        filterPanel.add(Box.createHorizontalGlue(), gbc);

        gbc.gridx = 7; gbc.weightx = 0;
        filterPanel.add(generateButton, gbc);
        gbc.gridx = 8;
        filterPanel.add(refreshButton, gbc);

        // Summary cards panel
        JPanel summaryCardsPanel = new JPanel(new GridLayout(1, 4, 15, 15));
        summaryCardsPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        summaryCardsPanel.setBackground(new Color(245, 245, 245));

        summaryCardsPanel.add(createStatCard("Total Revenue", totalRevenueLabel));
        summaryCardsPanel.add(createStatCard("Total Orders", totalOrdersLabel));
        summaryCardsPanel.add(createStatCard("Avg Order Value", avgOrderValueLabel));
        summaryCardsPanel.add(createStatCard("Items Sold", totalItemsLabel));

        // Tabbed pane for detailed reports
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("SansSerif", Font.BOLD, 13));

        tabbedPane.addTab("Summary", createScrollPane(summaryTable));
        tabbedPane.addTab("Daily Sales", createScrollPane(dailyTable));
        tabbedPane.addTab("By Category", createScrollPane(categoryTable));
        tabbedPane.addTab("By Product", createScrollPane(productTable));

        // Center panel
        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(0, 20, 20, 20));
        centerPanel.add(filterPanel, BorderLayout.NORTH);
        centerPanel.add(summaryCardsPanel, BorderLayout.CENTER);
        centerPanel.add(tabbedPane, BorderLayout.SOUTH);

        add(titlePanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
    }

    private JPanel createStatCard(String title, JLabel valueLabel) {
        JPanel card = new JPanel(new BorderLayout(5, 5));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        titleLabel.setForeground(new Color(100, 100, 100));

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private JScrollPane createScrollPane(JTable table) {
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        return scrollPane;
    }

    private void setupEventHandlers() {
        generateButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                generateReport();
            }
        });

        refreshButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                generateReport();
            }
        });

        // Enter key support for date spinners
        startDateSpinner.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyPressed(java.awt.event.KeyEvent e) {
                if (e.getKeyCode() == java.awt.event.KeyEvent.VK_ENTER) {
                    generateReport();
                }
            }
        });

        endDateSpinner.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyPressed(java.awt.event.KeyEvent e) {
                if (e.getKeyCode() == java.awt.event.KeyEvent.VK_ENTER) {
                    generateReport();
                }
            }
        });

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    }

    private void setDefaultDates() {
        LocalDate today = LocalDate.now();
        LocalDate firstDayOfMonth = today.withDayOfMonth(1);

        startDateSpinner.setValue(java.sql.Date.valueOf(firstDayOfMonth));
        endDateSpinner.setValue(java.sql.Date.valueOf(today));
    }

    private void generateReport() {
        Date startDate = (Date) startDateSpinner.getValue();
        Date endDate = (Date) endDateSpinner.getValue();

        if (startDate.after(endDate)) {
            JOptionPane.showMessageDialog(this, "Start date must be before end date!", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Timestamp startTs = new Timestamp(startDate.getTime());
        Timestamp endTs = new Timestamp(endDate.getTime());

        // Run report generation in background
        SwingWorker<SalesReportData, Void> worker = new SwingWorker<SalesReportData, Void>() {
            @Override
            protected SalesReportData doInBackground() {
                return buildSalesReport(startTs, endTs);
            }

            @Override
            protected void done() {
                try {
                    SalesReportData data = get();
                    updateUI(data);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(SalesReportFrame.this,
                        "Error generating report: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    ex.printStackTrace();
                }
            }
        };
        worker.execute();
    }

    private SalesReportData buildSalesReport(Timestamp start, Timestamp end) {
        SalesReportData data = new SalesReportData();
        List<Sales> rows = salesService.getSalesByDateRange(start, end);
        java.util.Set<Integer> customers = new java.util.HashSet<>();
        java.util.Set<Integer> products = new java.util.HashSet<>();
        java.util.Map<String, DailySales> daily = new java.util.TreeMap<>();
        java.util.Map<Integer, ProductSales> productTotals = new java.util.LinkedHashMap<>();
        java.util.Map<Integer, CategorySales> categoryTotals = new java.util.LinkedHashMap<>();
        for (Sales sale : rows) {
            if (sale.getTotalAmount() != null) data.totalRevenue = data.totalRevenue.add(sale.getTotalAmount());
            data.totalOrders++;
            customers.add(sale.getCustomerId());
            String day = new SimpleDateFormat("yyyy-MM-dd").format(sale.getSaleDate());
            DailySales ds = daily.get(day);
            if (ds == null) { ds = new DailySales(); ds.date = sale.getSaleDate(); ds.revenue = BigDecimal.ZERO; daily.put(day, ds); }
            ds.orders++;
            if (sale.getTotalAmount() != null) ds.revenue = ds.revenue.add(sale.getTotalAmount());
            for (model.OrderItem item : salesService.getOrderItemsForReport(sale.getOrderId())) {
                data.totalItems += item.getQuantity();
                ds.itemsSold += item.getQuantity();
                model.Product product = productService.getProductById(item.getProductId());
                if (product == null) continue;
                products.add(product.getProductId());
                BigDecimal amount = item.getSubtotal() == null ? BigDecimal.ZERO : item.getSubtotal();
                ProductSales ps = productTotals.get(product.getProductId());
                if (ps == null) {
                    ps = new ProductSales();
                    ps.productName = product.getName();
                    model.Category category = categoryService.getCategoryById(product.getCategoryId());
                    ps.categoryName = category == null ? "Uncategorized" : category.getName();
                    ps.revenue = BigDecimal.ZERO;
                    productTotals.put(product.getProductId(), ps);
                }
                ps.quantitySold += item.getQuantity(); ps.revenue = ps.revenue.add(amount);
                model.Category category = categoryService.getCategoryById(product.getCategoryId());
                int categoryId = product.getCategoryId();
                CategorySales cs = categoryTotals.get(categoryId);
                if (cs == null) { cs = new CategorySales(); cs.categoryName = category == null ? "Uncategorized" : category.getName(); cs.revenue = BigDecimal.ZERO; categoryTotals.put(categoryId, cs); }
                cs.orderIds.add(sale.getOrderId());
                cs.orders = cs.orderIds.size();
                cs.itemsSold += item.getQuantity();
                cs.revenue = cs.revenue.add(amount);
            }
        }
        data.uniqueCustomers = customers.size();
        data.uniqueProducts = products.size();
        data.avgOrderValue = data.totalOrders == 0 ? BigDecimal.ZERO : data.totalRevenue.divide(BigDecimal.valueOf(data.totalOrders), 2, java.math.RoundingMode.HALF_UP);
        data.dailySales.addAll(daily.values());
        data.productSales.addAll(productTotals.values());
        data.categorySales.addAll(categoryTotals.values());
        return data;
    }

    private void updateUI(SalesReportData data) {
        // Update summary cards
        totalRevenueLabel.setText("₱" + CURRENCY_FORMAT.format(data.totalRevenue));
        totalOrdersLabel.setText(String.valueOf(data.totalOrders));
        avgOrderValueLabel.setText("₱" + CURRENCY_FORMAT.format(data.avgOrderValue));
        totalItemsLabel.setText(String.valueOf(data.totalItems));

        // Update summary table
        summaryTableModel.setRowCount(0);
        summaryTableModel.addRow(new Object[]{"Report Period", DATE_FORMAT.format(startDateSpinner.getValue()) + " to " + DATE_FORMAT.format(endDateSpinner.getValue())});
        summaryTableModel.addRow(new Object[]{"Total Revenue", "₱" + CURRENCY_FORMAT.format(data.totalRevenue)});
        summaryTableModel.addRow(new Object[]{"Total Orders", data.totalOrders});
        summaryTableModel.addRow(new Object[]{"Total Items Sold", data.totalItems});
        summaryTableModel.addRow(new Object[]{"Average Order Value", "₱" + CURRENCY_FORMAT.format(data.avgOrderValue)});
        summaryTableModel.addRow(new Object[]{"Unique Customers", data.uniqueCustomers});
        summaryTableModel.addRow(new Object[]{"Unique Products Sold", data.uniqueProducts});

        // Update daily sales table
        dailyTableModel.setRowCount(0);
        for (DailySales ds : data.dailySales) {
            dailyTableModel.addRow(new Object[]{
                DATE_FORMAT.format(ds.date),
                ds.orders,
                ds.itemsSold,
                "₱" + CURRENCY_FORMAT.format(ds.revenue)
            });
        }

        // Update category sales table
        categoryTableModel.setRowCount(0);
        for (CategorySales cs : data.categorySales) {
            double percentage = data.totalRevenue.compareTo(BigDecimal.ZERO) > 0
                ? cs.revenue.divide(data.totalRevenue, 4, java.math.RoundingMode.HALF_UP).multiply(new BigDecimal("100")).doubleValue()
                : 0.0;
            categoryTableModel.addRow(new Object[]{
                cs.categoryName,
                cs.orders,
                cs.itemsSold,
                "₱" + CURRENCY_FORMAT.format(cs.revenue),
                String.format("%.1f%%", percentage)
            });
        }

        // Update product sales table
        productTableModel.setRowCount(0);
        for (ProductSales ps : data.productSales) {
            productTableModel.addRow(new Object[]{
                ps.productName,
                ps.categoryName,
                ps.quantitySold,
                "₱" + CURRENCY_FORMAT.format(ps.revenue)
            });
        }
    }

    private void configureFrame() {
        setTitle("Bakery Ordering System - Sales Reports");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(true);
        setMinimumSize(new Dimension(1000, 700));
        pack();
        setLocationRelativeTo(null);
    }

    // Inner data classes for report data
    private static class SalesReportData {
        BigDecimal totalRevenue = BigDecimal.ZERO;
        int totalOrders = 0;
        BigDecimal avgOrderValue = BigDecimal.ZERO;
        int totalItems = 0;
        int uniqueCustomers = 0;
        int uniqueProducts = 0;
        List<DailySales> dailySales = new java.util.ArrayList<>();
        List<CategorySales> categorySales = new java.util.ArrayList<>();
        List<ProductSales> productSales = new java.util.ArrayList<>();
    }

    private static class DailySales {
        Date date;
        int orders;
        int itemsSold;
        BigDecimal revenue;
    }

    private static class CategorySales {
        String categoryName;
        int orders;
        int itemsSold;
        BigDecimal revenue;
        java.util.Set<Integer> orderIds = new java.util.HashSet<>();
    }

    private static class ProductSales {
        String productName;
        String categoryName;
        int quantitySold;
        BigDecimal revenue;
    }
}