import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    public static Connection getConnection() throws SQLException {
        String url = System.getenv("DB_URL");
        String user = System.getenv("DB_USER"); // Change to your Oracle username
        String password = System.getenv("DB_PASSWORD");
        if (password == null || password.isEmpty()) {
            throw new SQLException("Set LIBRARY_DB_PASSWORD before running the application.");
        }
        return DriverManager.getConnection(url, user, password);
    }
}
