package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class databaseConnector {

    // JDBC URL - database name is 'hospitality'
    private static final String URL = "jdbc:mysql://localhost:3306/hospitality?useSSL=false&serverTimezone=UTC";
    private static final String USER = "root";                // change if your DB user differs
    private static final String PASS = "saagarika66"; // <-- REPLACE with your password

    public static Connection getConnection() {
        try {
            // Load the driver (optional for modern JVMs but safe)
            Class.forName("com.mysql.cj.jdbc.Driver");

            // Get a connection
            Connection conn = DriverManager.getConnection(URL, USER, PASS);
            System.out.println("Database Connected Successfully");
            return conn;
        } catch (ClassNotFoundException e) {
            System.out.println("MySQL JDBC Driver not found. Did you add the connector JAR?");
            e.printStackTrace();
            return null;
        } catch (SQLException e) {
            System.out.println("Failed to connect to DB. Check URL/user/password and that MySQL is running.");
            e.printStackTrace();
            return null;
        }
    }
}
