import java.util.ArrayList;
import java.util.HashMap;
import java.util.Scanner;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class SaleLine {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        LocalDate startDate = LocalDate.now();
        LocalDate endDate = LocalDate.now();

        boolean validStartDate = false;

        while (!validStartDate) {
            try {
                System.out.println("Enter Starting Date: YYYY-MM-DD");
                String sdate = scanner.nextLine();

                startDate = LocalDate.parse(sdate);
                validStartDate = true;

            } catch (DateTimeParseException e) {
                System.out.println("Invalid date format. Please try again.");
            }
        }

        boolean validEndDate = false;

        while (!validEndDate) {
            try {
                System.out.println("Enter End Date: YYYY-MM-DD");
                String edate = scanner.nextLine();

                endDate = LocalDate.parse(edate);

                if (endDate.isBefore(startDate)) {
                    throw new IllegalArgumentException(
                            "End date cannot be earlier than start date.");
                }

                validEndDate = true;

            } catch (DateTimeParseException e) {
                System.out.println("Invalid date format. Please try again.");

            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }

        System.out.println("Paid sales between " + startDate + " and " + endDate);

        String sql = "SELECT * FROM sale_line "
                + "WHERE order_date >= ? AND order_date < ? "
                + "AND order_status = 'PAID'";

        try (
                Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)
        ) {

            pstmt.setDate(1, Date.valueOf(startDate));
            pstmt.setDate(2, Date.valueOf(endDate.plusDays(1)));

         ArrayList<SaleRecord> saleList = new ArrayList<>();

            try (ResultSet rs = pstmt.executeQuery()) {

                while (rs.next()) {

                    int lineId = rs.getInt("LINE_ID");
                    int orderId = rs.getInt("ORDER_ID");
                    String customerName = rs.getString("CUSTOMER_NAME");
                    LocalDate orderDate = rs.getDate("ORDER_DATE").toLocalDate();
                    String productName = rs.getString("PRODUCT_NAME");
                    int quantity = rs.getInt("QUANTITY");
                    double unitPrice = rs.getDouble("UNIT_PRICE");
                    String orderStatus = rs.getString("ORDER_STATUS");

                    SaleRecord record = new SaleRecord(
                            lineId, orderId, customerName, orderDate,
                            productName, quantity, unitPrice, orderStatus
                    );

                    saleList.add(record);
                }
            }

            if (saleList.isEmpty()) {
                System.out.println("No paid sales found for this date range.");
            } else {

                HashMap<String, Double> customerSpending = new HashMap<>();

                System.out.println("\nPAID ORDER LINES:");

                for (SaleRecord record : saleList) {

                    double lineTotal = record.getQuantity() * record.getUnitPrice();

                    System.out.println(record);
                    System.out.printf("Line Total: RWF %,.2f%n", lineTotal);

                    String customerName = record.getCustomerName();

                    if (customerSpending.containsKey(customerName)) {
                        double currentTotal = customerSpending.get(customerName);
                        customerSpending.put(customerName, currentTotal + lineTotal);
                    } else {
                        customerSpending.put(customerName, lineTotal);
                    }
                }

                System.out.println("\nCUSTOMER SPENDING TOTALS:");

                for (String customerName : customerSpending.keySet()) {
                    System.out.printf("%s: RWF %,.2f%n",
                            customerName, customerSpending.get(customerName));
                }
            }

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }

        scanner.close();
    }
}
