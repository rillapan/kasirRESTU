
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    public static Connection getConnection() {
        Connection conn = null;
        try {
            String url = "jdbc:postgresql://localhost:5432/jalu"; // ganti 'jalu' dengan nama DB kamu
            String user = "postgres"; // ganti sesuai user PostgreSQL kamu
            String password = "12345678"; // ganti dengan password kamu

            conn = DriverManager.getConnection(url, user, password);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return conn;
    }
}

