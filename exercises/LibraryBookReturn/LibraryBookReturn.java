import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

public class LibraryBookReturn {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Library Book Return");
            JLabel idLabel = new JLabel("Borrowing ID:");
            JTextField idField = new JTextField(15);
            JLabel dateLabel = new JLabel("Actual Return Date (YYYY-MM-DD):");
            JTextField dateField = new JTextField(15);
            JButton processButton = new JButton("Process Return");
            JButton clearButton = new JButton("Clear");

            JPanel formPanel = new JPanel(new GridLayout(2, 2, 8, 8));
            formPanel.add(idLabel);
            formPanel.add(idField);
            formPanel.add(dateLabel);
            formPanel.add(dateField);

            JPanel buttonPanel = new JPanel();
            buttonPanel.add(processButton);
            buttonPanel.add(clearButton);

            clearButton.addActionListener(e -> {
                idField.setText("");
                dateField.setText("");
                idField.requestFocus();
            });

            processButton.addActionListener(e -> {
                String idText = idField.getText().trim();
                String dateText = dateField.getText().trim();
                if (idText.isEmpty() || dateText.isEmpty()) {
                    JOptionPane.showMessageDialog(frame, "Please fill in both fields.");
                    return;
                }

                int borrowingId;
                LocalDate returnDate;
                try {
                    borrowingId = Integer.parseInt(idText);
                    if (borrowingId <= 0) {
                        JOptionPane.showMessageDialog(frame, "Borrowing ID must be a positive whole number.");
                        return;
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(frame, "Borrowing ID must be a positive whole number.");
                    return;
                }

                try {
                    DateTimeFormatter format = DateTimeFormatter.ofPattern("uuuu-MM-dd")
                            .withResolverStyle(ResolverStyle.STRICT);
                    if (!dateText.matches("\\d{4}-\\d{2}-\\d{2}")) {
                        throw new DateTimeParseException("Invalid format", dateText, 0);
                    }
                    returnDate = LocalDate.parse(dateText, format);
                } catch (DateTimeParseException ex) {
                    JOptionPane.showMessageDialog(frame, "Enter a valid date in YYYY-MM-DD format.");
                    return;
                }

                Connection con = null;
                try {
                    con = DatabaseConnection.getConnection();
                    con.setAutoCommit(false);
                    String sql = "{call process_book_return(?, ?, ?, ?)}";
                    try (CallableStatement cs = con.prepareCall(sql)) {
                        cs.setInt(1, borrowingId);
                        cs.setDate(2, java.sql.Date.valueOf(returnDate));
                        cs.registerOutParameter(3, Types.NUMERIC);
                        cs.registerOutParameter(4, Types.NUMERIC);
                        cs.execute();
                        int overdueDays = cs.getInt(3);
                        long fineAmount = cs.getLong(4);
                        con.commit();
                        JOptionPane.showMessageDialog(frame,
                                "Book return processed successfully.\n" +
                                "Overdue days: " + overdueDays + "\n" +
                                "Fine amount: " + String.format("%,d", fineAmount) + " RWF");
                    }
                } catch (SQLException ex) {
                    if (con != null) {
                        try { con.rollback(); } catch (SQLException rollbackEx) {
                            ex.addSuppressed(rollbackEx);
                        }
                    }
                    String message = ex.getMessage();
                    if (message != null && message.contains("ORA-20001")) message = "Return date cannot be empty.";
                    else if (message != null && message.contains("ORA-20002")) message = "This book has already been returned.";
                    else if (message != null && message.contains("ORA-20003")) message = "Return date cannot be before borrowing date.";
                    else if (message != null && message.contains("ORA-20004")) message = "Borrowing ID does not exist.";
                    else message = "Database error: " + message;
                    JOptionPane.showMessageDialog(frame, message, "Error", JOptionPane.ERROR_MESSAGE);
                } finally {
                    if (con != null) {
                        try { con.close(); } catch (SQLException ex) {
                            System.err.println("Could not close connection: " + ex.getMessage());
                        }
                    }
                }
            });

            JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
            mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
            mainPanel.add(formPanel, BorderLayout.CENTER);
            mainPanel.add(buttonPanel, BorderLayout.SOUTH);
            frame.add(mainPanel);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
