package com.rnsit.canteen;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Stack;

/**
 * Handles reading and writing menu and order data using Core Java File Handling.
 * Demonstrates BufferedReader, BufferedWriter, try-with-resources, ArrayList, and Stack.
 */
public class FileManager {

    private final File menuFile;
    private final File ordersFile;

    public FileManager(String dataDirPath) {
        File dir = new File(dataDirPath);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        this.menuFile = new File(dir, "menu.txt");
        this.ordersFile = new File(dir, "orders.txt");
    }

    /**
     * Loads all food items from data/menu.txt into an ArrayList.
     */
    public ArrayList<FoodItem> loadMenu() throws CanteenException {
        ArrayList<FoodItem> menu = new ArrayList<>();
        if (!menuFile.exists()) {
            return menu;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(menuFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    menu.add(FoodItem.fromFileString(line));
                }
            }
        } catch (IOException e) {
            throw new CanteenException("Failed to read menu file: " + e.getMessage(), e);
        }
        return menu;
    }

    /**
     * Saves the entire menu ArrayList back to data/menu.txt.
     */
    public void saveMenu(ArrayList<FoodItem> menu) throws CanteenException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(menuFile, false))) {
            for (FoodItem item : menu) {
                writer.write(item.toFileString());
                writer.newLine();
            }
        } catch (IOException e) {
            throw new CanteenException("Failed to save menu file: " + e.getMessage(), e);
        }
    }

    /**
     * Appends a newly placed order to data/orders.txt.
     */
    public void saveOrder(Order order) throws CanteenException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(ordersFile, true))) {
            writer.write(order.toFileString());
            writer.newLine();
        } catch (IOException e) {
            throw new CanteenException("Failed to save order to file: " + e.getMessage(), e);
        }
    }

    /**
     * Loads all placed orders into a Stack (LIFO) so the most recent order appears first.
     */
    public Stack<Order> loadOrdersAsStack() throws CanteenException {
        Stack<Order> orderStack = new Stack<>();
        if (!ordersFile.exists()) {
            return orderStack;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(ordersFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    orderStack.push(Order.fromFileString(line));
                }
            }
        } catch (IOException e) {
            throw new CanteenException("Failed to read orders file: " + e.getMessage(), e);
        }
        return orderStack;
    }
}
