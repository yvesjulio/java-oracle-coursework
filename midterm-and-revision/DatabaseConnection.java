import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private static  final String url = System.getenv("DB_URL");
    private  static final String userName = System.getenv("DB_USER");
    private static final String password = System.getenv("DB_PASSWORD");


    public static Connection getConnection(){
        try {
            return DriverManager.getConnection(url, userName, password);
            
        } catch (SQLException ed) {
            System.out.println("error" + ed.getMessage());
                
        }
        return null;
      
        
        
    }



 

}
