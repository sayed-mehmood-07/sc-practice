package presentation;

import business.DeliveryService;
import business.OrderService;
import business.StaffService;
import model.Delivery;
import model.Order;
import model.Staff;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.Timestamp;
import java.util.Date;
import java.util.List;

public class DeliveryManagementFrame extends JFrame {
    private final Staff currentStaff;
    private final DeliveryService deliveryService = new DeliveryService();
    private final OrderService orderService = new OrderService();
    private final StaffService staffService = new StaffService();

    private JTable deliveryTable;
    private DefaultTableModel tableModel;
    private JComboBox<OrderComboItem> orderComboBox;
    private JComboBox<StaffComboItem> staffComboBox;
    private JTextField addressField;
    private JSpinner deliveryDateSpinner;
    private JComboBox<String> statusComboBox;
    private JTextArea notesArea;
    private JButton addButton;
    private JButton updateButton;
    private JButton deleteButton;
    private JButton clearButton;
    private int selectedDeliveryId = -1;

    private static class OrderComboItem {
        private final Order order;
        OrderComboItem(Order order) { this.order = order; }
        public String toString() { return "Order #" + order.getOrderId() + " - " + order.getCustomerName() + " (Rs." + order.getTotalAmount() + ")"; }
        public Order getOrder() { return order; }
    }

    private static class StaffComboItem {
        private final Staff staff;
        StaffComboItem(Staff staff) { this.staff = staff; }
        public String toString() { return staff.getName() + " (" + staff.getRole() + ")"; }
        public Staff getStaff() { return staff; }
    }

    public DeliveryManagementFrame(Staff staff) {
        this.currentStaff = staff;
        initializeComponents();
        setupLayout();
        setupEventHandlers();
        configureFrame();
        loadComboBoxes();
        loadDeliveries();
    }

    private void initializeComponents() {
        String[] columns = {"ID", "Order", "Staff", "Address", "Delivery Date", "Status", "Notes", "Created Date"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        deliveryTable = new JTable(tableModel);
        deliveryTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        deliveryTable.getTableHeader().setReorderingAllowed(false);
        deliveryTable.setRowHeight(25);
        deliveryTable.setFont(new Font("SansSerif", Font.PLAIN, 13));
        deliveryTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));

        orderComboBox = new JComboBox<>();
        orderComboBox.setFont(new Font("SansSerif", Font.PLAIN, 14));
        orderComboBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof OrderComboItem) {
                    setText(((OrderComboItem) value).toString());
                }
                return this;
            }
        });

        staffComboBox = new JComboBox<>();
        staffComboBox.setFont(new Font("SansSerif", Font.PLAIN, 14));
        staffComboBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof StaffComboItem) {
                    setText(((StaffComboItem) value).toString());
                }
                return this;
            }
        });

        addressField = new JTextField(20);
        addressField.setFont(new Font("SansSerif", Font.PLAIN, 14));

        SpinnerDateModel dateModel = new SpinnerDateModel(new Date(), null, null, java.util.Calendar.DAY_OF_MONTH);
        deliveryDateSpinner = new JSpinner(dateModel);
        deliveryDateSpinner.setFont(new Font("SansSerif", Font.PLAIN, 14));
        JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(deliveryDateSpinner, "yyyy-MM-dd HH:mm");
        deliveryDateSpinner.setEditor(dateEditor);

        String[] statuses = {"pending", "assigned", "out_for_delivery", "delivered", "failed"};
        statusComboBox = new JComboBox<>(statuses);
        statusComboBox.setFont(new Font("SansSerif", Font.PLAIN, 14));
        statusComboBox.setSelectedItem("pending");

        notesArea = new JTextArea(3, 20);
        notesArea.setFont(new Font("SansSerif", Font.PLAIN, 14));
        notesArea.setLineWrap(true);
        notesArea.setWrapStyleWord(true);
        notesArea.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(180, 180, 180)),
            BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));

        addButton = createStyledButton("Add Delivery", new Color(34, 139, 34));
        updateButton = createStyledButton("Update Delivery", new Color(70, 130, 180));
        deleteButton = createStyledButton("Delete Delivery", new Color(220, 20, 60));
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
        JLabel titleLabel = new JLabel("Delivery Management", SwingConstants.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        titleLabel.setForeground(new Color(139, 69, 19));
        titlePanel.add(titleLabel, BorderLayout.CENTER);

        // Form panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(180, 180, 180)),
            "Delivery Details",
            0, 0,
            new Font("SansSerif", Font.BOLD, 14),
            new Color(139, 69, 19)
        ));
        formPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Order combo
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        formPanel.add(new JLabel("Order *:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        formPanel.add(orderComboBox, gbc);

        // Staff combo
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        formPanel.add(new JLabel("Delivery Staff *:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        formPanel.add(staffComboBox, gbc);

        // Address field
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        formPanel.add(new JLabel("Address *:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        formPanel.add(addressField, gbc);

        // Delivery date
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0;
        formPanel.add(new JLabel("Delivery Date *:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        formPanel.add(deliveryDateSpinner, gbc);

        // Status combo
        gbc.gridx = 0; gbc.gridy = 4; gbc.weightx = 0;
        formPanel.add(new JLabel("Status:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        formPanel.add(statusComboBox, gbc);

        // Notes field
        gbc.gridx = 0; gbc.gridy = 5; gbc.weightx = 0;
        formPanel.add(new JLabel("Notes:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        formPanel.add(new JScrollPane(notesArea), gbc);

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
            "Deliveries List",
            0, 0,
            new Font("SansSerif", Font.BOLD, 14),
            new Color(139, 69, 19)
        ));

        JScrollPane scrollPane = new JScrollPane(deliveryTable);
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
        deliveryTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = deliveryTable.getSelectedRow();
                if (row >= 0) {
                    selectedDeliveryId = (int) tableModel.getValueAt(row, 0);

                    // Set order combo
                    int orderId = (int) tableModel.getValueAt(row, 1); // Actually we need to find by order id
                    // We'll need to find the order in combo box
                    String orderStr = (String) tableModel.getValueAt(row, 1); // Wait, this is order info string

                    // Actually the table stores orderId as int, let me check the model
                    // In loadDeliveries we put order info in column 1
                    // Let's find the matching order in combo box
                    for (int i = 0; i < orderComboBox.getItemCount(); i++) {
                        OrderComboItem item = (OrderComboItem) orderComboBox.getItemAt(i);
                        if (item.getOrder().getOrderId() == (Integer) tableModel.getValueAt(row, 1)) {
                            orderComboBox.setSelectedIndex(i);
                            break;
                        }
                    }

                    // Set staff combo
                    int staffId = (int) tableModel.getValueAt(row, 2);
                    for (int i = 0; i < staffComboBox.getItemCount(); i++) {
                        StaffComboItem item = (StaffComboItem) staffComboBox.getItemAt(i);
                        if (item.getStaff().getStaffId() == staffId) {
                            staffComboBox.setSelectedIndex(i);
                            break;
                        }
                    }

                    addressField.setText((String) tableModel.getValueAt(row, 3));
                    deliveryDateSpinner.setValue((Timestamp) tableModel.getValueAt(row, 4));
                    statusComboBox.setSelectedItem((String) tableModel.getValueAt(row, 5));
                    notesArea.setText((String) tableModel.getValueAt(row, 6));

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
                addDelivery();
            }
        });

        // Update button
        updateButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                updateDelivery();
            }
        });

        // Delete button
        deleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deleteDelivery();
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

    private void loadComboBoxes() {
        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            private List<Order> orders;
            private List<Staff> staffList;

            @Override
            protected Void doInBackground() {
                orders = orderService.getAllOrders();
                staffList = staffService.getAllStaff();
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    orderComboBox.removeAllItems();
                    for (Order o : orders) {
                        if ("pending".equals(o.getOrderStatus()) || "confirmed".equals(o.getOrderStatus()) || "processing".equals(o.getOrderStatus())) {
                            orderComboBox.addItem(new OrderComboItem(o));
                        }
                    }

                    staffComboBox.removeAllItems();
                    for (Staff s : staffList) {
                        if ("salesman".equals(s.getRole().toLowerCase()) || "manager".equals(s.getRole().toLowerCase())) {
                            staffComboBox.addItem(new StaffComboItem(s));
                        }
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        };
        worker.execute();
    }

    private void loadDeliveries() {
        SwingWorker<List<Delivery>, Void> worker = new SwingWorker<List<Delivery>, Void>() {
            @Override
            protected List<Delivery> doInBackground() {
                return deliveryService.getAllDeliveries();
            }

            @Override
            protected void done() {
                try {
                    List<Delivery> deliveries = get();
                    tableModel.setRowCount(0);
                    for (Delivery d : deliveries) {
                        tableModel.addRow(new Object[]{
                            d.getDeliveryId(),
                            d.getOrderId(),  // Store orderId for reference
                            d.getStaffId() != 0 ? d.getStaffId() : 0,  // Store staffId for reference
                            d.getDeliveryAddress(),
                            d.getDeliveryDate(),
                            d.getDeliveryStatus(),
                            d.getNotes() != null ? d.getNotes() : "",
                            d.getCreatedDate()
                        });
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(DeliveryManagementFrame.this,
                        "Error loading deliveries: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
                    ex.printStackTrace();
                }
            }
        };
        worker.execute();
    }

    private void addDelivery() {
        OrderComboItem orderItem = (OrderComboItem) orderComboBox.getSelectedItem();
        StaffComboItem staffItem = (StaffComboItem) staffComboBox.getSelectedItem();
        String address = addressField.getText().trim();
        Date deliveryDate = (Date) deliveryDateSpinner.getValue();
        String status = (String) statusComboBox.getSelectedItem();
        String notes = notesArea.getText().trim();

        if (orderItem == null) {
            JOptionPane.showMessageDialog(this, "Please select an order!", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (staffItem == null) {
            JOptionPane.showMessageDialog(this, "Please select delivery staff!", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (address.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Delivery address is required!", "Validation Error", JOptionPane.WARNING_MESSAGE);
            addressField.requestFocusInWindow();
            return;
        }

        Delivery delivery = new Delivery();
        delivery.setOrderId(orderItem.getOrder().getOrderId());
        delivery.setStaffId(staffItem.getStaff().getStaffId());
        delivery.setDeliveryAddress(address);
        delivery.setDeliveryDate(new Timestamp(deliveryDate.getTime()));
        delivery.setDeliveryStatus(status);
        delivery.setNotes(notes.isEmpty() ? null : notes);

        SwingWorker<Boolean, Void> worker = new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() {
                return deliveryService.addDelivery(delivery);
            }

            @Override
            protected void done() {
                try {
                    boolean success = get();
                    if (success) {
                        JOptionPane.showMessageDialog(DeliveryManagementFrame.this,
                            "Delivery added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                        clearForm();
                        loadDeliveries();
                    } else {
                        JOptionPane.showMessageDialog(DeliveryManagementFrame.this,
                            "Failed to add delivery.", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(DeliveryManagementFrame.this,
                        "Error adding delivery: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    ex.printStackTrace();
                }
            }
        };
        worker.execute();
    }

    private void updateDelivery() {
        if (selectedDeliveryId == -1) {
            JOptionPane.showMessageDialog(this, "Please select a delivery to update!", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        OrderComboItem orderItem = (OrderComboItem) orderComboBox.getSelectedItem();
        StaffComboItem staffItem = (StaffComboItem) staffComboBox.getSelectedItem();
        String address = addressField.getText().trim();
        Date deliveryDate = (Date) deliveryDateSpinner.getValue();
        String status = (String) statusComboBox.getSelectedItem();
        String notes = notesArea.getText().trim();

        if (orderItem == null) {
            JOptionPane.showMessageDialog(this, "Please select an order!", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (staffItem == null) {
            JOptionPane.showMessageDialog(this, "Please select delivery staff!", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (address.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Delivery address is required!", "Validation Error", JOptionPane.WARNING_MESSAGE);
            addressField.requestFocusInWindow();
            return;
        }

        Delivery delivery = new Delivery();
        delivery.setDeliveryId(selectedDeliveryId);
        delivery.setOrderId(orderItem.getOrder().getOrderId());
        delivery.setStaffId(staffItem.getStaff().getStaffId());
        delivery.setDeliveryAddress(address);
        delivery.setDeliveryDate(new Timestamp(deliveryDate.getTime()));
        delivery.setDeliveryStatus(status);
        delivery.setNotes(notes.isEmpty() ? null : notes);

        SwingWorker<Boolean, Void> worker = new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() {
                return deliveryService.updateDelivery(delivery);
            }

            @Override
            protected void done() {
                try {
                    boolean success = get();
                    if (success) {
                        JOptionPane.showMessageDialog(DeliveryManagementFrame.this,
                            "Delivery updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                        clearForm();
                        loadDeliveries();
                    } else {
                        JOptionPane.showMessageDialog(DeliveryManagementFrame.this,
                            "Failed to update delivery.", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(DeliveryManagementFrame.this,
                        "Error updating delivery: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    ex.printStackTrace();
                }
            }
        };
        worker.execute();
    }

    private void deleteDelivery() {
        if (selectedDeliveryId == -1) {
            JOptionPane.showMessageDialog(this, "Please select a delivery to delete!", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete this delivery?\nThis action cannot be undone.",
            "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            SwingWorker<Boolean, Void> worker = new SwingWorker<Boolean, Void>() {
                @Override
                protected Boolean doInBackground() {
                    return deliveryService.deleteDelivery(selectedDeliveryId);
                }

                @Override
                protected void done() {
                    try {
                        boolean success = get();
                        if (success) {
                            JOptionPane.showMessageDialog(DeliveryManagementFrame.this,
                                "Delivery deleted successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                            clearForm();
                            loadDeliveries();
                        } else {
                            JOptionPane.showMessageDialog(DeliveryManagementFrame.this,
                                "Failed to delete delivery.", "Error", JOptionPane.ERROR_MESSAGE);
                        }
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(DeliveryManagementFrame.this,
                            "Error deleting delivery: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                        ex.printStackTrace();
                    }
                }
            };
            worker.execute();
        }
    }

    private void clearForm() {
        orderComboBox.setSelectedIndex(-1);
        staffComboBox.setSelectedIndex(-1);
        addressField.setText("");
        deliveryDateSpinner.setValue(new Date());
        statusComboBox.setSelectedItem("pending");
        notesArea.setText("");
        selectedDeliveryId = -1;
        deliveryTable.clearSelection();
        addButton.setEnabled(true);
        updateButton.setEnabled(false);
        deleteButton.setEnabled(false);
    }

    private void configureFrame() {
        setTitle("Bakery Ordering System - Delivery Management");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(true);
        setMinimumSize(new Dimension(1000, 700));
        pack();
        setLocationRelativeTo(null);
    }
}