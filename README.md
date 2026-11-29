🍔 Food Ordering Management System (OOP CLI)

Laguna State Polytechnic University (LSPU)
Course: Object-Oriented Programming (OOP)
Final Requirement: Scenario 4 – Food Ordering Management System
Interface: Pure Command-Line Interface (Terminal Program)

📖 Overview

The Food Ordering Management System is a pure Java terminal-based software application engineered to manage food products, customer orders, real-time kitchen order processing, and multi-channel payment records.

Developed in accordance with the LSPU OOP Final Project requirements, this project strictly demonstrates the practical implementation of all Four Pillars of Object-Oriented Programming (OOP):

Encapsulation – Data hiding, guarded mutators, and unmodifiable collections.
Inheritance – Hierarchical specialization across products, orders, payments, and users.
Polymorphism – Runtime dynamic method dispatch and compile-time method overloading.
Abstraction – Abstract base classes, interfaces, and generic repository contracts.
🚀 Quick Start & How to Run
Prerequisites
Java Development Kit (JDK) 8 or higher.
JDK 11, 17, or 21 recommended.

Check your Java installation using the terminal:

bash
java -version
javac -version


If Java is not installed, download it from Eclipse Adoptium Temurin or Oracle JDK.

Windows (CMD or PowerShell)

1. Build the application:

bash
build.bat


2. Launch the terminal application:

bash
run.bat

Linux / macOS / Git Bash

1. Grant execute permissions and build the application:

bash
chmod +x build.sh run.sh
./build.sh


2. Launch the application:

bash
./run.sh

Manual Compilation & Execution

If you prefer to compile and run the application manually:

1. Compile all source files into the bin/ directory:

bash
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


2. Run the application:

bash
java -Dfile.encoding=UTF-8 -cp bin com.foodorder.Main

🔑 Default Credentials & Seed Accounts

The system features a Unified Authentication Facade at the landing screen, providing role-based routing (Admin vs. Customer) and built-in customer account creation.

System Accounts
Role	Name	Email / Username	Password	Notes
System Administrator	Mark Kirby Almanza	almanza.mark.kirby@admin.com	admin123	Full access to product management, live orders dispatcher, and financial analytics.
Student Customer	Mark Kirby Almanza	almanza.mark.kirby@gmail.com	user123	Enrolled customer with 10% Student Discount (LSPU) and 200 Loyalty Points.
Senior/PWD Customer	Maria Santos	maria@gmail.com	user123	Pre-configured with 20% Senior/PWD Discount (RA 9994).
Regular Customer	Pedro Penduko	pedro@yahoo.com	user123	Standard pricing and earns loyalty points.
Alternative Login Usernames

Users can log in using either their full email address or their simple username handle.

Account	Alternative Username
Administrator	almanza.mark.kirby.admin
Student Customer	almanza.mark.kirby
Senior/PWD Customer	maria.santos
Regular Customer	pedro.penduko
Note: Use the corresponding password listed in the System Accounts table.
💾 Local Persistent Database (data/ Directory)

All system data is automatically persisted into plain-text database files located directly inside the local data/ folder.

File	Description
data/users.txt	Persists administrator and customer accounts, credentials, and loyalty points.
data/menu.txt	Persists categorized meals, drinks (with size multipliers), desserts, and combos.
data/orders.txt	Persists Dine-In, Take-Out, and Courier Delivery orders with their statuses.
data/payments.txt	Persists Cash, Card, and E-Wallet transaction logs.
100% Portable

You can zip or copy the entire project folder to another computer, USB drive, classroom PC, or GitHub repository without losing saved data, provided the data/ directory is included.

The application requires:

Zero external database servers.
Zero external database drivers.
No internet connection for normal local operation.
🏛️ Project Structure
text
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
│           │   ├── discount/     # Strategy Pattern (Senior, Student, Promo, NoDiscount)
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
│   ├── users.txt                # User accounts and loyalty points
│   ├── menu.txt                 # Food products and inventory
│   ├── orders.txt               # Customer orders and statuses
│   └── payments.txt             # Payment transaction records
│
├── build.bat                    # Windows compilation script
├── run.bat                      # Windows execution script
├── build.sh                     # Unix compilation script
├── run.sh                       # Unix execution script
│
├── README.md                    # Project Readme
└── DOCUMENTATION.md             # Complete LSPU Academic Project Documentation & Presentation Guide

🎯 Key System Features
1. Customer Ordering Portal
Multiple Ordering Modes
Dine-In
Take-Out
Courier Delivery
Food Menu Browsing
Category filtering.
Price search.
Dish keyword lookup.
Beverage Customization
Regular, Large, and Jumbo sizes.
Hot or Iced options.
Adjustable sugar level from 0% to 100%.
Shopping Cart Management
Add products to the cart.
Update item quantities.
Remove items with automatic stock restoration.
Discount Management
20% Senior Citizen/PWD Discount (RA 9994).
10% Student Discount.
Promotional discount codes.
Multiple Payment Methods
Cash with automatic change calculation.
Card payments with security masking.
E-Wallet payments with reference generation.
Official Receipt Generation
Itemized order details.
Payment summaries.
VAT summaries.
2. Restaurant Management / Admin Portal
Product CRUD Operations
Add meals.
Add beverages.
Add desserts.
Create composite combo meals.
Update and delete existing products.
Inventory Management
Real-time inventory restocking.
Product price updates.
Stock monitoring.
Kitchen Order Management
Live order tracking.
Order status management.
State machine transitions:
text
PENDING
   |
   v
PREPARING
   |
   v
READY / DISPATCHED
   |
   v
COMPLETED

Business Intelligence
Sales reports.
Business analytics.
Financial summaries.
Key Performance Indicator (KPI) monitoring.
3. Unified Authentication Facade & Persistent Database
Secure login supporting Administrator and Customer roles.
Role-based access and navigation.
Built-in customer account registration.
Automatic account persistence in ./data/.
Automatic loading and saving of local database records.
4. Advanced Terminal User Interface (TUI)

The system provides a visually organized terminal experience using ASCII art, Unicode characters, and formatted output.

ASCII Art Brand Logo

Distinctive Food Ordering System typography banner.

Styled Card Containers

Clean bordered panels.
Organized menu options.
Action hotkeys such as [ 1 ] ──► ....

Active User Badges

Current user information.
Account role.
Loyalty points.
Customer privileges.

Unicode Grid Tables

Aligned menu displays.
Order history.
Inventory stock.
KPI analytics.

Order Lifecycle Pipeline Stepper

Real-time visual progress tracking:

text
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


Official Receipt Slips

High-contrast formatted invoices.
Double-line borders.
Itemized VAT summaries.
Payment and change details.

Simulated Progress Bars

Visual feedback animations during database synchronization and payment gateway authorization:

text
[WAIT] ... ██████████ [DONE]

🧠 Object-Oriented Programming Implementation

This project demonstrates the four fundamental pillars of OOP through practical implementation.

OOP Pillar	Implementation
Encapsulation	Private attributes, controlled accessors, guarded mutators, and unmodifiable collections.
Inheritance	Specialized classes extending common parent classes, such as MealItem, BeverageItem, and DessertItem.
Polymorphism	Method overriding, runtime dynamic dispatch, and compile-time method overloading.
Abstraction	Abstract classes, interfaces, and generic repository contracts.
Design Patterns and Principles

The project also incorporates:

Strategy Pattern – Handles different discount strategies, including Senior, Student, Promo, and NoDiscount.
Repository Pattern – Separates data access operations from business logic.
Facade Pattern – Provides a unified authentication and application entry workflow.
State Management – Controls order lifecycle transitions.
📚 Additional Documentation

For a more detailed explanation of the system, refer to:

DOCUMENTATION.md

This file contains the complete LSPU academic project documentation and presentation guide.

🎓 Academic Project Information
Information	Details
Institution	Laguna State Polytechnic University (LSPU)
Course	Object-Oriented Programming (OOP)
Project Title	Food Ordering Management System
Scenario	Final Requirement – Scenario 4
Programming Language	Java
Application Type	Command-Line Interface (CLI)
Database	Local Plain-Text File Storage
Architecture	Object-Oriented Programming

Developed as an Object-Oriented Programming Final Project for Laguna State Polytechnic University (LSPU).

Demonstrating the practical application of Encapsulation, Inheritance, Polymorphism, and Abstraction in Java.
