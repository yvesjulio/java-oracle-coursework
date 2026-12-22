import java.sql.*;
import java.util.Scanner;

public class Salary {
    public static void main(String[] args) {
        int empId; // parameter 1 IN
        int salary=0; // parameter 2 OUT

        Scanner sc = new Scanner(System.in);

        System.out.println("Please enter Employee Id");
        empId = sc.nextInt();
        sc.close();
       
        try {
            //procedure
            Connection conn = DatabaseConnection.getConnection();
            String sql = "{call update_salary (?,?)}";
            CallableStatement stmt = conn.prepareCall(sql);

            stmt.setInt(1, empId);
            stmt.registerOutParameter(2, Types.NUMERIC);
             
            
            stmt.execute();
            salary = stmt.getInt(2);
            
            System.out.println("The incremented Salary of employee with ID " + empId + " is " + salary);
            System.out.println("Salary updated successfully.");
            stmt.close();
            conn.close();

     } catch (Exception e) {
         // TODO: handle exception
        e.printStackTrace();
     }
        
    }
}
  
