package Exercise2_Hospital;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class HospitalBillingForm {

    public static Connection getConnection() {
        try {
            Class.forName("oracle.jdbc.OracleDriver");
            return DriverManager.getConnection(System.getenv("DB_URL"), System.getenv("DB_USER"), System.getenv("DB_PASSWORD"));
        } catch (Exception e) {
            System.out.println("DB Error: " + e.getMessage());
            return null;
        }
    }

    public static void main(String[] args) {
        JFrame frame = new JFrame("Hospital Inpatient Billing System");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(480, 680);
        frame.setLocationRelativeTo(null);

        // Input Fields
        JTextField txtBillId = new JTextField();
        JTextField txtPatientId = new JTextField();
        JTextField txtFirstName = new JTextField();
        JTextField txtLastName = new JTextField();

        String[] roomTypes = {"--please select--", "General Ward", "Private Room", "ICU"};
        JComboBox<String> cmbRoomType = new JComboBox<>(roomTypes);

        JTextField txtDays = new JTextField();
        JTextField txtDoctorFee = new JTextField("0");
        JTextField txtLabFee = new JTextField("0");
        JTextField txtMedicationFee = new JTextField("0");

        String[] insuranceTypes = {"--please select--", "None", "RSSB", "Private Insurance"};
        JComboBox<String> cmbInsurance = new JComboBox<>(insuranceTypes);

        // Computed Fields
        JTextField txtRoomCharge = new JTextField(); txtRoomCharge.setEditable(false);
        JTextField txtSubTotal = new JTextField(); txtSubTotal.setEditable(false);
        JTextField txtDiscount = new JTextField(); txtDiscount.setEditable(false);
        JTextField txtAdjustedAmount = new JTextField(); txtAdjustedAmount.setEditable(false);
        JTextField txtServiceCharge = new JTextField(); txtServiceCharge.setEditable(false);
        JTextField txtVat = new JTextField(); txtVat.setEditable(false);
        JTextField txtTotalAmount = new JTextField(); txtTotalAmount.setEditable(false);

        JButton btnSave = new JButton("Save");
        JButton btnClear = new JButton("Clear");

        JPanel panel = new JPanel(new GridLayout(18, 2, 6, 6));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        panel.add(new JLabel("Bill ID:")); panel.add(txtBillId);
        panel.add(new JLabel("Patient ID:")); panel.add(txtPatientId);
        panel.add(new JLabel("First Name:")); panel.add(txtFirstName);
        panel.add(new JLabel("Last Name:")); panel.add(txtLastName);
        panel.add(new JLabel("Room Type:")); panel.add(cmbRoomType);
        panel.add(new JLabel("Days Admitted:")); panel.add(txtDays);
        panel.add(new JLabel("Doctor Fee:")); panel.add(txtDoctorFee);
        panel.add(new JLabel("Lab Fee:")); panel.add(txtLabFee);
        panel.add(new JLabel("Medication Fee:")); panel.add(txtMedicationFee);
        panel.add(new JLabel("Insurance Type:")); panel.add(cmbInsurance);
        panel.add(new JLabel("Room Charge:")); panel.add(txtRoomCharge);
        panel.add(new JLabel("Sub Total:")); panel.add(txtSubTotal);
        panel.add(new JLabel("Discount:")); panel.add(txtDiscount);
        panel.add(new JLabel("Adjusted Amount:")); panel.add(txtAdjustedAmount);
        panel.add(new JLabel("Service Charge:")); panel.add(txtServiceCharge);
        panel.add(new JLabel("VAT:")); panel.add(txtVat);
        panel.add(new JLabel("Total Amount:")); panel.add(txtTotalAmount);
        panel.add(btnClear); panel.add(btnSave);

        frame.add(new JScrollPane(panel));

        // Calculation Method
        Runnable calculate = () -> {
            try {
                String room = (String) cmbRoomType.getSelectedItem();
                String insurance = (String) cmbInsurance.getSelectedItem();
                String daysStr = txtDays.getText().trim();

                if ("--please select--".equals(room) || daysStr.isEmpty()) return;

                int days = Integer.parseInt(daysStr);
                double docFee = txtDoctorFee.getText().trim().isEmpty() ? 0 : Double.parseDouble(txtDoctorFee.getText().trim());
                double labFee = txtLabFee.getText().trim().isEmpty() ? 0 : Double.parseDouble(txtLabFee.getText().trim());
                double medFee = txtMedicationFee.getText().trim().isEmpty() ? 0 : Double.parseDouble(txtMedicationFee.getText().trim());

                // 1. Room Rate
                double roomRate = 0;
                if ("General Ward".equals(room)) roomRate = 15000;
                else if ("Private Room".equals(room)) roomRate = 30000;
                else if ("ICU".equals(room)) roomRate = 50000;

                double roomCharge = roomRate * days;
                txtRoomCharge.setText(String.format("%.2f", roomCharge));

                // 2. Sub Total
                double subTotal = roomCharge + docFee + labFee + medFee;
                txtSubTotal.setText(String.format("%.2f", subTotal));

                // 3. Discount
                double discount = 0;
                if (days > 14) {
                    discount = 0.10 * subTotal;
                } else if (days > 7) {
                    discount = 0.05 * subTotal;
                }
                txtDiscount.setText(String.format("%.2f", discount));

                // 4. Adjusted Amount Based on Insurance
                double netAfterDiscount = subTotal - discount;
                double adjustedAmount = netAfterDiscount;
                if ("RSSB".equals(insurance)) {
                    adjustedAmount = 0.15 * netAfterDiscount;
                } else if ("Private Insurance".equals(insurance)) {
                    adjustedAmount = 0.10 * netAfterDiscount;
                } else if ("None".equals(insurance)) {
                    adjustedAmount = netAfterDiscount;
                }
                txtAdjustedAmount.setText(String.format("%.2f", adjustedAmount));

                // 5. Service Charge: 2% of days admitted
                double serviceCharge = 0.02 * days;
                txtServiceCharge.setText(String.format("%.2f", serviceCharge));

                // 6. VAT: 18% of adjusted amount
                double vat = 0.18 * adjustedAmount;
                txtVat.setText(String.format("%.2f", vat));

                // 7. Total Amount
                double totalAmount = adjustedAmount + serviceCharge + vat;
                txtTotalAmount.setText(String.format("%.2f", totalAmount));

            } catch (Exception ignored) {}
        };

        // Listeners for auto-calculation
        cmbRoomType.addItemListener(e -> calculate.run());
        cmbInsurance.addItemListener(e -> calculate.run());

        FocusAdapter fa = new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                calculate.run();
            }
        };
        txtDays.addFocusListener(fa);
        txtDoctorFee.addFocusListener(fa);
        txtLabFee.addFocusListener(fa);
        txtMedicationFee.addFocusListener(fa);

        // Clear Button
        btnClear.addActionListener(e -> {
            txtBillId.setText("");
            txtPatientId.setText("");
            txtFirstName.setText("");
            txtLastName.setText("");
            cmbRoomType.setSelectedIndex(0);
            cmbInsurance.setSelectedIndex(0);
            txtDays.setText("");
            txtDoctorFee.setText("0");
            txtLabFee.setText("0");
            txtMedicationFee.setText("0");
            txtRoomCharge.setText("");
            txtSubTotal.setText("");
            txtDiscount.setText("");
            txtAdjustedAmount.setText("");
            txtServiceCharge.setText("");
            txtVat.setText("");
            txtTotalAmount.setText("");
        });

        // Save Button
        btnSave.addActionListener(e -> {
            String billId = txtBillId.getText().trim();
            String patientId = txtPatientId.getText().trim();
            String firstName = txtFirstName.getText().trim();
            String lastName = txtLastName.getText().trim();
            String roomType = (String) cmbRoomType.getSelectedItem();
            String insurance = (String) cmbInsurance.getSelectedItem();
            String daysStr = txtDays.getText().trim();

            if (billId.isEmpty() || patientId.isEmpty() || firstName.isEmpty() || lastName.isEmpty() ||
                daysStr.isEmpty() || "--please select--".equals(roomType) || "--please select--".equals(insurance)) {
                JOptionPane.showMessageDialog(frame, "Please fill in all required fields and select room & insurance type!");
                return;
            }

            try {
                calculate.run();
                Connection conn = getConnection();
                if (conn == null) {
                    JOptionPane.showMessageDialog(frame, "Database Connection Failed!");
                    return;
                }

                String sql = "INSERT INTO INPATIENT_BILL VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
                PreparedStatement pstmt = conn.prepareStatement(sql);
                pstmt.setString(1, billId);
                pstmt.setString(2, patientId);
                pstmt.setString(3, firstName);
                pstmt.setString(4, lastName);
                pstmt.setString(5, roomType);
                pstmt.setInt(6, Integer.parseInt(daysStr));
                pstmt.setDouble(7, Double.parseDouble(txtDoctorFee.getText().trim()));
                pstmt.setDouble(8, Double.parseDouble(txtLabFee.getText().trim()));
                pstmt.setDouble(9, Double.parseDouble(txtMedicationFee.getText().trim()));
                pstmt.setString(10, insurance);
                pstmt.setDouble(11, Double.parseDouble(txtRoomCharge.getText().trim()));
                pstmt.setDouble(12, Double.parseDouble(txtSubTotal.getText().trim()));
                pstmt.setDouble(13, Double.parseDouble(txtDiscount.getText().trim()));
                pstmt.setDouble(14, Double.parseDouble(txtAdjustedAmount.getText().trim()));
                pstmt.setDouble(15, Double.parseDouble(txtServiceCharge.getText().trim()));
                pstmt.setDouble(16, Double.parseDouble(txtVat.getText().trim()));
                pstmt.setDouble(17, Double.parseDouble(txtTotalAmount.getText().trim()));

                pstmt.executeUpdate();
                pstmt.close();
                conn.close();

                JOptionPane.showMessageDialog(frame, "Patient Inpatient Bill Saved Successfully!");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(frame, "Database error: " + ex.getMessage());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, "Validation error: Check your number inputs!");
            }
        });

        frame.setVisible(true);
    }
}
