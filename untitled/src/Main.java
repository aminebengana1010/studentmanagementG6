import Database.ConnectionDB;

import java.sql.Connection;
import java.sql.SQLException;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
void main() {
    try {
        Connection connection = ConnectionDB.getConnection();
        System.out.println("Connection successful!");

    } catch (SQLException ex) {
        System.out.println("Error: " + ex.getMessage());
    }
}
