import java.sql.*;

public class SchemaDiagnoser {
    public static void main(String[] args) throws Exception {
        String url = "jdbc:postgresql://ep-bitter-sun-a44cor85.us-east-1.aws.neon.tech:5432/verceldb?currentSchema=aitf&sslmode=require";
        String user = "default";
        String pass = "1zGNCST4qeBh";
        String driver = "C:\\Users\\jjlee6\\.gradle\\caches\\modules-2\\files-2.1\\org.postgresql\\postgresql\\42.7.2\\86ed42574cd68662b05d3b00432a34e9a34cb12c\\postgresql-42.7.2.jar";

        try {
            Class.forName("org.postgresql.Driver");
            try (Connection conn = DriverManager.getConnection(url, user, pass)) {
                System.out.println("--- Table structure for aitf.payment ---");
                DatabaseMetaData metaData = conn.getMetaData();
                try (ResultSet rs = metaData.getColumns(null, "aitf", "payment", null)) {
                    while (rs.next()) {
                        String columnName = rs.getString("COLUMN_NAME");
                        String typeName = rs.getString("TYPE_NAME");
                        System.out.println(columnName + " (" + typeName + ")");
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
