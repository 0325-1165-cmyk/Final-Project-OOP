package com.foodorder.ui;

import com.foodorder.model.discount.Discount;
import com.foodorder.model.discount.NoDiscount;
import com.foodorder.model.discount.PromoCodeDiscount;
import com.foodorder.model.discount.SeniorCitizenDiscount;
import com.foodorder.model.discount.StudentDiscount;
import com.foodorder.model.menu.BeverageItem;
import com.foodorder.model.menu.Category;
import com.foodorder.model.menu.MealItem;
import com.foodorder.model.menu.MenuItem;
import com.foodorder.model.menu.Size;
import com.foodorder.model.order.DeliveryOrder;
import com.foodorder.model.order.DineInOrder;
import com.foodorder.model.order.Order;
import com.foodorder.model.order.OrderItem;
import com.foodorder.model.order.TakeOutOrder;
import com.foodorder.model.payment.CardPayment;
import com.foodorder.model.payment.CashPayment;
import com.foodorder.model.payment.EWalletPayment;
import com.foodorder.model.user.Customer;
import com.foodorder.model.user.CustomerType;
import com.foodorder.service.AuthService;
import com.foodorder.service.MenuService;
import com.foodorder.service.OrderService;
import com.foodorder.service.PaymentService;
import com.foodorder.util.ConsoleFormatter;
import com.foodorder.util.InputValidator;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * =========================================================================
 * Handles rich terminal UI interactions for customers.
 * Displays formatted tables, badges, progress bars, and receipt slips.
 * =========================================================================
 */
public class CustomerMenuHandler {

    private final MenuService menuService;
    private final OrderService orderService;
    private final PaymentService paymentService;
    private final AuthService authService;
    private final InputValidator input;

    public CustomerMenuHandler(MenuService menuService,
                               OrderService orderService,
                               PaymentService paymentService,
                               AuthService authService,
                               InputValidator input) {
        this.menuService = menuService;
        this.orderService = orderService;
        this.paymentService = paymentService;
        this.authService = authService;
        this.input = input;
    }

    public void runCustomerPortal() {
        ensureCustomerSession();

        boolean exitPortal = false;
        while (!exitPortal) {
            ConsoleFormatter.clearScreen();
            Customer current = (Customer) authService.getCurrentUser();
            ConsoleFormatter.printBanner("CUSTOMER ORDERING PORTAL");
            ConsoleFormatter.printUserBadge(current.getName(), "Customer (" + current.getCustomerType().name() + ")",
                    current.getLoyaltyPoints(), current.getCustomerType().getDescription());
            System.out.println();

            ConsoleFormatter.printCard("CUSTOMER ORDERING DASHBOARD",
                    " [ 1 ] ──► Start a New Food Order (Dine-In / Take-Out / Delivery)",
                    " [ 2 ] ──► View Full Restaurant Menu (Grid Table with Prices & Stock)",
                    " [ 3 ] ──► Search & Filter Food Catalog (By Name, Category, Price)",
                    " [ 4 ] ──► View My Order History & Real-Time Tracking Status",
                    " [ 5 ] ──► Switch Customer Profile / Change Account",
                    " [ 0 ] ──► Sign Out / Return to Main Gateway");

            int choice = input.readInt("\n  Select an action [0-5]: ", 0, 5);
            switch (choice) {
                case 1:
                    handleNewOrderFlow(current);
                    break;
                case 2:
                    displayAllMenuItems();
                    System.out.println();
                    input.pressEnterToContinue();
                    break;
                case 3:
                    handleSearchMenuFlow();
                    break;
                case 4:
                    viewCustomerOrderHistory(current);
                    break;
                case 5:
                    switchOrRegisterCustomer();
                    break;
                case 0:
                    exitPortal = true;
                    break;
            }
        }
    }

    private void ensureCustomerSession() {
        if (authService.getCurrentUser() instanceof Customer) {
            return;
        }
        switchOrRegisterCustomer();
    }

    private void switchOrRegisterCustomer() {
        ConsoleFormatter.clearScreen();
        ConsoleFormatter.printBanner("CUSTOMER PROFILE SELECTOR");
        ConsoleFormatter.printCard("SELECT EXISTING ACCOUNT OR REGISTER",
                " [ 1 ] ──► Primary Account : Mark Kirby Almanza (10% Student Discount - LSPU)",
                " [ 2 ] ──► Senior Account  : Maria Santos (20% Senior Citizen / PWD)",
                " [ 3 ] ──► Regular Account : Pedro Penduko (Standard Customer)",
                " [ 4 ] ──► Register a New Customer Profile",
                " [ 0 ] ──► Back");

        int choice = input.readInt("\n  Choose profile option [0-4]: ", 0, 4);
        switch (choice) {
            case 1:
                authService.loginAsCustomer("almanza.mark.kirby@gmail.com");
                ConsoleFormatter.printSuccess("Switched to Mark Kirby Almanza (Student).");
                input.pressEnterToContinue();
                break;
            case 2:
                authService.loginAsCustomer("maria@gmail.com");
                ConsoleFormatter.printSuccess("Switched to Maria Santos (Senior/PWD).");
                input.pressEnterToContinue();
                break;
            case 3:
                authService.loginAsCustomer("pedro@yahoo.com");
                ConsoleFormatter.printSuccess("Switched to Pedro Penduko (Regular).");
                input.pressEnterToContinue();
                break;
            case 4:
                registerNewCustomerFlow();
                break;
            case 0:
                break;
        }
    }

    private void registerNewCustomerFlow() {
        ConsoleFormatter.clearScreen();
        ConsoleFormatter.printBanner("REGISTER NEW CUSTOMER PROFILE");
        String name = input.readNonEmptyString("  Enter your full name: ");
        String email = input.readNonEmptyString("  Enter email address: ");
        String phone = input.readNonEmptyString("  Enter contact mobile number: ");

        ConsoleFormatter.printSectionHeader("CUSTOMER CLASSIFICATION & DISCOUNTS");
        System.out.println("  [ 1 ] Regular Customer (Standard pricing, loyalty points)");
        System.out.println("  [ 2 ] Student (10% Academic Discount - LSPU Enrolled)");
        System.out.println("  [ 3 ] Senior Citizen / Person With Disability (20% Discount - RA 9994)");
        int typeChoice = input.readInt("\n  Choose classification [1-3]: ", 1, 3);

        CustomerType type = CustomerType.REGULAR;
        if (typeChoice == 2) type = CustomerType.STUDENT;
        if (typeChoice == 3) type = CustomerType.SENIOR_PWD;

        ConsoleFormatter.simulateProgress("Saving customer account to persistent database...");
        Customer registered = authService.registerCustomer(name, email, phone, type);
        ConsoleFormatter.printSuccess("Customer profile registered successfully! Account ID: " + registered.getId());
        input.pressEnterToContinue();
    }

    // -------------------------------------------------------------------------
    // Order Placement Workflow
    // -------------------------------------------------------------------------

    private void handleNewOrderFlow(Customer customer) {
        ConsoleFormatter.clearScreen();
        ConsoleFormatter.printBanner("START A NEW FOOD ORDER");
        ConsoleFormatter.printCard("STEP 1: SELECT ORDER TYPE",
                " [ 1 ] ──► Dine-In   (Enjoy table service at the restaurant)",
                " [ 2 ] ──► Take-Out  (Packaged ready for takeaway pickup)",
                " [ 3 ] ──► Delivery  (Direct courier delivery to your doorstep)",
                " [ 0 ] ──► Cancel Order / Back");

        int diningChoice = input.readInt("\n  Select dining option [0-3]: ", 0, 3);
        if (diningChoice == 0) return;

        Order activeOrder = null;
        if (diningChoice == 1) {
            int tableNo = input.readInt("  Enter Table Number [1-50]: ", 1, 50);
            activeOrder = orderService.createDineInOrder(customer, tableNo);
        } else if (diningChoice == 2) {
            activeOrder = orderService.createTakeOutOrder(customer);
        } else if (diningChoice == 3) {
            String address = input.readNonEmptyString("  Enter exact Delivery Address: ");
            double distance = input.readDouble("  Enter estimated distance in km [0.5 to 30.0]: ", 0.5, 30.0);
            String phone = input.readString("  Enter contact number for rider", customer.getContactNumber());
            activeOrder = orderService.createDeliveryOrder(customer, address, distance, phone);
        }

        if (activeOrder == null) return;
        ConsoleFormatter.simulateProgress("Initializing " + activeOrder.getOrderType().getLabel() + " order session...");
        ConsoleFormatter.printSuccess(String.format("Created %s Order: %s",
                activeOrder.getOrderType().getLabel(), activeOrder.getId()));

        // Cart loop
        boolean ordering = true;
        while (ordering) {
            ConsoleFormatter.clearScreen();
            ConsoleFormatter.printBanner("ACTIVE ORDER CART - " + activeOrder.getId());
            displayOrderCart(activeOrder);
            System.out.println();

            ConsoleFormatter.printCard("CART ACTIONS",
                    " [ 1 ] ──► Browse Menu & Add Item to Cart",
                    " [ 2 ] ──► Remove / Adjust Item from Cart",
                    " [ 3 ] ──► Proceed to Checkout & Discounts",
                    " [ 0 ] ──► Void & Cancel This Entire Order");

            int cartChoice = input.readInt("\n  Select action [0-3]: ", 0, 3);
            switch (cartChoice) {
                case 1:
                    handleAddItemToCart(activeOrder);
                    break;
                case 2:
                    handleRemoveItemFromCart(activeOrder);
                    break;
                case 3:
                    if (activeOrder.getItems().isEmpty()) {
                        ConsoleFormatter.printWarning("Your cart is empty! Please add at least one item before checkout.");
                        input.pressEnterToContinue();
                    } else {
                        boolean completed = handleCheckoutAndPayment(activeOrder);
                        if (completed) {
                            return; // Finished flow
                        }
                    }
                    break;
                case 0:
                    if (input.readConfirmation("Are you sure you want to cancel this order?")) {
                        orderService.cancelOrder(activeOrder.getId());
                        ConsoleFormatter.printWarning("Order " + activeOrder.getId() + " has been cancelled.");
                        input.pressEnterToContinue();
                        return;
                    }
                    break;
            }
        }
    }

    private void handleAddItemToCart(Order order) {
        displayAllMenuItems();
        System.out.println();
        String itemId = input.readNonEmptyString("  Enter Product ID to add (or '0' to back): ").toUpperCase();
        if (itemId.equals("0")) return;

        Optional<MenuItem> itemOpt = menuService.getItemById(itemId);
        if (!itemOpt.isPresent()) {
            ConsoleFormatter.printError("Item ID not found.");
            input.pressEnterToContinue();
            return;
        }

        MenuItem item = itemOpt.get();
        if (!item.isAvailable()) {
            ConsoleFormatter.printError("Sorry, '" + item.getName() + "' is currently OUT OF STOCK.");
            input.pressEnterToContinue();
            return;
        }

        System.out.printf("  Selected: %s (Available Stock: %d units)\n", item.getName(), item.getStock());
        int qty = input.readInt("  Enter quantity to order (1 - " + item.getStock() + "): ", 1, item.getStock());

        // Subclass-specific customization
        String notes = "";
        if (item instanceof BeverageItem) {
            BeverageItem beverage = (BeverageItem) item;
            System.out.println();
            ConsoleFormatter.printCard("BEVERAGE CUSTOMIZATION",
                    " [ 1 ] ──► Regular  (Base Price)",
                    " [ 2 ] ──► Large    (+25% Surcharge)",
                    " [ 3 ] ──► Jumbo    (+50% Surcharge)");
            int sizeOpt = input.readInt("\n  Choose size [1-3]: ", 1, 3);
            Size selectedSize = Size.REGULAR;
            if (sizeOpt == 2) selectedSize = Size.LARGE;
            if (sizeOpt == 3) selectedSize = Size.JUMBO;

            int sugar = input.readInt("  Enter Sugar Level percentage (0, 25, 50, 75, 100)%: ", 0, 100);
            boolean hot = input.readConfirmation("  Serve hot? (y = Hot, n = Iced)");

            BeverageItem customBev = new BeverageItem(beverage.getId(), beverage.getName(),
                    beverage.getDescription(), beverage.getBasePrice(), beverage.getStock(),
                    selectedSize, hot, sugar);
            notes = String.format("%s, %s, %d%% Sugar", selectedSize.getLabel(), (hot ? "Hot" : "Cold"), sugar);
            item = customBev;
        } else if (item instanceof MealItem) {
            notes = input.readString("  Special kitchen instructions (e.g. less salt, extra sauce)", "Standard");
            if (notes.equalsIgnoreCase("Standard")) notes = "";
        }

        ConsoleFormatter.simulateProgress("Adding " + qty + "x " + item.getName() + " to cart...");
        boolean added = orderService.addItemToOrder(order.getId(), item.getId(), qty, notes);
        if (added) {
            ConsoleFormatter.printSuccess(String.format("Added %dx %s to your cart!", qty, item.getName()));
        } else {
            ConsoleFormatter.printError("Could not add item. Insufficient inventory.");
        }
        input.pressEnterToContinue();
    }

    private void handleRemoveItemFromCart(Order order) {
        if (order.getItems().isEmpty()) {
            ConsoleFormatter.printWarning("Your cart is already empty.");
            input.pressEnterToContinue();
            return;
        }
        displayOrderCart(order);
        System.out.println();
        String itemId = input.readNonEmptyString("  Enter Item ID to remove from cart (or '0' to back): ").toUpperCase();
        if (itemId.equals("0")) return;

        boolean removed = orderService.removeItemFromOrder(order.getId(), itemId);
        if (removed) {
            ConsoleFormatter.printSuccess("Item removed from cart and inventory restocked.");
        } else {
            ConsoleFormatter.printError("Item not found in your cart.");
        }
        input.pressEnterToContinue();
    }

    private void displayOrderCart(Order order) {
        if (order.getItems().isEmpty()) {
            ConsoleFormatter.printCard("CART STATUS: EMPTY",
                    "• Your cart currently has no items.",
                    "• Select '[ 1 ] Browse Menu' to choose food items.");
            return;
        }

        List<String[]> rows = new ArrayList<>();
        for (OrderItem oi : order.getItems()) {
            rows.add(new String[]{
                    oi.getItem().getId(),
                    oi.getItem().getName(),
                    String.valueOf(oi.getQuantity()),
                    String.format("₱%.2f", oi.getItem().calculatePrice()),
                    String.format("₱%.2f", oi.getSubtotal()),
                    oi.getSpecialInstructions().isEmpty() ? "Standard" : oi.getSpecialInstructions()
            });
        }
        String[] headers = {"ID", "Item Name", "Qty", "Price", "Subtotal", "Special Notes"};
        int[] widths = {6, 22, 5, 11, 11, 20};
        ConsoleFormatter.printTable(headers, rows, widths);

        System.out.printf("  Items: %d | Gross Subtotal: ₱%.2f | Fulfillment: %s\n",
                order.getTotalItemCount(), order.calculateSubtotal(), order.getFulfillmentDetails());
    }

    // -------------------------------------------------------------------------
    // Checkout & Payment Workflow
    // -------------------------------------------------------------------------

    private boolean handleCheckoutAndPayment(Order order) {
        ConsoleFormatter.clearScreen();
        ConsoleFormatter.printBanner("STEP 2: CHECKOUT & DISCOUNTS");
        Customer customer = order.getCustomer();

        ConsoleFormatter.printCard("CUSTOMER ELIGIBILITY & DISCOUNTS",
                "Customer: " + customer.getName() + " (" + customer.getCustomerType().getDescription() + ")",
                "Current Cart Items: " + order.getTotalItemCount() + " | Subtotal: ₱" + String.format("%.2f", order.calculateSubtotal()));

        System.out.println();
        ConsoleFormatter.printCard("SELECT DISCOUNT SCHEME",
                " [ 1 ] ──► Senior Citizen / PWD Discount (20% off - RA 9994)",
                " [ 2 ] ──► Student Academic Discount (10% off - LSPU Enrolled)",
                " [ 3 ] ──► Promotional Voucher Code (e.g. LSPU2026, WELCOME50)",
                " [ 4 ] ──► Standard Checkout (No Discount applied)");

        int discChoice = input.readInt("\n  Select discount scheme [1-4]: ", 1, 4);
        Discount discount = new NoDiscount();

        if (discChoice == 1) {
            String idNum = input.readNonEmptyString("  Enter Senior / PWD ID Number: ");
            discount = new SeniorCitizenDiscount(idNum, customer.getName());
        } else if (discChoice == 2) {
            String stuId = input.readNonEmptyString("  Enter Student ID Number: ");
            String school = input.readString("  Enter School Name", "LSPU");
            discount = new StudentDiscount(stuId, school);
        } else if (discChoice == 3) {
            String code = input.readNonEmptyString("  Enter Promo Code: ").toUpperCase();
            if (code.equals("LSPU2026")) {
                discount = new PromoCodeDiscount(code, 0.15, 0.0, 200.00);
                ConsoleFormatter.printSuccess("Promo Code Applied: 15% Off (LSPU Special)!");
            } else if (code.equals("WELCOME50")) {
                discount = new PromoCodeDiscount(code, 0.0, 50.0, 150.00);
                ConsoleFormatter.printSuccess("Promo Code Applied: ₱50.00 Off!");
            } else {
                ConsoleFormatter.printWarning("Invalid or expired promo code. No discount applied.");
            }
        }

        ConsoleFormatter.simulateProgress("Applying discount scheme and generating final invoice...");
        orderService.applyDiscount(order.getId(), discount);

        // Display Final Itemized Bill
        ConsoleFormatter.clearScreen();
        ConsoleFormatter.printBanner("FINAL INVOICE FOR PAYMENT");
        ConsoleFormatter.printReceiptSlip(order, null);

        double payable = order.getPayableAmount();
        System.out.println();
        ConsoleFormatter.printCard(String.format("SELECT PAYMENT METHOD (DUE: ₱%.2f)", payable),
                " [ 1 ] ──► Cash on Hand (Tender bills at counter)",
                " [ 2 ] ──► Debit / Credit Card (Visa / Mastercard chip & PIN)",
                " [ 3 ] ──► E-Wallet (GCash / Maya / GrabPay QR Code)",
                " [ 0 ] ──► Return to Cart");

        int payChoice = input.readInt("\n  Choose payment option [0-3]: ", 0, 3);
        if (payChoice == 0) return false;

        boolean paymentSuccess = false;
        com.foodorder.model.payment.Payment receiptPayment = null;

        if (payChoice == 1) {
            System.out.printf("\n  Total Payable: ₱%.2f\n", payable);
            double cash = input.readDouble("  Enter Cash Tendered Amount: ₱", payable, 50000.0);
            ConsoleFormatter.simulateProgress("Validating cash tendered & calculating change...");
            CashPayment cashPay = paymentService.processCashPayment(order, cash);
            paymentSuccess = (cashPay.getStatus() == com.foodorder.model.payment.PaymentStatus.SUCCESSFUL);
            receiptPayment = cashPay;
            if (paymentSuccess) {
                ConsoleFormatter.printSuccess(String.format("Cash Accepted! Change: ₱%.2f", cashPay.getChangeAmount()));
            }
        } else if (payChoice == 2) {
            String cardNum = input.readNonEmptyString("  Enter 16-digit Card Number: ");
            String holder = input.readNonEmptyString("  Enter Cardholder Name: ");
            String type = input.readString("  Card Type (Visa/Mastercard)", "Visa");
            ConsoleFormatter.simulateProgress("Connecting to banking merchant & authorizing EMV chip...");
            CardPayment cardPay = paymentService.processCardPayment(order, cardNum, holder, type);
            paymentSuccess = (cardPay.getStatus() == com.foodorder.model.payment.PaymentStatus.SUCCESSFUL);
            receiptPayment = cardPay;
            if (paymentSuccess) {
                ConsoleFormatter.printSuccess("Card Authorized Successfully!");
            }
        } else if (payChoice == 3) {
            String provider = input.readString("  Select E-Wallet (GCash / Maya / GrabPay)", "GCash");
            String mobile = input.readNonEmptyString("  Enter 11-digit Mobile Number (09XXXXXXXXX): ");
            ConsoleFormatter.simulateProgress("Authenticating with " + provider + " mobile gateway...");
            EWalletPayment walletPay = paymentService.processEWalletPayment(order, provider, mobile);
            paymentSuccess = (walletPay.getStatus() == com.foodorder.model.payment.PaymentStatus.SUCCESSFUL);
            receiptPayment = walletPay;
            if (paymentSuccess) {
                ConsoleFormatter.printSuccess(provider + " Transaction Approved!");
            }
        }

        if (paymentSuccess) {
            ConsoleFormatter.clearScreen();
            ConsoleFormatter.printBanner("PAYMENT COMPLETED & RECEIPT ISSUED");
            ConsoleFormatter.printReceiptSlip(order, receiptPayment);
            ConsoleFormatter.printStatusStepper("PREPARING");

            int pts = (int) (payable / 100.0);
            if (pts > 0) {
                System.out.println(ConsoleFormatter.color("  ★ You earned +" + pts + " Loyalty Points on this purchase!", ConsoleFormatter.BOLD + ConsoleFormatter.YELLOW));
            }
            System.out.println();
            input.pressEnterToContinue();
            return true;
        } else {
            ConsoleFormatter.printError("Payment processing failed. Please check payment details and retry.");
            input.pressEnterToContinue();
            return false;
        }
    }

    // -------------------------------------------------------------------------
    // Menu Browsing and Search
    // -------------------------------------------------------------------------

    public void displayAllMenuItems() {
        ConsoleFormatter.clearScreen();
        ConsoleFormatter.printBanner("OFFICIAL RESTAURANT MENU");
        List<MenuItem> all = menuService.getAllMenuItems();

        for (Category cat : Category.values()) {
            List<String[]> rows = new ArrayList<>();
            for (MenuItem item : all) {
                if (item.getCategory() == cat) {
                    String stockStr = item.isAvailable() ? item.getStock() + " units" : "OUT OF STOCK";
                    String priceStr = String.format("₱%.2f", item.calculatePrice());
                    rows.add(new String[]{
                            item.getId(),
                            item.getName(),
                            priceStr,
                            stockStr,
                            item.getSpecificDetails()
                    });
                }
            }
            if (!rows.isEmpty()) {
                System.out.println();
                System.out.println(ConsoleFormatter.color("  ● CATEGORY: " + cat.getDisplayName().toUpperCase() + " (" + rows.size() + " Items)", ConsoleFormatter.BOLD + ConsoleFormatter.YELLOW));
                String[] headers = {"ID", "Item Name", "Price", "Stock", "Special Details"};
                int[] widths = {6, 24, 11, 14, 20};
                ConsoleFormatter.printTable(headers, rows, widths);
            }
        }
    }

    private void handleSearchMenuFlow() {
        ConsoleFormatter.clearScreen();
        ConsoleFormatter.printBanner("SEARCH & FILTER MENU");
        ConsoleFormatter.printCard("CHOOSE FILTER CRITERIA",
                " [ 1 ] ──► Search by Keyword / Dish Name",
                " [ 2 ] ──► Filter by Product Category (Meals, Drinks, Desserts, Combos)",
                " [ 3 ] ──► Filter by Price Range (Min & Max Philippine Peso)",
                " [ 0 ] ──► Back to Dashboard");

        int choice = input.readInt("\n  Select filter method [0-3]: ", 0, 3);
        if (choice == 0) return;

        List<MenuItem> results;
        if (choice == 1) {
            String keyword = input.readNonEmptyString("  Enter search keyword: ");
            results = menuService.searchItems(keyword);
        } else if (choice == 2) {
            System.out.println("\n  Available Categories: [1] Meals, [2] Beverages, [3] Desserts, [4] Combos");
            int catChoice = input.readInt("  Choose category [1-4]: ", 1, 4);
            Category cat = Category.values()[catChoice - 1];
            results = menuService.searchItems(cat);
        } else {
            double min = input.readDouble("  Enter Minimum Price (₱): ", 0.0, 1000.0);
            double max = input.readDouble("  Enter Maximum Price (₱): ", min, 2000.0);
            results = menuService.searchItems(min, max);
        }

        ConsoleFormatter.clearScreen();
        ConsoleFormatter.printBanner(String.format("SEARCH RESULTS (%d ITEMS FOUND)", results.size()));

        if (results.isEmpty()) {
            ConsoleFormatter.printWarning("No matching dishes or beverages found for your search criteria.");
        } else {
            List<String[]> rows = new ArrayList<>();
            for (MenuItem item : results) {
                String stockStr = item.isAvailable() ? item.getStock() + " units" : "OUT OF STOCK";
                rows.add(new String[]{
                        item.getId(),
                        item.getName(),
                        item.getCategory().getDisplayName(),
                        String.format("₱%.2f", item.calculatePrice()),
                        stockStr,
                        item.getSpecificDetails()
                });
            }
            String[] headers = {"ID", "Item Name", "Category", "Price", "Stock", "Special Details"};
            int[] widths = {6, 22, 11, 10, 12, 14};
            ConsoleFormatter.printTable(headers, rows, widths);
        }
        System.out.println();
        input.pressEnterToContinue();
    }

    private void viewCustomerOrderHistory(Customer customer) {
        ConsoleFormatter.clearScreen();
        ConsoleFormatter.printBanner("ORDER HISTORY FOR: " + customer.getName());
        List<Order> orders = orderService.getOrdersByCustomer(customer.getId());
        if (orders.isEmpty()) {
            ConsoleFormatter.printWarning("You have not placed any orders yet.");
            input.pressEnterToContinue();
            return;
        }

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        List<String[]> rows = new ArrayList<>();
        for (Order o : orders) {
            rows.add(new String[]{
                    o.getId(),
                    o.getOrderType().getLabel(),
                    sdf.format(o.getCreatedAt()),
                    String.valueOf(o.getTotalItemCount()),
                    String.format("₱%.2f", o.getPayableAmount()),
                    o.getStatus().getDisplay()
            });
        }
        String[] headers = {"Order ID", "Type", "Date & Time", "Items", "Total Due", "Current Status"};
        int[] widths = {10, 10, 18, 7, 12, 18};
        ConsoleFormatter.printTable(headers, rows, widths);

        System.out.println();
        String inspectId = input.readString("  Enter Order ID to inspect receipt (or press Enter to return)", "");
        if (!inspectId.isEmpty()) {
            Optional<Order> opt = orderService.getOrderById(inspectId);
            if (opt.isPresent() && opt.get().getCustomer().getId().equals(customer.getId())) {
                Order target = opt.get();
                ConsoleFormatter.clearScreen();
                ConsoleFormatter.printReceiptSlip(target, null);
                ConsoleFormatter.printStatusStepper(target.getStatus().name());
            } else {
                ConsoleFormatter.printError("Order ID not found or unauthorized.");
            }
            input.pressEnterToContinue();
        }
    }
}
