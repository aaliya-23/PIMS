import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;


public class POS extends JPanel {

    private int userId;

    JTextField searchField;
    JTextField quantityField;
    JTable medicineTable;
    JTable cartTable;

    DefaultTableModel medicineModel;
    DefaultTableModel cartModel;

    JLabel totalLabel;

    double total = 0;

    public POS(int userId) {

        this.userId = userId;

        setLayout(new BorderLayout(10, 10));

        JPanel searchPanel = new JPanel();

        searchField = new JTextField(20);
        JButton searchButton = new JButton("Search");
        JButton refreshButton = new JButton("Refresh");

        searchPanel.add(new JLabel("Medicine:"));

        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(refreshButton);

        add(searchPanel, BorderLayout.NORTH);

        medicineModel = new DefaultTableModel();

        medicineModel.setColumnIdentifiers(
                new String[]{
                        "ID", "Medicine", "Price", "Stock", "Expiry"
                }
        );

        medicineTable = new JTable(medicineModel);

        JPanel left = new JPanel(new BorderLayout());

        left.add(new JLabel("Available Medicines"), BorderLayout.NORTH);

        left.add(new JScrollPane(medicineTable), BorderLayout.CENTER);

        JPanel addPanel = new JPanel();

        quantityField = new JTextField("1", 5);

        JButton addButton = new JButton("Add To Cart");

        addPanel.add(new JLabel("Quantity:"));

        addPanel.add(quantityField);
        addPanel.add(addButton);

        left.add(addPanel, BorderLayout.SOUTH);

        cartModel = new DefaultTableModel();

        cartModel.setColumnIdentifiers(
                new String[]{
                        "ID", "Medicine", "Price", "Quantity", "Subtotal"
                }
        );

        cartTable = new JTable(cartModel);

        JPanel right = new JPanel(new BorderLayout());

        right.add(new JLabel("Shopping Cart"), BorderLayout.NORTH);

        right.add(new JScrollPane(cartTable), BorderLayout.CENTER);

        JPanel checkoutPanel = new JPanel();

        totalLabel = new JLabel("Total: R0.00");

        JButton removeButton = new JButton("Remove Item");

        JButton checkoutButton = new JButton("Checkout");

        JButton clearButton = new JButton("Clear Cart");

        checkoutPanel.add(totalLabel);
        checkoutPanel.add(removeButton);
        checkoutPanel.add(clearButton);
        checkoutPanel.add(checkoutButton);

        right.add(checkoutPanel, BorderLayout.SOUTH);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, left, right);

        splitPane.setDividerLocation(500);

        add(splitPane, BorderLayout.CENTER);

        searchButton.addActionListener(e -> searchMedicine());

        refreshButton.addActionListener(e -> loadMedicines(""));

        addButton.addActionListener(e -> addToCart());

        removeButton.addActionListener(e -> removeFromCart());

        clearButton.addActionListener(e -> clearCart());

        checkoutButton.addActionListener(e -> checkout());

        loadMedicines("");
    }

    private void loadMedicines(String search) {

        medicineModel.setRowCount(0);

        String sql =
                "SELECT medicine_id, name, price, " +
                        "quantity_in_stock, expiry_date " +
                        "FROM medicines " +
                        "WHERE name LIKE ?";

        try (Connection con =
                     DBConnection.getConnection();
             PreparedStatement pst =
                     con.prepareStatement(sql)) {

            pst.setString(1, "%" + search + "%");

            ResultSet rs =
                    pst.executeQuery();

            while (rs.next()) {

                medicineModel.addRow(
                        new Object[]{
                                rs.getInt("medicine_id"),
                                rs.getString("name"),
                                rs.getDouble("price"),
                                rs.getInt("quantity_in_stock"),
                                rs.getDate("expiry_date")
                        }
                );
            }

        } catch (SQLException ex) {

            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void searchMedicine() {

        loadMedicines(searchField.getText());
    }

    private void addToCart() {

        int row =medicineTable.getSelectedRow();

        if (row < 0) {

            JOptionPane.showMessageDialog(this, "Select a medicine.");

            return;
        }

        try {

            int id = Integer.parseInt(medicineModel.getValueAt(row, 0).toString());

            String name = medicineModel.getValueAt(row, 1).toString();

            double price = Double.parseDouble(medicineModel.getValueAt(row, 2).toString());

            int stock = Integer.parseInt(medicineModel.getValueAt(row, 3).toString());

            int quantity = Integer.parseInt(quantityField.getText());

            if (quantity <= 0) {

                JOptionPane.showMessageDialog(this, "Quantity must be greater than zero.");

                return;
            }

            if (quantity > stock) {

                JOptionPane.showMessageDialog(this, "Not enough stock.");

                return;
            }

            double subtotal =
                    price * quantity;

            cartModel.addRow(
                    new Object[]{
                            id, name, price, quantity, subtotal
                    }
            );

            total += subtotal;

            updateTotal();

        }

        catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Enter a valid quantity please"
            );
        }
    }

    private void removeFromCart() {

        int row =
                cartTable.getSelectedRow();

        if (row < 0) {

            JOptionPane.showMessageDialog(
                    this,
                    "Select an item."
            );

            return;
        }

        double subtotal = Double.parseDouble(cartModel.getValueAt(row, 4).toString());

        total -= subtotal;

        cartModel.removeRow(row);

        updateTotal();
    }

    private void clearCart() {

        cartModel.setRowCount(0);

        total = 0;

        updateTotal();
    }

    private void updateTotal() {

        totalLabel.setText(
                String.format(
                        "Total: R%.2f",
                        total
                )
        );
    }

    private void checkout() {

        if (cartModel.getRowCount() == 0) {

            JOptionPane.showMessageDialog(
                    this,
                    "Cart is empty!!"
            );

            return;
        }

        Connection con = null;

        try {

            con = DBConnection.getConnection();

            con.setAutoCommit(false);

            String saleSQL =
                    "INSERT INTO sales " +
                            "(total_amount, user_id) " +
                            "VALUES (?, ?)";

            PreparedStatement saleStatement = con.prepareStatement(saleSQL, Statement.RETURN_GENERATED_KEYS);

            saleStatement.setDouble(1, total);
            saleStatement.setInt(2, userId);

            saleStatement.executeUpdate();

            ResultSet keys =
                    saleStatement.getGeneratedKeys();

            int saleId = 0;

            if (keys.next()) {
                saleId = keys.getInt(1);
            }

            String itemSQL =
                    "INSERT INTO sale_items " +
                            "(sale_id, medicine_id, quantity_sold, " +
                            "price_at_sale) " +
                            "VALUES (?, ?, ?, ?)";

            PreparedStatement itemStatement =
                    con.prepareStatement(itemSQL);

            String stockSQL =
                    "UPDATE medicines " +
                            "SET quantity_in_stock = " +
                            "quantity_in_stock - ? " +
                            "WHERE medicine_id=?";

            PreparedStatement stockStatement =
                    con.prepareStatement(stockSQL);

            for (int i = 0;
                 i < cartModel.getRowCount();
                 i++) {

                int medicineId =
                        Integer.parseInt(cartModel.getValueAt(i, 0).toString());

                double price = Double.parseDouble(cartModel.getValueAt(i, 2).toString());

                int quantity = Integer.parseInt(cartModel.getValueAt(i, 3).toString());

                itemStatement.setInt(1, saleId);
                itemStatement.setInt(2, medicineId);
                itemStatement.setInt(3, quantity);
                itemStatement.setDouble(4, price);

                itemStatement.executeUpdate();

                stockStatement.setInt(1, quantity);
                stockStatement.setInt(2, medicineId);

                stockStatement.executeUpdate();
            }

            con.commit();

            JOptionPane.showMessageDialog(
                    this,
                    "Sale completed successfully!"
            );

            new Bill(saleId, cartModel, total);

            clearCart();

            loadMedicines("");

        }

        catch (SQLException ex) {

            try {

                if (con != null) {
                    con.rollback();
                }

            }
            catch (SQLException ignored) {
            }

            JOptionPane.showMessageDialog(this, "Sale failed: " + ex.getMessage());


        }
        finally {
            try {

                if (con != null) {
                    con.setAutoCommit(true);
                    con.close();
                }

            }

            catch (SQLException ignored) {
            }

        }
    }


}
