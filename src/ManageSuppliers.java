import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;


public class ManageSuppliers extends JPanel {

    JTextField nameField;
    JTextField contactField;
    JTextField phoneField;
    JTextField emailField;
    JTextField addressField;

    JTable table;

    DefaultTableModel model;

    public ManageSuppliers() {
        setLayout(new BorderLayout());

        JPanel form = new JPanel(
                new GridLayout(5, 2, 10, 10)
        );

        nameField = new JTextField();
        contactField = new JTextField();
        phoneField = new JTextField();
        emailField = new JTextField();
        addressField = new JTextField();

        form.add(new JLabel("Supplier Name"));
        form.add(nameField);

        form.add(new JLabel("Contact Person"));
        form.add(contactField);

        form.add(new JLabel("Phone"));
        form.add(phoneField);

        form.add(new JLabel("Email"));
        form.add(emailField);

        form.add(new JLabel("Address"));
        form.add(addressField);

        add(form, BorderLayout.NORTH);

        model = new DefaultTableModel();
        model.setColumnIdentifiers(new String[]{
                "ID", "Name", "Contact", "Phone", "Email", "Address"
        });

        table = new JTable(model);

        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel buttons = new JPanel();
        JButton add = new JButton("Add");
        JButton update = new JButton("Update");
        JButton delete = new JButton("Delete");
        JButton clear = new JButton("Clear");

        buttons.add(add);
        buttons.add(update);
        buttons.add(delete);
        buttons.add(clear);

        add(buttons, BorderLayout.SOUTH);

        add.addActionListener(e -> addSupplier());
        update.addActionListener(e -> updateSupplier());
        delete.addActionListener(e -> deleteSupplier());
        clear.addActionListener(e -> clear());

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();

            if (row >= 0) {

                nameField.setText(
                        model.getValueAt(row, 1).toString()
                );

                contactField.setText(
                        model.getValueAt(row, 2).toString()
                );

                phoneField.setText(
                        model.getValueAt(row, 3).toString()
                );

                emailField.setText(
                        model.getValueAt(row, 4).toString()
                );

                addressField.setText(
                        model.getValueAt(row, 5).toString()
                );
            }
        });

        loadSuppliers();
    }

    private void loadSuppliers() {
        model.setRowCount(0);

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(
                     "SELECT * FROM suppliers")) {

            while (rs.next()) {

                model.addRow(new Object[]{
                        rs.getInt("supplier_id"),
                        rs.getString("name"),
                        rs.getString("contact_person"),
                        rs.getString("phone"),
                        rs.getString("email"),
                        rs.getString("address")
                });
            }

        }

        catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void addSupplier() {
        String sql =
                "INSERT INTO suppliers " +
                        "(name, contact_person, phone, email, address) " +
                        "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setString(1, nameField.getText());
            pst.setString(2, contactField.getText());
            pst.setString(3, phoneField.getText());
            pst.setString(4, emailField.getText());
            pst.setString(5, addressField.getText());

            pst.executeUpdate();

            JOptionPane.showMessageDialog(this, "Supplier added.");

            loadSuppliers();
            clear();

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void updateSupplier() {
        int row = table.getSelectedRow();

        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a supplier.");
            return;
        }

        int id =
                Integer.parseInt(
                        model.getValueAt(row, 0).toString()
                );

        String sql =
                "UPDATE suppliers SET " +
                        "name=?, contact_person=?, phone=?, email=?, address=? " +
                        "WHERE supplier_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setString(1, nameField.getText());
            pst.setString(2, contactField.getText());
            pst.setString(3, phoneField.getText());
            pst.setString(4, emailField.getText());
            pst.setString(5, addressField.getText());
            pst.setInt(6, id);

            pst.executeUpdate();

            JOptionPane.showMessageDialog(this, "Supplier updated.");

            loadSuppliers();

        }

        catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void deleteSupplier() {
        int row = table.getSelectedRow();

        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a supplier.");
            return;
        }

        int id = Integer.parseInt(model.getValueAt(row, 0).toString());

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(
                     "DELETE FROM suppliers WHERE supplier_id=?")) {

            pst.setInt(1, id);
            pst.executeUpdate();

            JOptionPane.showMessageDialog(this, "Supplier deleted.");

            loadSuppliers();

        }

        catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void clear() {

        nameField.setText("");
        contactField.setText("");
        phoneField.setText("");
        emailField.setText("");
        addressField.setText("");
    }
}
