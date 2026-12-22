import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.Types;
import java.util.Scanner;

public class Insurance {
    public static void main(String[] args) {
        int claimID;
        int payout;
        String sql="{? =call calculate_insurance_payout(?)}";

        Scanner sc = new Scanner(System.in);
        System.out.println("Input you claim ID");
        claimID = sc.nextInt();
        sc.nextLine();
        sc.close();
       


        try {
            //Function
            Connection conn = DatabaseConnection.getConnection();
            CallableStatement cstmt = conn.prepareCall(sql);
            
            cstmt.registerOutParameter(1, Types.NUMERIC);
            cstmt.setInt(2, claimID);
            cstmt.execute();

            payout = cstmt.getInt(1);

            System.out.println(""+payout);
            
            cstmt.close();
            conn.close();
} catch (Exception e) {
    // TODO: handle exceptionsql
    e.printStackTrace();
}
        
    }
    
}
