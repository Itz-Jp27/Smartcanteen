package com.rnsit.canteen;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.BindException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Stack;

/**
 * Entry point for the Smart Canteen Pre-Ordering System.
 * Uses Java's built-in HttpServer to connect the HTML/CSS/JS frontend with the Core Java backend.
 */
public class Main {

    private static final int DEFAULT_PORT = 8080;
    private static final Path WEB_ROOT = Paths.get("web").toAbsolutePath().normalize();

    private static FileManager fileManager;
    private static ArrayList<FoodItem> menu;
    private static Cart cart;
    private static BillGenerator billGenerator;
    private static Admin adminUser;
    private static int nextFoodId = 1;
    private static int nextOrderNum = 1001;

    public static void main(String[] args) {
        try {
            fileManager = new FileManager("data");
            menu = fileManager.loadMenu();
            cart = new Cart();
            billGenerator = new BillGenerator();
            adminUser = new Admin("ADM-001", "RNSIT Canteen Manager", "admin123");

            initCounters();

            int activePort = DEFAULT_PORT;
            HttpServer server = null;
            for (int port = DEFAULT_PORT; port <= DEFAULT_PORT + 10; port++) {
                try {
                    server = HttpServer.create(new InetSocketAddress(port), 0);
                    activePort = port;
                    break;
                } catch (BindException busy) {
                    // Port is in use, try the next port
                }
            }
            if (server == null) {
                throw new IOException("All ports from 8080 to 8090 are in use.");
            }

            // API routes
            server.createContext("/api/menu", Main::handleMenu);
            server.createContext("/api/cart", Main::handleCart);
            server.createContext("/api/order", Main::handleOrder);
            server.createContext("/api/admin", Main::handleAdmin);

            // Static website files (HTML, CSS, JS, Images)
            server.createContext("/", Main::handleStaticFiles);

            server.setExecutor(null);
            server.start();

            System.out.println("====================================================");
            System.out.println("  SMART CANTEEN PRE-ORDERING SYSTEM - RNSIT");
            System.out.println("  Server running at: http://localhost:" + activePort);
            System.out.println("  Admin Passcode  : admin123");
            System.out.println("====================================================");
        } catch (CanteenException | IOException e) {
            System.err.println("Startup error: " + e.getMessage());
        }
    }

    private static void initCounters() throws CanteenException {
        for (FoodItem item : menu) {
            if (item.getId() >= nextFoodId) {
                nextFoodId = item.getId() + 1;
            }
        }
        Stack<Order> existingOrders = fileManager.loadOrdersAsStack();
        nextOrderNum = 1001 + existingOrders.size();
    }

    // ==================== MENU HANDLER ====================

    private static void handleMenu(HttpExchange exchange) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, errorJson("Method not allowed."));
            return;
        }
        Map<String, String> query = parseParams(exchange.getRequestURI().getRawQuery());
        String search = query.getOrDefault("search", "").trim().toLowerCase();
        String category = query.getOrDefault("category", "All").trim();

        ArrayList<FoodItem> filtered = new ArrayList<>();
        for (FoodItem item : menu) {
            boolean matchesCategory = category.equalsIgnoreCase("All")
                    || item.getCategory().equalsIgnoreCase(category);
            boolean matchesSearch = search.isEmpty()
                    || item.getName().toLowerCase().contains(search)
                    || item.getCategory().toLowerCase().contains(search)
                    || item.getDescription().toLowerCase().contains(search);
            if (matchesCategory && matchesSearch) {
                filtered.add(item);
            }
        }

        StringBuilder sb = new StringBuilder();
        sb.append("{\"items\":[");
        for (int i = 0; i < filtered.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append(filtered.get(i).toJson());
        }
        sb.append("]}");
        sendJson(exchange, 200, sb.toString());
    }

    // ==================== CART HANDLER ====================

    private static void handleCart(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        String method = exchange.getRequestMethod();

        try {
            if ("GET".equalsIgnoreCase(method) && "/api/cart".equals(path)) {
                sendJson(exchange, 200, cart.toJson(billGenerator));
                return;
            }
            if (!"POST".equalsIgnoreCase(method)) {
                sendJson(exchange, 405, errorJson("Method not allowed."));
                return;
            }

            Map<String, String> params = parseParams(readBody(exchange));

            if ("/api/cart/add".equals(path)) {
                int id = parseIntParam(params.get("id"), "food item ID");
                FoodItem item = findFoodById(id);
                cart.addItem(item);
                sendJson(exchange, 200, cart.toJson(billGenerator));
            } else if ("/api/cart/update".equals(path)) {
                int id = parseIntParam(params.get("id"), "food item ID");
                int delta = parseIntParam(params.get("delta"), "quantity change");
                cart.updateQuantity(id, delta);
                sendJson(exchange, 200, cart.toJson(billGenerator));
            } else if ("/api/cart/remove".equals(path)) {
                int id = parseIntParam(params.get("id"), "food item ID");
                cart.removeItem(id);
                sendJson(exchange, 200, cart.toJson(billGenerator));
            } else if ("/api/cart/undo".equals(path)) {
                String message = cart.undoLastAction(menu);
                String json = "{\"message\":\"" + FoodItem.escapeJson(message) + "\","
                        + "\"cart\":" + cart.toJson(billGenerator) + "}";
                sendJson(exchange, 200, json);
            } else if ("/api/cart/clear".equals(path)) {
                cart.clear();
                sendJson(exchange, 200, cart.toJson(billGenerator));
            } else {
                sendJson(exchange, 404, errorJson("Unknown cart endpoint."));
            }
        } catch (CanteenException e) {
            sendJson(exchange, 400, errorJson(e.getMessage()));
        }
    }

    // ==================== ORDER HANDLER ====================

    private static void handleOrder(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, errorJson("Method not allowed."));
            return;
        }
        try {
            if (cart.isEmpty()) {
                throw new CanteenException("Your cart is empty. Please add food items before placing an order.");
            }
            Map<String, String> params = parseParams(readBody(exchange));
            String studentName = params.getOrDefault("name", "");
            String studentUsn = params.getOrDefault("usn", "");
            String department = params.getOrDefault("department", "CSE");

            // Polymorphism & Inheritance: Student is a User
            User student = new Student("STU-" + nextOrderNum, studentName, studentUsn, department);

            double totalBill = billGenerator.calculateTotal(cart.getItems());
            String summary = billGenerator.buildItemsSummary(cart.getItems());
            String orderId = "ORD-" + (nextOrderNum++);

            Order order = new Order(orderId, student.getName(), ((Student) student).getUsn(), summary, totalBill);
            fileManager.saveOrder(order);

            String receipt = billGenerator.generateReceipt(order);
            cart.clear();

            String responseJson = "{"
                    + "\"message\":\"Order placed successfully!\","
                    + "\"userRoleInfo\":\"" + FoodItem.escapeJson(student.getRoleDetails()) + "\","
                    + "\"order\":" + order.toJson() + ","
                    + "\"receipt\":\"" + FoodItem.escapeJson(receipt) + "\""
                    + "}";
            sendJson(exchange, 200, responseJson);
        } catch (CanteenException e) {
            sendJson(exchange, 400, errorJson(e.getMessage()));
        }
    }

    // ==================== ADMIN HANDLER ====================

    private static void handleAdmin(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        String method = exchange.getRequestMethod();

        try {
            if ("/api/admin/login".equals(path) && "POST".equalsIgnoreCase(method)) {
                Map<String, String> params = parseParams(readBody(exchange));
                String passcode = params.getOrDefault("passcode", "");
                if (!adminUser.verifyPasscode(passcode)) {
                    throw new CanteenException("Invalid admin passcode. Please try again.");
                }
                String json = "{\"success\":true,\"adminInfo\":\""
                        + FoodItem.escapeJson(adminUser.getRoleDetails()) + "\"}";
                sendJson(exchange, 200, json);
                return;
            }

            if ("/api/admin/orders".equals(path) && "GET".equalsIgnoreCase(method)) {
                Map<String, String> query = parseParams(exchange.getRequestURI().getRawQuery());
                verifyAdminAccess(query.get("passcode"));

                // Stack (LIFO): Most recent order is popped first
                Stack<Order> orderStack = fileManager.loadOrdersAsStack();
                StringBuilder sb = new StringBuilder();
                sb.append("{\"orders\":[");
                boolean first = true;
                while (!orderStack.isEmpty()) {
                    if (!first) sb.append(",");
                    sb.append(orderStack.pop().toJson());
                    first = false;
                }
                sb.append("]}");
                sendJson(exchange, 200, sb.toString());
                return;
            }

            if ("/api/admin/menu/add".equals(path) && "POST".equalsIgnoreCase(method)) {
                Map<String, String> params = parseParams(readBody(exchange));
                verifyAdminAccess(params.get("passcode"));

                String name = params.getOrDefault("name", "");
                String category = params.getOrDefault("category", "Snacks");
                String priceStr = params.getOrDefault("price", "");
                String imagePath = params.getOrDefault("imagePath", "images/default-food.svg");
                String description = params.getOrDefault("description", "Freshly prepared canteen item.");

                double price;
                try {
                    price = Double.parseDouble(priceStr.trim());
                } catch (NumberFormatException e) {
                    throw new CanteenException("Please enter a valid numeric price.");
                }

                FoodItem newItem = new FoodItem(nextFoodId++, name, category, price, imagePath, description);
                menu.add(newItem);
                fileManager.saveMenu(menu);

                sendJson(exchange, 200, "{\"message\":\"Food item added successfully.\",\"item\":" + newItem.toJson() + "}");
                return;
            }

            if ("/api/admin/menu/remove".equals(path) && "POST".equalsIgnoreCase(method)) {
                Map<String, String> params = parseParams(readBody(exchange));
                verifyAdminAccess(params.get("passcode"));

                int id = parseIntParam(params.get("id"), "food item ID");
                FoodItem target = findFoodById(id);
                if (target == null) {
                    throw new CanteenException("Food item not found.");
                }
                menu.remove(target);
                fileManager.saveMenu(menu);

                sendJson(exchange, 200, "{\"message\":\"Removed '" + FoodItem.escapeJson(target.getName()) + "' from menu.\"}");
                return;
            }

            sendJson(exchange, 404, errorJson("Unknown admin endpoint."));
        } catch (CanteenException e) {
            sendJson(exchange, 400, errorJson(e.getMessage()));
        }
    }

    // ==================== STATIC FILE HANDLER ====================

    private static void handleStaticFiles(HttpExchange exchange) throws IOException {
        String requestPath = exchange.getRequestURI().getPath();
        if ("/".equals(requestPath)) {
            requestPath = "/index.html";
        }

        // Prevent directory traversal outside web/
        Path filePath = WEB_ROOT.resolve(requestPath.substring(1)).normalize();
        if (!filePath.startsWith(WEB_ROOT) || !Files.exists(filePath) || Files.isDirectory(filePath)) {
            byte[] notFound = "404 - File Not Found".getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(404, notFound.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(notFound);
            }
            return;
        }

        String contentType = getContentType(filePath.toString());
        byte[] bytes = Files.readAllBytes(filePath);
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.sendResponseHeaders(200, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    // ==================== HELPER METHODS ====================

    private static void verifyAdminAccess(String passcode) throws CanteenException {
        if (!adminUser.verifyPasscode(passcode)) {
            throw new CanteenException("Unauthorized: Valid admin passcode is required.");
        }
    }

    private static FoodItem findFoodById(int id) {
        for (FoodItem item : menu) {
            if (item.getId() == id) {
                return item;
            }
        }
        return null;
    }

    private static int parseIntParam(String value, String fieldName) throws CanteenException {
        if (value == null || value.trim().isEmpty()) {
            throw new CanteenException("Missing " + fieldName + ".");
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            throw new CanteenException("Invalid " + fieldName + ".");
        }
    }

    private static String readBody(HttpExchange exchange) throws IOException {
        try (InputStream is = exchange.getRequestBody()) {
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private static Map<String, String> parseParams(String raw) {
        Map<String, String> map = new HashMap<>();
        if (raw == null || raw.isEmpty()) {
            return map;
        }
        String[] pairs = raw.split("&");
        for (String pair : pairs) {
            int idx = pair.indexOf('=');
            if (idx > 0) {
                String key = URLDecoder.decode(pair.substring(0, idx), StandardCharsets.UTF_8);
                String val = URLDecoder.decode(pair.substring(idx + 1), StandardCharsets.UTF_8);
                map.put(key, val);
            }
        }
        return map;
    }

    private static void sendJson(HttpExchange exchange, int statusCode, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(statusCode, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static String errorJson(String message) {
        return "{\"error\":\"" + FoodItem.escapeJson(message) + "\"}";
    }

    private static String getContentType(String path) {
        String lower = path.toLowerCase();
        if (lower.endsWith(".html")) return "text/html; charset=UTF-8";
        if (lower.endsWith(".css")) return "text/css; charset=UTF-8";
        if (lower.endsWith(".js")) return "application/javascript; charset=UTF-8";
        if (lower.endsWith(".png")) return "image/png";
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) return "image/jpeg";
        if (lower.endsWith(".svg")) return "image/svg+xml";
        return "application/octet-stream";
    }
}
