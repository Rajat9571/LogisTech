


package logistech;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Database {

    private static Connection connection;

    public static Connection getConnection() throws SQLException {

        String url = System.getenv("DB_URL");
        String user = System.getenv("DB_USER");
        String password = System.getenv("DB_PASSWORD");

        if (url == null || user == null || password == null) {
            throw new RuntimeException(" Environment variables not loaded. Check .env or EnvFile plugin.");
        }

        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(url, user, password);
        }

        return connection;
    }

    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("MySQL connection closed cleanly.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
