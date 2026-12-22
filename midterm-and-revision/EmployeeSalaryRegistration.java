import javax.swing.*;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import java.awt.GridLayout;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class EmployeeSalaryRegistration {

    // Restrict a field to digits only (for the employee ID).
    private static void allowDigitsOnly(JTextField field) {
        ((AbstractDocument) field.getDocument()).setDocumentFilter(new DocumentFilter() {
            @Override
            public void insertString(FilterBypass fb, int offset, String text, AttributeSet attr)
                    throws BadLocationException {
                if (text != null && text.matches("[0-9]+")) {
                    super.insertString(fb, offset, text, attr);
                }
            }

            @Override
            public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs)
                    throws BadLocationException {
                if (text == null || text.isEmpty() || text.matches("[0-9]+")) {
                    super.replace(fb, offset, length, text, attrs);
                }
            }
        });
    }

    // Restrict salary fields to digits and at most one decimal point.
    private static void allowDecimalNumbersOnly(JTextField field) {
        ((AbstractDocument) field.getDocument()).setDocumentFilter(new DocumentFilter() {
            private boolean isValid(String current, int offset, int length, String inserted) {
                String candidate = current.substring(0, offset)
                        + (inserted == null ? "" : inserted)
                        + current.substring(offset + length);
                return candidate.matches("[0-9]*([.][0-9]*)?");
            }

            @Override
            public void insertString(FilterBypass fb, int offset, String text, AttributeSet attr)
                    throws BadLocationException {
                String current = fb.getDocument().getText(0, fb.getDocument().getLength());
                if (isValid(current, offset, 0, text)) {
                    super.insertString(fb, offset, text, attr);
                }
            }

            @Override
            public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs)
                    throws BadLocationException {
                String current = fb.getDocument().getText(0, fb.getDocument().getLength());
                if (isValid(current, offset, length, text)) {
                    super.replace(fb, offset, length, text, attrs);
                }
            }
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame fFrame = new JFrame("Employee Salary Registration");
            fFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

            JLabel eLabel = new JLabel("Employee ID");
            JTextField eField = new JTextField();

            JLabel bLabel = new JLabel("Basic Salary");
            JTextField bfield = new JTextField();

            JLabel hLabel = new JLabel("Housing Allowance");
            JTextField hfield = new JTextField();

            JLabel trLabel = new JLabel("Transport Allowance");
            JTextField trfield = new JTextField();

            JLabel tLabel = new JLabel("Taxable Allowance");
            JTextField tfield = new JTextField();

            allowDigitsOnly(eField);
            allowDecimalNumbersOnly(bfield);
            allowDecimalNumbersOnly(hfield);
            allowDecimalNumbersOnly(trfield);
            allowDecimalNumbersOnly(tfield);

            JButton saveb = new JButton("Save");
            JPanel fPanel = new JPanel(new GridLayout(0, 2, 10, 10));

            fPanel.add(eLabel);
            fPanel.add(eField);
            fPanel.add(bLabel);
            fPanel.add(bfield);
            fPanel.add(hLabel);
            fPanel.add(hfield);
            fPanel.add(trLabel);
            fPanel.add(trfield);
            fPanel.add(tLabel);
            fPanel.add(tfield);
            fPanel.add(new JLabel());
            fPanel.add(saveb);

            fFrame.add(fPanel);
            fFrame.pack();
            fFrame.setLocationRelativeTo(null);
            fFrame.setVisible(true);

            saveb.addActionListener(e -> {
                String empId = eField.getText().trim();
                String basicText = bfield.getText().trim();
                String housingText = hfield.getText().trim();
                String transportText = trfield.getText().trim();
                String taxableText = tfield.getText().trim();

                if (empId.isEmpty() || basicText.isEmpty() || housingText.isEmpty()
                        || transportText.isEmpty() || taxableText.isEmpty()) {
                    JOptionPane.showMessageDialog(fFrame, "Please fill in all fields.");
                    return;
                }

                double basicS;
                double housingA;
                double trA;
                double taxableA;

                try {
                    basicS = Double.parseDouble(basicText);
                    housingA = Double.parseDouble(housingText);
                    trA = Double.parseDouble(transportText);
                    taxableA = Double.parseDouble(taxableText);
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(fFrame, "Enter valid numbers in all salary fields.");
                    return;
                }

                if (basicS < 0 || housingA < 0 || trA < 0 || taxableA < 0) {
                    JOptionPane.showMessageDialog(fFrame, "Salary values cannot be negative.");
                    return;
                }

                double grossSalary = basicS + housingA + trA + taxableA;
                double pension = grossSalary * (6.0 / 100);
                double mLeave = (grossSalary - trA) * (0.3 / 100);
                double mInsurance = basicS * (7.5 / 100);
                double cbhi = grossSalary * (0.5 / 100);
                double paye;

                if (grossSalary <= 60000) {
                    paye = 0;
                } else if (grossSalary <= 100000) {
                    paye = (grossSalary - 60000) * (10.0 / 100);
                } else if (grossSalary <= 200000) {
                    paye = 4000 + (grossSalary - 100000) * (20.0 / 100);
                } else {
                    paye = 24000 + (grossSalary - 200000) * (20.0 / 100);
                }

                double netSalary = grossSalary - (pension + mLeave + mInsurance + cbhi + paye);

                String query = "INSERT INTO employee_salary(employee_id, basic_salary, housing_allowance, "
                        + "transport_allowance, taxable_allowance, gross_salary, pension, materinity_leave, "
                        + "medical_insurance, paye, cbhi, net_salary) VALUES(?,?,?,?,?,?,?,?,?,?,?,?)";

                try (Connection conn = DatabaseConnection.getConnection()) {
                    if (conn == null) {
                        JOptionPane.showMessageDialog(fFrame, "Could not connect to the database.");
                        return;
                    }

                    try (PreparedStatement pstmt = conn.prepareStatement(query)) {
                        pstmt.setString(1, empId);
                        pstmt.setDouble(2, basicS);
                        pstmt.setDouble(3, housingA);
                        pstmt.setDouble(4, trA);
                        pstmt.setDouble(5, taxableA);
                        pstmt.setDouble(6, grossSalary);
                        pstmt.setDouble(7, pension);
                        pstmt.setDouble(8, mLeave);
                        pstmt.setDouble(9, mInsurance);
                        pstmt.setDouble(10, paye);
                        pstmt.setDouble(11, cbhi);
                        pstmt.setDouble(12, netSalary);

                        int rows = pstmt.executeUpdate();
                        if (rows > 0) {
                            JOptionPane.showMessageDialog(fFrame, "Your data was recorded successfully.");
                        }
                    }
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(fFrame, "Database error: " + ex.getMessage());
                }
            });
        });
    }
}
