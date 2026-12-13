package lk.ijse.grehasvillamanagement.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final String DB_URL =
            "jdbc:mysql://localhost:3306/grehas_villa_db";

    private static final String DB_USERNAME = "root";

    private static final String DB_PASSWORD = "Ijse@1234";

    private static DBConnection dbConnection;

    // Private constructor
    private DBConnection() {
    }

    // Singleton instance
    public static DBConnection getInstance() {

        if (dbConnection == null) {
            dbConnection = new DBConnection();
        }

        return dbConnection;
    }

    // Create a new database connection whenever requested
    public Connection getConnection() throws SQLException {

        return DriverManager.getConnection(
                DB_URL,
                DB_USERNAME,
                DB_PASSWORD
        );
    }
}