import javax.swing.*;
import java.awt.*;
import java.sql.*;


public class Login extends JFrame{

    private JTextField usernameField;
    private JPasswordField passwordField;

    public  Login(){

        setTitle("HEALTHFIRST PHARMACY LOGIN PAGE");
        setSize(450, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();

        gbc.insets = new Insets(10,10,10,10);

        JLabel title = new JLabel("HealthFirst Pharmacy");
        title.setFont(new Font("Arial", Font.BOLD, 22));

        JLabel subtitle = new JLabel("Pharmacy Inventory Management System(PIMS)");

        usernameField = new JTextField(20);
        passwordField = new JPasswordField(20);

        JButton loginButton = new JButton("Login");
        JButton exitButton = new JButton("Exit");

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        mainPanel.add(title, gbc);

        gbc.gridy++;
        mainPanel.add(subtitle, gbc);

        gbc.gridwidth = 1;

        gbc.gridx = 0;
        gbc.gridy++;
        mainPanel.add(new JLabel("Username:"), gbc);

        gbc.gridx = 1;
        mainPanel.add(usernameField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        mainPanel.add(new JLabel("Password:"), gbc);

        gbc.gridx = 1;
        mainPanel.add(passwordField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        mainPanel.add(loginButton, gbc);

        gbc.gridx = 1;
        mainPanel.add(exitButton, gbc);

        add(mainPanel);

        loginButton.addActionListener(e -> login());

        exitButton.addActionListener(e -> System.exit(0));

        setVisible(true);
    }

    private void login(){
         String username = usernameField.getText();
         String password = new String(passwordField.getPassword());

         if (username.isEmpty() || password.isEmpty()){
             JOptionPane.showMessageDialog(
                     this, "Please enter a username and password!");
             return;
         }

         String sql = "SELECT * FROM users WHERE username = ? AND password = ?";

         try(Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)){
             pst.setString(1, username);
             pst.setString(2,password);

             ResultSet rs = pst.executeQuery();

             if (rs.next()){
                 int userId = rs.getInt("user_id");
                 String role = rs.getString("role");
                 String fullName = rs.getString("full_name");

                 JOptionPane.showMessageDialog(
                         this,"Welcome " + fullName + "!");

                 dispose();

                 if (role.equals("Admin")) {
                     new AdminDashboard(userId, fullName);
                 }
                 else {
                     new CashierDashboard(userId, fullName);
                 }
             }
             else{
                 JOptionPane.showMessageDialog(
                         this,
                         "Invalid username or password.",
                         "Login Error",
                         JOptionPane.ERROR_MESSAGE
                 );
             }

         }
         catch (SQLException ex) {

             JOptionPane.showMessageDialog(
                     this,
                     "Database error: " + ex.getMessage()
             );
         }


    }



}
