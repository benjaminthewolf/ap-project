package com.example.final_project;

import java.sql.*;
import java.util.*;
import java.util.stream.Collectors;

public class DatabaseManager {
    private static final String URL = "jdbc:sqlite:elite_pro_v13.db";

    static {
        try {
            // Explicitly load the driver
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
    }
    public static void initialize() {
        try (Connection conn = DriverManager.getConnection(URL);
             Statement s = conn.createStatement()) {

            s.execute("CREATE TABLE IF NOT EXISTS users (" +
                    "username TEXT PRIMARY KEY, " +
                    "password TEXT, " +
                    "full_name TEXT, " +
                    "role TEXT DEFAULT 'USER')");

            s.execute("CREATE TABLE IF NOT EXISTS assets (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "name TEXT, " +
                    "detail TEXT, " +
                    "type TEXT, " +
                    "quantity INTEGER, " +
                    "is_maintenance INTEGER DEFAULT 0, " +
                    "image_path TEXT)");

            s.execute("CREATE TABLE IF NOT EXISTS bookings (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "user TEXT, " +
                    "item TEXT, " +
                    "type TEXT, " +
                    "date TEXT, " +
                    "slot TEXT, " +
                    "status TEXT DEFAULT 'PENDING')");

            s.execute("INSERT OR IGNORE INTO users VALUES ('admin', 'admin123', 'System Administrator', 'ADMIN')");

        } catch (Exception e) {
            System.err.println("Database initialization error: " + e.getMessage());
        }
    }

    public static boolean registerUser(String username, String password, String fullName) {
        String sql = "INSERT INTO users (username, password, full_name) VALUES (?,?,?)";
        try (Connection conn = DriverManager.getConnection(URL);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            ps.setString(3, fullName);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            System.err.println("Registration error: " + e.getMessage());
            return false;
        }
    }

    public static String authenticate(String username, String password) {
        String sql = "SELECT full_name FROM users WHERE username=? AND password=?";
        try (Connection conn = DriverManager.getConnection(URL);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? rs.getString("full_name") : null;
        } catch (Exception e) {
            System.err.println("Authentication error: " + e.getMessage());
            return null;
        }
    }

    public static boolean recoverPassword(String username, String fullName, String newPassword) {
        String sql = "UPDATE users SET password=? WHERE username=? AND full_name=?";
        try (Connection conn = DriverManager.getConnection(URL);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newPassword);
            ps.setString(2, username);
            ps.setString(3, fullName);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            System.err.println("Password recovery error: " + e.getMessage());
            return false;
        }
    }

    public static boolean updateUser(String username, String fullName, String password) {
        String sql = password == null ?
                "UPDATE users SET full_name=? WHERE username=?" :
                "UPDATE users SET full_name=?, password=? WHERE username=?";

        try (Connection conn = DriverManager.getConnection(URL);
             PreparedStatement ps = conn.prepareStatement(sql)) {

            if (password == null) {
                ps.setString(1, fullName);
                ps.setString(2, username);
            } else {
                ps.setString(1, fullName);
                ps.setString(2, password);
                ps.setString(3, username);
            }
            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            System.err.println("Update user error: " + e.getMessage());
            return false;
        }
    }

    public static void addAsset(String name, String detail, String type, int quantity, String imagePath) {
        String sql = "INSERT INTO assets (name, detail, type, quantity, image_path) VALUES (?,?,?,?,?)";
        try (Connection conn = DriverManager.getConnection(URL);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, detail);
            ps.setString(3, type);
            ps.setInt(4, quantity);
            ps.setString(5, imagePath);
            ps.executeUpdate();
        } catch (Exception e) {
            System.err.println("Add asset error: " + e.getMessage());
        }
    }

    public static List<Asset> getAssetsByType(String type) {
        List<Asset> assets = new ArrayList<>();
        String sql = "SELECT * FROM assets WHERE type=?";
        try (Connection conn = DriverManager.getConnection(URL);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, type);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                assets.add(new Asset(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("detail"),
                        rs.getString("type"),
                        rs.getInt("quantity"),
                        rs.getInt("is_maintenance"),
                        rs.getString("image_path")
                ));
            }
        } catch (Exception e) {
            System.err.println("Get assets by type error: " + e.getMessage());
        }
        return assets;
    }

    public static List<Asset> getAllAssets() {
        List<Asset> assets = new ArrayList<>();
        String sql = "SELECT * FROM assets";
        try (Connection conn = DriverManager.getConnection(URL);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                assets.add(new Asset(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("detail"),
                        rs.getString("type"),
                        rs.getInt("quantity"),
                        rs.getInt("is_maintenance"),
                        rs.getString("image_path")
                ));
            }
        } catch (Exception e) {
            System.err.println("Get all assets error: " + e.getMessage());
        }
        return assets;
    }

    public static int getUsedCount(String itemName, String date, String slot) {
        String sql = "SELECT COUNT(*) FROM bookings WHERE item=? AND date=? AND slot=? AND status != 'REJECTED'";
        try (Connection conn = DriverManager.getConnection(URL);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, itemName);
            ps.setString(2, date);
            ps.setString(3, slot);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? rs.getInt(1) : 0;
        } catch (Exception e) {
            System.err.println("Get used count error: " + e.getMessage());
            return 0;
        }
    }

    public static int addBookingWithConflictCheck(String user, Asset asset, String date, String slot) {
        try (Connection conn = DriverManager.getConnection(URL)) {
            // Check for user conflict
            String conflictSql = "SELECT COUNT(*) FROM bookings WHERE user=? AND date=? AND slot=? AND status != 'REJECTED'";
            PreparedStatement psConflict = conn.prepareStatement(conflictSql);
            psConflict.setString(1, user);
            psConflict.setString(2, date);
            psConflict.setString(3, slot);
            if (psConflict.executeQuery().getInt(1) > 0) return -1;

            // Check availability
            int used = getUsedCount(asset.getName(), date, slot);
            if (used >= asset.getQuantity()) return -2;

            // Insert booking
            String insertSql = "INSERT INTO bookings (user, item, type, date, slot) VALUES (?,?,?,?,?)";
            PreparedStatement psInsert = conn.prepareStatement(insertSql);
            psInsert.setString(1, user);
            psInsert.setString(2, asset.getName());
            psInsert.setString(3, asset.getType());
            psInsert.setString(4, date);
            psInsert.setString(5, slot);
            return psInsert.executeUpdate() > 0 ? 1 : 0;

        } catch (Exception e) {
            System.err.println("Add booking error: " + e.getMessage());
            return 0;
        }
    }

    public static void updateBookingStatus(int id, String status) {
        String sql = "UPDATE bookings SET status=? WHERE id=?";
        try (Connection conn = DriverManager.getConnection(URL);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (Exception e) {
            System.err.println("Update booking status error: " + e.getMessage());
        }
    }

    public static void deleteBooking(int id) {
        String sql = "DELETE FROM bookings WHERE id=?";
        try (Connection conn = DriverManager.getConnection(URL);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (Exception e) {
            System.err.println("Delete booking error: " + e.getMessage());
        }
    }

    public static List<Booking> getPendingBookings() {
        List<Booking> bookings = new ArrayList<>();
        String sql = "SELECT * FROM bookings WHERE status='PENDING'";
        try (Connection conn = DriverManager.getConnection(URL);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                bookings.add(new Booking(
                        rs.getInt("id"),
                        rs.getString("user"),
                        rs.getString("item"),
                        rs.getString("type"),
                        rs.getString("date"),
                        rs.getString("slot"),
                        rs.getString("status")
                ));
            }
        } catch (Exception e) {
            System.err.println("Get pending bookings error: " + e.getMessage());
        }
        return bookings;
    }

    public static List<Booking> getAllBookings() {
        List<Booking> bookings = new ArrayList<>();
        String sql = "SELECT * FROM bookings ORDER BY id DESC";
        try (Connection conn = DriverManager.getConnection(URL);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                bookings.add(new Booking(
                        rs.getInt("id"),
                        rs.getString("user"),
                        rs.getString("item"),
                        rs.getString("type"),
                        rs.getString("date"),
                        rs.getString("slot"),
                        rs.getString("status")
                ));
            }
        } catch (Exception e) {
            System.err.println("Get all bookings error: " + e.getMessage());
        }
        return bookings;
    }

    public static List<Booking> getUserBookings(String username) {
        List<Booking> bookings = new ArrayList<>();
        String sql = "SELECT * FROM bookings WHERE user=? ORDER BY id DESC";
        try (Connection conn = DriverManager.getConnection(URL);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                bookings.add(new Booking(
                        rs.getInt("id"),
                        rs.getString("user"),
                        rs.getString("item"),
                        rs.getString("type"),
                        rs.getString("date"),
                        rs.getString("slot"),
                        rs.getString("status")
                ));
            }
        } catch (Exception e) {
            System.err.println("Get user bookings error: " + e.getMessage());
        }
        return bookings;
    }

    public static int getPendingCount() {
        String sql = "SELECT COUNT(*) FROM bookings WHERE status='PENDING'";
        try (Connection conn = DriverManager.getConnection(URL);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (Exception e) {
            System.err.println("Get pending count error: " + e.getMessage());
            return 0;
        }
    }

    public static int getMaintenanceCount() {
        String sql = "SELECT COUNT(*) FROM assets WHERE is_maintenance=1";
        try (Connection conn = DriverManager.getConnection(URL);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (Exception e) {
            System.err.println("Get maintenance count error: " + e.getMessage());
            return 0;
        }
    }

    public static Map<String, Integer> getBookingTrends() {
        Map<String, Integer> trends = new LinkedHashMap<>();
        String[] days = {"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};
        Random random = new Random();
        for (String day : days) {
            trends.put(day, 5 + random.nextInt(15));
        }
        return trends;
    }

    public static class TestDriver {
        public static void main(String[] args) {
            try {
                Class.forName("org.sqlite.JDBC");
                System.out.println("✅ SQLite driver found!");
                Connection conn = DriverManager.getConnection("jdbc:sqlite:test.db");
                System.out.println("✅ Connection successful!");
                conn.close();
                System.out.println("🎉 Driver is working correctly!");
            } catch (Exception e) {
                System.err.println("❌ Error: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }
}