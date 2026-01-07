package com.oebp.dao;

import com.oebp.model.Payment;
import com.oebp.util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PaymentDAO {

    /**
     * Records a payment and updates the bill status using a Transaction (ACID
     * compliance).
     * Atomicity: Both operations succeed or both fail.
     * Isolation: Transaction is handled within a single connection.
     */
    public boolean processPaymentTransaction(Payment payment) {
        String insertPaymentSql = "INSERT INTO Payments (bill_id, razorpay_order_id, razorpay_payment_id, amount, payment_status) VALUES (?, ?, ?, ?, ?)";
        String updateBillSql = "UPDATE Bills SET status = 'PAID' WHERE bill_id = ?";

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false); // Start Transaction

            try (PreparedStatement paymentStmt = conn.prepareStatement(insertPaymentSql);
                    PreparedStatement billStmt = conn.prepareStatement(updateBillSql)) {

                // 1. Record Payment
                paymentStmt.setInt(1, payment.getBillId());
                paymentStmt.setString(2, payment.getRazorpayOrderId());
                paymentStmt.setString(3, payment.getRazorpayPaymentId());
                paymentStmt.setDouble(4, payment.getAmount());
                paymentStmt.setString(5, payment.getPaymentStatus());
                paymentStmt.executeUpdate();

                // 2. Update Bill Status
                billStmt.setInt(1, payment.getBillId());
                billStmt.executeUpdate();

                conn.commit(); // Durability: Commit changes
                return true;
            } catch (SQLException e) {
                if (conn != null)
                    conn.rollback(); // Atomicity: Rollback on failure
                e.printStackTrace();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            if (conn != null) {
                try {
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
        return false;
    }

    public List<Payment> getPaymentsByConsumer(int consumerId) {
        List<Payment> payments = new ArrayList<>();
        String sql = "SELECT p.* FROM Payments p JOIN Bills b ON p.bill_id = b.bill_id WHERE b.consumer_id = ?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, consumerId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                payments.add(new Payment(
                        rs.getInt("payment_id"),
                        rs.getInt("bill_id"),
                        rs.getString("razorpay_order_id"),
                        rs.getString("razorpay_payment_id"),
                        rs.getDouble("amount"),
                        rs.getTimestamp("payment_date"),
                        rs.getString("payment_status")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return payments;
    }

    public List<Payment> getAllPayments() {
        List<Payment> payments = new ArrayList<>();
        String sql = "SELECT * FROM Payments";
        try (Connection conn = DBConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                payments.add(new Payment(
                        rs.getInt("payment_id"),
                        rs.getInt("bill_id"),
                        rs.getString("razorpay_order_id"),
                        rs.getString("razorpay_payment_id"),
                        rs.getDouble("amount"),
                        rs.getTimestamp("payment_date"),
                        rs.getString("payment_status")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return payments;
    }
}
