package com.foodorder.ui;

import com.foodorder.model.menu.*;
import com.foodorder.model.order.Order;
import com.foodorder.model.order.OrderStatus;
import com.foodorder.model.order.OrderType;
import com.foodorder.model.user.Admin;
import com.foodorder.service.AuthService;
import com.foodorder.service.MenuService;
import com.foodorder.service.OrderService;
import com.foodorder.service.ReportService;
import com.foodorder.util.ConsoleFormatter;
import com.foodorder.util.InputValidator;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * =========================================================================
 * Handles terminal UI interactions for staff and restaurant administrators.
 * Displays styled cards, inventory tables, status steppers, and analytics.
 * =========================================================================
 */
public class AdminMenuHandler {

    private final MenuService menuService;
    private final OrderService orderService;
    private final ReportService reportService;
    private final AuthService authService;
    private final InputValidator input;

    public AdminMenuHandler(MenuService menuService,
                            OrderService orderService,
                            ReportService reportService,
                            AuthService authService,
                            InputValidator input) {
        this.menuService = menuService;
        this.orderService = orderService;
        this.reportService = reportService;
        this.authService = authService;
        this.input = input;
    }

    public void runAdminPortal() {
        if (!authenticateAdmin()) {
            return;
        }

        boolean exit = false;
        while (!exit) {
            ConsoleFormatter.clearScreen();
            Admin admin = (Admin) authService.getCurrentUser();
            ConsoleFormatter.printBanner("RESTAURANT MANAGEMENT PORTAL");
            ConsoleFormatter.printUserBadge(admin.getName(), admin.getRoleDescription(), 9999, "Full Kitchen & Inventory Control");
            System.out.println();

            ConsoleFormatter.printCard("ADMINISTRATOR CONTROL PANEL",
                    " [ 1 ] ──► Manage Food Products (Add, Price Update, Restock, Delete)",
                    " [ 2 ] ──► Live Order Processing & Dispatcher Pipeline",
                    " [ 3 ] ──► Financial Analytics & Sales Performance Report",
                    " [ 4 ] ──► View All Current Inventory Stock Levels",
                    " [ 0 ] ──► Secure Logout & Return to Main Gateway");

            int choice = input.readInt("\n  Select administrative action [0-4]: ", 0, 4);
            switch (choice) {
                case 1:
                    handleProductManagementMenu();
                    break;
                case 2:
                    handleOrderProcessingMenu();
                    break;
                case 3:
                    displayAnalyticsDashboard();
                    break;
                case 4:
                    displayInventoryTable();
                    System.out.println();
                    input.pressEnterToContinue();
                    break;
                case 0:
                    authService.logout();
                    ConsoleFormatter.printInfo("Logged out of administrator portal.");
                    exit = true;
                    break;
            }
        }
    }

    private boolean authenticateAdmin() {
        if (authService.isAdminLoggedIn()) {
            return true;
        }

        ConsoleFormatter.clearScreen();
        ConsoleFormatter.printBanner("ADMINISTRATOR CREDENTIAL CHECK");
        ConsoleFormatter.printCard("DEFAULT DEMO CREDENTIALS",
                "• Admin Identifier : almanza.mark.kirby (or almanza.mark.kirby@admin.com)",
                "• Admin Password   : admin123 (or PIN: 1234)");

        System.out.println();
        String identifier = input.readString("  Enter Admin Username/Email", "almanza.mark.kirby.admin");
        String pass = input.readNonEmptyString("  Enter Password / PIN: ");

        Optional<?> opt = authService.login(identifier, pass);
        if (opt.isPresent() && authService.isAdminLoggedIn()) {
            ConsoleFormatter.simulateProgress("Verifying administrative role & permissions...");
            ConsoleFormatter.printSuccess("Authentication successful! Welcome, " + authService.getCurrentUser().getName());
            input.pressEnterToContinue();
            return true;
        } else {
            ConsoleFormatter.printError("Invalid credentials or insufficient administrative privileges.");
            input.pressEnterToContinue();
            return false;
        }
    }

    // -------------------------------------------------------------------------
    // Product Management Menu
    // -------------------------------------------------------------------------

    private void handleProductManagementMenu() {
        boolean back = false;
        while (!back) {
            ConsoleFormatter.clearScreen();
            ConsoleFormatter.printBanner("FOOD PRODUCT MANAGEMENT");
            ConsoleFormatter.printCard("MENU CATALOG ACTIONS",
                    " [ 1 ] ──► Add New Meal Item (Entree/Main Dish)",
                    " [ 2 ] ──► Add New Beverage Item",
                    " [ 3 ] ──► Add New Dessert Item",
                    " [ 4 ] ──► Add New Value Combo Meal",
                    " [ 5 ] ──► Update Existing Product Price",
                    " [ 6 ] ──► Restock Product Inventory Units",
                    " [ 7 ] ──► Remove / Discontinue Product",
                    " [ 0 ] ──► Back to Admin Dashboard");

            int choice = input.readInt("\n  Select action [0-7]: ", 0, 7);
            switch (choice) {
                case 1:
                    addNewMealFlow();
                    break;
                case 2:
                    addNewBeverageFlow();
                    break;
                case 3:
                    addNewDessertFlow();
                    break;
                case 4:
                    addNewComboFlow();
                    break;
                case 5:
                    updatePriceFlow();
                    break;
                case 6:
                    restockFlow();
                    break;
                case 7:
                    removeProductFlow();
                    break;
                case 0:
                    back = true;
                    break;
            }
        }
    }

    private void addNewMealFlow() {
        ConsoleFormatter.clearScreen();
        ConsoleFormatter.printBanner("ADD NEW MEAL ITEM");
        String id = input.readNonEmptyString("  Enter Unique Item ID (e.g. M106): ").toUpperCase();
        String name = input.readNonEmptyString("  Enter Dish Name: ");
        String desc = input.readNonEmptyString("  Enter Description: ");
        double price = input.readDouble("  Enter Base Price: ₱", 1.0, 5000.0);
        int stock = input.readInt("  Enter Initial Stock: ", 1, 500);

        System.out.println("\n  Select Spice Level: [1] Non-Spicy, [2] Mild, [3] Medium, [4] Spicy, [5] Extra Hot");
        int spiceChoice = input.readInt("  Choice [1-5]: ", 1, 5);
        MealItem.SpiceLevel spice = MealItem.SpiceLevel.values()[spiceChoice - 1];

        boolean veg = input.readConfirmation("  Is this dish vegetarian? (y/n)");
        int prep = input.readInt("  Estimated preparation time (minutes): ", 1, 120);

        MealItem item = new MealItem(id, name, desc, price, stock, spice, veg, prep);
        try {
            ConsoleFormatter.simulateProgress("Saving new meal item to database...");
            menuService.addMenuItem(item);
            ConsoleFormatter.printSuccess("New Meal '" + name + "' added successfully!");
        } catch (Exception e) {
            ConsoleFormatter.printError(e.getMessage());
        }
        input.pressEnterToContinue();
    }

    private void addNewBeverageFlow() {
        ConsoleFormatter.clearScreen();
        ConsoleFormatter.printBanner("ADD NEW BEVERAGE ITEM");
        String id = input.readNonEmptyString("  Enter Unique Item ID (e.g. B205): ").toUpperCase();
        String name = input.readNonEmptyString("  Enter Drink Name: ");
        String desc = input.readNonEmptyString("  Enter Description: ");
        double price = input.readDouble("  Enter Base Regular Price: ₱", 1.0, 2000.0);
        int stock = input.readInt("  Enter Initial Stock: ", 1, 500);
        boolean hot = input.readConfirmation("  Is this typically served hot? (y/n)");

        BeverageItem item = new BeverageItem(id, name, desc, price, stock, Size.REGULAR, hot, 100);
        try {
            ConsoleFormatter.simulateProgress("Saving new beverage item to database...");
            menuService.addMenuItem(item);
            ConsoleFormatter.printSuccess("New Beverage '" + name + "' added successfully!");
        } catch (Exception e) {
            ConsoleFormatter.printError(e.getMessage());
        }
        input.pressEnterToContinue();
    }

    private void addNewDessertFlow() {
        ConsoleFormatter.clearScreen();
        ConsoleFormatter.printBanner("ADD NEW DESSERT ITEM");
        String id = input.readNonEmptyString("  Enter Unique Item ID (e.g. D304): ").toUpperCase();
        String name = input.readNonEmptyString("  Enter Dessert Name: ");
        String desc = input.readNonEmptyString("  Enter Description: ");
        double price = input.readDouble("  Enter Base Price: ₱", 1.0, 2000.0);
        int stock = input.readInt("  Enter Initial Stock: ", 1, 500);
        int cals = input.readInt("  Enter Calories (kcal): ", 10, 2000);
        boolean gf = input.readConfirmation("  Is this dessert Gluten-Free? (y/n)");
        boolean dairy = input.readConfirmation("  Does it contain Dairy? (y/n)");

        DessertItem item = new DessertItem(id, name, desc, price, stock, cals, gf, dairy);
        try {
            ConsoleFormatter.simulateProgress("Saving new dessert item to database...");
            menuService.addMenuItem(item);
            ConsoleFormatter.printSuccess("New Dessert '" + name + "' added successfully!");
        } catch (Exception e) {
            ConsoleFormatter.printError(e.getMessage());
        }
        input.pressEnterToContinue();
    }

    private void addNewComboFlow() {
        ConsoleFormatter.clearScreen();
        ConsoleFormatter.printBanner("ADD NEW VALUE COMBO MEAL");
        String id = input.readNonEmptyString("  Enter Combo ID (e.g. C403): ").toUpperCase();
        String name = input.readNonEmptyString("  Enter Combo Name: ");
        String desc = input.readNonEmptyString("  Enter Combo Description: ");
        double discPercent = input.readDouble("  Enter Bundle Discount (e.g. 0.15 for 15%): ", 0.05, 0.50);
        int stock = input.readInt("  Enter Available Combo Stock: ", 1, 200);

        ComboMeal combo = new ComboMeal(id, name, desc, discPercent, stock);

        System.out.println();
        displayInventoryTable();
        System.out.println("\n  Select products to bundle into this combo:");

        boolean adding = true;
        while (adding) {
            String itemId = input.readNonEmptyString("  Enter Menu ID to bundle (or 'done' to finish): ").toUpperCase();
            if (itemId.equals("DONE")) {
                if (combo.getIncludedItems().size() < 2) {
                    ConsoleFormatter.printWarning("A combo should bundle at least 2 items!");
                } else {
                    adding = false;
                }
            } else {
                Optional<MenuItem> opt = menuService.getItemById(itemId);
                if (opt.isPresent()) {
                    combo.addIncludedItem(opt.get());
                    ConsoleFormatter.printSuccess("Bundled: " + opt.get().getName());
                } else {
                    ConsoleFormatter.printError("Item not found.");
                }
            }
        }

        try {
            ConsoleFormatter.simulateProgress("Building and saving combo meal...");
            menuService.addMenuItem(combo);
            ConsoleFormatter.printSuccess(String.format("Combo '%s' created! Bundle price: ₱%.2f",
                    name, combo.calculatePrice()));
        } catch (Exception e) {
            ConsoleFormatter.printError(e.getMessage());
        }
        input.pressEnterToContinue();
    }

    private void updatePriceFlow() {
        displayInventoryTable();
        System.out.println();
        String id = input.readNonEmptyString("  Enter Item ID to update price (or '0' to back): ").toUpperCase();
        if (id.equals("0")) return;

        Optional<MenuItem> opt = menuService.getItemById(id);
        if (!opt.isPresent()) {
            ConsoleFormatter.printError("Item ID not found.");
            input.pressEnterToContinue();
            return;
        }

        MenuItem item = opt.get();
        System.out.printf("  Current Base Price for '%s' is ₱%.2f\n", item.getName(), item.getBasePrice());
        double newPrice = input.readDouble("  Enter New Base Price: ₱", 1.0, 10000.0);

        ConsoleFormatter.simulateProgress("Updating price in catalog & persistent database...");
        if (menuService.updatePrice(id, newPrice)) {
            ConsoleFormatter.printSuccess("Price updated successfully!");
        } else {
            ConsoleFormatter.printError("Failed to update price.");
        }
        input.pressEnterToContinue();
    }

    private void restockFlow() {
        displayInventoryTable();
        System.out.println();
        String id = input.readNonEmptyString("  Enter Item ID to restock (or '0' to back): ").toUpperCase();
        if (id.equals("0")) return;

        Optional<MenuItem> opt = menuService.getItemById(id);
        if (!opt.isPresent()) {
            ConsoleFormatter.printError("Item ID not found.");
            input.pressEnterToContinue();
            return;
        }

        MenuItem item = opt.get();
        System.out.printf("  Current Stock for '%s' is %d units.\n", item.getName(), item.getStock());
        int addUnits = input.readInt("  Enter number of units to add: ", 1, 1000);

        ConsoleFormatter.simulateProgress("Updating inventory stock in persistent database...");
        if (menuService.restockItem(id, addUnits)) {
            ConsoleFormatter.printSuccess(String.format("Restocked! New Stock: %d units.", item.getStock()));
        } else {
            ConsoleFormatter.printError("Failed to restock.");
        }
        input.pressEnterToContinue();
    }

    private void removeProductFlow() {
        displayInventoryTable();
        System.out.println();
        String id = input.readNonEmptyString("  Enter Item ID to discontinue (or '0' to back): ").toUpperCase();
        if (id.equals("0")) return;

        if (input.readConfirmation("  Confirm discontinuation of product ID " + id + "?")) {
            ConsoleFormatter.simulateProgress("Discontinuing item and updating catalog...");
            if (menuService.removeMenuItem(id)) {
                ConsoleFormatter.printSuccess("Product removed from active menu.");
            } else {
                ConsoleFormatter.printError("Item ID not found.");
            }
        }
        input.pressEnterToContinue();
    }

    // -------------------------------------------------------------------------
    // Order Processing Menu
    // -------------------------------------------------------------------------

    private void handleOrderProcessingMenu() {
        ConsoleFormatter.clearScreen();
        ConsoleFormatter.printBanner("ACTIVE RESTAURANT ORDERS");
        List<Order> orders = orderService.getAllOrders();

        if (orders.isEmpty()) {
            ConsoleFormatter.printWarning("No orders recorded in system.");
            input.pressEnterToContinue();
            return;
        }

        List<String[]> rows = new ArrayList<>();
        for (Order o : orders) {
            rows.add(new String[]{
                    o.getId(),
                    o.getOrderType().getLabel(),
                    o.getCustomer().getName(),
                    String.valueOf(o.getTotalItemCount()),
                    String.format("₱%.2f", o.getPayableAmount()),
                    o.getStatus().getDisplay()
            });
        }
        String[] headers = {"Order ID", "Type", "Customer", "Items", "Amount Due", "Current Status"};
        int[] widths = {10, 10, 20, 7, 12, 17};
        ConsoleFormatter.printTable(headers, rows, widths);

        System.out.println();
        ConsoleFormatter.printCard("ORDER MANAGEMENT ACTIONS",
                " [ 1 ] ──► Inspect Full Order Details & Invoice Breakdown",
                " [ 2 ] ──► Advance Order Lifecycle Status (Pipeline Dispatcher)",
                " [ 3 ] ──► Cancel & Void Order (Auto-Restocks Items)",
                " [ 0 ] ──► Back to Admin Menu");

        int choice = input.readInt("\n  Select action [0-3]: ", 0, 3);
        if (choice == 1) {
            String oid = input.readNonEmptyString("  Enter Order ID to view: ").toUpperCase();
            Optional<Order> opt = orderService.getOrderById(oid);
            if (opt.isPresent()) {
                Order order = opt.get();
                ConsoleFormatter.clearScreen();
                ConsoleFormatter.printReceiptSlip(order, null);
                ConsoleFormatter.printStatusStepper(order.getStatus().name());
            } else {
                ConsoleFormatter.printError("Order not found.");
            }
            input.pressEnterToContinue();
        } else if (choice == 2) {
            String oid = input.readNonEmptyString("  Enter Order ID to transition: ").toUpperCase();
            Optional<Order> opt = orderService.getOrderById(oid);
            if (!opt.isPresent()) {
                ConsoleFormatter.printError("Order not found.");
                input.pressEnterToContinue();
                return;
            }

            Order o = opt.get();
            ConsoleFormatter.clearScreen();
            ConsoleFormatter.printBanner("ORDER LIFECYCLE DISPATCHER - " + o.getId());
            ConsoleFormatter.printStatusStepper(o.getStatus().name());

            ConsoleFormatter.printCard("SELECT NEW LIFECYCLE STATE",
                    " [ 1 ] ──► ⏳ PENDING     (Awaiting kitchen confirmation)",
                    " [ 2 ] ──► 🍳 PREPARING   (Cooking & assembling in kitchen)",
                    " [ 3 ] ──► 🔔 READY       (Ready for dining table or pickup counter)",
                    " [ 4 ] ──► 🛵 DELIVERING  (Handed over to courier on route)",
                    " [ 5 ] ──► ✅ COMPLETED   (Customer successfully served / delivered)",
                    " [ 6 ] ──► ❌ CANCELLED   (Void order and release items)");

            int statChoice = input.readInt("\n  Choose status [1-6]: ", 1, 6);
            OrderStatus newStatus = OrderStatus.values()[statChoice - 1];

            try {
                ConsoleFormatter.simulateProgress("Updating order status in persistent database...");
                orderService.updateOrderStatus(oid, newStatus);
                ConsoleFormatter.printSuccess("Order " + oid + " transitioned to: " + newStatus.getDisplay());
                ConsoleFormatter.printStatusStepper(newStatus.name());
            } catch (Exception e) {
                ConsoleFormatter.printError("Transition failed: " + e.getMessage());
            }
            input.pressEnterToContinue();
        } else if (choice == 3) {
            String oid = input.readNonEmptyString("  Enter Order ID to cancel: ").toUpperCase();
            if (input.readConfirmation("  Confirm cancellation of Order " + oid + "? (Items will be restocked)")) {
                try {
                    ConsoleFormatter.simulateProgress("Voiding order and returning inventory to stock...");
                    orderService.cancelOrder(oid);
                    ConsoleFormatter.printSuccess("Order " + oid + " cancelled and restocked.");
                } catch (Exception e) {
                    ConsoleFormatter.printError(e.getMessage());
                }
            }
            input.pressEnterToContinue();
        }
    }

    public void displayInventoryTable() {
        ConsoleFormatter.clearScreen();
        ConsoleFormatter.printBanner("CURRENT INVENTORY & STOCK LEVELS");
        List<MenuItem> all = menuService.getAllMenuItems();
        List<String[]> rows = new ArrayList<>();
        for (MenuItem item : all) {
            String status = (item.getStock() == 0) ? "OUT OF STOCK" : (item.getStock() < 10 ? "LOW STOCK" : "IN STOCK");
            rows.add(new String[]{
                    item.getId(),
                    item.getName(),
                    item.getCategory().getDisplayName(),
                    String.format("₱%.2f", item.calculatePrice()),
                    item.getStock() + " units",
                    status
            });
        }
        String[] headers = {"ID", "Product Name", "Category", "Price", "Stock", "Status"};
        int[] widths = {6, 24, 11, 11, 11, 12};
        ConsoleFormatter.printTable(headers, rows, widths);
    }

    private void displayAnalyticsDashboard() {
        ConsoleFormatter.clearScreen();
        ConsoleFormatter.printBanner("MANAGEMENT & FINANCIAL ANALYTICS");
        ReportService.SalesAnalytics a = reportService.compileAnalytics();

        ConsoleFormatter.printCard("KEY SALES PERFORMANCE INDICATORS (KPIs)",
                String.format("• Total Orders Logged    : %-5d │ • Realized Revenue : ₱%,12.2f", a.totalOrders, a.totalRevenue),
                String.format("• Orders Completed       : %-5d │ • Average Ticket   : ₱%,12.2f", a.completedOrders, a.averageOrderValue),
                String.format("• Orders In-Progress     : %-5d │ • Cancelled Orders : %-5d", a.pendingOrders, a.cancelledOrders));

        System.out.println();
        System.out.println(ConsoleFormatter.color("  ● REVENUE BREAKDOWN BY ORDER CHANNEL", ConsoleFormatter.BOLD + ConsoleFormatter.YELLOW));
        List<String[]> channelRows = new ArrayList<>();
        for (OrderType type : OrderType.values()) {
            double rev = a.revenueByOrderType.getOrDefault(type, 0.0);
            double pct = (a.totalRevenue > 0) ? (rev / a.totalRevenue * 100.0) : 0.0;
            channelRows.add(new String[]{
                    type.getLabel(),
                    String.format("₱%,12.2f", rev),
                    String.format("%.1f%%", pct)
            });
        }
        ConsoleFormatter.printTable(new String[]{"Fulfillment Channel", "Gross Revenue", "Share of Revenue"}, channelRows, new int[]{32, 22, 21});

        System.out.println();
        System.out.println(ConsoleFormatter.color("  ● TOP 5 BEST-SELLING FOOD DISHES & BEVERAGES", ConsoleFormatter.BOLD + ConsoleFormatter.YELLOW));
        List<Map.Entry<String, Integer>> sorted = new ArrayList<>(a.itemSalesCount.entrySet());
        sorted.sort((e1, e2) -> e2.getValue().compareTo(e1.getValue()));

        List<String[]> topRows = new ArrayList<>();
        if (sorted.isEmpty()) {
            topRows.add(new String[]{"-", "No item sales recorded yet", "0 units"});
        } else {
            int rank = 1;
            for (Map.Entry<String, Integer> e : sorted) {
                if (rank > 5) break;
                topRows.add(new String[]{
                        "#" + rank++,
                        e.getKey(),
                        e.getValue() + " units sold"
                });
            }
        }
        ConsoleFormatter.printTable(new String[]{"Rank", "Product Name", "Sales Volume"}, topRows, new int[]{8, 44, 23});

        System.out.println();
        input.pressEnterToContinue();
    }
}
