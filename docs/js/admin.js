/* =========================================================
   Admin Portal Logic: Passcode Check, Menu CRUD & Orders
   ========================================================= */

let currentPasscode = "";

const adminLoginSection = document.getElementById("adminLoginSection");
const adminDashboard = document.getElementById("adminDashboard");
const adminLoginForm = document.getElementById("adminLoginForm");
const adminLogoutBtn = document.getElementById("adminLogoutBtn");
const adminRoleInfo = document.getElementById("adminRoleInfo");

const addFoodForm = document.getElementById("addFoodForm");
const ordersTableBody = document.getElementById("ordersTableBody");
const adminMenuTableBody = document.getElementById("adminMenuTableBody");
const refreshOrdersBtn = document.getElementById("refreshOrdersBtn");
const toastEl = document.getElementById("toast");

adminLoginForm.addEventListener("submit", async (e) => {
    e.preventDefault();
    const passcode = document.getElementById("adminPasscode").value.trim();

    try {
        const res = await fetch("/api/admin/login", {
            method: "POST",
            headers: { "Content-Type": "application/x-www-form-urlencoded" },
            body: new URLSearchParams({ passcode })
        });
        const data = await res.json();
        if (!res.ok) throw new Error(data.error || "Invalid passcode.");

        currentPasscode = passcode;
        adminRoleInfo.textContent = data.adminInfo;
        adminLoginSection.style.display = "none";
        adminDashboard.style.display = "block";
        showToast("Admin portal unlocked!");
        loadAdminMenu();
        loadAdminOrders();
    } catch (err) {
        showToast(err.message, true);
    }
});

adminLogoutBtn.addEventListener("click", () => {
    currentPasscode = "";
    adminDashboard.style.display = "none";
    adminLoginSection.style.display = "block";
    adminLoginForm.reset();
});

refreshOrdersBtn.addEventListener("click", () => {
    loadAdminOrders();
    showToast("Orders refreshed.");
});

addFoodForm.addEventListener("submit", async (e) => {
    e.preventDefault();
    const name = document.getElementById("foodName").value.trim();
    const category = document.getElementById("foodCategory").value;
    const price = document.getElementById("foodPrice").value.trim();
    const imagePath = document.getElementById("foodImage").value;
    const description = document.getElementById("foodDesc").value.trim();

    try {
        const res = await fetch("/api/admin/menu/add", {
            method: "POST",
            headers: { "Content-Type": "application/x-www-form-urlencoded" },
            body: new URLSearchParams({
                passcode: currentPasscode,
                name,
                category,
                price,
                imagePath,
                description
            })
        });
        const data = await res.json();
        if (!res.ok) throw new Error(data.error || "Failed to add food item.");

        addFoodForm.reset();
        showToast(data.message);
        loadAdminMenu();
    } catch (err) {
        showToast(err.message, true);
    }
});

async function loadAdminMenu() {
    try {
        const res = await fetch("/api/menu?category=All");
        const data = await res.json();
        const items = data.items || [];

        if (items.length === 0) {
            adminMenuTableBody.innerHTML = `<tr><td colspan="5">No items in menu.</td></tr>`;
            return;
        }

        adminMenuTableBody.innerHTML = items.map(item => `
            <tr>
                <td>#${item.id}</td>
                <td><strong>${escapeHtml(item.name)}</strong></td>
                <td>${escapeHtml(item.category)}</td>
                <td>₹${Number(item.price).toFixed(2)}</td>
                <td>
                    <button class="btn btn-danger btn-sm" onclick="removeMenuItem(${item.id})">
                        Remove
                    </button>
                </td>
            </tr>
        `).join("");
    } catch (err) {
        showToast("Failed to load menu.", true);
    }
}

async function removeMenuItem(id) {
    try {
        const res = await fetch("/api/admin/menu/remove", {
            method: "POST",
            headers: { "Content-Type": "application/x-www-form-urlencoded" },
            body: new URLSearchParams({ passcode: currentPasscode, id })
        });
        const data = await res.json();
        if (!res.ok) throw new Error(data.error || "Failed to remove item.");
        showToast(data.message);
        loadAdminMenu();
    } catch (err) {
        showToast(err.message, true);
    }
}

async function loadAdminOrders() {
    try {
        const params = new URLSearchParams({ passcode: currentPasscode });
        const res = await fetch(`/api/admin/orders?${params.toString()}`);
        const data = await res.json();
        if (!res.ok) throw new Error(data.error || "Failed to load orders.");

        const orders = data.orders || [];
        if (orders.length === 0) {
            ordersTableBody.innerHTML = `<tr><td colspan="5">No orders placed yet.</td></tr>`;
            return;
        }

        ordersTableBody.innerHTML = orders.map(order => `
            <tr>
                <td><strong>${escapeHtml(order.orderId)}</strong></td>
                <td>${escapeHtml(order.studentName)}<br><small style="color: var(--text-muted);">${escapeHtml(order.studentUsn)}</small></td>
                <td>${escapeHtml(order.itemsSummary)}</td>
                <td><strong>₹${Number(order.totalAmount).toFixed(2)}</strong></td>
                <td>${escapeHtml(order.timestamp)}</td>
            </tr>
        `).join("");
    } catch (err) {
        showToast(err.message, true);
    }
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
