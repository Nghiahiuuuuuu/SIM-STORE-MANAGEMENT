package simstore.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseManager {
    private static final String URL = "jdbc:mysql://localhost:3306/sim_store";
    private static final String USER = "simstore";
    private static final String PASSWORD = "simstore123";

    private static DatabaseManager instance;
    private Connection connection;

    private DatabaseManager() { }

    public static DatabaseManager getInstance() {
        //if instance is null, create it; then return instance
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }


    public Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(URL, USER, PASSWORD);
        }
        DriverManager.getConnection(URL, USER, PASSWORD);
        return connection;
    }
}
