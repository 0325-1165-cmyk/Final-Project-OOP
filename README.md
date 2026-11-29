# Food Ordering Management System (OOP CLI)

**Laguna State Polytechnic University (LSPU)**  
**Course:** Object-Oriented Programming (OOP)  
**Final Requirement:** Scenario 4 – Food Ordering Management System  
**Interface:** Pure Command-Line Interface (CLI / Terminal Program)

---

## 📖 Overview

The **Food Ordering Management System** is a pure Java terminal-based software application designed to manage food products, customer orders, real-time kitchen order processing, and multi-channel payment transactions.

Developed in accordance with the LSPU Object-Oriented Programming (OOP) Final Project requirements, this system demonstrates the practical implementation of the **Four Pillars of Object-Oriented Programming**:

1. **Encapsulation** – Data hiding, guarded mutators, and unmodifiable collections.
2. **Inheritance** – Hierarchical specialization across products, orders, payments, and users.
3. **Polymorphism** – Runtime dynamic method dispatch and compile-time method overloading.
4. **Abstraction** – Abstract base classes, interfaces, and generic repository contracts.

---

## 🚀 Quick Start & How to Run

### Prerequisites

- Java Development Kit (JDK) 8 or higher.
- Recommended versions: JDK 11, 17, or 21.
- Windows CMD, PowerShell, Linux Terminal, macOS Terminal, or Git Bash.

**Check your Java installation:**

```bash
java -version
javac -version
```

If Java is not installed, download it from:

- [Eclipse Temurin (Adoptium)](https://adoptium.net/)
- [Oracle JDK](https://www.oracle.com/java/technologies/downloads/)

### Windows (CMD or PowerShell)

**1. Build the application:**

```bat
build.bat
```

**2. Launch the application:**

```bat
run.bat
```

### Linux / macOS / Git Bash

**1. Grant execution permissions:**

```bash
chmod +x build.sh run.sh
```

**2. Build the application:**

```bash
./build.sh
```

**3. Launch the application:**

```bash
./run.sh
```

### Manual Compilation & Execution

If you prefer to compile and run the application manually:

**1. Compile all Java source files:**

```bash
javac -encoding UTF-8 -d bin \
src/com/foodorder/model/common/*.java \
src/com/foodorder/model/discount/*.java \
src/com/foodorder/model/menu/*.java \
src/com/foodorder/model/order/*.java \
src/com/foodorder/model/payment/*.java \
src/com/foodorder/model/user/*.java \
src/com/foodorder/repository/*.java \
src/com/foodorder/service/*.java \
src/com/foodorder/util/*.java \
src/com/foodorder/ui/*.java \
src/com/foodorder/Main.java
```

**2. Run the application:**

```bash
java -Dfile.encoding=UTF-8 -cp bin com.foodorder.Main
```

---

## 🔑 Default Credentials & Seed Accounts

The system features a **Unified Authentication Facade** at the landing screen, providing role-based access for administrators and customers. It also supports customer account creation.

| Role | Name | Email / Username | Password | Notes |
|---|---|---|---|---|
| System Administrator | Mark Kirby Almanza | `almanza.mark.kirby@admin.com` or `almanza.mark.kirby.admin` | `admin123` | Full access to product management, live order dispatching, and financial analytics. |
| Student Customer | Mark Kirby Almanza | `almanza.mark.kirby@gmail.com` or `almanza.mark.kirby` | `user123` | Eligible for 10% LSPU student discount and starts with 200 loyalty points. |
| Senior/PWD Customer | Maria Santos | `maria@gmail.com` or `maria.santos` | `user123` | Pre-configured with 20% Senior Citizen/PWD discount under RA 9994. |
| Regular Customer | Pedro Penduko | `pedro@yahoo.com` or `pedro.penduko` | `user123` | Standard pricing with loyalty point rewards. |

**Note:** Users can log in using either their complete email address or their assigned username handle.

Examples:

- `almanza.mark.kirby.admin`
- `almanza.mark.kirby`

---

## 💾 Local Persistent Database

All system data is automatically saved in plain-text database files located inside the local `data/` directory.

| File | Description |
|---|---|
| `data/users.txt` | Stores administrator and customer accounts, credentials, and loyalty points. |
| `data/menu.txt` | Stores categorized meals, beverages, desserts, and combo meals, including size multipliers. |
| `data/orders.txt` | Stores Dine-In, Take-Out, and Courier Delivery orders, including their respective statuses. |
| `data/payments.txt` | Stores Cash, Card, and E-Wallet transaction records. |

### Portability

The system uses local file-based storage and does not require an external database server or database drivers.

You can copy or transfer the entire project folder, including the `data/` directory, to another computer. Existing records will remain available as long as the data files are included.

---

## 🏛️ Project Structure

```text
Food Ordering System/
│
├── src/
│   └── com/
│       └── foodorder/
│           │
│           ├── Main.java
│           │
│           ├── model/
│           │   ├── common/       # Common Interfaces (Identifiable, Printable, Payable)
│           │   ├── discount/     # Discount Strategies (Senior, Student, Promo, NoDiscount)
│           │   ├── menu/         # MenuItem, MealItem, BeverageItem, DessertItem, ComboMeal
│           │   ├── order/        # Order, DineInOrder, TakeOutOrder, DeliveryOrder, OrderItem
│           │   ├── payment/      # Payment, CashPayment, CardPayment, EWalletPayment
│           │   └── user/         # User, Customer, Admin, CustomerType
│           │
│           ├── repository/       # Generic Repository Interface & In-Memory Stores
│           ├── service/          # Business Logic, Overloaded APIs & Workflows
│           ├── ui/               # Terminal UI Handlers (Customer, Admin, System Facade)
│           └── util/             # Safe Input Validators, Formatters & Seed Data
│
├── data/
│   ├── users.txt                 # User and account records
│   ├── menu.txt                  # Menu and inventory records
│   ├── orders.txt                # Customer order records
│   └── payments.txt              # Payment transaction records
│
├── build.bat                     # Windows compilation script
├── run.bat                       # Windows execution script
├── build.sh                      # Linux/macOS compilation script
├── run.sh                        # Linux/macOS execution script
├── README.md                     # Project Readme
└── DOCUMENTATION.md              # Complete Academic Project Documentation & Presentation Guide
```

---

## 🎯 Key System Features

### 1. Customer Ordering Portal

- **Multiple Ordering Modes**
  - Dine-In
  - Take-Out
  - Courier Delivery

- **Menu Browsing and Searching**
  - Category filtering.
  - Price-based searching.
  - Dish keyword lookup.

- **Beverage Customization**
  - Regular, Large, and Jumbo sizes.
  - Hot or Iced options.
  - Adjustable sugar levels from 0% to 100%.

- **Shopping Cart Management**
  - Add items to cart.
  - Update item quantities.
  - Remove items.
  - Automatic stock restoration when items are removed.

- **Discount Management**
  - 20% Senior Citizen/PWD discount under RA 9994.
  - 10% Student discount.
  - Promotional discount codes.

- **Multiple Payment Methods**
  - Cash payment with change calculation.
  - Card payment with security masking.
  - E-Wallet payment with reference number generation.

- **Receipt Generation**
  - Itemized official receipt printing.
  - Transaction summaries.
  - VAT summaries.

### 2. Restaurant Management / Admin Portal

- **Product Management (CRUD)**
  - Add, view, update, and delete food products.
  - Manage meals, beverages, desserts, and composite combo meals.

- **Inventory Management**
  - Real-time inventory monitoring.
  - Stock replenishment.
  - Product price updates.

- **Kitchen Order Management**
  - Live order monitoring and dispatching.
  - Order status tracking.
  - Controlled order state transitions:

```text
PENDING
   |
   v
PREPARING
   |
   v
READY
   |
   v
COMPLETED
```

- **Business Intelligence and Analytics**
  - Sales reports.
  - Financial analytics.
  - Order monitoring.
  - Inventory insights.

### 3. Unified Authentication & Persistent Database

- Secure login for administrators and customers.
- Role-based access and navigation.
- Built-in customer account registration.
- Automatic account persistence.
- Local file-based data storage.
- Customer loyalty point management.

### 4. Advanced Terminal User Interface (TUI)

The application provides an enhanced command-line experience through the following interface elements:

- **ASCII Art Brand Logo** – Distinctive Food Ordering System typography banner.
- **Styled Card Containers** – Clean bordered panels with organized action hotkeys (e.g., `[ 1 ] ──► ...`).
- **Active User Badges** – Displays the current user's name, role, loyalty points, and privileges.
- **Unicode Grid Tables** – Organized tabular views for menus, order history, inventory, and KPI analytics.
- **Order Lifecycle Pipeline Stepper** – Visual progress tracking:

```text
[● PENDING]
     |
     v
[● PREPARING]
     |
     v
[● READY / DISPATCHED]
     |
     v
[● COMPLETED]
```

- **Official Receipt Slips** – High-contrast formatted invoices with double-line borders and itemized VAT summaries.
- **Simulated Progress Bars** – Visual feedback animations during database synchronization and payment gateway authorization.

Example:

```text
[WAIT]  ████████████████████  [DONE]
```

---

## 🧩 Object-Oriented Programming Implementation

This project demonstrates the four fundamental principles of OOP through its domain models, services, and application workflows.

| OOP Principle | Implementation | Description |
|---|---|---|
| Encapsulation | Private fields, guarded setters, and unmodifiable collections | Protects internal object data and controls access to class attributes. |
| Inheritance | Specialized product, order, payment, and user classes | Promotes code reuse through parent-child class relationships. |
| Polymorphism | Method overriding and method overloading | Supports flexible behavior through runtime and compile-time polymorphism. |
| Abstraction | Abstract classes, interfaces, and generic repositories | Hides implementation details and defines common contracts. |

---

## 📚 Project Documentation

For the complete academic documentation, technical explanations, and presentation guide, refer to:

**`DOCUMENTATION.md`**

This file contains the additional project information intended to support the system demonstration and final project presentation.

---

## 🎓 Academic Information

**Institution:** Laguna State Polytechnic University (LSPU)  
**Course:** Object-Oriented Programming  
**Project:** Food Ordering Management System  
**Scenario:** Scenario 4 – Food Ordering Management System  
**Programming Language:** Java  
**Application Type:** Command-Line Interface (CLI)  
**Storage:** Local File-Based Persistence

---

*Developed as a Final Project Requirement for Object-Oriented Programming at Laguna State Polytechnic University.*
