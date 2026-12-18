import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.FileWriter;
import java.io.IOException;



public class Bill extends JFrame {
    private int saleId;
    private DefaultTableModel cartModel;
    private double total;

    public Bill(int saleId, DefaultTableModel cartModel, double total) {

        this.saleId = saleId;
        this.cartModel = cartModel;
        this.total = total;

        setTitle("HealthFirst - Customer Bill" + saleId);

        setSize(600, 600);

        setLocationRelativeTo(null);

        setLayout(new BorderLayout());

        JTextArea billArea = new JTextArea();

        billArea.setFont(new Font("Monospaced", Font.PLAIN,14));

        StringBuilder bill = new StringBuilder();

        bill.append("====================================\n");

        bill.append("       HEALTHFIRST PHARMACY\n");

        bill.append("          CUSTOMER BILL\n");

        bill.append("************************************\n");

        bill.append("Sale ID: " + saleId + "\n");

        bill.append("************************************\n");

        bill.append(String.format("%-15s %-8s %-8s\n", "Medicine", "Qty", "Total"));

        bill.append("------------------------------------\n");

        for (int i = 0; i < cartModel.getRowCount(); i++) {

            String name = cartModel.getValueAt(i, 1).toString();

            String quantity = cartModel.getValueAt(i, 3).toString();

            String subtotal =
                    String.format("R%.2f", Double.parseDouble(cartModel.getValueAt(i, 4).toString()));

            bill.append(String.format("%-15s %-8s %-8s\n", name, quantity, subtotal));
        }

        bill.append("------------------------------------\n");

        bill.append(String.format("TOTAL: R%.2f\n", total));

        bill.append("************************************\n");

        bill.append("Thank you for shopping at HealthFirst!");

        billArea.setText(bill.toString());

        add(new JScrollPane(billArea), BorderLayout.CENTER);

        JPanel buttons = new JPanel();

        JButton saveButton = new JButton("Save Bill");

        JButton printButton = new JButton("Print");

        buttons.add(saveButton);
        buttons.add(printButton);

        add(buttons, BorderLayout.SOUTH);

        saveButton.addActionListener(e -> saveBill(bill.toString()));

        printButton.addActionListener(e -> {

            try {
                billArea.print();

            }

            catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Unable to print!!");
            }
        });

        setVisible(true);
    }

    private void saveBill(String text) {

        JFileChooser chooser = new JFileChooser();

        chooser.setSelectedFile(new java.io.File("Bill_" + saleId + ".txt"));

        int result = chooser.showSaveDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {

            try (FileWriter writer = new FileWriter(chooser.getSelectedFile())){

                writer.write(text);

                JOptionPane.showMessageDialog(this, "Bill saved successfully.");

            }
            catch (IOException ex) {

                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        }
    }




}
