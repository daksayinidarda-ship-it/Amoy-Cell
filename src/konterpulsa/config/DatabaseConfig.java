package konterpulsa.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConfig {
    private static final String URL = "jdbc:mysql://localhost:3306/konterpulsa?useSSL=false&allowPublicKeyRetrieval=true&connectTimeout=5000&autoReconnect=true&failOverReadOnly=false&maxReconnects=5";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    private static Connection connection;

    public static Connection getConnection() throws SQLException {
        try {
            if (connection == null || connection.isClosed()) {
                try {
                    Class.forName("com.mysql.cj.jdbc.Driver");
                } catch (ClassNotFoundException e) {
                    e.printStackTrace();
                }
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
            } else {
                // Test koneksi masih hidup
                try (java.sql.Statement stmt = connection.createStatement()) {
                    stmt.executeQuery("SELECT 1");
                } catch (SQLException e) {
                    // Koneksi mati, buat ulang
                    try { connection.close(); } catch (Exception ex) {}
                    connection = DriverManager.getConnection(URL, USER, PASSWORD);
                }
            }
        } catch (SQLException e) {
            // Retry sekali lagi
            try { Thread.sleep(1000); } catch (InterruptedException ie) {}
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
            } catch (ClassNotFoundException cnfe) {
                cnfe.printStackTrace();
            }
            connection = DriverManager.getConnection(URL, USER, PASSWORD);
        }
        return connection;
    }

    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
