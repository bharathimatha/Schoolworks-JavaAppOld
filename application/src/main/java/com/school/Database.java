package com.school;

import java.sql.*;

public class Database {

    private static final String HOST = System.getenv().getOrDefault("DB_HOST", "localhost");
    private static final String PORT = System.getenv().getOrDefault("DB_PORT", "3306");
    private static final String USER = System.getenv().getOrDefault("DB_USER", "root");
    private static final String PASS = System.getenv().getOrDefault("DB_PASS", "root");
    private static final String NAME = System.getenv().getOrDefault("DB_NAME", "school_db");

    private static final String URL =
        "jdbc:mysql://" + HOST + ":" + PORT + "/" + NAME + "?useSSL=false&allowPublicKeyRetrieval=true";

    public static Connection connect() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    /** Retries until MySQL is ready (important in Docker Compose). */
    public static void waitForDb() {
        for (int i = 1; i <= 30; i++) {
            try (Connection c = connect()) {
                System.out.println("✅ Connected to MySQL at " + HOST + ":" + PORT + "/" + NAME);
                return;
            } catch (SQLException e) {
                System.out.println("⏳ Waiting for MySQL... (" + i + "/30)");
                try { Thread.sleep(2000); } catch (InterruptedException ignored) {}
            }
        }
        throw new RuntimeException("❌ Could not connect to MySQL");
    }

    public static void setup() {
        try (Connection c = connect(); Statement st = c.createStatement()) {
            st.execute("""
                CREATE TABLE IF NOT EXISTS users (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    username VARCHAR(50) UNIQUE NOT NULL,
                    password VARCHAR(100) NOT NULL,
                    role VARCHAR(20) NOT NULL
                )""");
            st.execute("""
                CREATE TABLE IF NOT EXISTS students (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    name VARCHAR(100) NOT NULL,
                    age INT,
                    class_name VARCHAR(50),
                    email VARCHAR(100),
                    phone VARCHAR(15)
                )""");
            st.execute("""
                CREATE TABLE IF NOT EXISTS teachers (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    name VARCHAR(100) NOT NULL,
                    subject VARCHAR(50),
                    email VARCHAR(100),
                    phone VARCHAR(15)
                )""");
            System.out.println("✅ Tables ready.");
        } catch (SQLException e) {
            System.out.println("[SETUP ERROR] " + e.getMessage());
        }
    }

    // ---------- AUTH ----------
    public static boolean register(String user, String pass, String role) {
        String sql = "INSERT INTO users (username, password, role) VALUES (?,?,?)";
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, user);
            ps.setString(2, pass);
            ps.setString(3, role);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("❌ Register failed: " + e.getMessage());
            return false;
        }
    }

    public static String[] login(String user, String pass) {
        String sql = "SELECT username, role FROM users WHERE username=? AND password=?";
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, user);
            ps.setString(2, pass);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return new String[]{ rs.getString("username"), rs.getString("role") };
        } catch (SQLException e) {
            System.out.println("[LOGIN ERROR] " + e.getMessage());
        }
        return null;
    }
}
