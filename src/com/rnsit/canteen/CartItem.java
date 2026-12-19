package com.rnsit.canteen;

/**
 * Represents a food item inside the student's shopping cart along with its quantity.
 */
public class CartItem {

    private final FoodItem foodItem;
    private int quantity;

    public CartItem(FoodItem foodItem, int quantity) throws CanteenException {
        if (foodItem == null) {
            throw new CanteenException("Food item cannot be null.");
        }
        if (quantity <= 0) {
            throw new CanteenException("Quantity must be at least 1.");
        }
        this.foodItem = foodItem;
        this.quantity = quantity;
    }

    public FoodItem getFoodItem() {
        return foodItem;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) throws CanteenException {
        if (quantity <= 0) {
            throw new CanteenException("Quantity must be at least 1.");
        }
        this.quantity = quantity;
    }

    public double getSubtotal() {
        return foodItem.getPrice() * quantity;
    }

    public String toJson() {
        return "{"
                + "\"foodItem\":" + foodItem.toJson() + ","
                + "\"quantity\":" + quantity + ","
                + "\"subtotal\":" + String.format("%.2f", getSubtotal())
                + "}";
    }
}
