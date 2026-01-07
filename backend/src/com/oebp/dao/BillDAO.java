package com.oebp.dao;

import com.oebp.model.Bill;
import com.oebp.util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BillDAO {
    public boolean generateBill(Bill bill) {
        String sql = "INSERT INTO Bills (consumer_id, month, units_consumed, bill_amount, due_date, status) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, bill.getConsumerId());
            pstmt.setString(2, bill.getMonth());
            pstmt.setDouble(3, bill.getUnitsConsumed());
            pstmt.setDouble(4, bill.getBillAmount());
            pstmt.setDate(5, bill.getDueDate());
            pstmt.setString(6, bill.getStatus());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<Bill> getBillsByConsumerId(int consumerId) {
        List<Bill> bills = new ArrayList<>();
        String sql = "SELECT * FROM Bills WHERE consumer_id = ?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, consumerId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                bills.add(new Bill(
                        rs.getInt("bill_id"),
                        rs.getInt("consumer_id"),
                        rs.getString("month"),
                        rs.getDouble("units_consumed"),
                        rs.getDouble("bill_amount"),
                        rs.getDate("due_date"),
                        rs.getString("status")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return bills;
    }

    public List<Bill> getAllBills() {
        List<Bill> bills = new ArrayList<>();
        String sql = "SELECT * FROM Bills";
        try (Connection conn = DBConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                bills.add(new Bill(
                        rs.getInt("bill_id"),
                        rs.getInt("consumer_id"),
                        rs.getString("month"),
                        rs.getDouble("units_consumed"),
                        rs.getDouble("bill_amount"),
                        rs.getDate("due_date"),
                        rs.getString("status")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return bills;
    }

    public boolean updateBillStatus(int billId, String status) {
        String sql = "UPDATE Bills SET status = ? WHERE bill_id = ?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status);
            pstmt.setInt(2, billId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public Bill getBillById(int billId) {
        String sql = "SELECT * FROM Bills WHERE bill_id = ?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, billId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return new Bill(
                        rs.getInt("bill_id"),
                        rs.getInt("consumer_id"),
                        rs.getString("month"),
                        rs.getDouble("units_consumed"),
                        rs.getDouble("bill_amount"),
                        rs.getDate("due_date"),
                        rs.getString("status"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
}
