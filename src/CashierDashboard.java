import javax.swing.*;
import java.awt.*;



public class CashierDashboard extends JFrame {

    public CashierDashboard(
            int userId,
            String fullName) {

        setTitle("HealthFirst - Cashier Dashboard");
        setSize(1000, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel top = new JPanel(new BorderLayout());

        JLabel welcome =
                new JLabel("Welcome, " + fullName);

        welcome.setFont(
                new Font("Arial", Font.BOLD, 18)
        );

        JButton logout = new JButton("Logout");

        top.add(welcome, BorderLayout.WEST);
        top.add(logout, BorderLayout.EAST);

        add(top, BorderLayout.NORTH);

        add(
                new POS(userId),
                BorderLayout.CENTER
        );

        logout.addActionListener(e -> {
            dispose();
            new Login();

        });

        setVisible(true);
    }
}