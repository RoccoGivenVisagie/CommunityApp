package Connection;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final String[] POSSIBLE_URLS = {
        "jdbc:derby://localhost:1527/CommunityApplication",
        "jdbc:derby://localhost:1527/CommunityApplication;create=true",
        "jdbc:derby://localhost:1527/CommunityApps",
        "jdbc:derby://localhost:1527/CommunityApps;create=true"
    };

    private static final String[][] CREDENTIALS = {
        {"administrator", "admin"},
        {"admins", "admins"},
        {"app", "app"}
    };

    public static Connection getConnection() throws SQLException {
        System.out.println("=== DBConnection: Attempting to connect ===");

        try {
            Class.forName("org.apache.derby.jdbc.ClientDriver");
            System.out.println("✅ Derby driver loaded successfully");
        } catch (ClassNotFoundException e) {
            throw new SQLException("❌ Derby JDBC Driver not found", e);
        }

        SQLException lastException = null;

        for (String url : POSSIBLE_URLS) {
            for (String[] cred : CREDENTIALS) {
                String user = cred[0];
                String password = cred[1];

                System.out.println("Trying: " + url);
                System.out.println("With: " + user + "/" + password);

                try {
                    Connection connection = DriverManager.getConnection(url, user, password);
                    System.out.println("✅ SUCCESS! Connected to: " + url);
                    System.out.println("✅ Username: " + user + ", Database: " + connection.getCatalog());
                    return connection;
                } catch (SQLException e) {
                    System.err.println("❌ Failed: " + e.getMessage());
                    lastException = e;
                }
            }
        }

        System.err.println("\n=== ALL CONNECTION ATTEMPTS FAILED ===");
        System.err.println("Please check:");
        System.err.println("1. Derby server is running (Services → Databases → Java DB → Start Server)");
        System.err.println("2. Database exists in NetBeans Services tab");
        System.err.println("3. Correct username/password");

        throw new SQLException("Unable to connect to Derby database", lastException);
    }

    public static boolean testConnection() {
        System.out.println("\n=== Testing Database Connection ===");
        try {
            Connection conn = getConnection();
            if (conn != null && !conn.isClosed()) {
                System.out.println("✅ Database test: CONNECTED");
                conn.close();
                return true;
            }
            return false;
        } catch (SQLException e) {
            System.err.println("❌ Database test: FAILED - " + e.getMessage());
            return false;
        }
    }

    public static Connection derbyConnection() throws SQLException {
        return getConnection();
    }
}
