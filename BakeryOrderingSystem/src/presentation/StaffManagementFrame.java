package presentation;

import business.StaffService;
import model.Staff;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class StaffManagementFrame extends JFrame {
    private final StaffService staffService = new StaffService();
    private final Staff currentStaff;

    private JTable staffTable;
    private DefaultTableModel staffTableModel;
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JTextField fullNameField;
    private JTextField phoneField;
    private JTextField emailField;
    private JComboBox<String> roleComboBox;
    private JCheckBox activeCheckBox;
    private JButton addButton;
    private JButton updateButton;
    private JButton deleteButton;
    private JButton clearButton;

    public StaffManagementFrame(Staff currentStaff) {
        this.currentStaff = currentStaff;
        initializeComponents();
        setupLayout();
        setupEventHandlers();
        configureFrame();
        loadStaff();
    }

    private void initializeComponents() {
        // Staff table
        String[] columns = {"ID", "Username", "Full Name", "Role", "Phone", "Email", "Active"};
        staffTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        staffTable = new JTable(staffTableModel);
        staffTable.setRowHeight(25);
        staffTable.setFont(new Font("SansSerif", Font.PLAIN, 13));
        staffTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));

        // Form fields
        usernameField = new JTextField(15);
        passwordField = new JPasswordField(15);
        fullNameField = new JTextField(15);
        phoneField = new JTextField(15);
        emailField = new JTextField(15);

        roleComboBox = new JComboBox<>(new String[]{"admin", "manager", "salesman"});
        roleComboBox.setSelectedIndex(-1);

        activeCheckBox = new JCheckBox("Active");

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
            "Staff Details",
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
        formPanel.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1;
        formPanel.add(usernameField, gbc);

        gbc.gridx = 2; gbc.gridy = 0; gbc.gridwidth = 2;
        formPanel.add(new JLabel("Password:"), gbc);
        gbc.gridx = 3;
        formPanel.add(passwordField, gbc);
        gbc.gridwidth = 1;

        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("Full Name:"), gbc);
        gbc.gridx = 1;
        formPanel.add(fullNameField, gbc);

        gbc.gridx = 2; gbc.gridy = 1; gbc.gridwidth = 2;
        formPanel.add(new JLabel("Role:"), gbc);
        gbc.gridx = 3;
        formPanel.add(roleComboBox, gbc);
        gbc.gridwidth = 1;

        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("Phone:"), gbc);
        gbc.gridx = 1;
        formPanel.add(phoneField, gbc);

        gbc.gridx = 2; gbc.gridy = 2; gbc.gridwidth = 2;
        formPanel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 3;
        formPanel.add(emailField, gbc);
        gbc.gridwidth = 1;

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        formPanel.add(new JLabel("Active:"), gbc);
        gbc.gridx = 3;
        formPanel.add(activeCheckBox, gbc);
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
        tablePanel.add(new JScrollPane(staffTable), BorderLayout.CENTER);

        // Add components
        add(formPanel, BorderLayout.NORTH);
        add(tablePanel, BorderLayout.CENTER);
        add(buttonsPanel, BorderLayout.SOUTH);
    }

    private void setupEventHandlers() {
        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addStaff();
            }
        });

        updateButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                updateStaff();
            }
        });

        deleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deleteStaff();
            }
        });

        clearButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                clearFields();
            }
        });

        // Enter key support
        usernameField.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyPressed(java.awt.event.KeyEvent e) {
                if (e.getKeyCode() == java.awt.event.KeyEvent.VK_ENTER) {
                    passwordField.requestFocus();
                }
            }
        });
        passwordField.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyPressed(java.awt.event.KeyEvent e) {
                if (e.getKeyCode() == java.awt.event.KeyEvent.VK_ENTER) {
                    fullNameField.requestFocus();
                }
            }
        });
        fullNameField.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyPressed(java.awt.event.KeyEvent e) {
                if (e.getKeyCode() == java.awt.event.KeyEvent.VK_ENTER) {
                    roleComboBox.requestFocus();
                }
            }
        });
        phoneField.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyPressed(java.awt.event.KeyEvent e) {
                if (e.getKeyCode() == java.awt.event.KeyEvent.VK_ENTER) {
                    emailField.requestFocus();
                }
            }
        });
        emailField.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyPressed(java.awt.event.KeyEvent e) {
                if (e.getKeyCode() == java.awt.event.KeyEvent.VK_ENTER) {
                    activeCheckBox.doClick();
                }
            }
        });

        // Table row selection
        staffTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                int row = staffTable.getSelectedRow();
                if (row >= 0) {
                    usernameField.setText(staffTable.getValueAt(row, 1).toString());
                    fullNameField.setText(staffTable.getValueAt(row, 2).toString());
                    roleComboBox.setSelectedItem(staffTable.getValueAt(row, 3).toString());
                    phoneField.setText(staffTable.getValueAt(row, 4).toString());
                    emailField.setText(staffTable.getValueAt(row, 5).toString());
                    activeCheckBox.setSelected(Boolean.parseBoolean(staffTable.getValueAt(row, 6).toString()));
                }
            }
        });
    }

    private void loadStaff() {
        SwingWorker<List<Staff>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<Staff> doInBackground() {
                return staffService.getAllStaff();
            }

            @Override
            protected void done() {
                try {
                    staffTableModel.setRowCount(0);
                    List<Staff> staffList = get();
                    for (Staff s : staffList) {
                        staffTableModel.addRow(new Object[]{
                            s.getStaffId(),
                            s.getUsername(),
                            s.getFullName(),
                            s.getRole(),
                            s.getPhone(),
                            s.getEmail(),
                            s.isActive()
                        });
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(StaffManagementFrame.this,
                        "Error loading staff: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    ex.printStackTrace();
                }
            }
        };
        worker.execute();
    }

    private void addStaff() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();
        String fullName = fullNameField.getText().trim();
        String role = (String) roleComboBox.getSelectedItem();
        String phone = phoneField.getText().trim();
        String email = emailField.getText().trim();
        boolean active = activeCheckBox.isSelected();

        if (username.isEmpty() || fullName.isEmpty() || role == null) {
            JOptionPane.showMessageDialog(this, "Username, full name, and role are required!", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Staff staff = new Staff();
        staff.setUsername(username);
        staff.setPassword(password);
        staff.setFullName(fullName);
        staff.setRole(role);
        staff.setPhone(phone);
        staff.setEmail(email);
        staff.setActive(active);

        SwingWorker<Staff, Void> worker = new SwingWorker<>() {
            @Override
            protected Staff doInBackground() {
                return staffService.addStaff(staff);
            }

            @Override
            protected void done() {
                try {
                    Staff created = get();
                    staffTableModel.addRow(new Object[]{
                        created.getStaffId(),
                        created.getUsername(),
                        created.getFullName(),
                        created.getRole(),
                        created.getPhone(),
                        created.getEmail(),
                        created.isActive()
                    });
                    clearFields();
                    loadStaff();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(StaffManagementFrame.this,
                        "Error adding staff: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    ex.printStackTrace();
                }
            }
        };
        worker.execute();
    }

    private void updateStaff() {
        int selectedRow = staffTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a staff member to update!", "Selection Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int staffId = (Integer) staffTable.getValueAt(selectedRow, 0);
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();
        String fullName = fullNameField.getText().trim();
        String role = (String) roleComboBox.getSelectedItem();
        String phone = phoneField.getText().trim();
        String email = emailField.getText().trim();
        boolean active = activeCheckBox.isSelected();

        if (username.isEmpty() || fullName.isEmpty() || role == null) {
            JOptionPane.showMessageDialog(this, "Username, full name, and role are required!", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Staff staff = new Staff();
        staff.setStaffId(staffId);
        staff.setUsername(username);
        if (!password.isEmpty()) {
            staff.setPassword(password);
        }
        staff.setFullName(fullName);
        staff.setRole(role);
        staff.setPhone(phone);
        staff.setEmail(email);
        staff.setActive(active);

        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() {
                staffService.updateStaff(staff);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    loadStaff();
                    clearFields();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(StaffManagementFrame.this,
                        "Error updating staff: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    ex.printStackTrace();
                }
            }
        };
        worker.execute();
    }

    private void deleteStaff() {
        int selectedRow = staffTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a staff member to delete!", "Selection Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int staffId = (Integer) staffTable.getValueAt(selectedRow, 0);
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete this staff member?", "Confirm Delete",
            JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        // Check role-based access: only admin can manage staff
        if (currentStaff != null && !"admin".equals(currentStaff.getRole())) {
            JOptionPane.showMessageDialog(this,
                "Only admin role can manage staff members!", "Access Denied", JOptionPane.ERROR_MESSAGE);
            return;
        }

        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() {
                staffService.deleteStaff(staffId);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    loadStaff();
                    clearFields();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(StaffManagementFrame.this,
                        "Error deleting staff: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    ex.printStackTrace();
                }
            }
        };
        worker.execute();
    }

    private void clearFields() {
        usernameField.setText("");
        passwordField.setText("");
        fullNameField.setText("");
        roleComboBox.setSelectedIndex(-1);
        phoneField.setText("");
        emailField.setText("");
        activeCheckBox.setSelected(false);
    }

    private void configureFrame() {
        setTitle("Bakery Ordering System - Staff Management");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(true);
        setMinimumSize(new Dimension(800, 500));
        pack();
        setLocationRelativeTo(null);
    }
}