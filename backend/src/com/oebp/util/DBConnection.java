package com.oebp.util;

import java.sql.*;
import java.util.Random;

public class DBConnection {
    private static final String DB_NAME = "Online_Bill_Payment_Database";
    private static final String SERVER_URL = "jdbc:mysql://localhost:3306/";
    private static final String USER = "root";
    private static final String PASSWORD = "@paraspatil7777777";

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            initializeDatabase();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static Connection getConnection() throws SQLException {
        Connection conn = DriverManager
                .getConnection(SERVER_URL + DB_NAME + "?useSSL=false&allowPublicKeyRetrieval=true", USER, PASSWORD);
        // Set Transaction Isolation Level (Standard: Repeatable Read or Read Committed)
        conn.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
        return conn;
    }

    private static void initializeDatabase() {
        try (Connection conn = DriverManager.getConnection(SERVER_URL, USER, PASSWORD);
                Statement stmt = conn.createStatement()) {

            stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS " + DB_NAME);
            stmt.executeUpdate("USE " + DB_NAME);

            // 1. Users Table (Normalized 3NF)
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS Users (" +
                    "user_id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "name VARCHAR(100) NOT NULL, " +
                    "username VARCHAR(100) UNIQUE NOT NULL, " +
                    "password VARCHAR(255) NOT NULL, " +
                    "section ENUM('ADMIN', 'CUSTOMER') NOT NULL" +
                    ") ENGINE=InnoDB");

            // 2. Consumers Table (Normalized)
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS Consumers (" +
                    "consumer_id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "user_id INT UNIQUE, " +
                    "meter_number VARCHAR(50) UNIQUE NOT NULL, " +
                    "address TEXT NOT NULL, " +
                    "tariff_type ENUM('DOMESTIC', 'COMMERCIAL') NOT NULL, " +
                    "FOREIGN KEY (user_id) REFERENCES Users(user_id) ON DELETE CASCADE" +
                    ") ENGINE=InnoDB");

            // 3. Bills Table (Normalized with CHECK constraints)
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS Bills (" +
                    "bill_id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "consumer_id INT NOT NULL, " +
                    "month VARCHAR(20) NOT NULL, " +
                    "units_consumed DOUBLE NOT NULL CHECK (units_consumed >= 0), " +
                    "bill_amount DOUBLE NOT NULL CHECK (bill_amount >= 0), " +
                    "due_date DATE NOT NULL, " +
                    "status ENUM('PENDING', 'PAID') DEFAULT 'PENDING', " +
                    "FOREIGN KEY (consumer_id) REFERENCES Consumers(consumer_id) ON DELETE CASCADE" +
                    ") ENGINE=InnoDB");

            // 4. Payments Table (Normalized)
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS Payments (" +
                    "payment_id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "bill_id INT NOT NULL, " +
                    "razorpay_order_id VARCHAR(100), " +
                    "razorpay_payment_id VARCHAR(100), " +
                    "amount DOUBLE NOT NULL, " +
                    "payment_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                    "payment_status ENUM('SUCCESS', 'FAILED', 'PENDING') DEFAULT 'PENDING', " +
                    "FOREIGN KEY (bill_id) REFERENCES Bills(bill_id) ON DELETE CASCADE" +
                    ") ENGINE=InnoDB");

            // Bootstrap Admin
            stmt.executeUpdate(
                    "INSERT IGNORE INTO Users (name, username, password, section) VALUES ('Admin User', 'OEBP', 'OEBPOEBP', 'ADMIN')");

            // Check if seeding is needed (Data Integrity / Testing)
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM Users");
            if (rs.next() && rs.getInt(1) < 10) {
                seedData(conn);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static void seedData(Connection conn) {
        System.out.println("Seeding 1000 records for performance testing...");
        try {
            conn.setAutoCommit(false); // ATOMICITY: All rows or none
            String userSql = "INSERT INTO Users (name, username, password, section) VALUES (?, ?, ?, 'CUSTOMER')";
            String consumerSql = "INSERT INTO Consumers (user_id, meter_number, address, tariff_type) VALUES (?, ?, ?, ?)";

            PreparedStatement userStmt = conn.prepareStatement(userSql, Statement.RETURN_GENERATED_KEYS);
            PreparedStatement consumerStmt = conn.prepareStatement(consumerSql);

            Random rand = new Random();
            for (int i = 1; i <= 1000; i++) {
                userStmt.setString(1, "User " + i);
                userStmt.setString(2, "user" + i);
                userStmt.setString(3, "pass" + i);
                userStmt.executeUpdate();

                ResultSet rs = userStmt.getGeneratedKeys();
                if (rs.next()) {
                    int userId = rs.getInt(1);
                    consumerStmt.setInt(1, userId);
                    consumerStmt.setString(2, "MET" + (10000 + i));
                    consumerStmt.setString(3, "Street Address " + i + ", Building " + (rand.nextInt(100) + 1));
                    consumerStmt.setString(4, i % 2 == 0 ? "DOMESTIC" : "COMMERCIAL");
                    consumerStmt.executeUpdate();
                }
            }
            conn.commit(); // DURABILITY: Finalize data
            System.out.println("Seeding completed successfully.");
        } catch (SQLException e) {
            try {
                conn.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            e.printStackTrace();
        } finally {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}
