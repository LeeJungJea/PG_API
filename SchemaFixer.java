import java.sql.*;

public class SchemaFixer {
    public static void main(String[] args) throws Exception {
        String url = "jdbc:postgresql://ep-bitter-sun-a44cor85.us-east-1.aws.neon.tech:5432/verceldb?currentSchema=aitf&sslmode=require";
        String user = "default";
        String pass = "1zGNCST4qeBh";
        String driver = "C:\\Users\\jjlee6\\.gradle\\caches\\modules-2\\files-2.1\\org.postgresql\\postgresql\\42.7.2\\86ed42574cd68662b05d3b00432a34e9a34cb12c\\postgresql-42.7.2.jar";

        try {
            Class.forName("org.postgresql.Driver");
            try (Connection conn = DriverManager.getConnection(url, user, pass);
                 Statement stmt = conn.createStatement()) {
                
                System.out.println("--- Dropping legacy columns from aitf.payment ---");
                
                stmt.execute("ALTER TABLE aitf.payment DROP COLUMN IF EXISTS paid_at CASCADE;");
                System.out.println("Column paid_at dropped.");
                
                stmt.execute("ALTER TABLE aitf.payment DROP COLUMN IF EXISTS vat CASCADE;");
                System.out.println("Column vat dropped.");
                
                stmt.execute("ALTER TABLE aitf.payment DROP COLUMN IF EXISTS fee CASCADE;");
                System.out.println("Column fee dropped.");
                
                System.out.println("--- Column Cleanup Complete ---");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
