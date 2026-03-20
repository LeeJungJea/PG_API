import java.sql.*;
import java.nio.file.*;
import java.util.*;

public class DbFixer {
    public static void main(String[] args) throws Exception {
        String url = "jdbc:postgresql://ep-bitter-sun-a44cor85.us-east-1.aws.neon.tech:5432/verceldb?currentSchema=aitf&sslmode=require";
        String user = "default";
        String password = "1zGNCST4qeBh";

        Class.forName("org.postgresql.Driver");
        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            System.out.println("Connected to database.");
            
            String[] steps = {
                "ALTER TABLE IF EXISTS aitf.payment_method ADD COLUMN IF NOT EXISTS payment_method_id VARCHAR(50)",
                "UPDATE aitf.payment_method SET payment_method_id = code WHERE payment_method_id IS NULL",
                "ALTER TABLE IF EXISTS aitf.payment_method DROP COLUMN IF EXISTS payment_methods_id",
                "DO $$ BEGIN " +
                " IF EXISTS (SELECT 1 FROM information_schema.table_constraints WHERE table_schema = 'aitf' AND table_name = 'payment_method' AND constraint_type = 'PRIMARY KEY') THEN " +
                "  EXECUTE ('ALTER TABLE aitf.payment_method DROP CONSTRAINT ' || (SELECT constraint_name FROM information_schema.table_constraints WHERE table_schema = 'aitf' AND table_name = 'payment_method' AND constraint_type = 'PRIMARY KEY' LIMIT 1)); " +
                " END IF; " +
                " IF NOT EXISTS (SELECT 1 FROM information_schema.table_constraints WHERE table_schema = 'aitf' AND table_name = 'payment_method' AND constraint_type = 'PRIMARY KEY') THEN " +
                "  ALTER TABLE aitf.payment_method ADD PRIMARY KEY (payment_method_id); " +
                " END IF; " +
                "END $$;",
                "COMMENT ON COLUMN aitf.payment_method.payment_method_id IS 'payment method identifier (PK)'"
            };

            for (String sql : steps) {
                System.out.println("Executing: " + sql);
                try (Statement stmt = conn.createStatement()) {
                    stmt.execute(sql);
                    System.out.println("Success.");
                } catch (SQLException e) {
                    System.err.println("Error executing: " + sql);
                    e.printStackTrace();
                }
            }
            System.out.println("Completed all steps.");
        }
    }
}
