import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class BankDatabaseConnection {

    private static final String JDBC_URL = System.getenv("DB_URL");
    private static final String USERNAME = System.getenv("DB_USER");
    private static final String PASSWORD = System.getenv("DB_PASSWORD");
    private static final String DRIVER   = "oracle.jdbc.OracleDriver";

    public static Connection getConnection() throws SQLException, ClassNotFoundException {
        Class.forName(DRIVER);
        return DriverManager.getConnection(JDBC_URL, USERNAME, PASSWORD);
    }
}
