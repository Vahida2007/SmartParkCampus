package org.example;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

/**
 * SmartPark Campus - Enterprise Parking Management System
 * Production-Grade Swing GUI aligned with MySQL Schema
 */
public class SmartParkGUI extends JFrame {

    // --- MYSQL DATABASE CONFIGURATION ---
    private static final String DB_URL = "jdbc:mysql://localhost:3306/smartpark_campus?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "29172007";

    // UI Color Palette (Catppuccin Macchiato Theme)
    private static final Color BG_DARK = Color.decode("#11111B");
    private static final Color SIDEBAR_BG = Color.decode("#1E1E2E");
    private static final Color CARD_BG = Color.decode("#181825");
    private static final Color TEXT_WHITE = Color.decode("#CDD6F4");
    private static final Color ACCENT_BLUE = Color.decode("#89B4FA");
    private static final Color COLOR_GREEN = Color.decode("#A6E3A1");
    private static final Color COLOR_RED = Color.decode("#F38BA8");
    private static final Color COLOR_YELLOW = Color.decode("#F9E2AF");

    private CardLayout appCardLayout;
    private JPanel appContainerPanel;
    private CardLayout moduleCardLayout;
    private JPanel moduleContentPanel;

    private JLabel lblTotalBays;
    private JLabel lblOccupiedBays;
    private JLabel lblAvailableBays;
    private JLabel lblRevenue;
    private JPanel gridPanelContainer;

    public SmartParkGUI() {
        setTitle("SmartPark Campus | Enterprise Management System");
        setSize(1240, 820);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initializeLayout();
        refreshDashboardMetrics();
    }

    private Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL Driver not found in classpath: " + e.getMessage());
        }
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
    }

    private void initializeLayout() {
        appCardLayout = new CardLayout();
        appContainerPanel = new JPanel(appCardLayout);

        appContainerPanel.add(createLoginView(), "LOGIN_VIEW");
        appContainerPanel.add(createDashboardView(), "DASHBOARD_VIEW");

        add(appContainerPanel);
        appCardLayout.show(appContainerPanel, "LOGIN_VIEW");
    }

    private JPanel createLoginView() {
        JPanel outer = new JPanel(new GridBagLayout());
        outer.setBackground(BG_DARK);

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(SIDEBAR_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ACCENT_BLUE, 2),
                new EmptyBorder(40, 50, 40, 50)
        ));

        JLabel title = new JLabel("SMARTPARK CAMPUS", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(ACCENT_BLUE);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JTextField txtUser = new JTextField(15);
        txtUser.setMaximumSize(new Dimension(250, 35));
        JPasswordField txtPass = new JPasswordField(15);
        txtPass.setMaximumSize(new Dimension(250, 35));

        JButton btnLogin = createStyledButton("Sign In to Portal", COLOR_GREEN);
        btnLogin.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnLogin.addActionListener(e -> {
            refreshAllModules();
            refreshDashboardMetrics();
            appCardLayout.show(appContainerPanel, "DASHBOARD_VIEW");
        });

        card.add(title);
        card.add(Box.createRigidArea(new Dimension(0, 20)));
        card.add(createLabel("Username:"));
        card.add(txtUser);
        card.add(Box.createRigidArea(new Dimension(0, 10)));
        card.add(createLabel("Password:"));
        card.add(txtPass);
        card.add(Box.createRigidArea(new Dimension(0, 20)));
        card.add(btnLogin);

        outer.add(card);
        return outer;
    }

    private JPanel createDashboardView() {
        JPanel dashboard = new JPanel(new BorderLayout());
        dashboard.setBackground(BG_DARK);

        dashboard.add(createMetricHeaderBar(), BorderLayout.NORTH);
        dashboard.add(createSidebarNavigation(), BorderLayout.WEST);

        moduleCardLayout = new CardLayout();
        moduleContentPanel = new JPanel(moduleCardLayout);
        moduleContentPanel.setBackground(BG_DARK);

        dashboard.add(moduleContentPanel, BorderLayout.CENTER);
        return dashboard;
    }

    private JPanel createSidebarNavigation() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(SIDEBAR_BG);
        sidebar.setBorder(new EmptyBorder(15, 10, 15, 10));

        sidebar.add(createNavButton("Users", "MODULE_USERS"));
        sidebar.add(Box.createRigidArea(new Dimension(0, 5)));
        sidebar.add(createNavButton("Vehicles", "MODULE_VEHICLES"));
        sidebar.add(Box.createRigidArea(new Dimension(0, 5)));
        sidebar.add(createNavButton("Parking Zones", "MODULE_ZONES"));
        sidebar.add(Box.createRigidArea(new Dimension(0, 5)));
        sidebar.add(createNavButton("Reservations", "MODULE_RESERVATIONS"));
        sidebar.add(Box.createRigidArea(new Dimension(0, 5)));
        sidebar.add(createNavButton("Vehicle Entry", "MODULE_ENTRY"));
        sidebar.add(Box.createRigidArea(new Dimension(0, 5)));
        sidebar.add(createNavButton("Vehicle Exit", "MODULE_EXIT"));
        sidebar.add(Box.createRigidArea(new Dimension(0, 5)));
        sidebar.add(createNavButton("Fee & Payments", "MODULE_PAYMENTS"));
        sidebar.add(Box.createRigidArea(new Dimension(0, 5)));
        sidebar.add(createNavButton("Violations", "MODULE_VIOLATIONS"));
        sidebar.add(Box.createRigidArea(new Dimension(0, 5)));
        sidebar.add(createNavButton("Reports", "MODULE_REPORTS"));

        return sidebar;
    }

    private void refreshAllModules() {
        moduleContentPanel.removeAll();
        moduleContentPanel.add(createUserManagementPanel(), "MODULE_USERS");
        moduleContentPanel.add(createVehicleManagementPanel(), "MODULE_VEHICLES");
        moduleContentPanel.add(createZoneGridPanel(), "MODULE_ZONES");
        moduleContentPanel.add(createReservationManagementPanel(), "MODULE_RESERVATIONS");
        moduleContentPanel.add(createEntryFormPanel(), "MODULE_ENTRY");
        moduleContentPanel.add(createExitFormPanel(), "MODULE_EXIT");
        moduleContentPanel.add(createDynamicTablePanel("SELECT * FROM payments"), "MODULE_PAYMENTS");
        moduleContentPanel.add(createDynamicTablePanel("SELECT * FROM violations"), "MODULE_VIOLATIONS");
        moduleContentPanel.add(createDynamicTablePanel("SELECT * FROM parking_sessions"), "MODULE_REPORTS");

        moduleContentPanel.revalidate();
        moduleContentPanel.repaint();
    }

    // --- USER MANAGEMENT (MATCHES DATABASE SCHEMA: name, user_type, contact_number, email) ---
    private JPanel createUserManagementPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BG_DARK);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 10));
        form.setBackground(SIDEBAR_BG);

        JTextField txtName = new JTextField(9);
        JTextField txtEmail = new JTextField(9);
        JTextField txtPhone = new JTextField(8);
        JComboBox<String> comboRole = new JComboBox<>(new String[]{"Student Pass", "Faculty Pass", "Staff VIP", "Guest Visitor"});
        JButton btnAdd = createStyledButton("Add User", COLOR_GREEN);

        form.add(createLabel("Name:")); form.add(txtName);
        form.add(createLabel("User Type:")); form.add(comboRole);
        form.add(createLabel("Contact:")); form.add(txtPhone);
        form.add(createLabel("Email:")); form.add(txtEmail);
        form.add(btnAdd);

        JPanel tablePanel = createDynamicTablePanel("SELECT * FROM users");

        btnAdd.addActionListener(e -> {
            String name = txtName.getText().trim();
            String email = txtEmail.getText().trim();
            String phone = txtPhone.getText().trim();

            if (name.isEmpty() || email.isEmpty() || phone.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in Name, Contact Number, and Email!", "Input Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try (Connection conn = getConnection()) {
                String sql = "INSERT INTO users (name, user_type, contact_number, email) VALUES (?, ?, ?, ?)";
                PreparedStatement pstmt = conn.prepareStatement(sql);
                pstmt.setString(1, name);
                pstmt.setString(2, comboRole.getSelectedItem().toString());
                pstmt.setString(3, phone);
                pstmt.setString(4, email);
                pstmt.executeUpdate();

                JOptionPane.showMessageDialog(this, "User Added Successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                refreshAllModules();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        panel.add(form, BorderLayout.NORTH);
        panel.add(tablePanel, BorderLayout.CENTER);
        return panel;
    }

    // --- VEHICLE MANAGEMENT ---
    private JPanel createVehicleManagementPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BG_DARK);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        form.setBackground(SIDEBAR_BG);

        JTextField txtUser = new JTextField(4);
        JTextField txtPlate = new JTextField(8);
        JTextField txtType = new JTextField(6);
        JButton btnAdd = createStyledButton("Add Vehicle", COLOR_GREEN);

        form.add(createLabel("User ID:")); form.add(txtUser);
        form.add(createLabel("Plate No:")); form.add(txtPlate);
        form.add(createLabel("Type:")); form.add(txtType);
        form.add(btnAdd);

        JPanel tablePanel = createDynamicTablePanel("SELECT * FROM vehicles");

        btnAdd.addActionListener(e -> {
            String userIdStr = txtUser.getText().trim();
            String plate = txtPlate.getText().trim();
            String type = txtType.getText().trim();

            if (userIdStr.isEmpty() || plate.isEmpty()) {
                JOptionPane.showMessageDialog(this, "User ID and Plate Number are required!", "Input Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                int userId = Integer.parseInt(userIdStr);
                try (Connection conn = getConnection()) {
                    String sql = "INSERT INTO vehicles (user_id, vehicle_number, vehicle_type) VALUES (?, ?, ?)";
                    PreparedStatement pstmt = conn.prepareStatement(sql);
                    pstmt.setInt(1, userId);
                    pstmt.setString(2, plate);
                    pstmt.setString(3, type.isEmpty() ? "CAR" : type);
                    pstmt.executeUpdate();

                    JOptionPane.showMessageDialog(this, "Vehicle Added Successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    refreshAllModules();
                }
            } catch (NumberFormatException nfe) {
                JOptionPane.showMessageDialog(this, "User ID must be a numeric integer!", "Input Error", JOptionPane.WARNING_MESSAGE);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        panel.add(form, BorderLayout.NORTH);
        panel.add(tablePanel, BorderLayout.CENTER);
        return panel;
    }

    // --- RESERVATIONS MANAGEMENT ---
    private JPanel createReservationManagementPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BG_DARK);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        form.setBackground(SIDEBAR_BG);

        JTextField txtUser = new JTextField(4);
        JTextField txtSlot = new JTextField(4);
        JButton btnAdd = createStyledButton("Reserve Slot", COLOR_YELLOW);

        form.add(createLabel("User ID:")); form.add(txtUser);
        form.add(createLabel("Slot ID:")); form.add(txtSlot);
        form.add(btnAdd);

        JPanel tablePanel = createDynamicTablePanel("SELECT * FROM reservations");

        btnAdd.addActionListener(e -> {
            String uStr = txtUser.getText().trim();
            String sStr = txtSlot.getText().trim();

            if (uStr.isEmpty() || sStr.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Both User ID and Slot ID are required!", "Input Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                int userId = Integer.parseInt(uStr);
                int slotId = Integer.parseInt(sStr);

                try (Connection conn = getConnection()) {
                    PreparedStatement ps1 = conn.prepareStatement("INSERT INTO reservations (user_id, slot_id, reservation_time) VALUES (?, ?, NOW())");
                    ps1.setInt(1, userId);
                    ps1.setInt(2, slotId);
                    ps1.executeUpdate();

                    PreparedStatement ps2 = conn.prepareStatement("UPDATE parking_slots SET slot_status = 'RESERVED' WHERE slot_id = ?");
                    ps2.setInt(1, slotId);
                    ps2.executeUpdate();

                    JOptionPane.showMessageDialog(this, "Slot Reserved Successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    refreshDashboardMetrics();
                    refreshAllModules();
                }
            } catch (NumberFormatException nfe) {
                JOptionPane.showMessageDialog(this, "IDs must be valid numbers!", "Input Error", JOptionPane.WARNING_MESSAGE);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        panel.add(form, BorderLayout.NORTH);
        panel.add(tablePanel, BorderLayout.CENTER);
        return panel;
    }

    // --- VEHICLE ENTRY ---
    private JPanel createEntryFormPanel() {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(SIDEBAR_BG);
        card.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(8, 8, 8, 8);
        g.fill = GridBagConstraints.HORIZONTAL;

        JTextField txtPlate = new JTextField(12);
        JTextField txtSlot = new JTextField(12);
        JButton btnSubmit = createStyledButton("Process Vehicle Entry", COLOR_GREEN);

        g.gridx = 0; g.gridy = 0; card.add(createLabel("Plate Number:"), g);
        g.gridx = 1; g.gridy = 0; card.add(txtPlate, g);
        g.gridx = 0; g.gridy = 1; card.add(createLabel("Assign Slot ID:"), g);
        g.gridx = 1; g.gridy = 1; card.add(txtSlot, g);
        g.gridx = 0; g.gridy = 2; g.gridwidth = 2; card.add(btnSubmit, g);

        btnSubmit.addActionListener(e -> {
            String plate = txtPlate.getText().trim();
            String slotStr = txtSlot.getText().trim();

            if (plate.isEmpty() || slotStr.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please provide both Plate Number and Slot ID!", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                int slotId = Integer.parseInt(slotStr);
                try (Connection conn = getConnection()) {
                    PreparedStatement ps1 = conn.prepareStatement("SELECT vehicle_id FROM vehicles WHERE vehicle_number = ?");
                    ps1.setString(1, plate);
                    ResultSet rs = ps1.executeQuery();

                    if (rs.next()) {
                        int vId = rs.getInt("vehicle_id");

                        PreparedStatement ps2 = conn.prepareStatement("INSERT INTO parking_sessions (vehicle_id, slot_id, entry_time) VALUES (?, ?, NOW())");
                        ps2.setInt(1, vId);
                        ps2.setInt(2, slotId);
                        ps2.executeUpdate();

                        PreparedStatement ps3 = conn.prepareStatement("UPDATE parking_slots SET slot_status = 'OCCUPIED' WHERE slot_id = ?");
                        ps3.setInt(1, slotId);
                        ps3.executeUpdate();

                        JOptionPane.showMessageDialog(this, "Vehicle Entry Logged!", "Success", JOptionPane.INFORMATION_MESSAGE);
                        refreshDashboardMetrics();
                        refreshAllModules();
                    } else {
                        JOptionPane.showMessageDialog(this, "Vehicle plate not found! Add it in 'Vehicles' first.", "Not Found", JOptionPane.WARNING_MESSAGE);
                    }
                }
            } catch (NumberFormatException nfe) {
                JOptionPane.showMessageDialog(this, "Slot ID must be a number!", "Input Error", JOptionPane.WARNING_MESSAGE);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        JPanel wrap = new JPanel(new GridBagLayout());
        wrap.setBackground(BG_DARK);
        wrap.add(card);
        return wrap;
    }

    // --- VEHICLE EXIT ---
    private JPanel createExitFormPanel() {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(SIDEBAR_BG);
        card.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(8, 8, 8, 8);
        g.fill = GridBagConstraints.HORIZONTAL;

        JTextField txtPlate = new JTextField(12);
        JButton btnExit = createStyledButton("Process Exit & Payment", COLOR_RED);

        g.gridx = 0; g.gridy = 0; card.add(createLabel("Exiting Plate Number:"), g);
        g.gridx = 1; g.gridy = 0; card.add(txtPlate, g);
        g.gridx = 0; g.gridy = 1; g.gridwidth = 2; card.add(btnExit, g);

        btnExit.addActionListener(e -> {
            String plate = txtPlate.getText().trim();
            if (plate.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter a Plate Number!", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }
            processVehicleExit(plate);
        });

        JPanel wrap = new JPanel(new GridBagLayout());
        wrap.setBackground(BG_DARK);
        wrap.add(card);
        return wrap;
    }

    private JPanel createZoneGridPanel() {
        JPanel outerPanel = new JPanel(new BorderLayout());
        outerPanel.setBackground(BG_DARK);
        outerPanel.setBorder(new EmptyBorder(15, 15, 15, 15));

        JLabel header = new JLabel("Live Parking Bay Grid View");
        header.setFont(new Font("Segoe UI", Font.BOLD, 16));
        header.setForeground(ACCENT_BLUE);
        header.setBorder(new EmptyBorder(0, 0, 10, 0));
        outerPanel.add(header, BorderLayout.NORTH);

        gridPanelContainer = new JPanel(new GridLayout(0, 4, 15, 15));
        gridPanelContainer.setBackground(BG_DARK);

        renderParkingSlotsGrid();

        JScrollPane scrollPane = new JScrollPane(gridPanelContainer);
        scrollPane.getViewport().setBackground(BG_DARK);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        outerPanel.add(scrollPane, BorderLayout.CENTER);
        return outerPanel;
    }

    private void renderParkingSlotsGrid() {
        if (gridPanelContainer == null) return;
        gridPanelContainer.removeAll();

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM parking_slots ORDER BY slot_id ASC")) {

            boolean hasSlots = false;
            while (rs.next()) {
                hasSlots = true;
                int slotId = rs.getInt("slot_id");

                int zoneId = 1;
                try { zoneId = rs.getInt("zone_id"); } catch (SQLException ignored) {}

                String slotNum = "Bay #" + slotId;
                try {
                    String tmp = rs.getString("slot_number");
                    if (tmp != null && !tmp.isEmpty()) slotNum = tmp;
                } catch (SQLException ignored) {}

                String status = "AVAILABLE";
                try {
                    String tmp = rs.getString("slot_status");
                    if (tmp != null && !tmp.isEmpty()) status = tmp;
                } catch (SQLException ignored) {}

                gridPanelContainer.add(createBayCard(slotId, zoneId, slotNum, status));
            }

            if (!hasSlots) {
                JLabel emptyLabel = new JLabel("No parking bays found in database table.", SwingConstants.CENTER);
                emptyLabel.setForeground(TEXT_WHITE);
                gridPanelContainer.add(emptyLabel);
            }
        } catch (SQLException e) {
            JLabel errLabel = new JLabel("Database Query Error: " + e.getMessage(), SwingConstants.CENTER);
            errLabel.setForeground(COLOR_RED);
            gridPanelContainer.add(errLabel);
        }

        gridPanelContainer.revalidate();
        gridPanelContainer.repaint();
    }

    private JPanel createBayCard(int slotId, int zoneId, String slotNum, String status) {
        JPanel card = new JPanel(new BorderLayout(5, 5));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.decode("#313244"), 1),
                new EmptyBorder(12, 12, 12, 12)
        ));
        card.setBackground(CARD_BG);

        Color bgStatusColor = "OCCUPIED".equalsIgnoreCase(status) ? COLOR_RED :
                "RESERVED".equalsIgnoreCase(status) ? COLOR_YELLOW : COLOR_GREEN;

        JLabel titleLbl = new JLabel(slotNum, SwingConstants.LEFT);
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        titleLbl.setForeground(TEXT_WHITE);

        JLabel subLbl = new JLabel("Zone ID: " + zoneId + " | Slot ID: " + slotId);
        subLbl.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        subLbl.setForeground(Color.decode("#A6ADC8"));

        JLabel statusBadge = new JLabel(status.toUpperCase(), SwingConstants.CENTER);
        statusBadge.setOpaque(true);
        statusBadge.setBackground(bgStatusColor);
        statusBadge.setForeground(Color.decode("#11111B"));
        statusBadge.setFont(new Font("Segoe UI", Font.BOLD, 12));
        statusBadge.setBorder(new EmptyBorder(4, 8, 4, 8));

        JPanel topBox = new JPanel(new GridLayout(2, 1));
        topBox.setBackground(CARD_BG);
        topBox.add(titleLbl);
        topBox.add(subLbl);

        card.add(topBox, BorderLayout.CENTER);
        card.add(statusBadge, BorderLayout.SOUTH);

        return card;
    }

    private JPanel createDynamicTablePanel(String query) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BG_DARK);
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        DefaultTableModel model = new DefaultTableModel();
        JTable table = new JTable(model);
        table.setBackground(CARD_BG);
        table.setForeground(TEXT_WHITE);
        table.setGridColor(Color.decode("#313244"));
        table.setRowHeight(28);

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            ResultSetMetaData metaData = rs.getMetaData();
            int columnCount = metaData.getColumnCount();

            for (int i = 1; i <= columnCount; i++) {
                model.addColumn(metaData.getColumnName(i).toUpperCase());
            }

            while (rs.next()) {
                Object[] row = new Object[columnCount];
                for (int i = 1; i <= columnCount; i++) {
                    row[i - 1] = rs.getObject(i);
                }
                model.addRow(row);
            }
        } catch (SQLException e) {
            System.err.println("Table Query Error: " + e.getMessage());
        }

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.getViewport().setBackground(BG_DARK);
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createMetricHeaderBar() {
        JPanel bar = new JPanel(new GridLayout(1, 4, 10, 10));
        bar.setBackground(BG_DARK);
        bar.setBorder(new EmptyBorder(10, 15, 10, 15));

        lblTotalBays = createMetricCard("TOTAL SLOTS", "0");
        lblOccupiedBays = createMetricCard("OCCUPIED", "0");
        lblAvailableBays = createMetricCard("AVAILABLE", "0");
        lblRevenue = createMetricCard("REVENUE", "$0.00");

        bar.add(lblTotalBays);
        bar.add(lblOccupiedBays);
        bar.add(lblAvailableBays);
        bar.add(lblRevenue);
        return bar;
    }

    public void refreshDashboardMetrics() {
        try (Connection conn = getConnection()) {
            String slotQuery = "SELECT COUNT(*) AS total, " +
                    "SUM(CASE WHEN slot_status = 'OCCUPIED' THEN 1 ELSE 0 END) AS occupied, " +
                    "SUM(CASE WHEN slot_status = 'AVAILABLE' THEN 1 ELSE 0 END) AS available " +
                    "FROM parking_slots";
            ResultSet rs = conn.prepareStatement(slotQuery).executeQuery();
            if (rs.next()) {
                lblTotalBays.setText("<html><center>TOTAL SLOTS<br><b><font size='5'>" + rs.getInt("total") + "</font></b></center></html>");
                lblOccupiedBays.setText("<html><center>OCCUPIED<br><b><font size='5'>" + rs.getInt("occupied") + "</font></b></center></html>");
                lblAvailableBays.setText("<html><center>AVAILABLE<br><b><font size='5'>" + rs.getInt("available") + "</font></b></center></html>");
            }

            String revQuery = "SELECT SUM(amount) AS total_rev FROM payments";
            rs = conn.prepareStatement(revQuery).executeQuery();
            if (rs.next()) {
                double rev = rs.getDouble("total_rev");
                lblRevenue.setText("<html><center>REVENUE<br><b><font size='5'>$" + String.format("%.2f", rev) + "</font></b></center></html>");
            }
        } catch (SQLException e) {
            System.err.println("Metrics Load Error: " + e.getMessage());
        }
    }

    private void processVehicleExit(String vehicleNum) {
        try (Connection conn = getConnection()) {
            String sql = "SELECT s.session_id, s.slot_id FROM parking_sessions s JOIN vehicles v ON s.vehicle_id = v.vehicle_id WHERE v.vehicle_number = ? AND s.exit_time IS NULL";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, vehicleNum);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                int sessionId = rs.getInt("session_id");
                int slotId = rs.getInt("slot_id");

                conn.prepareStatement("UPDATE parking_sessions SET exit_time = NOW(), parking_fee = 10.00 WHERE session_id = " + sessionId).executeUpdate();
                conn.prepareStatement("UPDATE parking_slots SET slot_status = 'AVAILABLE' WHERE slot_id = " + slotId).executeUpdate();
                conn.prepareStatement("INSERT INTO payments (session_id, amount, payment_method, payment_date, payment_status) VALUES (" + sessionId + ", 10.00, 'CARD', NOW(), 'PAID')").executeUpdate();

                JOptionPane.showMessageDialog(this, "Vehicle Exit Processed!\nFee Collected: $10.00", "Success", JOptionPane.INFORMATION_MESSAGE);
                refreshDashboardMetrics();
                refreshAllModules();
            } else {
                JOptionPane.showMessageDialog(this, "No active session found for vehicle: " + vehicleNum, "Notice", JOptionPane.WARNING_MESSAGE);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Exit Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JButton createNavButton(String title, String cardName) {
        JButton btn = createStyledButton(title, SIDEBAR_BG);
        btn.setForeground(TEXT_WHITE);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setMaximumSize(new Dimension(180, 40));
        btn.addActionListener(e -> moduleCardLayout.show(moduleContentPanel, cardName));
        return btn;
    }

    private JButton createStyledButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(bg);
        btn.setFocusPainted(false);
        return btn;
    }

    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(TEXT_WHITE);
        return label;
    }

    private JLabel createMetricCard(String title, String val) {
        JLabel label = new JLabel("<html><center>" + title + "<br><b><font size='5'>" + val + "</font></b></center></html>", SwingConstants.CENTER);
        label.setOpaque(true);
        label.setBackground(SIDEBAR_BG);
        label.setForeground(ACCENT_BLUE);
        label.setBorder(BorderFactory.createLineBorder(CARD_BG));
        return label;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SmartParkGUI().setVisible(true));
    }
}