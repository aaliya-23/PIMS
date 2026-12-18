import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class Reports extends JPanel {

    JTable table;
    DefaultTableModel model;

    public Reports() {

        setLayout(new BorderLayout());

        JPanel buttons = new JPanel();

        JButton sales = new JButton("Sales Report");

        JButton itemWise = new JButton("Item-Wise Sales");

        JButton lowStock = new JButton("Low Stock");

        JButton expiry = new JButton("Expiry Report");

        buttons.add(sales);
        buttons.add(itemWise);
        buttons.add(lowStock);
        buttons.add(expiry);

        add(buttons, BorderLayout.NORTH);

        model = new DefaultTableModel();

        table = new JTable(model);

        add(new JScrollPane(table), BorderLayout.CENTER);

        sales.addActionListener(e -> salesReport());

        itemWise.addActionListener(e -> itemWiseReport());

        lowStock.addActionListener(e -> lowStockReport());

        expiry.addActionListener(e -> expiryReport());
    }

    private void salesReport() {

        model.setColumnIdentifiers(
                new String[]{
                        "Sale ID", "Date", "Cashier", "Total"
                }
        );

        model.setRowCount(0);

        String sql =
                "SELECT s.sale_id, s.sale_date, " +
                        "u.full_name, s.total_amount " +
                        "FROM sales s " +
                        "LEFT JOIN users u " +
                        "ON s.user_id = u.user_id " +
                        "ORDER BY s.sale_date DESC";

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {

                model.addRow(
                        new Object[]{
                                rs.getInt("sale_id"),
                                rs.getTimestamp("sale_date"),
                                rs.getString("full_name"),
                                rs.getDouble("total_amount")
                        }
                );
            }

        } catch (SQLException ex) {

            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void itemWiseReport() {

        model.setColumnIdentifiers(
                new String[]{
                        "Medicine", "Quantity Sold", "Total Sales"
                }
        );

        model.setRowCount(0);

        String sql =
                "SELECT m.name, " +
                        "SUM(si.quantity_sold) AS quantity, " +
                        "SUM(si.quantity_sold * " +
                        "si.price_at_sale) AS total " +
                        "FROM sale_items si " +
                        "JOIN medicines m " +
                        "ON si.medicine_id = m.medicine_id " +
                        "GROUP BY m.medicine_id, m.name " +
                        "ORDER BY total DESC";

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {

                model.addRow(
                        new Object[]{
                                rs.getString("name"),
                                rs.getInt("quantity"),
                                rs.getDouble("total")
                        }
                );
            }

        } catch (SQLException ex) {

            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void lowStockReport() {

        model.setColumnIdentifiers(
                new String[]{
                        "Medicine", "Current Stock", "Reorder Level", "Supplier"
                }
        );

        model.setRowCount(0);

        String sql =
                "SELECT m.name, " +
                        "m.quantity_in_stock, " +
                        "m.reorder_level, " +
                        "s.name AS supplier " +
                        "FROM medicines m " +
                        "LEFT JOIN suppliers s " +
                        "ON m.supplier_id = s.supplier_id " +
                        "WHERE m.quantity_in_stock <= " +
                        "m.reorder_level";

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {

                model.addRow(
                        new Object[]{
                                rs.getString("name"),
                                rs.getInt("quantity_in_stock"),
                                rs.getInt("reorder_level"),
                                rs.getString("supplier")
                        }
                );
            }

        } catch (SQLException ex) {

            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void expiryReport() {

        model.setColumnIdentifiers(
                new String[]{
                        "Medicine", "Expiry Date", "Stock", "Supplier"
                }
        );

        model.setRowCount(0);

        String sql =
                "SELECT m.name, m.expiry_date, " +
                        "m.quantity_in_stock, " +
                        "s.name AS supplier " +
                        "FROM medicines m " +
                        "LEFT JOIN suppliers s " +
                        "ON m.supplier_id = s.supplier_id " +
                        "WHERE m.expiry_date BETWEEN " +
                        "CURDATE() AND " +
                        "DATE_ADD(CURDATE(), INTERVAL 1 MONTH) " +
                        "ORDER BY m.expiry_date";

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {

                model.addRow(
                        new Object[]{
                                rs.getString("name"),
                                rs.getDate("expiry_date"),
                                rs.getInt("quantity_in_stock"),
                                rs.getString("supplier")
                        }
                );
            }

        }
        catch (SQLException ex) {

            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }
}
