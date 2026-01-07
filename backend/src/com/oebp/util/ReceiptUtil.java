package com.oebp.util;

import com.oebp.model.Bill;
import com.oebp.model.Payment;
import java.io.FileWriter;
import java.io.PrintWriter;

public class ReceiptUtil {
    public static void generateReceipt(Bill bill, Payment payment, String userName) {
        String fileName = "Receipt_Bill_" + bill.getBillId() + ".txt";
        try (PrintWriter writer = new PrintWriter(new FileWriter(fileName))) {
            writer.println("-------------------------------------------");
            writer.println("       ONLINE ELECTRICITY BILL PAYMENT      ");
            writer.println("-------------------------------------------");
            writer.println("Date: " + payment.getPaymentDate());
            writer.println("Customer Name: " + userName);
            writer.println("Bill ID: " + bill.getBillId());
            writer.println("Month: " + bill.getMonth());
            writer.println("Units Consumed: " + bill.getUnitsConsumed());
            writer.println("Amount Paid: ₹" + payment.getAmount());
            writer.println("Transaction ID: " + payment.getRazorpayPaymentId());
            writer.println("Status: " + payment.getPaymentStatus());
            writer.println("-------------------------------------------");
            writer.println("       Thank you for your payment!         ");
            writer.println("-------------------------------------------");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
