package Gluesql;

import Connection.DBConnection;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseManager {

    public static Connection getConnection() {
        try {
            return DBConnection.getConnection();
        } catch (SQLException e) {
            System.err.println("Database connection failed: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
    public static void initializeDatabase() {
        System.out.println("Initializing database tables...");

        String createStudentLoginTable
                = "CREATE TABLE student_login ("
                + "username VARCHAR(100) PRIMARY KEY, "
                + "password VARCHAR(100) NOT NULL)";

        String createStudentsTable
                = "CREATE TABLE students ("
                + "id INTEGER PRIMARY KEY GENERATED ALWAYS AS IDENTITY (START WITH 1, INCREMENT BY 1), "
                + "name VARCHAR(100) NOT NULL, "
                + "email VARCHAR(100) UNIQUE NOT NULL)";

        String createItemsTable
                = "CREATE TABLE items ("
                + "id INTEGER PRIMARY KEY GENERATED ALWAYS AS IDENTITY (START WITH 1, INCREMENT BY 1), "
                + "name VARCHAR(100) NOT NULL, "
                + "description VARCHAR(500), "
                + "price DECIMAL(10,2) NOT NULL, "
                + "seller_id INTEGER NOT NULL, "
                + "seller_name VARCHAR(100) NOT NULL)";

        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {

            if (conn != null) {
              
                try {
                    stmt.execute(createStudentLoginTable);
                    System.out.println("✓ student_login table created");
                } catch (SQLException e) {
                    System.out.println("✓ student_login table already exists");
                }

                // Create students table
                try {
                    stmt.execute(createStudentsTable);
                    System.out.println("✓ students table created");
                } catch (SQLException e) {
                    System.out.println("✓ students table already exists");
                }

                // Create items table
                try {
                    stmt.execute(createItemsTable);
                    System.out.println("✓ items table created");
                } catch (SQLException e) {
                    System.out.println("✓ items table already exists");
                }

                System.out.println("Database initialization completed successfully");
            } else {
                System.err.println("✗ Cannot initialize database - no connection available");
            }

        } catch (SQLException e) {
            System.err.println("Database initialization failed: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Optional: Method to check if database is properly set up
    public static boolean isDatabaseReady() {
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {

            // Try to query each table to see if they exist and are accessible
            stmt.executeQuery("SELECT 1 FROM student_login");
            stmt.executeQuery("SELECT 1 FROM students");
            stmt.executeQuery("SELECT 1 FROM items");

            return true;

        } catch (SQLException e) {
            return false;
        }
    }

    // Optional: Method to reset database (use with caution!)
    public static void resetDatabase() {
        System.out.println("Resetting database...");

        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {

            // Drop tables in correct order (respecting foreign key constraints if any)
            try {
                stmt.execute("DROP TABLE items");
                System.out.println("✓ items table dropped");
            } catch (SQLException e) {
                System.out.println("✓ items table didn't exist or couldn't be dropped");
            }

            try {
                stmt.execute("DROP TABLE students");
                System.out.println("✓ students table dropped");
            } catch (SQLException e) {
                System.out.println("✓ students table didn't exist or couldn't be dropped");
            }

            try {
                stmt.execute("DROP TABLE student_login");
                System.out.println("✓ student_login table dropped");
            } catch (SQLException e) {
                System.out.println("✓ student_login table didn't exist or couldn't be dropped");
            }

            // Recreate tables
            initializeDatabase();

        } catch (SQLException e) {
            System.err.println("Database reset failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
