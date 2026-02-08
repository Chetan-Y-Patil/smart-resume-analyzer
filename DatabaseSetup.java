import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.sql.SQLException;
import java.nio.file.Files;
import java.nio.file.Paths;

public class DatabaseSetup {
    private static final String URL = "jdbc:mysql://localhost:3306?useSSL=false&allowPublicKeyRetrieval=true";
    private static final String USERNAME = "resume_app";
    private static final String PASSWORD = "resume_app@123";
    private static final String DRIVER = "com.mysql.cj.jdbc.Driver";
    
    public static void main(String[] args) {
        try {
            // Load the JDBC driver
            Class.forName(DRIVER);
            System.out.println("MySQL JDBC Driver loaded successfully");
            
            // Read the SQL file
            String sqlContent = new String(Files.readAllBytes(Paths.get("database_schema.sql")));
            
            // Split by semicolon to execute statements one by one
            String[] statements = sqlContent.split(";");
            
            try (Connection conn = DriverManager.getConnection(URL, USERNAME, PASSWORD);
                 Statement stmt = conn.createStatement()) {
                
                System.out.println("Connected to MySQL server");
                
                for (String sql : statements) {
                    sql = sql.trim();
                    if (!sql.isEmpty() && !sql.startsWith("--")) {
                        try {
                            stmt.execute(sql);
                            System.out.println("Executed: " + (sql.length() > 50 ? sql.substring(0, 50) + "..." : sql));
                        } catch (SQLException e) {
                            System.err.println("Error executing: " + sql.substring(0, Math.min(50, sql.length())) + "...");
                            System.err.println("Error: " + e.getMessage());
                        }
                    }
                }
                
                System.out.println("Database setup completed successfully!");
                
            } catch (SQLException e) {
                System.err.println("Database connection error: " + e.getMessage());
                e.printStackTrace();
            }
            
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}