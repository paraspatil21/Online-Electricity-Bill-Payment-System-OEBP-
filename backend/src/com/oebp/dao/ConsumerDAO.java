package com.oebp.dao;

import com.oebp.model.Consumer;
import com.oebp.util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ConsumerDAO {

    public List<Consumer> getAllConsumers() {
        List<Consumer> consumers = new ArrayList<>();
        // JOIN with Users to get the name
        String sql = "SELECT c.*, u.name as consumer_name FROM Consumers c JOIN Users u ON c.user_id = u.user_id";
        try (Connection conn = DBConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Consumer c = new Consumer(
                        rs.getInt("consumer_id"),
                        rs.getInt("user_id"),
                        rs.getString("meter_number"),
                        rs.getString("address"),
                        rs.getString("tariff_type"));
                c.setConsumerName(rs.getString("consumer_name"));
                consumers.add(c);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return consumers;
    }

    public Consumer getConsumerByUserId(int userId) {
        String sql = "SELECT c.*, u.name as consumer_name FROM Consumers c JOIN Users u ON c.user_id = u.user_id WHERE c.user_id = ?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                Consumer c = new Consumer(
                        rs.getInt("consumer_id"),
                        rs.getInt("user_id"),
                        rs.getString("meter_number"),
                        rs.getString("address"),
                        rs.getString("tariff_type"));
                c.setConsumerName(rs.getString("consumer_name"));
                return c;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean addConsumer(Consumer c) {
        String sql = "INSERT INTO Consumers (user_id, meter_number, address, tariff_type) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, c.getUserId());
            pstmt.setString(2, c.getMeterNumber());
            pstmt.setString(3, c.getAddress());
            pstmt.setString(4, c.getTariffType());
            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    c.setConsumerId(rs.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public Consumer getConsumerById(int consumerId) {
        String sql = "SELECT c.*, u.name as consumer_name FROM Consumers c JOIN Users u ON c.user_id = u.user_id WHERE c.consumer_id = ?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, consumerId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                Consumer c = new Consumer(
                        rs.getInt("consumer_id"),
                        rs.getInt("user_id"),
                        rs.getString("meter_number"),
                        rs.getString("address"),
                        rs.getString("tariff_type"));
                c.setConsumerName(rs.getString("consumer_name"));
                return c;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean deleteConsumer(int consumerId) {
        String sql = "DELETE FROM Consumers WHERE consumer_id = ?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, consumerId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}
