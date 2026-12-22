package Practical_Library;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

public class LibraryManagementForm {

    public static Connection getConnection() {
        try {
            Class.forName("oracle.jdbc.OracleDriver");
            return DriverManager.getConnection(System.getenv("DB_URL"), System.getenv("DB_USER"), System.getenv("DB_PASSWORD"));
        } catch (Exception e) {
            System.out.println("Connection error: " + e.getMessage());
            return null;
        }
    }

    public static void main(String[] args) {
        JFrame frame = new JFrame("Library Book Borrowing and Fine Management System");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(480, 450);
        frame.setLocationRelativeTo(null);

        // GUI Components
        JTextField txtBorrowId = new JTextField();
        JTextField txtStudentName = new JTextField();

        String[] categories = {"General Books", "Science and Technology Books", "Reference Books"};
        JComboBox<String> cmbCategory = new JComboBox<>(categories);

        JTextField txtNumBooks = new JTextField();
        JTextField txtBorrowDate = new JTextField("01/10/2026"); // DD/MM/YYYY
        JTextField txtReturnDate = new JTextField("20/10/2026"); // DD/MM/YYYY

        JButton btnSave = new JButton("Save Transaction");
        JButton btnClear = new JButton("Clear");

        JPanel panel = new GridLayout(7, 2, 8, 8);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        panel.add(new JLabel("Borrowing ID:")); panel.add(txtBorrowId);
        panel.add(new JLabel("Student Name:")); panel.add(txtStudentName);
        panel.add(new JLabel("Book Category:")); panel.add(cmbCategory);
        panel.add(new JLabel("Number of Books:")); panel.add(txtNumBooks);
        panel.add(new JLabel("Borrowing Date (DD/MM/YYYY):")); panel.add(txtBorrowDate);
        panel.add(new JLabel("Return Date (DD/MM/YYYY):")); panel.add(txtReturnDate);
        panel.add(btnClear); panel.add(btnSave);

        frame.add(panel);

        // Clear action
        btnClear.addActionListener(e -> {
            txtBorrowId.setText("");
            txtStudentName.setText("");
            txtNumBooks.setText("");
            txtBorrowDate.setText("");
            txtReturnDate.setText("");
            cmbCategory.setSelectedIndex(0);
        });

        // Save action
        btnSave.addActionListener(e -> {
            String borrowId = txtBorrowId.getText().trim();
            String studentName = txtStudentName.getText().trim();
            String category = (String) cmbCategory.getSelectedItem();
            String numBooksStr = txtNumBooks.getText().trim();
            String borrowDateStr = txtBorrowDate.getText().trim();
            String returnDateStr = txtReturnDate.getText().trim();

            if (borrowId.isEmpty() || studentName.isEmpty() || numBooksStr.isEmpty() ||
                borrowDateStr.isEmpty() || returnDateStr.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "Please fill in all fields!");
                return;
            }

            int numBooks;
            try {
                numBooks = Integer.parseInt(numBooksStr);
                if (numBooks <= 0) {
                    JOptionPane.showMessageDialog(frame, "Number of books must be greater than 0!");
                    return;
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(frame, "Number of books must be an integer!");
                return;
            }

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            LocalDate borrowDate, returnDate;
            try {
                borrowDate = LocalDate.parse(borrowDateStr, formatter);
                returnDate = LocalDate.parse(returnDateStr, formatter);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, "Invalid Date format! Please use DD/MM/YYYY.");
                return;
            }

            if (returnDate.isBefore(borrowDate)) {
                JOptionPane.showMessageDialog(frame, "Return date cannot be earlier than borrowing date!");
                return;
            }

            // 1. Allowed Days
            int allowedDays = 14;
            if ("Science and Technology Books".equals(category)) {
                allowedDays = 10;
            } else if ("Reference Books".equals(category)) {
                allowedDays = 5;
            }

            // 2. Overdue Days
            long daysBorrowed = ChronoUnit.DAYS.between(borrowDate, returnDate);
            long overdueCalc = daysBorrowed - allowedDays;
            int overdueDays = overdueCalc > 0 ? (int) overdueCalc : 0;

            // 3. Fine Rate
            int fineRate = 0;
            int adminFee = 0;
            if (overdueDays > 10) {
                fineRate = 500;
                adminFee = 3500;
            } else if (overdueDays >= 6) {
                fineRate = 350;
                adminFee = 2000;
            } else if (overdueDays >= 1) {
                fineRate = 200;
                adminFee = 1000;
            }

            // 4. Late Return Fine
            int lateFine = overdueDays * numBooks * fineRate;

            // 5. Category Surcharge
            int categorySurcharge = 0;
            if (overdueDays > 0) {
                if ("Science and Technology Books".equals(category)) {
                    categorySurcharge = (int) Math.round(lateFine * 0.05);
                } else if ("Reference Books".equals(category)) {
                    categorySurcharge = (int) Math.round(lateFine * 0.10);
                }
            }

            // 6. Total Fine
            int totalFine = lateFine + adminFee + categorySurcharge;

            // Save to Oracle DB
            try {
                Connection conn = getConnection();
                if (conn == null) {
                    JOptionPane.showMessageDialog(frame, "Failed to connect to Oracle database!");
                    return;
                }

                String sql = "INSERT INTO library_borrowing VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
                PreparedStatement pstmt = conn.prepareStatement(sql);
                pstmt.setString(1, borrowId);
                pstmt.setString(2, studentName);
                pstmt.setString(3, category);
                pstmt.setInt(4, numBooks);
                pstmt.setDate(5, java.sql.Date.valueOf(borrowDate));
                pstmt.setDate(6, java.sql.Date.valueOf(returnDate));
                pstmt.setInt(7, allowedDays);
                pstmt.setInt(8, overdueDays);
                pstmt.setInt(9, fineRate);
                pstmt.setInt(10, lateFine);
                pstmt.setInt(11, adminFee);
                pstmt.setInt(12, categorySurcharge);
                pstmt.setInt(13, totalFine);

                pstmt.executeUpdate();
                pstmt.close();
                conn.close();

                String summary = "Transaction Saved Successfully!\n" +
                                 "Overdue Days: " + overdueDays + "\n" +
                                 "Late Fine: " + lateFine + " RWF\n" +
                                 "Admin Fee: " + adminFee + " RWF\n" +
                                 "Surcharge: " + categorySurcharge + " RWF\n" +
                                 "Total Fine Payable: " + totalFine + " RWF";

                JOptionPane.showMessageDialog(frame, summary, "Success", JOptionPane.INFORMATION_MESSAGE);

            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(frame, "Database Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        frame.setVisible(true);
    }
}
