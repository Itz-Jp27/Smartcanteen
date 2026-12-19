package com.rnsit.canteen;

import java.util.ArrayList;

/**
 * Calculates total bills and formats order receipts.
 * Demonstrates Method Overloading (Compile-time Polymorphism).
 */
public class BillGenerator {

    /**
     * Calculates the total bill for all items in the cart.
     */
    public double calculateTotal(ArrayList<CartItem> items) {
        double total = 0.0;
        for (CartItem item : items) {
            total += item.getSubtotal();
        }
        return total;
    }

    /**
     * Overloaded method: calculates total bill with an optional discount percentage.
     */
    public double calculateTotal(ArrayList<CartItem> items, double discountPercent) {
        double total = calculateTotal(items);
        if (discountPercent > 0 && discountPercent <= 100) {
            total = total - (total * discountPercent / 100.0);
        }
        return total;
    }

    /**
     * Builds a concise comma-separated summary of items for order storage.
     */
    public String buildItemsSummary(ArrayList<CartItem> items) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < items.size(); i++) {
            if (i > 0) sb.append(", ");
            CartItem item = items.get(i);
            sb.append(item.getFoodItem().getName())
              .append(" x")
              .append(item.getQuantity());
        }
        return sb.toString();
    }

    /**
     * Generates a formatted receipt string for the placed order.
     */
    public String generateReceipt(Order order) {
        return "RNSIT SMART CANTEEN RECEIPT\n"
                + "Order ID : " + order.getOrderId() + "\n"
                + "Student  : " + order.getStudentName() + " (" + order.getStudentUsn() + ")\n"
                + "Items    : " + order.getItemsSummary() + "\n"
                + "Total    : Rs. " + String.format("%.2f", order.getTotalAmount()) + "\n"
                + "Time     : " + order.getTimestamp();
    }
}
