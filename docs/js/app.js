/* =========================================================
   Student Menu, Search, Cart & Checkout Logic
   ========================================================= */

let activeCategory = "All";
let searchQuery = "";

const menuGrid = document.getElementById("menuGrid");
const searchInput = document.getElementById("searchInput");
const clearSearchBtn = document.getElementById("clearSearchBtn");
const categoryTabs = document.getElementById("categoryTabs");

const cartItemsList = document.getElementById("cartItemsList");
const cartCountBadge = document.getElementById("cartCountBadge");
const cartTotal = document.getElementById("cartTotal");
const undoCartBtn = document.getElementById("undoCartBtn");
const clearCartBtn = document.getElementById("clearCartBtn");
const placeOrderBtn = document.getElementById("placeOrderBtn");
const checkoutForm = document.getElementById("checkoutForm");

const orderModal = document.getElementById("orderModal");
const modalSubtitle = document.getElementById("modalSubtitle");
const receiptBox = document.getElementById("receiptBox");
const closeModalBtn = document.getElementById("closeModalBtn");
const toastEl = document.getElementById("toast");

document.addEventListener("DOMContentLoaded", () => {
    loadMenu();
    loadCart();
});

// Search input listener
searchInput.addEventListener("input", () => {
    searchQuery = searchInput.value.trim();
    loadMenu();
});

clearSearchBtn.addEventListener("click", () => {
    searchInput.value = "";
    searchQuery = "";
    activeCategory = "All";
    document.querySelectorAll(".cat-btn").forEach(btn => {
        btn.classList.toggle("active", btn.dataset.category === "All");
    });
    loadMenu();
});

// Category filter buttons
categoryTabs.addEventListener("click", (e) => {
    const btn = e.target.closest(".cat-btn");
    if (!btn) return;
    activeCategory = btn.dataset.category;
    document.querySelectorAll(".cat-btn").forEach(b => b.classList.remove("active"));
    btn.classList.add("active");
    loadMenu();
});

// Undo last cart action (Java Stack)
undoCartBtn.addEventListener("click", async () => {
    try {
        const res = await fetch("/api/cart/undo", { method: "POST" });
        const data = await res.json();
        if (!res.ok) throw new Error(data.error || "Cannot undo.");
        renderCart(data.cart);
        showToast(data.message);
    } catch (err) {
        showToast(err.message, true);
    }
});

// Clear cart
clearCartBtn.addEventListener("click", async () => {
    try {
        const res = await fetch("/api/cart/clear", { method: "POST" });
        const data = await res.json();
        if (!res.ok) throw new Error(data.error || "Failed to clear cart.");
        renderCart(data);
        showToast("Cart cleared.");
    } catch (err) {
        showToast(err.message, true);
    }
});

// Place order
checkoutForm.addEventListener("submit", async (e) => {
    e.preventDefault();
    const name = document.getElementById("studentName").value.trim();
    const usn = document.getElementById("studentUsn").value.trim();
    const department = document.getElementById("studentDept").value;

    const body = new URLSearchParams({ name, usn, department });

    try {
        const res = await fetch("/api/order", {
            method: "POST",
            headers: { "Content-Type": "application/x-www-form-urlencoded" },
            body
        });
        const data = await res.json();
        if (!res.ok) throw new Error(data.error || "Order failed.");

        modalSubtitle.textContent = data.userRoleInfo;
        receiptBox.textContent = data.receipt;
        orderModal.classList.add("show");
        checkoutForm.reset();
        loadCart();
    } catch (err) {
        showToast(err.message, true);
    }
});

closeModalBtn.addEventListener("click", () => {
    orderModal.classList.remove("show");
});

async function loadMenu() {
    try {
        const params = new URLSearchParams({
            category: activeCategory,
            search: searchQuery
        });
        const res = await fetch(`/api/menu?${params.toString()}`);
        const data = await res.json();
        renderMenu(data.items || []);
    } catch (err) {
        showToast("Failed to load menu.", true);
    }
}

function renderMenu(items) {
    if (items.length === 0) {
        menuGrid.innerHTML = `<div class="card-box" style="grid-column: 1 / -1; text-align: center;">
            No food items matched your search. Try another keyword or category.
        </div>`;
        return;
    }

    menuGrid.innerHTML = items.map(item => `
        <article class="food-card">
            <div class="food-img-wrap">
                <img src="${escapeHtml(item.imagePath)}" alt="${escapeHtml(item.name)}"
                     onerror="this.src='images/default-food.svg'">
                <span class="food-cat-badge">${escapeHtml(item.category)}</span>
            </div>
            <div class="food-body">
                <h4 class="food-title">${escapeHtml(item.name)}</h4>
                <p class="food-desc">${escapeHtml(item.description)}</p>
                <div class="food-footer">
                    <span class="food-price">₹${Number(item.price).toFixed(2)}</span>
                    <button class="btn btn-primary btn-sm" onclick="addToCart(${item.id})">
                        + Add to Cart
                    </button>
                </div>
            </div>
        </article>
    `).join("");
}

async function loadCart() {
    try {
        const res = await fetch("/api/cart");
        const data = await res.json();
        renderCart(data);
    } catch (err) {
        showToast("Failed to load cart.", true);
    }
}

async function addToCart(id) {
    try {
        const res = await fetch("/api/cart/add", {
            method: "POST",
            headers: { "Content-Type": "application/x-www-form-urlencoded" },
            body: new URLSearchParams({ id })
        });
        const data = await res.json();
        if (!res.ok) throw new Error(data.error || "Could not add item.");
        renderCart(data);
        showToast("Added to cart!");
    } catch (err) {
        showToast(err.message, true);
    }
}

async function updateQty(id, delta) {
    try {
        const res = await fetch("/api/cart/update", {
            method: "POST",
            headers: { "Content-Type": "application/x-www-form-urlencoded" },
            body: new URLSearchParams({ id, delta })
        });
        const data = await res.json();
        if (!res.ok) throw new Error(data.error || "Could not update quantity.");
        renderCart(data);
    } catch (err) {
        showToast(err.message, true);
    }
}

async function removeFromCart(id) {
    try {
        const res = await fetch("/api/cart/remove", {
            method: "POST",
            headers: { "Content-Type": "application/x-www-form-urlencoded" },
            body: new URLSearchParams({ id })
        });
        const data = await res.json();
        if (!res.ok) throw new Error(data.error || "Could not remove item.");
        renderCart(data);
        showToast("Item removed from cart.");
    } catch (err) {
        showToast(err.message, true);
    }
}

function renderCart(cart) {
    const items = cart.items || [];
    cartCountBadge.textContent = `${cart.totalCount || 0} item${cart.totalCount === 1 ? "" : "s"}`;
    cartTotal.textContent = `₹${Number(cart.totalAmount || 0).toFixed(2)}`;

    undoCartBtn.disabled = !cart.canUndo;
    clearCartBtn.disabled = items.length === 0;
    placeOrderBtn.disabled = items.length === 0;

    if (items.length === 0) {
        cartItemsList.innerHTML = `<div class="cart-empty">Your cart is empty. Add items from the menu!</div>`;
        return;
    }

    cartItemsList.innerHTML = items.map(entry => {
        const food = entry.foodItem;
        return `
            <div class="cart-item-row">
                <div class="cart-item-info">
                    <h4>${escapeHtml(food.name)}</h4>
                    <span>₹${Number(food.price).toFixed(2)} × ${entry.quantity} = <strong>₹${Number(entry.subtotal).toFixed(2)}</strong></span>
                </div>
                <div class="cart-qty-controls">
                    <button class="qty-btn" type="button" onclick="updateQty(${food.id}, -1)">-</button>
                    <span>${entry.quantity}</span>
                    <button class="qty-btn" type="button" onclick="updateQty(${food.id}, 1)">+</button>
                    <button class="remove-btn" type="button" title="Remove item" onclick="removeFromCart(${food.id})">✕</button>
                </div>
            </div>
        `;
    }).join("");
}

function showToast(message, isError = false) {
    toastEl.textContent = message;
    toastEl.className = "toast show" + (isError ? " error" : "");
    setTimeout(() => {
        toastEl.classList.remove("show");
    }, 2600);
}

function escapeHtml(text) {
    const div = document.createElement("div");
    div.textContent = text == null ? "" : String(text);
    return div.innerHTML;
}
