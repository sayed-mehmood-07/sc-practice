package presentation;

import business.PaymentService;
import model.Payment;
import model.Staff;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class PaymentManagementFrame extends JFrame {
    private final PaymentService paymentService = new PaymentService();
    private final Staff currentStaff;

    private JTable paymentTable;
    private DefaultTableModel paymentTableModel;
    private JTextField orderIdField;
    private JTextField methodField;
    private JTextField amountField;
    private JTextField dateField;
    private JTextField notesField;
    private JComboBox<String> statusComboBox;
    private JButton addButton;
    private JButton updateButton;
    private JButton deleteButton;
    private JButton clearButton;

    public PaymentManagementFrame(Staff currentStaff) {
        this.currentStaff = currentStaff;
        initializeComponents();
        setupLayout();
        setupEventHandlers();
        configureFrame();
        loadPayments();
    }

    private void initializeComponents() {
        // Payment table
        String[] columns = {"ID", "Method", "Amount", "Date", "Status", "Notes"};
        paymentTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        paymentTable = new JTable(paymentTableModel);
        paymentTable.setRowHeight(25);
        paymentTable.setFont(new Font("SansSerif", Font.PLAIN, 13));
        paymentTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));

        // Form fields
        orderIdField = new JTextField(15);
        methodField = new JTextField(15);
        amountField = new JTextField(15);
        dateField = new JTextField(15);
        notesField = new JTextField(15);

        statusComboBox = new JComboBox<>(new String[]{"pending", "completed", "failed", "refunded"});
        statusComboBox.setSelectedIndex(-1);

        // Buttons
        addButton = new JButton("Add");
        updateButton = new JButton("Update");
        deleteButton = new JButton("Delete");
        clearButton = new JButton("Clear");
    }

    private void setupLayout() {
        setLayout(new BorderLayout(10, 10));

        // Form panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(180, 180, 180)),
            "Payment Details",
            0, 0,
            new Font("SansSerif", Font.BOLD, 14),
            new Color(139, 69, 19)
        ));
        formPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Order ID:"), gbc);
        gbc.gridx = 1;
        formPanel.add(orderIdField, gbc);
        gbc.gridx = 2; gbc.gridy = 0;
        formPanel.add(new JLabel("Method:"), gbc);
        gbc.gridx = 3;
        formPanel.add(methodField, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 1;
        formPanel.add(new JLabel("Amount:"), gbc);
        gbc.gridx = 1;
        formPanel.add(amountField, gbc);
        gbc.gridwidth = 1;

        gbc.gridx = 2; gbc.gridy = 1;
        formPanel.add(new JLabel("Date (yyyy-mm-dd):"), gbc);
        gbc.gridx = 3;
        formPanel.add(dateField, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 1;
        formPanel.add(new JLabel("Status:"), gbc);
        gbc.gridx = 1;
        formPanel.add(statusComboBox, gbc);
        gbc.gridwidth = 1;

        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(new JLabel("Notes:"), gbc);
        gbc.gridx = 1; gbc.gridy = 3; gbc.gridwidth = 3;
        formPanel.add(notesField, gbc);
        gbc.gridwidth = 1;

        // Buttons panel
        JPanel buttonsPanel = new JPanel();
        buttonsPanel.add(addButton);
        buttonsPanel.add(updateButton);
        buttonsPanel.add(deleteButton);
        buttonsPanel.add(clearButton);

        // Table panel
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));
        tablePanel.add(new JScrollPane(paymentTable), BorderLayout.CENTER);

        // Add components
        add(formPanel, BorderLayout.NORTH);
        add(buttonsPanel, BorderLayout.CENTER);
        add(tablePanel, BorderLayout.SOUTH);
    }

    private void setupEventHandlers() {
        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addPayment();
            }
        });

        updateButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                updatePayment();
            }
        });

        deleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deletePayment();
            }
        });

        clearButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                clearFields();
            }
        });

        // Enter key support
        methodField.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyPressed(java.awt.event.KeyEvent e) {
                if (e.getKeyCode() == java.awt.event.KeyEvent.VK_ENTER) {
                    amountField.requestFocus();
                }
            }
        });
        amountField.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyPressed(java.awt.event.KeyEvent e) {
                if (e.getKeyCode() == java.awt.event.KeyEvent.VK_ENTER) {
                    dateField.requestFocus();
                }
            }
        });
        dateField.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyPressed(java.awt.event.KeyEvent e) {
                if (e.getKeyCode() == java.awt.event.KeyEvent.VK_ENTER) {
                    statusComboBox.requestFocus();
                }
            }
        });
        notesField.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyPressed(java.awt.event.KeyEvent e) {
                if (e.getKeyCode() == java.awt.event.KeyEvent.VK_ENTER) {
                    addButton.doClick();
                }
            }
        });

        // Table row selection
        paymentTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                int row = paymentTable.getSelectedRow();
                if (row >= 0) {
                    int selectedPaymentId = (Integer) paymentTable.getValueAt(row, 0);
                    Payment selectedPayment = paymentService.getPaymentById(selectedPaymentId);
                    orderIdField.setText(selectedPayment == null ? "" : String.valueOf(selectedPayment.getOrderId()));
                    methodField.setText(paymentTable.getValueAt(row, 1).toString());
                    amountField.setText(paymentTable.getValueAt(row, 2).toString());
                    dateField.setText(paymentTable.getValueAt(row, 3).toString());
                    statusComboBox.setSelectedItem(paymentTable.getValueAt(row, 4).toString());
                    notesField.setText(paymentTable.getValueAt(row, 5).toString());
                }
            }
        });
    }

    private void loadPayments() {
        SwingWorker<List<Payment>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<Payment> doInBackground() {
                return paymentService.getAllPayments();
            }

            @Override
            protected void done() {
                try {
                    paymentTableModel.setRowCount(0);
                    List<Payment> paymentList = get();
                    for (Payment p : paymentList) {
                        paymentTableModel.addRow(new Object[]{
                            p.getPaymentId(),
                            p.getMethod(),
                            p.getAmount(),
                            p.getDate(),
                            p.getStatus(),
                            p.getNotes()
                        });
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(PaymentManagementFrame.this,
                        "Error loading payments: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    ex.printStackTrace();
                }
            }
        };
        worker.execute();
    }

    private void addPayment() {
        String method = methodField.getText().trim();
        String amount = amountField.getText().trim();
        String date = dateField.getText().trim();
        String status = (String) statusComboBox.getSelectedItem();
        String notes = notesField.getText().trim();

        if (method.isEmpty() || amount.isEmpty() || date.isEmpty() || status == null) {
            JOptionPane.showMessageDialog(this, "All fields are required!", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int orderId;
        try { orderId = Integer.parseInt(orderIdField.getText().trim()); } catch (NumberFormatException ex) { JOptionPane.showMessageDialog(this, "Enter a valid order ID."); return; }
        Payment payment = new Payment();
        payment.setOrderId(orderId);
        payment.setMethod(method);
        payment.setAmount(amount);
        payment.setDate(date);
        payment.setStatus(status);
        payment.setNotes(notes);

        SwingWorker<Payment, Void> worker = new SwingWorker<>() {
            @Override
            protected Payment doInBackground() {
                return paymentService.addPayment(payment);
            }

            @Override
            protected void done() {
                try {
                    Payment created = get();
                    paymentTableModel.addRow(new Object[]{
                        created.getPaymentId(),
                        created.getMethod(),
                        created.getAmount(),
                        created.getDate(),
                        created.getStatus(),
                        created.getNotes()
                    });
                    clearFields();
                    loadPayments();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(PaymentManagementFrame.this,
                        "Error adding payment: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    ex.printStackTrace();
                }
            }
        };
        worker.execute();
    }

    private void updatePayment() {
        int selectedRow = paymentTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a payment to update!", "Selection Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int paymentId = (Integer) paymentTable.getValueAt(selectedRow, 0);
        String method = methodField.getText().trim();
        String amount = amountField.getText().trim();
        String date = dateField.getText().trim();
        String status = (String) statusComboBox.getSelectedItem();
        String notes = notesField.getText().trim();

        if (method.isEmpty() || amount.isEmpty() || date.isEmpty() || status == null) {
            JOptionPane.showMessageDialog(this, "All fields are required!", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int orderId;
        try { orderId = Integer.parseInt(orderIdField.getText().trim()); } catch (NumberFormatException ex) { JOptionPane.showMessageDialog(this, "Enter a valid order ID."); return; }
        Payment payment = new Payment();
        payment.setPaymentId(paymentId);
        payment.setOrderId(orderId);
        payment.setMethod(method);
        payment.setAmount(amount);
        payment.setDate(date);
        payment.setStatus(status);
        payment.setNotes(notes);

        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() {
                paymentService.updatePayment(payment);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    loadPayments();
                    clearFields();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(PaymentManagementFrame.this,
                        "Error updating payment: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    ex.printStackTrace();
                }
            }
        };
        worker.execute();
    }

    private void deletePayment() {
        int selectedRow = paymentTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a payment to delete!", "Selection Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int paymentId = (Integer) paymentTable.getValueAt(selectedRow, 0);

        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() {
                paymentService.deletePayment(paymentId);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    loadPayments();
                    clearFields();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(PaymentManagementFrame.this,
                        "Error deleting payment: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    ex.printStackTrace();
                }
            }
        };
        worker.execute();
    }

    private void clearFields() {
        methodField.setText("");
        amountField.setText("");
        dateField.setText("");
        statusComboBox.setSelectedIndex(-1);
        notesField.setText("");
    }

    private void configureFrame() {
        setTitle("Bakery Ordering System - Payment Management");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(true);
        setMinimumSize(new Dimension(800, 500));
        pack();
        setLocationRelativeTo(null);
    }
}