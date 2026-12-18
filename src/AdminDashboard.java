import javax.swing.*;
import java.awt.*;

public class AdminDashboard extends JFrame {

    private int userId;
    private String fullName;

    public AdminDashboard(int userId, String fullName) {

        this.userId = userId;
        this.fullName = fullName;

        setTitle("HealthFirst - Administrator Dashboard");
        setSize(1100, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel topPanel = new JPanel(new BorderLayout());

        JLabel welcome =
                new JLabel("  Welcome, " + fullName);

        welcome.setFont(new Font("Arial", Font.BOLD, 18));

        JButton logout = new JButton("Logout");

        topPanel.add(welcome, BorderLayout.WEST);
        topPanel.add(logout, BorderLayout.EAST);

        JTabbedPane tabs = new JTabbedPane();

        tabs.addTab(
                "Manage Medicines", new ManageMedicines());

        tabs.addTab("Manage Suppliers", new ManageSuppliers());

        tabs.addTab("Manage Users", new ManageUsers());

        tabs.addTab("Reports", new Reports());

        add(topPanel, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);

        logout.addActionListener(e -> {

            dispose();
            new Login();

        });

        setVisible(true);
    }
}
