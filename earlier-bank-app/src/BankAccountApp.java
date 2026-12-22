import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class BankAccountApp {

    public static void main(String[] args) {

        String sql = "SELECT account_id, account_number, account_type, "
                   + "customer_id, balance, currency, status "
                   + "FROM bank_account "
                   + "WHERE balance > ? AND status = ?";

        try (Connection conn = BankDatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDouble(1, 100000);
            ps.setString(2, "Active");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    System.out.println("Account ID: " + rs.getInt("account_id"));
                    System.out.println("Account Number: " + rs.getString("account_number"));
                    System.out.println("Account Type: " + rs.getString("account_type"));
                    System.out.println("Customer ID: " + rs.getInt("customer_id"));
                    System.out.println("Balance: " + rs.getDouble("balance"));
                    System.out.println("Currency: " + rs.getString("currency"));
                    System.out.println("Status: " + rs.getString("status"));
                    System.out.println("-------------------------------------");
                }
            }

        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
        }
    }
}
