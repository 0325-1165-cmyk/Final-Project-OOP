package com.foodorder.ui;

import com.foodorder.model.user.Admin;
import com.foodorder.model.user.Customer;
import com.foodorder.model.user.CustomerType;
import com.foodorder.model.user.User;
import com.foodorder.repository.MenuItemRepository;
import com.foodorder.repository.OrderRepository;
import com.foodorder.repository.PaymentRepository;
import com.foodorder.repository.UserRepository;
import com.foodorder.service.*;
import com.foodorder.storage.FileDatabaseManager;
import com.foodorder.util.ConsoleFormatter;
import com.foodorder.util.InputValidator;

import java.util.Optional;
import java.util.Scanner;

/**
 * =========================================================================
 * LSPU OBJECT-ORIENTED PROGRAMMING FINAL PROJECT
 * Scenario 4: Food Ordering Management System
 *
 * TerminalUI serves as the Unified System Facade and Authentication Gateway.
 * Coordinates persistent file-based storage, user authentication, role-based
 * dispatching, and global lifecycle transitions with an advanced terminal UI.
 * =========================================================================
 */
public class TerminalUI {

    private final InputValidator input;
    private final FileDatabaseManager dbManager;
    private final AuthService authService;
    private final CustomerMenuHandler customerHandler;
    private final AdminMenuHandler adminHandler;

    public TerminalUI() {
        Scanner scanner = new Scanner(System.in);
        this.input = new InputValidator(scanner);

        // Initialize Data Repositories
        MenuItemRepository menuRepo = new MenuItemRepository();
        UserRepository userRepo = new UserRepository();
        OrderRepository orderRepo = new OrderRepository();
        PaymentRepository paymentRepo = new PaymentRepository();

        // Initialize File-Based Persistent Database in local "data/" directory
        this.dbManager = new FileDatabaseManager();
        this.dbManager.initializeOrLoad(userRepo, menuRepo, orderRepo, paymentRepo);

        // Initialize Services wired with Persistent Storage syncing
        MenuService menuService = new MenuService(menuRepo, dbManager);
        OrderService orderService = new OrderService(orderRepo, menuRepo, dbManager);
        PaymentService paymentService = new PaymentService(paymentRepo, orderRepo, dbManager);
        ReportService reportService = new ReportService(orderRepo, paymentRepo);
        this.authService = new AuthService(userRepo, dbManager);

        // Initialize Subsystem Menu Handlers
        this.customerHandler = new CustomerMenuHandler(menuService, orderService, paymentService, authService, input);
        this.adminHandler = new AdminMenuHandler(menuService, orderService, reportService, authService, input);
    }

    public void start() {
        boolean running = true;
        while (running) {
            ConsoleFormatter.clearScreen();
            ConsoleFormatter.printBrandLogo();
            System.out.println();

            ConsoleFormatter.printCard("SYSTEM NAVIGATION GATEWAY",
                    " [ 1 ] ──► Sign In to System (Administrator / Customer)",
                    " [ 2 ] ──► Create New Customer Account",
                    " [ 3 ] ──► System Architecture & Database Specifications",
                    " [ 0 ] ──► Exit Application");

            int choice = input.readInt("\n  Select an action [0-3]: ", 0, 3);
            switch (choice) {
                case 1:
                    handleLoginFlow();
                    break;
                case 2:
                    handleRegistrationFlow();
                    break;
                case 3:
                    ConsoleFormatter.clearScreen();
                    displaySystemOverview();
                    break;
                case 0:
                    running = false;
                    ConsoleFormatter.clearScreen();
                    printExitFarewell();
                    break;
            }
        }
    }

    // -------------------------------------------------------------------------
    // Unified Authentication Gateway (Facade Pattern)
    // -------------------------------------------------------------------------

    private void handleLoginFlow() {
        ConsoleFormatter.clearScreen();
        ConsoleFormatter.printBanner("SYSTEM AUTHENTICATION & LOGIN GATEWAY");

        ConsoleFormatter.printCard("DEFAULT DEMO CREDENTIALS (MARK KIRBY ALMANZA)",
                "• Administrator Account : almanza.mark.kirby (or almanza.mark.kirby@admin.com)",
                "  Password              : admin123  (Grants Staff & Kitchen Management access)",
                "• Customer Account      : almanza.mark.kirby (or almanza.mark.kirby@gmail.com)",
                "  Password              : user123   (Enrolled student with 10% discount & 200 pts)",
                "-----------------------------------------------------------------------",
                "Tip: You may enter either your short username or full email address!");

        System.out.println();
        String identifier = input.readNonEmptyString("  Enter Email or Username (or '0' to back): ");
        if (identifier.equals("0")) return;

        String password = input.readNonEmptyString("  Enter Password: ");

        Optional<User> userOpt = authService.login(identifier, password);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            ConsoleFormatter.simulateProgress("Authenticating credentials & syncing database session...");
            ConsoleFormatter.printSuccess(String.format("Authentication successful! Welcome, %s.", user.getName()));
            input.pressEnterToContinue();

            // Role-Based Access Control Dispatch (Facade)
            if (user.hasAdminPrivileges()) {
                adminHandler.runAdminPortal();
            } else {
                customerHandler.runCustomerPortal();
            }
        } else {
            ConsoleFormatter.printError("Invalid email/username or password. Please try again.");
            input.pressEnterToContinue();
        }
    }

    private void handleRegistrationFlow() {
        ConsoleFormatter.clearScreen();
        ConsoleFormatter.printBanner("CREATE NEW CUSTOMER ACCOUNT");

        ConsoleFormatter.printCard("CUSTOMER ONBOARDING NOTICE",
                "• All registrations are instantly committed to local storage (data/users.txt).",
                "• New accounts are rewarded with 50 Welcome Loyalty Points!",
                "• Students & Seniors receive automatic verified discount privileges.");

        System.out.println();
        String name = input.readNonEmptyString("  Enter Full Name (e.g. Mark Kirby Almanza): ");
        String email = input.readNonEmptyString("  Enter Email Address: ");
        String username = input.readNonEmptyString("  Enter Desired Username: ");
        String password = input.readNonEmptyString("  Enter Account Password: ");
        String phone = input.readNonEmptyString("  Enter Contact Mobile Number: ");

        ConsoleFormatter.printSectionHeader("CUSTOMER CLASSIFICATION & DISCOUNTS");
        System.out.println("  [ 1 ] Regular Customer (Standard pricing, earns points)");
        System.out.println("  [ 2 ] Student (10% Academic Discount - LSPU Enrolled)");
        System.out.println("  [ 3 ] Senior Citizen / PWD (20% Statutory Discount - RA 9994)");
        int typeChoice = input.readInt("\n  Choose classification [1-3]: ", 1, 3);

        CustomerType type = CustomerType.REGULAR;
        if (typeChoice == 2) type = CustomerType.STUDENT;
        if (typeChoice == 3) type = CustomerType.SENIOR_PWD;

        try {
            ConsoleFormatter.simulateProgress("Registering customer profile to persistent storage...");
            Customer registered = authService.registerCustomer(name, email, username, password, phone, type);
            ConsoleFormatter.printSuccess(String.format("Account created successfully! Account ID: %s", registered.getId()));
            System.out.println("  Data safely recorded to ./data/users.txt");
            input.pressEnterToContinue();

            // Auto-launch customer portal
            customerHandler.runCustomerPortal();
        } catch (Exception e) {
            ConsoleFormatter.printError("Registration failed: " + e.getMessage());
            input.pressEnterToContinue();
        }
    }

    private void displaySystemOverview() {
        ConsoleFormatter.printBanner("SYSTEM ARCHITECTURE & DATABASE SPECIFICATIONS");

        ConsoleFormatter.printCard("PROJECT PROFILE",
                "• Project Title : Food Ordering Management System (LSPU OOP Final Project)",
                "• Course        : Object-Oriented Programming (OOP)",
                "• Institution   : Laguna State Polytechnic University - Province of Laguna",
                "• Lead Subject  : Scenario 4 - Food Products, Customer Orders & Payments");

        System.out.println();
        ConsoleFormatter.printCard("PERSISTENCE & FACADE DESIGN",
                "• Facade Pattern : Unified login gateway with role-based routing (RBAC).",
                "• Database Path  : Stored in './data/' in this project's folder.",
                "  - data/users.txt    : Stores Admin & Customer credentials & loyalty points.",
                "  - data/menu.txt     : Stores categorized meals, drinks, desserts & combos.",
                "  - data/orders.txt   : Stores Dine-in, Takeout, Delivery orders & statuses.",
                "  - data/payments.txt : Stores Cash, Card, and E-Wallet transaction logs.",
                "• Portability    : Entire folder can be moved to another PC without data loss!");

        System.out.println();
        ConsoleFormatter.printCard("THE FOUR PILLARS OF OOP IN ACTION",
                "1. ENCAPSULATION : Private fields, guarded mutators, unmodifiable collections.",
                "2. INHERITANCE   : MenuItem, Order, Payment, and User class hierarchies.",
                "3. POLYMORPHISM  : Dynamic dispatch (calculatePrice, processPayment) & Overloading.",
                "4. ABSTRACTION   : Abstract base classes & Identifiable, Printable, Payable contracts.");

        ConsoleFormatter.printDivider();
        input.pressEnterToContinue();
    }

    private void printExitFarewell() {
        ConsoleFormatter.printBanner("THANK YOU FOR USING THE FOOD ORDERING SYSTEM");
        System.out.println(ConsoleFormatter.color("  ╔═════════════════════════════════════════════════════════════════════════════╗", ConsoleFormatter.GREEN));
        System.out.println(ConsoleFormatter.color("  ║  [✔] All session data, orders, and user accounts have been safely persisted ║", ConsoleFormatter.BOLD + ConsoleFormatter.GREEN));
        System.out.println(ConsoleFormatter.color("  ║      to the local 'data/' directory. System exited cleanly.                 ║", ConsoleFormatter.BOLD + ConsoleFormatter.GREEN));
        System.out.println(ConsoleFormatter.color("  ╚═════════════════════════════════════════════════════════════════════════════╝", ConsoleFormatter.GREEN));
        System.out.println();
    }
}
