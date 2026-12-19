package com.rnsit.canteen;

import java.util.ArrayList;
import java.util.Stack;

/**
 * Manages the student's cart using an ArrayList of CartItems
 * and a Stack (LIFO) to support "Undo Last Cart Action".
 */
public class Cart {

    private final ArrayList<CartItem> items;
    private final Stack<String> undoStack;

    public Cart() {
        this.items = new ArrayList<>();
        this.undoStack = new Stack<>();
    }

    public ArrayList<CartItem> getItems() {
        return items;
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public boolean canUndo() {
        return !undoStack.isEmpty();
    }

    /**
     * Adds a food item to the cart (or increments quantity by 1 if already present).
     * Pushes the previous state onto undoStack for LIFO undo.
     */
    public void addItem(FoodItem foodItem) throws CanteenException {
        if (foodItem == null) {
            throw new CanteenException("Selected food item does not exist.");
        }
        CartItem existing = findCartItem(foodItem.getId());
        if (existing != null) {
            int oldQty = existing.getQuantity();
            undoStack.push(foodItem.getId() + ":" + oldQty);
            existing.setQuantity(oldQty + 1);
        } else {
            undoStack.push(foodItem.getId() + ":0");
            items.add(new CartItem(foodItem, 1));
        }
    }

    /**
     * Updates the quantity of an item in the cart by delta (+1 or -1).
     * Removes the item if the resulting quantity is 0 or less.
     */
    public void updateQuantity(int itemId, int delta) throws CanteenException {
        CartItem existing = findCartItem(itemId);
        if (existing == null) {
            throw new CanteenException("Item not found in cart.");
        }
        int oldQty = existing.getQuantity();
        int newQty = oldQty + delta;
        undoStack.push(itemId + ":" + oldQty);

        if (newQty <= 0) {
            items.remove(existing);
        } else {
            existing.setQuantity(newQty);
        }
    }

    /**
     * Removes an item completely from the cart.
     */
    public void removeItem(int itemId) throws CanteenException {
        CartItem existing = findCartItem(itemId);
        if (existing == null) {
            throw new CanteenException("Item not found in cart.");
        }
        undoStack.push(itemId + ":" + existing.getQuantity());
        items.remove(existing);
    }

    /**
     * Pops the most recent action from the Stack and restores the cart's previous state.
     */
    public String undoLastAction(ArrayList<FoodItem> menu) throws CanteenException {
        if (undoStack.isEmpty()) {
            throw new CanteenException("Nothing to undo.");
        }
        String lastAction = undoStack.pop();
        String[] parts = lastAction.split(":");
        int itemId = Integer.parseInt(parts[0]);
        int previousQty = Integer.parseInt(parts[1]);

        CartItem existing = findCartItem(itemId);
        if (previousQty == 0) {
            if (existing != null) {
                items.remove(existing);
            }
            return "Undid last add action.";
        } else {
            if (existing != null) {
                existing.setQuantity(previousQty);
            } else {
                FoodItem menuFood = findFoodInMenu(menu, itemId);
                if (menuFood != null) {
                    items.add(new CartItem(menuFood, previousQty));
                }
            }
            return "Restored item quantity to " + previousQty + ".";
        }
    }

    public void clear() {
        items.clear();
        undoStack.clear();
    }

    public int getTotalItemCount() {
        int count = 0;
        for (CartItem item : items) {
            count += item.getQuantity();
        }
        return count;
    }

    private CartItem findCartItem(int itemId) {
        for (CartItem item : items) {
            if (item.getFoodItem().getId() == itemId) {
                return item;
            }
        }
        return null;
    }

    private FoodItem findFoodInMenu(ArrayList<FoodItem> menu, int itemId) {
        for (FoodItem food : menu) {
            if (food.getId() == itemId) {
                return food;
            }
        }
        return null;
    }

    public String toJson(BillGenerator billGenerator) {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"items\":[");
        for (int i = 0; i < items.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append(items.get(i).toJson());
        }
        sb.append("],");
        sb.append("\"totalCount\":").append(getTotalItemCount()).append(",");
        sb.append("\"totalAmount\":").append(String.format("%.2f", billGenerator.calculateTotal(items))).append(",");
        sb.append("\"canUndo\":").append(canUndo());
        sb.append("}");
        return sb.toString();
    }
}
