package Q1_Bank;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class BankApp {
    public static void main(String[] args) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            // 1. Get database connection
            conn = BankDatabaseConnection.getConnection();
            if (conn == null) {
                System.out.println("Could not connect to database.");
                return;
            }

            // 2. SQL Query to get Active accounts with balance > 100000
            String sql = "SELECT account_id, account_number, account_type, customer_id, balance, currency, status " +
                         "FROM bank_account WHERE balance > ? AND status = ?";

            pstmt = conn.prepareStatement(sql);
            pstmt.setDouble(1, 100000);
            pstmt.setString(2, "Active");

            // 3. Execute query and iterate
            rs = pstmt.executeQuery();

            System.out.println("===============================");
            System.out.println("       ACTIVE BANK ACCOUNTS    ");
            System.out.println("    (Balance > 100,000 RWF)    ");
            System.out.println("===============================");

            while (rs.next()) {
                System.out.println("Account ID: " + rs.getInt("account_id"));
                System.out.println("Account Number: " + rs.getString("account_number"));
                System.out.println("Account Type: " + rs.getString("account_type"));
                System.out.println("Customer ID: " + rs.getInt("customer_id"));
                System.out.println("Balance: " + rs.getDouble("balance"));
                System.out.println("Currency: " + rs.getString("currency"));
                System.out.println("Status: " + rs.getString("status"));
                System.out.println("-------------------------------");
            }

        } catch (SQLException e) {
            System.out.println("SQL Error: " + e.getMessage());
        } finally {
            // Close resources
            try {
                if (rs != null) rs.close();
                if (pstmt != null) pstmt.close();
                if (conn != null) conn.close();
            } catch (SQLException e) {
                System.out.println("Close Error: " + e.getMessage());
            }
        }
    }
}
