package Q2_Loan;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class LoanApplicationForm {

    private static Connection getConnection() {
        try {
            Class.forName("oracle.jdbc.OracleDriver");
            return DriverManager.getConnection(System.getenv("DB_URL"), System.getenv("DB_USER"), System.getenv("DB_PASSWORD"));
        } catch (Exception e) {
            System.out.println("Database Error: " + e.getMessage());
            return null;
        }
    }

    public static void main(String[] args) {
        JFrame frame = new JFrame("Loan Application Form");
        frame.setSize(450, 550);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);

        // Components
        JLabel lblMemberId = new JLabel("Member Id");
        JTextField txtMemberId = new JTextField();

        JLabel lblFirstName = new JLabel("First Name");
        JTextField txtFirstName = new JTextField();

        JLabel lblLastName = new JLabel("Last Name");
        JTextField txtLastName = new JTextField();

        JLabel lblLoanType = new JLabel("Loan Type");
        String[] loanTypes = {"Personal", "Student", "Home", "Payday"};
        JComboBox<String> cmbLoanType = new JComboBox<>(loanTypes);

        JLabel lblContribution = new JLabel("Contribution");
        JTextField txtContribution = new JTextField();

        JLabel lblMaxAmount = new JLabel("Max. Allowed Amount");
        JTextField txtMaxAmount = new JTextField();
        txtMaxAmount.setEditable(false);

        JLabel lblLoanPeriod = new JLabel("Loan Period(Years:1/2/3)");
        JTextField txtLoanPeriod = new JTextField();

        JLabel lblRequestedAmount = new JLabel("Requested Amount");
        JTextField txtRequestedAmount = new JTextField();

        JLabel lblCapital = new JLabel("Capital");
        JTextField txtCapital = new JTextField();
        txtCapital.setEditable(false);

        JLabel lblInterest = new JLabel("Interest");
        JTextField txtInterest = new JTextField();
        txtInterest.setEditable(false);

        JLabel lblCapitalInterest = new JLabel("Capital+Interest");
        JTextField txtCapitalInterest = new JTextField();
        txtCapitalInterest.setEditable(false);

        JButton btnSave = new JButton("Save");

        // Layout
        JPanel panel = new JPanel(new GridLayout(12, 2, 8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        panel.add(lblMemberId); panel.add(txtMemberId);
        panel.add(lblFirstName); panel.add(txtFirstName);
        panel.add(lblLastName); panel.add(txtLastName);
        panel.add(lblLoanType); panel.add(cmbLoanType);
        panel.add(lblContribution); panel.add(txtContribution);
        panel.add(lblMaxAmount); panel.add(txtMaxAmount);
        panel.add(lblLoanPeriod); panel.add(txtLoanPeriod);
        panel.add(lblRequestedAmount); panel.add(txtRequestedAmount);
        panel.add(lblCapital); panel.add(txtCapital);
        panel.add(lblInterest); panel.add(txtInterest);
        panel.add(lblCapitalInterest); panel.add(txtCapitalInterest);
        panel.add(new JLabel("")); panel.add(btnSave);

        frame.add(panel);

        // Calculation helper
        Runnable calculate = () -> {
            try {
                // Compute Max Allowed Amount
                if (!txtContribution.getText().trim().isEmpty()) {
                    double contribution = Double.parseDouble(txtContribution.getText().trim());
                    double maxAllowed = 5 * contribution;
                    txtMaxAmount.setText(String.format("%.2f", maxAllowed));
                }

                // Compute Capital and Interest
                if (!txtRequestedAmount.getText().trim().isEmpty() && !txtLoanPeriod.getText().trim().isEmpty()) {
                    double reqAmount = Double.parseDouble(txtRequestedAmount.getText().trim());
                    int period = Integer.parseInt(txtLoanPeriod.getText().trim());

                    if (period == 1 || period == 2 || period == 3) {
                        double capital = reqAmount / (period * 12);
                        double interest = (reqAmount * 0.05) / (period * 12);
                        double totalMonthly = capital + interest;

                        txtCapital.setText(String.format("%.2f", capital));
                        txtInterest.setText(String.format("%.2f", interest));
                        txtCapitalInterest.setText(String.format("%.2f", totalMonthly));
                    }
                }
            } catch (NumberFormatException ignored) {}
        };

        // Add Focus Listeners to trigger calculation when user leaves field
        txtContribution.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                calculate.run();
            }
        });

        txtLoanPeriod.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                calculate.run();
            }
        });

        txtRequestedAmount.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                calculate.run();
            }
        });

        // Save Button Handler
        btnSave.addActionListener(e -> {
            try {
                // Validation
                String memberIdStr = txtMemberId.getText().trim();
                String firstName = txtFirstName.getText().trim();
                String lastName = txtLastName.getText().trim();
                String loanType = (String) cmbLoanType.getSelectedItem();
                String contributionStr = txtContribution.getText().trim();
                String periodStr = txtLoanPeriod.getText().trim();
                String reqAmountStr = txtRequestedAmount.getText().trim();

                if (memberIdStr.isEmpty() || firstName.isEmpty() || lastName.isEmpty() ||
                    contributionStr.isEmpty() || periodStr.isEmpty() || reqAmountStr.isEmpty()) {
                    JOptionPane.showMessageDialog(frame, "Please fill in all fields!", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                long memberId;
                try {
                    memberId = Long.parseLong(memberIdStr);
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(frame, "Member ID must be a valid number!", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                double contribution = Double.parseDouble(contributionStr);
                double maxAllowed = 5 * contribution;
                int period = Integer.parseInt(periodStr);

                if (period != 1 && period != 2 && period != 3) {
                    JOptionPane.showMessageDialog(frame, "Loan Period must be 1, 2, or 3 years!", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                double reqAmount = Double.parseDouble(reqAmountStr);
                if (reqAmount < 1000 || reqAmount > maxAllowed) {
                    JOptionPane.showMessageDialog(frame, "Requested amount must be at least 1,000 and not exceed Max. Allowed (" + maxAllowed + ")!", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                double capital = reqAmount / (period * 12);
                double interest = (reqAmount * 0.05) / (period * 12);
                double total = capital + interest;

                // Save to Database
                Connection conn = getConnection();
                if (conn == null) {
                    JOptionPane.showMessageDialog(frame, "Database connection failed!", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                String sql = "INSERT INTO LOAN_DETAILS VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
                PreparedStatement pstmt = conn.prepareStatement(sql);
                pstmt.setLong(1, memberId);
                pstmt.setString(2, firstName);
                pstmt.setString(3, lastName);
                pstmt.setString(4, loanType);
                pstmt.setDouble(5, contribution);
                pstmt.setDouble(6, maxAllowed);
                pstmt.setInt(7, period);
                pstmt.setDouble(8, reqAmount);
                pstmt.setDouble(9, capital);
                pstmt.setDouble(10, interest);
                pstmt.setDouble(11, total);

                pstmt.executeUpdate();
                pstmt.close();
                conn.close();

                JOptionPane.showMessageDialog(frame, "Loan Application Saved Successfully!");

                // Reset form
                txtMemberId.setText("");
                txtFirstName.setText("");
                txtLastName.setText("");
                txtContribution.setText("");
                txtMaxAmount.setText("");
                txtLoanPeriod.setText("");
                txtRequestedAmount.setText("");
                txtCapital.setText("");
                txtInterest.setText("");
                txtCapitalInterest.setText("");

            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(frame, "Database Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, "Invalid input! Please check your values.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        frame.setVisible(true);
    }
}
