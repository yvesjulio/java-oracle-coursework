import java.sql.Connection;
import java.sql.CallableStatement;
import java.sql.SQLException;
import java.sql.Types;
import java.util.Scanner;

public class SalesIncentive {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        System.out.println("Enter Performance ID:");
        int performanceId = scanner.nextInt();

        String functionCall = "{? = call CALCULATE_SALES_INCENTIVE(?)}";

        try (
                Connection conn = DatabaseConnection.getConnection();
                CallableStatement cstmt = conn.prepareCall(functionCall)
        ) {

            cstmt.registerOutParameter(1, Types.NUMERIC);
            cstmt.setInt(2, performanceId);

            cstmt.execute();

            double incentive = cstmt.getDouble(1);

            System.out.println("--------------------------------");
            System.out.println("Performance ID: " + performanceId);
            System.out.printf("Incentive Amount: RWF %,.2f%n", incentive);
            System.out.println("--------------------------------");

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }

        scanner.close();
    }
}
