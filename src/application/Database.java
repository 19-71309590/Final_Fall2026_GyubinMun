package application;

import java.sql.*;

public class Database {
    public static Connection connect() throws SQLException {
        String password = System.getenv("VEHICLE_DB_PASSWORD");
        if (password == null)
            throw new SQLException("Missing database configuration", "28000");
        String user = System.getenv().getOrDefault("VEHICLE_DB_USER", "root");
        return DriverManager.getConnection(
            "jdbc:mysql://localhost:3306/vehicle_service_db?connectTimeout=5000&socketTimeout=15000",
            user, password);
    }
}
