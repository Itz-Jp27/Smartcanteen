/* =========================================================
   Static Preview Fallback for GitHub Pages (github.io)
   When running locally via Java HttpServer (localhost), this
   file does nothing and all requests go to the Java backend.
   ========================================================= */

(function () {
    const isStaticPreview =
        window.location.hostname.includes("github.io") ||
        window.location.protocol === "file:";

    if (!isStaticPreview) return;

    const DEFAULT_MENU = [
        { id: 1, name: "Idli Vada", category: "Breakfast", price: 35.00, imagePath: "images/idli-vada.jpg", description: "Steamed soft idlis and crispy medu vada served with sambar and coconut chutney." },
        { id: 2, name: "Masala Dosa", category: "Breakfast", price: 55.00, imagePath: "images/masala-dosa.jpg", description: "Golden crispy dosa stuffed with spiced potato masala, served with chutney and sambar." },
        { id: 3, name: "Poha & Chutney", category: "Breakfast", price: 30.00, imagePath: "images/poha.svg", description: "Light flattened rice tempered with mustard seeds, curry leaves, peanuts, and lemon." },
        { id: 4, name: "Poori Sagu", category: "Breakfast", price: 50.00, imagePath: "images/poori-sagu.svg", description: "Fluffy whole-wheat pooris served with mildly spiced vegetable sagu." },
        { id: 5, name: "Crispy Samosa (2 pcs)", category: "Snacks", price: 25.00, imagePath: "images/samosa.jpg", description: "Golden fried pastry triangles filled with spiced potatoes and green peas." },
        { id: 6, name: "Veg Puff", category: "Snacks", price: 25.00, imagePath: "images/veg-puff.jpg", description: "Flaky baked puff pastry stuffed with savory mixed vegetable masala." },
        { id: 7, name: "Veg Grilled Sandwich", category: "Snacks", price: 45.00, imagePath: "images/sandwich.jpg", description: "Toasted sandwich layered with fresh veggies, green chutney, and melted cheese." },
        { id: 8, name: "Masala Maggi", category: "Snacks", price: 40.00, imagePath: "images/maggi.jpg", description: "Hot and comforting noodles tossed with veggies and signature masala." },
        { id: 9, name: "Veg Fried Rice", category: "Meals & Combos", price: 70.00, imagePath: "images/fried-rice.jpg", description: "Aromatic wok-tossed rice with fresh vegetables and mild soy-garlic seasoning." },
        { id: 10, name: "Breakfast Combo", category: "Meals & Combos", price: 55.00, imagePath: "images/breakfast-combo.jpg", description: "Budget combo: 2 Idlis + 1 Vada + Hot Filter Coffee." },
        { id: 11, name: "Campus Snack Combo", category: "Meals & Combos", price: 55.00, imagePath: "images/snack-combo.jpg", description: "Budget combo: 1 Samosa + 1 Veg Puff + Hot Masala Tea." },
        { id: 12, name: "Student Meal Combo", category: "Meals & Combos", price: 85.00, imagePath: "images/meal-combo.jpg", description: "Budget combo: Veg Fried Rice + Chilled Cold Drink." },
        { id: 13, name: "Filter Coffee", category: "Beverages", price: 20.00, imagePath: "images/filter-coffee.jpg", description: "Authentic South Indian filter coffee brewed fresh with frothy milk." },
        { id: 14, name: "Hot Masala Tea", category: "Beverages", price: 15.00, imagePath: "images/tea.jpg", description: "Refreshing Indian chai brewed with ginger and cardamom." },
        { id: 15, name: "Chilled Cold Drink", category: "Beverages", price: 25.00, imagePath: "images/cold-drink.jpg", description: "Ice-cold fizzy soft drink served chilled." },
        { id: 16, name: "Fresh Lemon Soda", category: "Beverages", price: 25.00, imagePath: "images/lemon-soda.svg", description: "Zesty sparkling lemon soda with a pinch of salt and sugar." }
    ];

    const DEFAULT_ORDERS = [
        { orderId: "ORD-1002", studentName: "Rohan Sharma", studentUsn: "1RN25IS034", itemsSummary: "Breakfast Combo x1, Crispy Samosa (2 pcs) x1", totalAmount: 80.00, timestamp: "19-12-2026 08:55" },
        { orderId: "ORD-1001", studentName: "Ananya Rao", studentUsn: "1RN25CS012", itemsSummary: "Masala Dosa x1, Filter Coffee x1", totalAmount: 75.00, timestamp: "19-12-2026 08:45" }
    ];

    function getMenu() {
        const saved = localStorage.getItem("sc_menu");
        return saved ? JSON.parse(saved) : [...DEFAULT_MENU];
    }
    function saveMenu(menu) { localStorage.setItem("sc_menu", JSON.stringify(menu)); }

    function getCart() {
        const saved = localStorage.getItem("sc_cart");
        return saved ? JSON.parse(saved) : { items: [], undoStack: [] };
    }
    function saveCart(cart) { localStorage.setItem("sc_cart", JSON.stringify(cart)); }

    function getOrders() {
        const saved = localStorage.getItem("sc_orders");
        return saved ? JSON.parse(saved) : [...DEFAULT_ORDERS];
    }
    function saveOrders(orders) { localStorage.setItem("sc_orders", JSON.stringify(orders)); }

    function formatCart(cart) {
        let totalCount = 0;
        let totalAmount = 0;
        const items = cart.items.map(entry => {
            const subtotal = entry.foodItem.price * entry.quantity;
            totalCount += entry.quantity;
            totalAmount += subtotal;
            return { foodItem: entry.foodItem, quantity: entry.quantity, subtotal };
        });
        return { items, totalCount, totalAmount, canUndo: cart.undoStack.length > 0 };
    }

    function jsonRes(obj, status = 200) {
        return new Response(JSON.stringify(obj), {
            status,
            headers: { "Content-Type": "application/json" }
        });
    }

    const originalFetch = window.fetch.bind(window);
    window.fetch = async function (input, init = {}) {
        const urlStr = typeof input === "string" ? input : input.url;
        if (!urlStr.startsWith("/api/")) {
            return originalFetch(input, init);
        }

        const url = new URL(urlStr, window.location.origin);
        const path = url.pathname;
        const params = new URLSearchParams(init.body || url.search);

        if (path === "/api/menu") {
            const cat = (params.get("category") || "All").toLowerCase();
            const search = (params.get("search") || "").trim().toLowerCase();
            const items = getMenu().filter(i =>
                (cat === "all" || i.category.toLowerCase() === cat) &&
                (!search || i.name.toLowerCase().includes(search) || i.description.toLowerCase().includes(search))
            );
            return jsonRes({ items });
        }

        if (path === "/api/cart") return jsonRes(formatCart(getCart()));

        if (path === "/api/cart/add") {
            const id = Number(params.get("id"));
            const food = getMenu().find(f => f.id === id);
            if (!food) return jsonRes({ error: "Item not found." }, 400);
            const cart = getCart();
            const existing = cart.items.find(e => e.foodItem.id === id);
            if (existing) {
                cart.undoStack.push(`${id}:${existing.quantity}`);
                existing.quantity += 1;
            } else {
                cart.undoStack.push(`${id}:0`);
                cart.items.push({ foodItem: food, quantity: 1 });
            }
            saveCart(cart);
            return jsonRes(formatCart(cart));
        }

        if (path === "/api/cart/update") {
            const id = Number(params.get("id"));
            const delta = Number(params.get("delta"));
            const cart = getCart();
            const idx = cart.items.findIndex(e => e.foodItem.id === id);
            if (idx === -1) return jsonRes({ error: "Item not in cart." }, 400);
            const oldQty = cart.items[idx].quantity;
            cart.undoStack.push(`${id}:${oldQty}`);
            if (oldQty + delta <= 0) cart.items.splice(idx, 1);
            else cart.items[idx].quantity = oldQty + delta;
            saveCart(cart);
            return jsonRes(formatCart(cart));
        }

        if (path === "/api/cart/remove") {
            const id = Number(params.get("id"));
            const cart = getCart();
            const idx = cart.items.findIndex(e => e.foodItem.id === id);
            if (idx !== -1) {
                cart.undoStack.push(`${id}:${cart.items[idx].quantity}`);
                cart.items.splice(idx, 1);
                saveCart(cart);
            }
            return jsonRes(formatCart(cart));
        }

        if (path === "/api/cart/undo") {
            const cart = getCart();
            if (!cart.undoStack.length) return jsonRes({ error: "Nothing to undo." }, 400);
            const [idStr, prevQtyStr] = cart.undoStack.pop().split(":");
            const id = Number(idStr);
            const prevQty = Number(prevQtyStr);
            const idx = cart.items.findIndex(e => e.foodItem.id === id);
            let message = "";
            if (prevQty === 0) {
                if (idx !== -1) cart.items.splice(idx, 1);
                message = "Undid last add action.";
            } else {
                if (idx !== -1) cart.items[idx].quantity = prevQty;
                else {
                    const food = getMenu().find(f => f.id === id);
                    if (food) cart.items.push({ foodItem: food, quantity: prevQty });
                }
                message = `Restored item quantity to ${prevQty}.`;
            }
            saveCart(cart);
            return jsonRes({ message, cart: formatCart(cart) });
        }

        if (path === "/api/cart/clear") {
            saveCart({ items: [], undoStack: [] });
            return jsonRes(formatCart({ items: [], undoStack: [] }));
        }

        if (path === "/api/order") {
            const cart = getCart();
            if (!cart.items.length) return jsonRes({ error: "Your cart is empty." }, 400);
            const name = (params.get("name") || "").trim();
            const usn = (params.get("usn") || "").trim().toUpperCase();
            const dept = params.get("department") || "CSE";
            const orders = getOrders();
            const orderId = `ORD-${1001 + orders.length}`;
            const formatted = formatCart(cart);
            const summary = cart.items.map(e => `${e.foodItem.name} x${e.quantity}`).join(", ");
            const now = new Date();
            const ts = now.toLocaleDateString("en-GB").replace(/\//g, "-") + " " + now.toTimeString().slice(0, 5);
            const order = { orderId, studentName: name, studentUsn: usn, itemsSummary: summary, totalAmount: formatted.totalAmount, timestamp: ts };
            orders.unshift(order);
            saveOrders(orders);
            saveCart({ items: [], undoStack: [] });
            const receipt = `RNSIT SMART CANTEEN RECEIPT (Preview)\nOrder ID : ${orderId}\nStudent  : ${name} (${usn})\nItems    : ${summary}\nTotal    : Rs. ${formatted.totalAmount.toFixed(2)}\nTime     : ${ts}`;
            return jsonRes({ message: "Order placed!", userRoleInfo: `Student: ${name} | USN: ${usn} (${dept})`, order, receipt });
        }

        if (path === "/api/admin/login") {
            if ((params.get("passcode") || "").trim() !== "admin123") {
                return jsonRes({ error: "Invalid admin passcode." }, 400);
            }
            return jsonRes({ success: true, adminInfo: "Admin: RNSIT Canteen Manager [Static Preview Mode]" });
        }

        if (path === "/api/admin/orders") {
            return jsonRes({ orders: getOrders() });
        }

        if (path === "/api/admin/menu/add") {
            const menu = getMenu();
            const nextId = menu.reduce((m, i) => Math.max(m, i.id), 0) + 1;
            const item = {
                id: nextId,
                name: (params.get("name") || "").trim(),
                category: params.get("category") || "Snacks",
                price: Number(params.get("price") || 0),
                imagePath: params.get("imagePath") || "images/default-food.svg",
                description: (params.get("description") || "Freshly prepared canteen item.").trim()
            };
            menu.push(item);
            saveMenu(menu);
            return jsonRes({ message: "Food item added successfully.", item });
        }

        if (path === "/api/admin/menu/remove") {
            const id = Number(params.get("id"));
            const menu = getMenu();
            const target = menu.find(i => i.id === id);
            saveMenu(menu.filter(i => i.id !== id));
            return jsonRes({ message: `Removed '${target ? target.name : "item"}' from menu.` });
        }

        return jsonRes({ error: "Unknown endpoint" }, 404);
    };
})();
