import java.sql.*;
import java.util.*;

public class SchemaDiagnoser {
    public static void main(String[] args) throws Exception {
        String url = "jdbc:postgresql://ep-bitter-sun-a44cor85.us-east-1.aws.neon.tech:5432/verceldb?currentSchema=aitf&sslmode=require";
        String user = "default";
        String pass = "1zGNCST4qeBh";

        try (Connection conn = DriverManager.getConnection(url, user, pass)) {
            System.out.println("--- Table: payment ---");
            printColumns(conn, "payment");
            System.out.println("\n--- Table: payment_method ---");
            printColumns(conn, "payment_method");
        }
    }

    private static void printColumns(Connection conn, String tableName) throws SQLException {
        DatabaseMetaData meta = conn.getMetaData();
        try (ResultSet rs = meta.getColumns(null, "aitf", tableName, null)) {
            while (rs.next()) {
                System.out.printf("Column: %-20s Type: %-15s%n", 
                    rs.getString("COLUMN_NAME"), 
                    rs.getString("TYPE_NAME"));
            }
        }
    }
}
