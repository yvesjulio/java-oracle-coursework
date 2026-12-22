package Exercise1_Login;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class LoginForm {

    public static Connection getConnection() {
        try {
            Class.forName("oracle.jdbc.OracleDriver");
            return DriverManager.getConnection(System.getenv("DB_URL"), System.getenv("DB_USER"), System.getenv("DB_PASSWORD"));
        } catch (Exception e) {
            System.out.println("Database Error: " + e.getMessage());
            return null;
        }
    }

    public static void main(String[] args) {
        JFrame frame = new JFrame("Login Form");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.pack();
        frame.setLocationRelativeTo(null);

        JLabel lblUsername = new JLabel("Username:");
        JTextField txtUsername = new JTextField();

        JLabel lblPassword = new JLabel("Password:");
        JPasswordField txtPassword = new JPasswordField();

        JButton btnLogin = new JButton("Login");

        JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        panel.add(lblUsername);
        panel.add(txtUsername);
        panel.add(lblPassword);
        panel.add(txtPassword);
        panel.add(new JLabel(""));
        panel.add(btnLogin);

        frame.add(panel);

        btnLogin.addActionListener(e -> {
            String username = txtUsername.getText().trim();
            String password = new String(txtPassword.getPassword()).trim();

            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "Please enter both Username and Password.");
                return;
            }

            Connection conn = getConnection();
            if (conn == null) {
                JOptionPane.showMessageDialog(frame, "Unable to connect to database!");
                return;
            }

            try {
                String sql = "SELECT FIRST_NAME, PASSWORD, ACCOUNT_STATUS FROM USERS WHERE USER_NAME = ?";
                PreparedStatement pstmt = conn.prepareStatement(sql);
                pstmt.setString(1, username);

                ResultSet rs = pstmt.executeQuery();

                if (rs.next()) {
                    String dbPassword = rs.getString("PASSWORD");
                    String accountStatus = rs.getString("ACCOUNT_STATUS");
                    String firstName = rs.getString("FIRST_NAME");

                    // Check password
                    if (dbPassword.equals(password)) {
                        // Check account status
                        if ("E".equalsIgnoreCase(accountStatus)) {
                            JOptionPane.showMessageDialog(frame, "Login successful. Welcome, " + firstName + "!");
                        } else {
                            JOptionPane.showMessageDialog(frame, "Your account is disabled. Please contact the administrator.");
                        }
                    } else {
                        // Incorrect password
                        JOptionPane.showMessageDialog(frame, "Invalid username or password.");
                    }
                } else {
                    // Username does not exist
                    JOptionPane.showMessageDialog(frame, "Invalid username or password.");
                }

                rs.close();
                pstmt.close();
                conn.close();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(frame, "Database error: " + ex.getMessage());
            }
        });

        frame.setVisible(true);
    }
}
