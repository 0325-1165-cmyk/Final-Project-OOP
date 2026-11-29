Food Ordering Management System (OOP CLI)
Laguna State Polytechnic University (LSPU)
Course: Object-Oriented Programming (OOP)
Final Requirement / Scenario 4: Food Ordering Management System
Interface: Pure Command-Line Interface (Terminal Program)

________________________________________
📖 Overview
The Food Ordering Management System is a pure Java terminal software application engineered to manage food products, customer orders, real-time kitchen order processing, and multi-channel payment records.

Developed in accordance with the LSPU OOP Final Project requirements, this project strictly demonstrates the practical implementation of all Four Pillars of Object-Oriented Programming (OOP):

1.	Encapsulation (Data hiding, guarded mutators, unmodifiable collections)
2.	Inheritance (Hierarchical specialization across products, orders, payments, and users)
3.	Polymorphism (Runtime dynamic method dispatch & compile-time method overloading)
4.	Abstraction (Abstract base classes, interfaces, generic repository contracts)

________________________________________
🚀 Quick Start & How to Run
Prerequisites
-	Java Development Kit (JDK) 8 or higher (JDK 11, 17, or 21 recommended).
●	Check via terminal: java -version and javac -version.
●	If not installed, download from Adoptium Eclipse Temurin or Oracle JDK.
Windows (CMD or PowerShell)
1.	Double-click or run:

build.bat

2.	Launch the terminal application:

run.bat
Linux / macOS / Git Bash
1.	Grant execute permissions and build:

chmod +x build.sh run.sh
./build.sh

2.	Launch the application:

./run.sh
Manual Compilation & Execution
# Compile all source files into bin/ directory
javac -encoding UTF-8 -d bin src/com/foodorder/model/common/*.java src/com/foodorder/model/discount/*.java src/com/foodorder/model/menu/*.java src/com/foodorder/model/order/*.java src/com/foodorder/model/payment/*.java src/com/foodorder/model/user/*.java src/com/foodorder/repository/*.java src/com/foodorder/service/*.java src/com/foodorder/util/*.java src/com/foodorder/ui/*.java src/com/foodorder/Main.java

# Run Main
java -Dfile.encoding=UTF-8 -cp bin com.foodorder.Main

________________________________________
🔑 Default Credentials & Seed Accounts
The system features a Unified Authentication Facade at the landing screen with role-based routing (Admin vs. Customer) and built-in Customer Account Creation:

Role	Name	Email / Username	Password	Notes
System Administrator	Mark Kirby Almanza	almanza.mark.kirby@admin.com

(or username: almanza.mark.kirby.admin)	admin123	Full access to product management, live orders dispatcher, and financial analytics.
Student Customer	Mark Kirby Almanza	almanza.mark.kirby@gmail.com

(or username: almanza.mark.kirby)	user123	Enrolled customer with 10% Student Discount (LSPU) & 200 Loyalty Points.
Senior/PWD Customer	Maria Santos	maria@gmail.com (or maria.santos)	user123	Pre-configured with 20% Senior/PWD Discount (RA 9994).
Regular Customer	Pedro Penduko	pedro@yahoo.com (or pedro.penduko)	user123	Standard pricing, earns loyalty points.

Note: You can log in using either the full email or the simple username handle (e.g. almanza.mark.kirby.admin or almanza.mark.kirby).

________________________________________
💾 Local Persistent Database (data/ Directory)
All system data is automatically persisted into plain-text database files located directly inside the local data/ folder:

-	data/users.txt — Persists Admin and Customer accounts, credentials, and loyalty points.
-	data/menu.txt — Persists categorized meals, drinks (with size multipliers), desserts, and combos.
-	data/orders.txt — Persists Dine-In, Take-Out, and Courier Delivery orders with statuses.
-	data/payments.txt — Persists Cash, Card, and E-Wallet transaction logs.

100% Portable: You can zip or copy this entire folder to any other computer (USB drive, classroom PC, GitHub), and no data is lost! It requires zero external database servers or drivers.

________________________________________
🏛️ Project Structure
Food Ordering System/
├── src/
│   └── com/
│       └── foodorder/
│           ├── Main.java                         <-- Application Entry Point
│           ├── model/                            <-- Domain Entities & Value Objects
│           │   ├── common/                       <-- Common Interfaces (Identifiable, Printable, Payable)
│           │   ├── discount/                     <-- Strategy Pattern (Senior, Student, Promo, NoDiscount)
│           │   ├── menu/                         <-- MenuItem, MealItem, BeverageItem, DessertItem, ComboMeal
│           │   ├── order/                        <-- Order, DineInOrder, TakeOutOrder, DeliveryOrder, OrderItem
│           │   ├── payment/                      <-- Payment, CashPayment, CardPayment, EWalletPayment
│           │   └── user/                         <-- User, Customer, Admin, CustomerType
│           ├── repository/                       <-- Generic Repository Interface & In-Memory Stores
│           ├── service/                          <-- Business Logic, Overloaded APIs & Workflows
│           ├── ui/                               <-- Terminal UI Handlers (Customer, Admin, System Facade)
│           └── util/                             <-- Safe Input Validators, Formatters & Seed Data
├── build.bat                                     <-- Windows compilation script
├── run.bat                                       <-- Windows execution script
├── build.sh                                      <-- Unix compilation script
├── run.sh                                        <-- Unix execution script
├── README.md                                     <-- Project Readme
└── DOCUMENTATION.md                              <-- Complete LSPU Academic Project Documentation & Presentation Guide

________________________________________
🎯 Key System Features
-	Customer Ordering Portal:
-	Dine-In, Take-Out, and Courier Delivery ordering modes.
-	Category filtering, price search, and dish keyword lookup.
-	Beverage customization (Regular, Large, Jumbo sizes, hot/iced, sugar level 0-100%).
-	Active cart management (quantity updates, item removal with automatic stock restoration).
-	Discount engines (Senior Citizen/PWD RA 9994 20%, Student 10%, Promo codes).
-	Multi-method payments (Cash with change calculator, Card with security masking, E-Wallet with reference generation).
-	Itemized official receipt printing.
-	Restaurant Management / Admin Portal:
-	Product CRUD (Add Meals, Beverages, Desserts, Composite Combos).
-	Real-time inventory restocking and price updates.
-	Kitchen order tracking and state machine transitions (PENDING ➔ PREPARING ➔ READY ➔ COMPLETED).
-	Business intelligence analytics and sales reports.
-	Unified Authentication Facade & Persistent Database:
-	Secure login supporting both Administrator and Customer roles.
-	Customer account creation saved directly to ./data/ persistent storage.
-	Advanced Terminal User Interface (TUI):
-	ASCII Art Brand Logo: Distinctive Food Ordering System typography banner.
-	Styled Card Containers: Clean bordered panels with action hotkeys ([ 1 ] ──► ...).
-	Active User Badges: Visual cards showcasing current user, role, loyalty points, and privileges.
-	Unicode Grid Tables: Aligned tabular views for menus, order history, inventory stock, and KPI analytics.
-	Order Lifecycle Pipeline Stepper: Real-time visual progress across [● PENDING] ──► [● PREPARING] ──► [● READY/DISPATCHED] ──► [● COMPLETED].
-	Official Receipt Slips: High-contrast formatted invoices with double-line borders and itemized VAT summaries.
-	Simulated Progress Bars: Visual feedback animation ([WAIT] ... █ [DONE]) during database sync and gateway authorization.
