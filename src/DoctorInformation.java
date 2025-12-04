import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.*;

public class DoctorInformation extends JFrame {

    // Database 

    private static final String DB_URL = "jdbc:mysql://localhost:3306/hospital_db?useSSL=false&serverTimezone=UTC";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "";

    // 🔒 Non-editable table model
    private DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"ID", "Name", "Age", "Specialty"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;  // Disable editing
        }
    };

    private JTable personTable = new JTable(tableModel);

    public DoctorInformation() {
        setTitle("Doctor Information");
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

        // TABLE SETTINGS
        personTable.setFont(new Font("Arial", Font.PLAIN, 16));
        personTable.setRowHeight(30);

        JTableHeader header = personTable.getTableHeader();
        header.setFont(new Font("Arial", Font.BOLD, 16));
        header.setBackground(Color.DARK_GRAY);
        header.setForeground(Color.WHITE);

        // 🔒 Disable column moving
        header.setReorderingAllowed(false);

        // 🔒 Optional: disable resizing (remove if you want resizing)
        header.setResizingAllowed(false);

        JScrollPane scroll = new JScrollPane(personTable);
        root.add(scroll, BorderLayout.CENTER);

        // Buttons panel
        JPanel controls = new JPanel();
        controls.setLayout(new BoxLayout(controls, BoxLayout.Y_AXIS));
        controls.setBackground(Color.GRAY);

        JButton btnAddDoctor = new JButton("Add Doctor");
        styleButton(btnAddDoctor);
        btnAddDoctor.addActionListener(this::onAddDoctor);

        JButton btnUpdateDoctor = new JButton("Update Doctor");
        styleButton(btnUpdateDoctor);
        btnUpdateDoctor.addActionListener(e -> updateSelectedDoctor());

        JButton btnDelete = new JButton("Delete");
        styleButton(btnDelete);
        btnDelete.addActionListener(e -> deleteSelectedRow());

        JButton btnBack = new JButton("Back");
        styleButton(btnBack);
        btnBack.addActionListener(e -> goBack());

        controls.add(Box.createVerticalStrut(10));
        controls.add(btnAddDoctor);
        controls.add(Box.createVerticalStrut(10));
        controls.add(btnUpdateDoctor);
        controls.add(Box.createVerticalStrut(10));
        controls.add(btnDelete);
        controls.add(Box.createVerticalStrut(10));
        controls.add(btnBack);

        root.add(controls, BorderLayout.EAST);
        add(root);
    }

    private void onAddDoctor(ActionEvent e) {
        String name = JOptionPane.showInputDialog(this, "Doctor Name:");
        if (name == null || name.isEmpty()) return;

        String ageStr = JOptionPane.showInputDialog(this, "Age:");
        if (ageStr == null || ageStr.isEmpty()) return;

        String[] specialties = {
                "Surgeon", "Neurologist", "Pediatrician", "Cardiologist",
                "General Physician", "Dermatologist", "Orthopedic"
        };

        String selectedType = (String) JOptionPane.showInputDialog(
                this, "Doctor Specialty:", "Doctor Type",
                JOptionPane.QUESTION_MESSAGE, null, specialties, specialties[0]
        );
        if (selectedType == null) return;

        int age = parseIntSafe(ageStr, 0);
        int generatedId = insertToDatabase(name, age, selectedType);

        if (generatedId > 0) {
            tableModel.addRow(new Object[]{generatedId, name, age, selectedType});
        }
    }

    private void updateSelectedDoctor() {
        int idx = personTable.getSelectedRow();
        if (idx < 0) {
            JOptionPane.showMessageDialog(this, "Please select a doctor to update!");
            return;
        }

        int id = Integer.parseInt(tableModel.getValueAt(idx, 0).toString());
        String currentName = tableModel.getValueAt(idx, 1).toString();
        int currentAge = Integer.parseInt(tableModel.getValueAt(idx, 2).toString());
        String currentType = tableModel.getValueAt(idx, 3).toString();

        String newName = JOptionPane.showInputDialog(this, "Update Name:", currentName);
        if (newName == null || newName.isEmpty()) return;

        String newAgeStr = JOptionPane.showInputDialog(this, "Update Age:", currentAge);
        if (newAgeStr == null || newAgeStr.isEmpty()) return;

        String[] specialties = {
                "Surgeon", "Neurologist", "Pediatrician", "Cardiologist",
                "General Physician", "Dermatologist", "Orthopedic"
        };
        String newType = (String) JOptionPane.showInputDialog(
                this, "Update Specialty:", "Doctor Type",
                JOptionPane.QUESTION_MESSAGE, null, specialties, currentType
        );
        if (newType == null) return;

        int newAge = parseIntSafe(newAgeStr, currentAge);

        // Update in database
        if (updateDoctorInDatabase(id, newName, newAge, newType)) {
            // Update in table
            tableModel.setValueAt(newName, idx, 1);
            tableModel.setValueAt(newAge, idx, 2);
            tableModel.setValueAt(newType, idx, 3);
        }
    }

    private boolean updateDoctorInDatabase(int id, String name, int age, String type) {
        String sql = "UPDATE employee SET name=?, age=?, type=? WHERE id=?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, name);
            stmt.setInt(2, age);
            stmt.setString(3, type);
            stmt.setInt(4, id);

            int updated = stmt.executeUpdate();
            return updated > 0;

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error updating doctor!");
            return false;
        }
    }

    private void deleteSelectedRow() {
        int idx = personTable.getSelectedRow();
        if (idx >= 0) {
            int id = Integer.parseInt(tableModel.getValueAt(idx, 0).toString());
            deleteFromDatabase(id);
            tableModel.removeRow(idx);
        }
    }

    private void goBack() {
        this.dispose();
        new MainDashboard().setVisible(true);
    }

    // Database methods
    private Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException ignored) {}
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
    }

    private void loadFromDatabase() {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT id, name, age, type FROM employee")) {

            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("name");
                int age = rs.getInt("age");
                String type = rs.getString("type");

                tableModel.addRow(new Object[]{id, name, age, type});
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading data!");
        }
    }

    private int insertToDatabase(String name, int age, String type) {
        String sql = "INSERT INTO employee(name, age, type) VALUES(?,?,?)";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, name);
            stmt.setInt(2, age);
            stmt.setString(3, type);
            stmt.executeUpdate();

            ResultSet keys = stmt.getGeneratedKeys();
            if (keys.next()) return keys.getInt(1);

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error saving doctor!");
        }
        return -1;
    }

    private void deleteFromDatabase(int id) {
        String sql = "DELETE FROM employee WHERE id=?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error deleting doctor!");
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
        SwingUtilities.invokeLater(() -> new DoctorInformation().setVisible(true));
    }
}
