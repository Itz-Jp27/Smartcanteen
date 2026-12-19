package com.rnsit.canteen;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Represents a confirmed canteen pre-order.
 * Stores student info, ordered items summary, total bill, and timestamp.
 */
public class Order {

    private final String orderId;
    private final String studentName;
    private final String studentUsn;
    private final String itemsSummary;
    private final double totalAmount;
    private final String timestamp;

    public Order(String orderId, String studentName, String studentUsn,
                 String itemsSummary, double totalAmount) {
        this.orderId = orderId;
        this.studentName = studentName;
        this.studentUsn = studentUsn;
        this.itemsSummary = itemsSummary;
        this.totalAmount = totalAmount;
        this.timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm"));
    }

    public Order(String orderId, String studentName, String studentUsn,
                 String itemsSummary, double totalAmount, String timestamp) {
        this.orderId = orderId;
        this.studentName = studentName;
        this.studentUsn = studentUsn;
        this.itemsSummary = itemsSummary;
        this.totalAmount = totalAmount;
        this.timestamp = timestamp;
    }

    public String getOrderId() {
        return orderId;
    }

    public String getStudentName() {
        return studentName;
    }

    public String getStudentUsn() {
        return studentUsn;
    }

    public String getItemsSummary() {
        return itemsSummary;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public String toFileString() {
        return orderId + "|" + sanitize(studentName) + "|" + sanitize(studentUsn) + "|"
                + sanitize(itemsSummary) + "|" + String.format("%.2f", totalAmount) + "|" + sanitize(timestamp);
    }

    public static Order fromFileString(String line) throws CanteenException {
        String[] parts = line.split("\\|", -1);
        if (parts.length < 6) {
            throw new CanteenException("Corrupted order record: " + line);
        }
        try {
            String orderId = parts[0].trim();
            String studentName = parts[1].trim();
            String studentUsn = parts[2].trim();
            String itemsSummary = parts[3].trim();
            double totalAmount = Double.parseDouble(parts[4].trim());
            String timestamp = parts[5].trim();
            return new Order(orderId, studentName, studentUsn, itemsSummary, totalAmount, timestamp);
        } catch (NumberFormatException e) {
            throw new CanteenException("Invalid bill amount in order record: " + line, e);
        }
    }

    public String toJson() {
        return "{"
                + "\"orderId\":\"" + FoodItem.escapeJson(orderId) + "\","
                + "\"studentName\":\"" + FoodItem.escapeJson(studentName) + "\","
                + "\"studentUsn\":\"" + FoodItem.escapeJson(studentUsn) + "\","
                + "\"itemsSummary\":\"" + FoodItem.escapeJson(itemsSummary) + "\","
                + "\"totalAmount\":" + String.format("%.2f", totalAmount) + ","
                + "\"timestamp\":\"" + FoodItem.escapeJson(timestamp) + "\""
                + "}";
    }

    private static String sanitize(String value) {
        return value.replace("|", "-").replace("\n", " ").replace("\r", " ");
    }
}
