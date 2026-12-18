import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class ManageUsers extends JPanel {

    JTextField usernameField;
    JPasswordField passwordField;
    JTextField nameField;

    JComboBox<String> roleBox;

    JTable table;
    DefaultTableModel model;

    public ManageUsers() {
        setLayout(new BorderLayout());

        JPanel form = new JPanel(
                new GridLayout(4, 2, 10, 10)
        );

        usernameField = new JTextField();
        passwordField = new JPasswordField();
        nameField = new JTextField();

        roleBox = new JComboBox<>(
                new String[]{"Admin", "Cashier"}
        );

        form.add(new JLabel("Username"));
        form.add(usernameField);

        form.add(new JLabel("Password"));
        form.add(passwordField);

        form.add(new JLabel("Full Name"));
        form.add(nameField);

        form.add(new JLabel("Role"));
        form.add(roleBox);

        add(form, BorderLayout.NORTH);

        model = new DefaultTableModel();

        model.setColumnIdentifiers(
                new String[]{
                        "ID","Username","Role", "Full Name"
                });

        table = new JTable(model);

        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel buttons = new JPanel();

        JButton add = new JButton("Create User");
        JButton delete = new JButton("Delete User");
        JButton clear = new JButton("Clear");

        buttons.add(add);
        buttons.add(delete);
        buttons.add(clear);

        add(buttons, BorderLayout.SOUTH);

        add.addActionListener(e -> addUser());
        delete.addActionListener(e -> deleteUser());
        clear.addActionListener(e -> clear());

        loadUsers();
    }

    private void loadUsers() {

        model.setRowCount(0);

        String sql =
                "SELECT user_id, username, role, full_name FROM users";

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {

                model.addRow(new Object[]{
                        rs.getInt("user_id"),
                        rs.getString("username"),
                        rs.getString("role"),
                        rs.getString("full_name")
                });
            }

        }
        catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage()
            );
        }
    }

    private void addUser() {

        String sql =
                "INSERT INTO users " + "(username, password, role, full_name) " +
                        "VALUES (?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst =
                     con.prepareStatement(sql)) {

            pst.setString(1, usernameField.getText());

            pst.setString(
                    2,
                    new String(passwordField.getPassword())
            );

            pst.setString(3, roleBox.getSelectedItem().toString());

            pst.setString(4, nameField.getText());

            pst.executeUpdate();

            JOptionPane.showMessageDialog(this, "User created successfully.");

            loadUsers();
            clear();

        }
        catch (SQLException ex) {

            JOptionPane.showMessageDialog(this, "Could not create user: " + ex.getMessage());
        }
    }

    private void deleteUser() {

        int row = table.getSelectedRow();

        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a user.");
            return;
        }

        int id =
                Integer.parseInt(
                        model.getValueAt(row, 0).toString()
                );

        int answer = JOptionPane.showConfirmDialog(
                this, "Delete this user?", "Confirm", JOptionPane.YES_NO_OPTION);

        if (answer != JOptionPane.YES_OPTION) {
            return;
        }

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement("DELETE FROM users WHERE user_id=?")) {

            pst.setInt(1, id);

            pst.executeUpdate();

            JOptionPane.showMessageDialog(this, "User deleted.");

            loadUsers();

        }

        catch (SQLException ex) {

            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void clear() {

        usernameField.setText("");
        passwordField.setText("");
        nameField.setText("");
        roleBox.setSelectedIndex(0);
    }
}