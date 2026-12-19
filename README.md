# Smart Canteen Pre-Ordering System

**College:** RNS Institute of Technology (RNSIT)  
**Subject:** Object Oriented Programming Using Java (`25BCSIC302`)  
**Semester:** 3rd Semester Mini Project  
**Academic Year:** 2026–2027  

---

## 1. Project Overview

The **Smart Canteen Pre-Ordering System** is a lightweight, beginner-friendly web application built with **Core Java (JDK 17)** and **HTML / CSS / JavaScript**. It uses Java's built-in `com.sun.net.httpserver.HttpServer` to serve the web interface and handle student and admin requests without any heavy frameworks or external databases.

### Key Features
- **Student Portal (`index.html`)**
  - Welcome banner and clear 3-step ordering flow.
  - Categorized menu (**Breakfast**, **Snacks**, **Meals & Combos**, **Beverages**) with food images and prices.
  - Real-time search and category filtering.
  - Shopping cart with **Add**, **Increase/Decrease Quantity**, **Remove**, and **Undo Last Action** (using `java.util.Stack`).
  - Automatic bill calculation and order confirmation receipt.
- **Admin Portal (`admin.html`)**
  - Simple demonstration passcode gate (`admin123`).
  - Add new food items and remove existing items.
  - View all placed orders in **LIFO order** (newest order first using `java.util.Stack`).
- **Text File Persistence**
  - Menu items are stored in `data/menu.txt`.
  - Placed orders are appended to `data/orders.txt`.

---

## 2. Core Java & OOP Concepts Demonstrated

| Concept | Where It Is Implemented |
| :--- | :--- |
| **Classes & Objects** | `FoodItem`, `CartItem`, `Cart`, `Order`, `BillGenerator`, `FileManager`, `User`, `Student`, `Admin` |
| **Inheritance** | `Student extends User` and `Admin extends User` |
| **Encapsulation** | Private fields with validated getters/setters in `FoodItem`, `CartItem`, `Order`, `Student`, `Admin` |
| **Polymorphism** | **Runtime:** `getRoleDetails()` overridden in `Student` and `Admin`. **Compile-time:** `calculateTotal(...)` overloaded in `BillGenerator` |
| **Constructors** | Default and parameterized constructors across model and service classes |
| **ArrayList** | `ArrayList<FoodItem>` for the menu and `ArrayList<CartItem>` for the cart |
| **Stack (LIFO)** | `Stack<String>` in `Cart` for *Undo Last Action*; `Stack<Order>` in `FileManager`/`Main` to show newest orders first |
| **Exception Handling** | Custom `CanteenException` class + `try-catch` / `throws` for invalid inputs and file I/O |
| **File Handling** | `BufferedReader` and `BufferedWriter` in `FileManager` reading/writing `data/menu.txt` and `data/orders.txt` |

---

## 3. Folder Structure

```text
SmartCanteenSystem/
├── .project                 # Eclipse project metadata
├── .classpath               # Eclipse JDK 17 classpath
├── src/com/rnsit/canteen/   # Core Java source files
├── web/                     # HTML, CSS, JS, and food images
├── data/                    # menu.txt and orders.txt
├── docs/                    # Test case documentation
├── screenshots/             # Application screenshots
└── README.md                # Setup & viva guide
```

---

## 4. How to Run

### Option A: Using Eclipse IDE
1. Open **Eclipse IDE**.
2. Go to **File → Open Projects from File System...** (or **Import → Existing Projects into Workspace**).
3. Select the `SmartCanteenSystem` folder and click **Finish**.
4. Ensure **JDK 17** is configured in Project Properties → Java Build Path.
5. Right-click `src/com/rnsit/canteen/Main.java` → **Run As → Java Application**.
6. Open your browser and visit: `http://localhost:8080`

### Option B: Using Command Prompt / PowerShell (JDK 17)
```powershell
cd SmartCanteenSystem
mkdir bin -Force
javac -d bin src\com\rnsit\canteen\*.java
java -cp bin com.rnsit.canteen.Main
```
Then open `http://localhost:8080` in your browser.

- **Student Menu:** `http://localhost:8080/index.html`
- **Admin Portal:** `http://localhost:8080/admin.html` (Demo Passcode: `admin123`)
