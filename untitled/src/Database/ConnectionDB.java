package Database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConnectionDB {
    private static String URL  = "jdbc:sqlserver://localhost:1433;databaseName=schoolmanagement;Encrypt=True;TrustServerCertificate=True;";
    private static String USER = "sa";
    private static String PASSWORD = "sa";



    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
    public void closeConnection(Connection connection) throws SQLException {
        if(connection != null) connection.close();
    }

}
