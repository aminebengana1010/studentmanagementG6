import java.sql.*;
import Database.ConnectionDB;

public class InspectDB {
    public static void main(String[] args) {
        try (Connection c = ConnectionDB.getConnection()) {
            DatabaseMetaData meta = c.getMetaData();
            ResultSet tables = meta.getTables(null, "dbo", "%", new String[]{"TABLE"});
            while (tables.next()) {
                String tableName = tables.getString("TABLE_NAME");
                System.out.println("TABLE: " + tableName);
                ResultSet cols = meta.getColumns(null, "dbo", tableName, "%");
                while (cols.next()) {
                    System.out.println("  " + cols.getString("COLUMN_NAME") + " | " + cols.getString("TYPE_NAME") + " | nullable=" + cols.getString("IS_NULLABLE"));
                }
            }

            System.out.println("\n--- DATA ---");
            Statement st = c.createStatement();
            ResultSet t2 = meta.getTables(null, "dbo", "%", new String[]{"TABLE"});
            while (t2.next()) {
                String tn = t2.getString("TABLE_NAME");
                System.out.println("\n>> " + tn);
                try {
                    ResultSet rs = st.executeQuery("SELECT * FROM [" + tn + "]");
                    ResultSetMetaData rm = rs.getMetaData();
                    int colCount = rm.getColumnCount();
                    StringBuilder header = new StringBuilder();
                    for (int i = 1; i <= colCount; i++) {
                        if (i > 1) header.append(" | ");
                        header.append(rm.getColumnName(i));
                    }
                    System.out.println(header);
                    int rows = 0;
                    while (rs.next() && rows < 20) {
                        StringBuilder row = new StringBuilder();
                        for (int i = 1; i <= colCount; i++) {
                            if (i > 1) row.append(" | ");
                            row.append(rs.getString(i));
                        }
                        System.out.println(row);
                        rows++;
                    }
                    if (rows == 0) System.out.println("(vide)");
                } catch (Exception ex) {
                    System.out.println("Erreur: " + ex.getMessage());
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
