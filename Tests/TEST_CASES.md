# Test Case Document — Smart Canteen Pre-Ordering System

**Subject:** Object Oriented Programming Using Java (`25BCSIC302`)  
**College:** RNS Institute of Technology  
**Academic Year:** 2026–2027  
**Verified Against Live Server:** `http://localhost:8081` (19-12-2026)

| Test ID | Feature / Module | Test Scenario & Steps | Actual Observed Result | Status |
| :--- | :--- | :--- | :--- | :--- |
| **TC-01** | Menu Display | Open `http://localhost:8081/index.html` | Welcome hero, 5 category buttons, and all 16 menu items rendered; all 16 images returned HTTP 200. | **PASS** |
| **TC-02** | Category Filter | Click `Meals & Combos`, then `All Items` | Filtered to 4 items (`Veg Fried Rice`, `Breakfast Combo`, `Campus Snack Combo`, `Student Meal Combo`); `All Items` restored all 16. | **PASS** |
| **TC-03** | Search Functionality | Type `Dosa` in search box, then click `Reset` | Filtered to `Masala Dosa` (₹55.00); `Reset` restored all 16 items. | **PASS** |
| **TC-04** | Add to Cart & Bill | Add `Masala Dosa` (₹55) and `Filter Coffee` (₹20) | Cart showed `2 items` and `Total Bill` `₹75.00`. | **PASS** |
| **TC-05** | Quantity Change | Click `+` on `Filter Coffee` in cart | Cart updated to `3 items`, `Filter Coffee` `₹20.00 × 2 = ₹40.00`, `Total Bill` `₹95.00`. | **PASS** |
| **TC-06** | Undo Last Action (Stack) | Click `Undo Last Action` | Toast `Restored item quantity to 1.` shown; cart reverted to `2 items` and `₹75.00`. | **PASS** |
| **TC-07** | Place Order & File Storage | Enter `Kiran Kumar`, `1RN25CS055`, `CSE` and click `Place Pre-Order` | `Order Confirmed!` modal showed `ORD-1003` receipt (`Rs. 75.00`); `ORD-1003` verified in `data/orders.txt`. | **PASS** |
| **TC-08** | Admin Passcode Gate | Open `admin.html` and enter `admin123` | Unlocked `Canteen Admin Dashboard` with toast `Admin portal unlocked!`. | **PASS** |
| **TC-09** | Admin View Orders (Stack) | Check `Placed Orders (Newest First)` table | `ORD-1003` (`Kiran Kumar`, `1RN25CS055`, `₹75.00`) appeared in row 1 above `ORD-1002` and `ORD-1001`. | **PASS** |
| **TC-10** | Admin Add & Remove Food | Add `Vada Pav` (Snacks, ₹25), then click `Remove` | Added `#17 · Vada Pav · Snacks · ₹25.00` (17 rows), then removed it cleanly back to 16 rows. | **PASS** |
