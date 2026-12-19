package com.rnsit.canteen;

/**
 * Represents a single food item or combo on the canteen menu.
 * Demonstrates Encapsulation with private fields, validation, and file serialization.
 */
public class FoodItem {

    private int id;
    private String name;
    private String category;
    private double price;
    private String imagePath;
    private String description;

    public FoodItem() {
        this.id = 0;
        this.name = "Unnamed Item";
        this.category = "Snacks";
        this.price = 10.0;
        this.imagePath = "images/default-food.svg";
        this.description = "Freshly prepared canteen item.";
    }

    public FoodItem(int id, String name, String category, double price, String imagePath, String description)
            throws CanteenException {
        if (name == null || name.trim().isEmpty()) {
            throw new CanteenException("Food item name cannot be empty.");
        }
        if (price <= 0) {
            throw new CanteenException("Food item price must be greater than zero.");
        }
        this.id = id;
        this.name = name.trim();
        this.category = (category == null || category.trim().isEmpty()) ? "Snacks" : category.trim();
        this.price = price;
        this.imagePath = (imagePath == null || imagePath.trim().isEmpty())
                ? "images/default-food.svg" : imagePath.trim();
        this.description = (description == null || description.trim().isEmpty())
                ? "Freshly prepared at RNSIT Canteen." : description.trim();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) throws CanteenException {
        if (name == null || name.trim().isEmpty()) {
            throw new CanteenException("Food item name cannot be empty.");
        }
        this.name = name.trim();
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) throws CanteenException {
        if (price <= 0) {
            throw new CanteenException("Price must be greater than zero.");
        }
        this.price = price;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Converts FoodItem to a pipe-delimited line for storing in menu.txt.
     */
    public String toFileString() {
        return id + "|" + sanitize(name) + "|" + sanitize(category) + "|"
                + String.format("%.2f", price) + "|" + sanitize(imagePath) + "|" + sanitize(description);
    }

    /**
     * Parses a pipe-delimited line from menu.txt back into a FoodItem object.
     */
    public static FoodItem fromFileString(String line) throws CanteenException {
        String[] parts = line.split("\\|", -1);
        if (parts.length < 6) {
            throw new CanteenException("Corrupted menu record: " + line);
        }
        try {
            int id = Integer.parseInt(parts[0].trim());
            String name = parts[1].trim();
            String category = parts[2].trim();
            double price = Double.parseDouble(parts[3].trim());
            String imagePath = parts[4].trim();
            String description = parts[5].trim();
            return new FoodItem(id, name, category, price, imagePath, description);
        } catch (NumberFormatException e) {
            throw new CanteenException("Invalid number in menu record: " + line, e);
        }
    }

    public String toJson() {
        return "{"
                + "\"id\":" + id + ","
                + "\"name\":\"" + escapeJson(name) + "\","
                + "\"category\":\"" + escapeJson(category) + "\","
                + "\"price\":" + String.format("%.2f", price) + ","
                + "\"imagePath\":\"" + escapeJson(imagePath) + "\","
                + "\"description\":\"" + escapeJson(description) + "\""
                + "}";
    }

    private static String sanitize(String value) {
        return value.replace("|", "-").replace("\n", " ").replace("\r", " ");
    }

    public static String escapeJson(String value) {
        if (value == null) return "";
        return value.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
    }
}
