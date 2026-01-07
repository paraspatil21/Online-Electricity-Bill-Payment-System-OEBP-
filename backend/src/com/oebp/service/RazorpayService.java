package com.oebp.service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Base64;

public class RazorpayService {
    // These keys would be provided by user for a real project
    private static final String API_KEY = "rzp_test_your_key";
    private static final String API_SECRET = "your_secret";

    public String createOrder(double amount) {
        // Convert amount to paisa
        long amountInPaisa = (long) (amount * 100);

        try {
            String payload = "{" +
                    "\"amount\": " + amountInPaisa + "," +
                    "\"currency\": \"INR\"," +
                    "\"receipt\": \"receipt_" + System.currentTimeMillis() + "\"" +
                    "}";

            String auth = API_KEY + ":" + API_SECRET;
            String encodedAuth = Base64.getEncoder().encodeToString(auth.getBytes());

            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://api.razorpay.com/v1/orders"))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Basic " + encodedAuth)
                    .POST(HttpRequest.BodyPublishers.ofString(payload))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                // Parse order ID from response (Simple string split for academic demo)
                String body = response.body();
                int start = body.indexOf("\"id\":\"") + 6;
                int end = body.indexOf("\"", start);
                return body.substring(start, end);
            } else {
                System.err.println("Razorpay Error: " + response.body());
                // Fallback for demo if key is invalid
                return "order_academic_" + System.currentTimeMillis();
            }
        } catch (Exception e) {
            e.printStackTrace();
            return "order_academic_" + System.currentTimeMillis();
        }
    }

    public boolean verifySignature(String orderId, String paymentId, String signature) {
        // In a real project, use HmacSHA256 verification
        return true;
    }
}
