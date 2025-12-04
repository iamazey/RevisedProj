import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.*;

public class MainFrame extends JFrame {

    private static final String DB_URL =
            "jdbc:mysql://localhost:3306/hospital_db?useSSL=false&serverTimezone=UTC";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "";

    // TABLE MODEL (Locked: not editable)
    private DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"Name", "Age", "ID", "ContactNum", "Address"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;  // 🔒 Prevent editing
        }
    };

    private JTable personTable = new JTable(tableModel);

    public MainFrame() {
        super("Patient Information");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 500);
        setLocationRelativeTo(null);
        initComponents();
        loadFromDatabase();
    }

    private void initComponents() {

        JPanel root = new JPanel(new BorderLayout(20, 20));
        root.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        root.setBackground(Color.GRAY);

        // TABLE
        personTable.setFont(new Font("Arial", Font.PLAIN, 16));
        personTable.setRowHeight(30);
        personTable.setGridColor(Color.DARK_GRAY);
        personTable.setFillsViewportHeight(true);

        JTableHeader header = personTable.getTableHeader();
        header.setFont(new Font("Arial", Font.BOLD, 16));
        header.setBackground(Color.DARK_GRAY);
        header.setForeground(Color.WHITE);

        // 🔒 Prevent column moving
        header.setReorderingAllowed(false);

        // 🔒 Optional: prevent resizing
        header.setResizingAllowed(false);

        JScrollPane scroll = new JScrollPane(personTable);
        root.add(scroll, BorderLayout.CENTER);

        // BUTTON PANEL
        JPanel controls = new JPanel();
        controls.setLayout(new BoxLayout(controls, BoxLayout.Y_AXIS));
        controls.setBackground(Color.GRAY);

        JButton btnAddPatient = new JButton("Add Patient");
        styleButton(btnAddPatient);
        btnAddPatient.addActionListener(this::onAddPatient);

        JButton btnUpdatePatient = new JButton("Update Patient");
        styleButton(btnUpdatePatient);
        btnUpdatePatient.addActionListener(e -> updateSelectedPatient());

        JButton btnDelete = new JButton("Delete");
        styleButton(btnDelete);
        btnDelete.addActionListener(e -> deleteSelectedRow());

        JButton btnBack = new JButton("Back");
        styleButton(btnBack);
        btnBack.addActionListener(e -> goBack());

        controls.add(btnAddPatient);
        controls.add(Box.createVerticalStrut(10));
        controls.add(btnUpdatePatient);
        controls.add(Box.createVerticalStrut(10));
        controls.add(btnDelete);
        controls.add(Box.createVerticalStrut(10));
        controls.add(btnBack);

        root.add(controls, BorderLayout.EAST);
        add(root);
    }

    private void onAddPatient(ActionEvent e) {
        String name = JOptionPane.showInputDialog(this, "Patient Name:");
        if (name == null || name.isEmpty()) return;

        String ageStr = JOptionPane.showInputDialog(this, "Age:");
        if (ageStr == null || ageStr.isEmpty()) return;
        int age = parseIntSafe(ageStr, 0);

        String contactnum = JOptionPane.showInputDialog(this, "Contact Number:");
        if (contactnum == null || contactnum.isEmpty()) return;

        String address = JOptionPane.showInputDialog(this, "Address:");
        if (address == null || address.isEmpty()) return;

        int generatedId = insertToDatabase(name, age, "Patient", contactnum, address);

        if (generatedId > 0) {
            tableModel.addRow(new Object[]{name, age, generatedId, contactnum, address});
        }
    }

    private void updateSelectedPatient() {
        int idx = personTable.getSelectedRow();
        if (idx < 0) {
            JOptionPane.showMessageDialog(this, "Please select a patient to update!");
            return;
        }

        int id = Integer.parseInt(tableModel.getValueAt(idx, 2).toString());
        String currentName = tableModel.getValueAt(idx, 0).toString();
        int currentAge = Integer.parseInt(tableModel.getValueAt(idx, 1).toString());
        String currentContact = tableModel.getValueAt(idx, 3).toString();
        String currentAddress = tableModel.getValueAt(idx, 4).toString();

        String newName = JOptionPane.showInputDialog(this, "Update Name:", currentName);
        if (newName == null || newName.isEmpty()) return;

        String newAgeStr = JOptionPane.showInputDialog(this, "Update Age:", currentAge);
        if (newAgeStr == null || newAgeStr.isEmpty()) return;
        int newAge = parseIntSafe(newAgeStr, currentAge);

        String newContact = JOptionPane.showInputDialog(this, "Update Contact Number:", currentContact);
        if (newContact == null || newContact.isEmpty()) return;

        String newAddress = JOptionPane.showInputDialog(this, "Update Address:", currentAddress);
        if (newAddress == null || newAddress.isEmpty()) return;

        if (updatePatientInDatabase(id, newName, newAge, newContact, newAddress)) {
            tableModel.setValueAt(newName, idx, 0);
            tableModel.setValueAt(newAge, idx, 1);
            tableModel.setValueAt(newContact, idx, 3);
            tableModel.setValueAt(newAddress, idx, 4);
        }
    }

    private boolean updatePatientInDatabase(int id, String name, int age, String contactnum, String address) {
        String sql = "UPDATE person SET name=?, age=?, contactnum=?, address=? WHERE id=?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, name);
            stmt.setInt(2, age);
            stmt.setString(3, contactnum);
            stmt.setString(4, address);
            stmt.setInt(5, id);

            return stmt.executeUpdate() > 0;

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error updating patient!");
            return false;
        }
    }

    private void deleteSelectedRow() {
        int idx = personTable.getSelectedRow();
        if (idx >= 0) {
            int id = Integer.parseInt(tableModel.getValueAt(idx, 2).toString());
            deleteFromDatabase(id);
            tableModel.removeRow(idx);
        }
    }

    private void goBack() {
        this.dispose();
        new MainDashboard().setVisible(true);
    }

    private Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
    }

    private void loadFromDatabase() {
        String sql = "SELECT id, name, age, contactnum, address FROM person WHERE type='Patient'";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("name");
                int age = rs.getInt("age");
                String contactnum = rs.getString("contactnum");
                String address = rs.getString("address");

                tableModel.addRow(new Object[]{name, age, id, contactnum, address});
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading data!");
        }
    }

    private int insertToDatabase(String name, int age, String type, String contactnum, String address) {
        String sql = "INSERT INTO person(name, age, type, contactnum, address) VALUES(?,?,?,?,?)";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, name);
            stmt.setInt(2, age);
            stmt.setString(3, type);
            stmt.setString(4, contactnum);
            stmt.setString(5, address);
            stmt.executeUpdate();

            ResultSet keys = stmt.getGeneratedKeys();
            if (keys.next()) return keys.getInt(1);

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error saving patient!");
        }
        return -1;
    }

    private void deleteFromDatabase(int id) {
        String sql = "DELETE FROM person WHERE id=?";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error deleting!");
        }
    }

    private int parseIntSafe(String s, int def) {
        try {
            return Integer.parseInt(s.trim());
        } catch (Exception ex) {
            return def;
        }
    }

    private void styleButton(JButton btn) {
        btn.setFont(new Font("Arial", Font.BOLD, 16));
        btn.setBackground(Color.BLACK);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setMaximumSize(new Dimension(150, 40));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}
