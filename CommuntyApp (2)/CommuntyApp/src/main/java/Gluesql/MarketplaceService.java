package Gluesql;

import Connection.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class MarketplaceService {

    private static Connection getConnection() {
        try {
            return DBConnection.getConnection();
        } catch (Exception e) {
            System.err.println("Failed to get database connection: " + e.getMessage());
            return null;
        }
    }

    public static void initializeSampleData() {
        Connection conn = getConnection();
        if (conn == null) {
            System.err.println("No database connection available for initialization");
            return;
        }

        try {

            String createLoginTable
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

            Statement stmt = conn.createStatement();

            try {
                stmt.execute(createLoginTable);
                System.out.println("Student login table created");
            } catch (Exception e) {
                System.out.println("Login table already exists or error: " + e.getMessage());
            }

            try {
                stmt.execute(createStudentsTable);
                System.out.println("Students table created");
            } catch (Exception e) {
                System.out.println("Students table already exists or error: " + e.getMessage());
            }

            try {
                stmt.execute(createItemsTable);
                System.out.println("Items table created");
            } catch (Exception e) {
                System.out.println("Items table already exists or error: " + e.getMessage());
            }

            String checkLoginData = "SELECT COUNT(*) as count FROM student_login";
            ResultSet rs = stmt.executeQuery(checkLoginData);
            if (rs.next() && rs.getInt("count") == 0) {

                String[] studentLogins = {
                    "INSERT INTO student_login (username, password) VALUES ('roccovisagie@student.com', 'fridge')",
                    "INSERT INTO student_login (username, password) VALUES ('aidensauls@student.com', 'depressed')",
                    "INSERT INTO student_login (username, password) VALUES ('lukezyster@student.com', 'goggins')",
                    "INSERT INTO student_login (username, password) VALUES ('davidsepkitt@student.com', 'busout')",
                    "INSERT INTO student_login (username, password) VALUES ('adriaanvanderwesthuizen@student.com', 'Noooo')"
                };

                for (String sql : studentLogins) {
                    try {
                        stmt.execute(sql);
                        System.out.println("Inserted student: " + sql);
                    } catch (Exception e) {
                        System.out.println("Student already exists: " + e.getMessage());
                    }
                }
            }

            String checkStudentData = "SELECT COUNT(*) as count FROM students";
            rs = stmt.executeQuery(checkStudentData);
            if (rs.next() && rs.getInt("count") == 0) {
                String[] studentInserts = {
                    "INSERT INTO students (name, email) VALUES ('John Doe', 'john@university.com')",
                    "INSERT INTO students (name, email) VALUES ('Jane Smith', 'jane@university.com')",
                    "INSERT INTO students (name, email) VALUES ('Mike Johnson', 'mike@university.com')"
                };

                for (String sql : studentInserts) {
                    stmt.execute(sql);
                }
            }

            String checkItemData = "SELECT COUNT(*) as count FROM items";
            rs = stmt.executeQuery(checkItemData);
            if (rs.next() && rs.getInt("count") == 0) {
                String[] itemInserts = {
                    "INSERT INTO items (name, description, price, seller_id, seller_name) VALUES "
                    + "('Textbook: Calculus', 'Like new condition', 250.00, 1, 'John Doe')",
                    "INSERT INTO items (name, description, price, seller_id, seller_name) VALUES "
                    + "('Laptop', '2 years old, works perfectly', 3500.00, 2, 'Jane Smith')",
                    "INSERT INTO items (name, description, price, seller_id, seller_name) VALUES "
                    + "('Bicycle', 'Mountain bike, good condition', 800.00, 3, 'Mike Johnson')"
                };

                for (String sql : itemInserts) {
                    stmt.execute(sql);
                }
            }

            stmt.close();
            System.out.println("Database initialization completed successfully");

        } catch (Exception e) {
            System.err.println("Error during database initialization: " + e.getMessage());
            e.printStackTrace();
        } finally {
            try {
                if (conn != null) {
                    conn.close();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public static boolean authenticateStudent(String username, String password) {
        Connection conn = getConnection();
        if (conn == null) {
            System.err.println("No database connection for authentication");
            return false;
        }

        String sql = "SELECT * FROM student_login WHERE username = ? AND password = ?";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.setString(2, password);

            ResultSet rs = pstmt.executeQuery();
            boolean authenticated = rs.next();

            System.out.println("Authentication attempt - Username: " + username + ", Success: " + authenticated);
            return authenticated;

        } catch (Exception e) {
            System.err.println("Authentication error: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            try {
                if (conn != null) {
                    conn.close();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public static List<Student> getAllStudents() {
        List<Student> students = new ArrayList<>();
        Connection conn = getConnection();
        if (conn == null) {
            return students;
        }

        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery("SELECT * FROM students")) {

            while (rs.next()) {
                Student s = new Student();
                s.setId(rs.getInt("id"));
                s.setName(rs.getString("name"));
                s.setEmail(rs.getString("email"));
                students.add(s);
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                if (conn != null) {
                    conn.close();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        return students;
    }

    public static int addStudent(String name, String email) {
        Connection conn = getConnection();
        if (conn == null) {
            return -1;
        }

        try (PreparedStatement pstmt = conn.prepareStatement(
                "INSERT INTO students (name, email) VALUES (?, ?)")) {
            pstmt.setString(1, name);
            pstmt.setString(2, email);
            pstmt.executeUpdate();
            return 1;
        } catch (Exception e) {
            e.printStackTrace();
            return -1;
        } finally {
            try {
                if (conn != null) {
                    conn.close();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public static List<Item> getAvailableItems() {
        List<Item> items = new ArrayList<>();
        Connection conn = getConnection();
        if (conn == null) {
            return items;
        }

        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery("SELECT * FROM items")) {

            while (rs.next()) {
                Item item = new Item();
                item.setId(rs.getInt("id"));
                item.setName(rs.getString("name"));
                item.setDescription(rs.getString("description"));
                item.setPrice(rs.getDouble("price"));
                item.setSellerId(rs.getInt("seller_id"));
                item.setSellerName(rs.getString("seller_name"));
                items.add(item);
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                if (conn != null) {
                    conn.close();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        return items;
    }

    public static int addItem(String name, String description, double price, int sellerId, String sellerName) {
        Connection conn = getConnection();
        if (conn == null) {
            return -1;
        }

        try (PreparedStatement pstmt = conn.prepareStatement(
                "INSERT INTO items (name, description, price, seller_id, seller_name) VALUES (?, ?, ?, ?, ?)")) {
            pstmt.setString(1, name);
            pstmt.setString(2, description);
            pstmt.setDouble(3, price);
            pstmt.setInt(4, sellerId);
            pstmt.setString(5, sellerName);
            pstmt.executeUpdate();
            return 1;
        } catch (Exception e) {
            e.printStackTrace();
            return -1;
        } finally {
            try {
                if (conn != null) {
                    conn.close();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public static List<Item> getItemsBySeller(int sellerId) {
        List<Item> items = new ArrayList<>();
        Connection conn = getConnection();
        if (conn == null) {
            return items;
        }

        try (PreparedStatement pstmt = conn.prepareStatement("SELECT * FROM items WHERE seller_id = ?")) {
            pstmt.setInt(1, sellerId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Item item = new Item();
                item.setId(rs.getInt("id"));
                item.setName(rs.getString("name"));
                item.setDescription(rs.getString("description"));
                item.setPrice(rs.getDouble("price"));
                item.setSellerId(rs.getInt("seller_id"));
                item.setSellerName(rs.getString("seller_name"));
                items.add(item);
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                if (conn != null) {
                    conn.close();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        return items;
    }

    public static class Student {

        private int id;
        private String name;
        private String email;

        public int getId() {
            return id;
        }

        public void setId(int id) {
            this.id = id;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        @Override
        public String toString() {
            return name + " (" + email + ")";
        }
    }

    public static class Item {

        private int id;
        private String name;
        private String description;
        private double price;
        private int sellerId;
        private String sellerName;

        public int getId() {
            return id;
        }

        public void setId(int id) {
            this.id = id;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public double getPrice() {
            return price;
        }

        public void setPrice(double price) {
            this.price = price;
        }

        public int getSellerId() {
            return sellerId;
        }

        public void setSellerId(int sellerId) {
            this.sellerId = sellerId;
        }

        public String getSellerName() {
            return sellerName;
        }

        public void setSellerName(String sellerName) {
            this.sellerName = sellerName;
        }

        @Override
        public String toString() {
            return name + " - R" + price + " (Seller: " + sellerName + ")";
        }
    }
}
