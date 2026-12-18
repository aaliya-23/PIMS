import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class ManageMedicines extends JPanel {
    JTextField nameField;
    JTextField companyField;
    JTextField typeField;
    JTextField priceField;
    JTextField quantityField;
    JTextField reorderField;
    JTextField expiryField;
    JTextField supplierField;

    JTable table;
    DefaultTableModel model;

    public ManageMedicines() {
        setLayout(new BorderLayout(10, 10));
        JPanel form = new JPanel(new GridLayout(4, 4, 10, 10));


        nameField = new JTextField();
        companyField = new JTextField();
        typeField = new JTextField();
        priceField = new JTextField();
        quantityField = new JTextField();
        reorderField = new JTextField();
        expiryField = new JTextField();
        supplierField = new JTextField();

        form.add(new JLabel("Medicine Name"));
        form.add(nameField);

        form.add(new JLabel("Company"));
        form.add(companyField);

        form.add(new JLabel("Type"));
        form.add(typeField);

        form.add(new JLabel("Price"));
        form.add(priceField);

        form.add(new JLabel("Quantity"));
        form.add(quantityField);

        form.add(new JLabel("Reorder"));
        form.add(reorderField);

        form.add(new JLabel("Expiry date"));
        form.add(expiryField);

        form.add(new JLabel("Supplier ID"));
        form.add(supplierField);

        add(form, BorderLayout.NORTH);

        model = new DefaultTableModel();


        model.setColumnIdentifiers(new String[]{
                "ID", "Name", "Company", "Type", "Price", "Stock", "Reorder", "Expiry date", "Supplier"
        });

        table = new JTable(model);

        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel buttons = new JPanel();

        JButton addButton = new JButton("ADD");
        JButton updateButton = new JButton("UPDATE");
        JButton deleteButton = new JButton("DELETE");
        JButton clearButton = new JButton("CLEAR");
        JButton refreshButton = new JButton("REFRESH");
        buttons.add(addButton);
        buttons.add(updateButton);
        buttons.add(deleteButton);
        buttons.add(clearButton);
        buttons.add(refreshButton);

        add(buttons, BorderLayout.SOUTH);

        addButton.addActionListener(e -> addMedicine());
        updateButton.addActionListener(e -> updateMedicine());
        deleteButton.addActionListener(e -> deleteMedicine());
        clearButton.addActionListener(e -> clearFields());
        refreshButton.addActionListener(e -> loadMedicines());

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                nameField.setText(model.getValueAt(row, 1).toString());

                companyField.setText(model.getValueAt(row, 2).toString());
                typeField.setText(model.getValueAt(row, 3).toString());
                priceField.setText(model.getValueAt(row, 4).toString());
                quantityField.setText(model.getValueAt(row, 5).toString());
                reorderField.setText(model.getValueAt(row, 6).toString());
                expiryField.setText(model.getValueAt(row, 7).toString());
                supplierField.setText(model.getValueAt(row, 8).toString());

            }

        });
        loadMedicines();


    }

    private void loadMedicines() {
        model.setRowCount(0);

        String sql = "SELECT* FROM medicines";

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {

                model.addRow(new Object[]{
                        rs.getInt("medicine_id"),
                        rs.getString("name"),
                        rs.getString("company"),
                        rs.getString("medicine_type"),
                        rs.getDouble("price"),
                        rs.getInt("quantity_in_stock"),
                        rs.getInt("reorder_level"),
                        rs.getDate("expiry_date"),
                        rs.getObject("supplier_id")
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
    private void addMedicine() {

        String sql =
                "INSERT INTO medicines " +
                        "(name, company, medicine_type, price, " +
                        "quantity_in_stock, reorder_level, expiry_date, supplier_id) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setString(1, nameField.getText());
            pst.setString(2, companyField.getText());
            pst.setString(3, typeField.getText());
            pst.setDouble(4, Double.parseDouble(priceField.getText()));
            pst.setInt(5, Integer.parseInt(quantityField.getText()));
            pst.setInt(6, Integer.parseInt(reorderField.getText()));
            pst.setDate(7, Date.valueOf(expiryField.getText()));

            pst.setInt(8, Integer.parseInt(supplierField.getText()));

            pst.executeUpdate();

            JOptionPane.showMessageDialog(this,"Medicine added successfully.");

            loadMedicines();
            clearFields();

        }

        catch (Exception ex) {

            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void updateMedicine() {

        int row = table.getSelectedRow();

        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a medicine first.");
            return;
        }

        int id = Integer.parseInt(model.getValueAt(row, 0).toString());

        String sql =
                "UPDATE medicines SET " +
                        "name=?, company=?, medicine_type=?, price=?, " +
                        "quantity_in_stock=?, reorder_level=?, " +
                        "expiry_date=?, supplier_id=? " +
                        "WHERE medicine_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setString(1, nameField.getText());
            pst.setString(2, companyField.getText());
            pst.setString(3, typeField.getText());
            pst.setDouble(4, Double.parseDouble(priceField.getText()));
            pst.setInt(5, Integer.parseInt(quantityField.getText()));
            pst.setInt(6, Integer.parseInt(reorderField.getText()));

            pst.setDate(7, Date.valueOf(expiryField.getText()));

            pst.setInt(8, Integer.parseInt(supplierField.getText()));
            pst.setInt(9, id);

            pst.executeUpdate();

            JOptionPane.showMessageDialog(this, "Medicine updated successfully.");

            loadMedicines();

        }

        catch (Exception ex) {

            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void deleteMedicine() {

        int row = table.getSelectedRow();

        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a medicine first.");
            return;
        }

        int id = Integer.parseInt(model.getValueAt(row, 0).toString());

        int answer = JOptionPane.showConfirmDialog(this, "Delete this medicine?", "Confirm", JOptionPane.YES_NO_OPTION);

        if (answer != JOptionPane.YES_OPTION) {
            return;
        }

        String sql =
                "DELETE FROM medicines WHERE medicine_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, id);
            pst.executeUpdate();

            JOptionPane.showMessageDialog(this, "Medicine deleted successfully!");

            loadMedicines();
            clearFields();

        }

        catch (SQLException ex) {

            JOptionPane.showMessageDialog(this, "Cannot delete medicine if it has sales.");
        }
    }

    private void clearFields() {

        nameField.setText("");
        companyField.setText("");
        typeField.setText("");
        priceField.setText("");
        quantityField.setText("");
        reorderField.setText("");
        expiryField.setText("");
        supplierField.setText("");
    }


}
