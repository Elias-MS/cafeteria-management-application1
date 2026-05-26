package com.campus.db;

import java.sql.*;

public class DBConnection {
    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            initializeDatabase();
        } catch (Exception e) {
            System.err.println("DBConnection Initialization Error: " + e.getMessage());
        }
    }

    public static Connection getRegistrarConn() throws SQLException {
        return DriverManager.getConnection("jdbc:mysql://localhost:3306/registrar_db", "root", "root");
    }

    public static Connection getCafeConn() throws SQLException {
        return DriverManager.getConnection("jdbc:mysql://localhost:3306/cafeteria", "root", "root");
    }

    public static void initializeDatabase() {
        // Create registrar_accounts in registrar_db
        try (Connection conn = getRegistrarConn();
             Statement stmt = conn.createStatement()) {
            stmt.execute("CREATE TABLE IF NOT EXISTS registrar_accounts (" +
                         "username VARCHAR(50) PRIMARY KEY, " +
                         "password VARCHAR(100) NOT NULL, " +
                         "full_name VARCHAR(100))");
            
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT IGNORE INTO registrar_accounts (username, password, full_name) VALUES ('admin', '123', 'System Registrar')")) {
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            System.err.println("DB Connection Warning: could not initialize registrar_accounts: " + e.getMessage());
        }

        // Ensure staff_accounts in cafeteria is initialized
        try (Connection conn = getCafeConn();
             Statement stmt = conn.createStatement()) {
            stmt.execute("CREATE TABLE IF NOT EXISTS staff_accounts (" +
                         "username VARCHAR(50) PRIMARY KEY, " +
                         "password VARCHAR(100) NOT NULL, " +
                         "role VARCHAR(50) NOT NULL)");
            
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT IGNORE INTO staff_accounts (username, password, role) VALUES ('cafe_manager', '123', 'Manager')")) {
                ps.executeUpdate();
            }
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT IGNORE INTO staff_accounts (username, password, role) VALUES ('cafe_cashier', '123', 'Cashier')")) {
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            System.err.println("DB Connection Warning: could not initialize staff_accounts: " + e.getMessage());
        }
    }
}