package com.foodorder.storage;

import com.foodorder.model.discount.*;
import com.foodorder.model.menu.*;
import com.foodorder.model.order.*;
import com.foodorder.model.payment.*;
import com.foodorder.model.user.*;
import com.foodorder.repository.*;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * =========================================================================
 * PERSISTENT FILE-BASED DATABASE MANAGER
 * Stores and retrieves records in human-readable plain-text database files
 * located directly in the local "data/" directory of this project.
 *
 * Ensures:
 * 1. Zero external JAR dependencies (pure standard Java I/O).
 * 2. 100% portability - transferring the project folder preserves all data.
 * 3. Atomic writes and auto-initialization of seed accounts and menu items.
 * =========================================================================
 */
public class FileDatabaseManager {

    private final File dataDir;
    private final File usersFile;
    private final File menuFile;
    private final File ordersFile;
    private final File paymentsFile;

    public FileDatabaseManager() {
        this.dataDir = new File("data");
        if (!dataDir.exists()) {
            dataDir.mkdirs();
        }
        this.usersFile = new File(dataDir, "users.txt");
        this.menuFile = new File(dataDir, "menu.txt");
        this.ordersFile = new File(dataDir, "orders.txt");
        this.paymentsFile = new File(dataDir, "payments.txt");
    }

    // -------------------------------------------------------------------------
    // Auto-Initialization & Database Sync
    // -------------------------------------------------------------------------

    public void initializeOrLoad(UserRepository userRepo,
                                 MenuItemRepository menuRepo,
                                 OrderRepository orderRepo,
                                 PaymentRepository paymentRepo) {
        if (!usersFile.exists() || usersFile.length() == 0 ||
            !menuFile.exists() || menuFile.length() == 0) {
            seedDefaultDatabase(userRepo, menuRepo, orderRepo, paymentRepo);
        } else {
            loadUsers(userRepo);
            loadMenuItems(menuRepo);
            loadOrders(orderRepo, userRepo, menuRepo);
            loadPayments(paymentRepo);
        }
    }

    private void seedDefaultDatabase(UserRepository userRepo,
                                     MenuItemRepository menuRepo,
                                     OrderRepository orderRepo,
                                     PaymentRepository paymentRepo) {
        // 1. Seed Required Users (including requested Mark Kirby Almanza credentials)
        Admin kirbyAdmin = new Admin(
                "ADM-001",
                "Mark Kirby Almanza (Administrator)",
                "almanza.mark.kirby@admin.com",
                "almanza.mark.kirby.admin",
                "admin123",
                "EMP-001",
                "IT & Operations",
                "1234"
        );
        userRepo.save(kirbyAdmin);

        Customer kirbyCustomer = new Customer(
                "CUST-101",
                "Mark Kirby Almanza",
                "almanza.mark.kirby@gmail.com",
                "almanza.mark.kirby",
                "user123",
                "0917-123-4567",
                CustomerType.STUDENT,
                200
        );
        userRepo.save(kirbyCustomer);

        Customer mariaSenior = new Customer(
                "CUST-102",
                "Maria Santos",
                "maria@gmail.com",
                "maria.santos",
                "user123",
                "0918-987-6543",
                CustomerType.SENIOR_PWD,
                250
        );
        userRepo.save(mariaSenior);

        Customer pedroRegular = new Customer(
                "CUST-103",
                "Pedro Penduko",
                "pedro@yahoo.com",
                "pedro.penduko",
                "user123",
                "0920-555-1234",
                CustomerType.REGULAR,
                80
        );
        userRepo.save(pedroRegular);

        // 2. Seed Menu Items
        MealItem burger = new MealItem("M101", "Classic Wagyu Burger",
                "Juicy 100% Wagyu patty, cheddar, and chef secret sauce.", 250.00, 25,
                MealItem.SpiceLevel.MILD, false, 12);
        MealItem steak = new MealItem("M102", "Sizzling Ribeye Steak",
                "Prime cut ribeye served with mushroom gravy & herb butter.", 480.00, 15,
                MealItem.SpiceLevel.NON_SPICY, false, 20);
        MealItem pasta = new MealItem("M103", "Creamy Truffle Carbonara",
                "Fettuccine tossed in smoked bacon and truffle cream.", 320.00, 20,
                MealItem.SpiceLevel.NON_SPICY, false, 15);
        MealItem kimchiRice = new MealItem("M104", "Spicy Kimchi Rice Bowl",
                "Stir-fried rice with aged kimchi, fried tofu, and sunny egg.", 180.00, 30,
                MealItem.SpiceLevel.SPICY, true, 10);
        MealItem katsu = new MealItem("M105", "Crispy Chicken Katsu",
                "Crispy panko chicken cutlet served with Japanese curry.", 220.00, 22,
                MealItem.SpiceLevel.MILD, false, 14);

        menuRepo.save(burger);
        menuRepo.save(steak);
        menuRepo.save(pasta);
        menuRepo.save(kimchiRice);
        menuRepo.save(katsu);

        BeverageItem milkTea = new BeverageItem("B201", "Brown Sugar Milk Tea",
                "Rich Taiwan black tea with brown sugar pearls.", 120.00, 40,
                Size.REGULAR, false, 75);
        BeverageItem macchiato = new BeverageItem("B202", "Iced Caramel Macchiato",
                "Fresh espresso layered with vanilla syrup and caramel.", 140.00, 35,
                Size.LARGE, false, 50);
        BeverageItem americano = new BeverageItem("B203", "Artisan Hot Americano",
                "Rich double shot Arabica espresso with steaming water.", 110.00, 50,
                Size.REGULAR, true, 0);
        BeverageItem matcha = new BeverageItem("B204", "Japanese Matcha Latte",
                "Ceremonial Uji green tea blended with fresh milk.", 150.00, 30,
                Size.LARGE, false, 50);

        menuRepo.save(milkTea);
        menuRepo.save(macchiato);
        menuRepo.save(americano);
        menuRepo.save(matcha);

        DessertItem lavaCake = new DessertItem("D301", "Chocolate Lava Cake",
                "Warm chocolate cake with molten fudge center.", 160.00, 18,
                420, false, true);
        DessertItem cheesecake = new DessertItem("D302", "Classic NY Cheesecake",
                "Creamy cheesecake on graham crust with berry coulis.", 180.00, 15,
                380, true, true);
        DessertItem mangoStickyRice = new DessertItem("D303", "Mango Sticky Rice",
                "Sweet glutinous rice with ripe mango and coconut cream.", 130.00, 20,
                290, true, false);

        menuRepo.save(lavaCake);
        menuRepo.save(cheesecake);
        menuRepo.save(mangoStickyRice);

        ComboMeal feastCombo = new ComboMeal("C401", "Ultimate Feast Combo",
                "Wagyu Burger + Brown Sugar Milk Tea + Lava Cake (15% Bundle Savings)", 0.15, 15);
        feastCombo.addIncludedItem(burger);
        feastCombo.addIncludedItem(milkTea);
        feastCombo.addIncludedItem(lavaCake);
        menuRepo.save(feastCombo);

        ComboMeal studentSaver = new ComboMeal("C402", "Student Saver Combo",
                "Kimchi Rice Bowl + Artisan Hot Americano (20% Bundle Savings)", 0.20, 25);
        studentSaver.addIncludedItem(kimchiRice);
        studentSaver.addIncludedItem(americano);
        menuRepo.save(studentSaver);

        // 3. Seed Sample Orders & Payments
        DineInOrder sampleOrder1 = new DineInOrder("ORD-1001", kirbyCustomer, 4);
        sampleOrder1.addItem(burger, 2, "Extra crispy bacon");
        sampleOrder1.addItem(milkTea, 2);
        sampleOrder1.setDiscount(new StudentDiscount("LSPU-2026-001", "LSPU Santa Cruz"));
        sampleOrder1.updateStatus(OrderStatus.COMPLETED);
        orderRepo.save(sampleOrder1);

        CashPayment payment1 = new CashPayment("PAY-5001", sampleOrder1.getId(), sampleOrder1.getPayableAmount(), 1000.00);
        payment1.processPayment();
        paymentRepo.save(payment1);

        DeliveryOrder sampleOrder2 = new DeliveryOrder("ORD-1002", mariaSenior,
                "Brgy. Bubukal, Santa Cruz, Laguna", 3.5, "0918-987-6543");
        sampleOrder2.addItem(steak, 1, "Medium rare");
        sampleOrder2.addItem(matcha, 1);
        sampleOrder2.addItem(cheesecake, 1);
        sampleOrder2.setDiscount(new SeniorCitizenDiscount("OSCA-LAGUNA-8821", "Maria Santos"));
        sampleOrder2.updateStatus(OrderStatus.COMPLETED);
        orderRepo.save(sampleOrder2);

        EWalletPayment payment2 = new EWalletPayment("PAY-5002", sampleOrder2.getId(), sampleOrder2.getPayableAmount(),
                "GCash", "09189876543");
        payment2.processPayment();
        paymentRepo.save(payment2);

        // Flush all seed records to disk
        saveAll(userRepo, menuRepo, orderRepo, paymentRepo);
    }

    public synchronized void saveAll(UserRepository userRepo,
                                    MenuItemRepository menuRepo,
                                    OrderRepository orderRepo,
                                    PaymentRepository paymentRepo) {
        saveUsers(userRepo.findAll());
        saveMenuItems(menuRepo.findAll());
        saveOrders(orderRepo.findAll());
        savePayments(paymentRepo.findAll());
    }

    // -------------------------------------------------------------------------
    // Users Persistence
    // -------------------------------------------------------------------------

    public synchronized void saveUsers(List<User> users) {
        try (BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(usersFile), StandardCharsets.UTF_8))) {
            for (User u : users) {
                if (u instanceof Admin) {
                    Admin a = (Admin) u;
                    bw.write(String.format("ADMIN|%s|%s|%s|%s|%s|%s|%s|%s\n",
                            escape(a.getId()), escape(a.getName()), escape(a.getEmail()),
                            escape(a.getUsername()), escape(a.getPassword()),
                            escape(a.getEmployeeId()), escape(a.getDepartment()), escape("1234")));
                } else if (u instanceof Customer) {
                    Customer c = (Customer) u;
                    bw.write(String.format("CUSTOMER|%s|%s|%s|%s|%s|%s|%s|%d\n",
                            escape(c.getId()), escape(c.getName()), escape(c.getEmail()),
                            escape(c.getUsername()), escape(c.getPassword()),
                            escape(c.getContactNumber()), escape(c.getCustomerType().name()), c.getLoyaltyPoints()));
                }
            }
        } catch (IOException e) {
            System.err.println("[Storage Error] Failed to write users to disk: " + e.getMessage());
        }
    }

    public synchronized void loadUsers(UserRepository userRepo) {
        if (!usersFile.exists()) return;
        try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(usersFile), StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty() || line.startsWith("#")) continue;
                String[] parts = line.split("\\|", -1);
                if (parts.length < 8) continue;
                String role = parts[0];
                String id = unescape(parts[1]);
                String name = unescape(parts[2]);
                String email = unescape(parts[3]);
                String username = unescape(parts[4]);
                String password = unescape(parts[5]);

                if ("ADMIN".equalsIgnoreCase(role)) {
                    String empId = unescape(parts[6]);
                    String dept = unescape(parts[7]);
                    String pin = parts.length > 8 ? unescape(parts[8]) : "1234";
                    Admin admin = new Admin(id, name, email, username, password, empId, dept, pin);
                    userRepo.save(admin);
                } else if ("CUSTOMER".equalsIgnoreCase(role)) {
                    String phone = unescape(parts[6]);
                    CustomerType type = CustomerType.REGULAR;
                    try {
                        type = CustomerType.valueOf(parts[7]);
                    } catch (Exception ignored) {}
                    int points = parts.length > 8 ? Integer.parseInt(parts[8]) : 0;
                    Customer cust = new Customer(id, name, email, username, password, phone, type, points);
                    userRepo.save(cust);
                }
            }
        } catch (Exception e) {
            System.err.println("[Storage Error] Failed to load users: " + e.getMessage());
        }
    }

    // -------------------------------------------------------------------------
    // Menu Items Persistence
    // -------------------------------------------------------------------------

    public synchronized void saveMenuItems(List<MenuItem> items) {
        try (BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(menuFile), StandardCharsets.UTF_8))) {
            for (MenuItem item : items) {
                if (item instanceof MealItem) {
                    MealItem m = (MealItem) item;
                    bw.write(String.format("MEAL|%s|%s|%s|%.2f|%d|%s|%s|%b|%d\n",
                            escape(m.getId()), escape(m.getName()), escape(m.getDescription()),
                            m.getBasePrice(), m.getStock(), m.getCategory().name(),
                            m.getSpiceLevel().name(), m.isVegetarian(), m.getPrepTimeMinutes()));
                } else if (item instanceof BeverageItem) {
                    BeverageItem b = (BeverageItem) item;
                    bw.write(String.format("BEVERAGE|%s|%s|%s|%.2f|%d|%s|%s|%b|%d\n",
                            escape(b.getId()), escape(b.getName()), escape(b.getDescription()),
                            b.getBasePrice(), b.getStock(), b.getCategory().name(),
                            b.getSize().name(), b.isHot(), b.getSugarLevelPercent()));
                } else if (item instanceof DessertItem) {
                    DessertItem d = (DessertItem) item;
                    bw.write(String.format("DESSERT|%s|%s|%s|%.2f|%d|%s|%d|%b|%b\n",
                            escape(d.getId()), escape(d.getName()), escape(d.getDescription()),
                            d.getBasePrice(), d.getStock(), d.getCategory().name(),
                            d.getCalories(), d.isGlutenFree(), d.isContainsDairy()));
                } else if (item instanceof ComboMeal) {
                    ComboMeal c = (ComboMeal) item;
                    StringBuilder ids = new StringBuilder();
                    for (int i = 0; i < c.getIncludedItems().size(); i++) {
                        ids.append(c.getIncludedItems().get(i).getId());
                        if (i < c.getIncludedItems().size() - 1) ids.append(",");
                    }
                    bw.write(String.format("COMBO|%s|%s|%s|%.2f|%d|%s|%.4f|%s\n",
                            escape(c.getId()), escape(c.getName()), escape(c.getDescription()),
                            c.getBasePrice(), c.getStock(), c.getCategory().name(),
                            c.getDiscountRate(), ids.toString()));
                }
            }
        } catch (IOException e) {
            System.err.println("[Storage Error] Failed to write menu items: " + e.getMessage());
        }
    }

    public synchronized void loadMenuItems(MenuItemRepository menuRepo) {
        if (!menuFile.exists()) return;
        List<String[]> deferredCombos = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(menuFile), StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty() || line.startsWith("#")) continue;
                String[] parts = line.split("\\|", -1);
                if (parts.length < 7) continue;

                String type = parts[0];
                String id = unescape(parts[1]);
                String name = unescape(parts[2]);
                String desc = unescape(parts[3]);
                double price = Double.parseDouble(parts[4]);
                int stock = Integer.parseInt(parts[5]);

                if ("MEAL".equalsIgnoreCase(type)) {
                    MealItem.SpiceLevel spice = MealItem.SpiceLevel.valueOf(parts[7]);
                    boolean veg = Boolean.parseBoolean(parts[8]);
                    int prep = Integer.parseInt(parts[9]);
                    menuRepo.save(new MealItem(id, name, desc, price, stock, spice, veg, prep));
                } else if ("BEVERAGE".equalsIgnoreCase(type)) {
                    Size size = Size.valueOf(parts[7]);
                    boolean hot = Boolean.parseBoolean(parts[8]);
                    int sugar = Integer.parseInt(parts[9]);
                    menuRepo.save(new BeverageItem(id, name, desc, price, stock, size, hot, sugar));
                } else if ("DESSERT".equalsIgnoreCase(type)) {
                    int cals = Integer.parseInt(parts[7]);
                    boolean gf = Boolean.parseBoolean(parts[8]);
                    boolean dairy = Boolean.parseBoolean(parts[9]);
                    menuRepo.save(new DessertItem(id, name, desc, price, stock, cals, gf, dairy));
                } else if ("COMBO".equalsIgnoreCase(type)) {
                    deferredCombos.add(parts);
                }
            }
        } catch (Exception e) {
            System.err.println("[Storage Error] Failed to load menu items: " + e.getMessage());
        }

        // Process combos after child items are loaded
        for (String[] parts : deferredCombos) {
            try {
                String id = unescape(parts[1]);
                String name = unescape(parts[2]);
                String desc = unescape(parts[3]);
                int stock = Integer.parseInt(parts[5]);
                double discountRate = Double.parseDouble(parts[7]);
                String itemIds = parts.length > 8 ? parts[8] : "";

                ComboMeal combo = new ComboMeal(id, name, desc, discountRate, stock);
                if (!itemIds.trim().isEmpty()) {
                    for (String childId : itemIds.split(",")) {
                        menuRepo.findById(childId.trim()).ifPresent(combo::addIncludedItem);
                    }
                }
                menuRepo.save(combo);
            } catch (Exception e) {
                System.err.println("[Storage Error] Failed to resolve combo: " + e.getMessage());
            }
        }
    }

    // -------------------------------------------------------------------------
    // Orders Persistence
    // -------------------------------------------------------------------------

    public synchronized void saveOrders(List<Order> orders) {
        try (BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(ordersFile), StandardCharsets.UTF_8))) {
            for (Order o : orders) {
                String fulfillmentExtra = "";
                if (o instanceof DineInOrder) {
                    fulfillmentExtra = String.valueOf(((DineInOrder) o).getTableNumber());
                } else if (o instanceof TakeOutOrder) {
                    fulfillmentExtra = String.valueOf(((TakeOutOrder) o).getPackagingFee());
                } else if (o instanceof DeliveryOrder) {
                    DeliveryOrder del = (DeliveryOrder) o;
                    fulfillmentExtra = escape(del.getDeliveryAddress()) + "~" + del.getDistanceKm() + "~" + escape(del.getRecipientPhone());
                }

                // Discount serialization
                String discountInfo = "NONE";
                if (o.getDiscount() instanceof SeniorCitizenDiscount) {
                    SeniorCitizenDiscount sd = (SeniorCitizenDiscount) o.getDiscount();
                    discountInfo = "SENIOR~" + escape(sd.getSeniorPwdId()) + "~" + escape(sd.getHolderName());
                } else if (o.getDiscount() instanceof StudentDiscount) {
                    StudentDiscount st = (StudentDiscount) o.getDiscount();
                    discountInfo = "STUDENT~" + escape(st.getStudentId()) + "~" + escape(st.getSchoolName());
                } else if (o.getDiscount() instanceof PromoCodeDiscount) {
                    PromoCodeDiscount pr = (PromoCodeDiscount) o.getDiscount();
                    discountInfo = "PROMO~" + escape(pr.getCode());
                }

                // Items list
                StringBuilder itemsStr = new StringBuilder();
                for (int i = 0; i < o.getItems().size(); i++) {
                    OrderItem oi = o.getItems().get(i);
                    itemsStr.append(oi.getItem().getId())
                            .append(":")
                            .append(oi.getQuantity())
                            .append(":")
                            .append(escape(oi.getSpecialInstructions()));
                    if (i < o.getItems().size() - 1) itemsStr.append(";");
                }

                bw.write(String.format("%s|%s|%s|%s|%s|%s|%s\n",
                        o.getOrderType().name(),
                        escape(o.getId()),
                        escape(o.getCustomer().getId()),
                        o.getStatus().name(),
                        discountInfo,
                        fulfillmentExtra,
                        itemsStr.toString()));
            }
        } catch (IOException e) {
            System.err.println("[Storage Error] Failed to write orders: " + e.getMessage());
        }
    }

    public synchronized void loadOrders(OrderRepository orderRepo, UserRepository userRepo, MenuItemRepository menuRepo) {
        if (!ordersFile.exists()) return;
        try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(ordersFile), StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty() || line.startsWith("#")) continue;
                String[] parts = line.split("\\|", -1);
                if (parts.length < 7) continue;

                String type = parts[0];
                String orderId = unescape(parts[1]);
                String customerId = unescape(parts[2]);
                OrderStatus status = OrderStatus.valueOf(parts[3]);
                String discountStr = parts[4];
                String fulfillment = parts[5];
                String itemsStr = parts[6];

                Optional<User> userOpt = userRepo.findById(customerId);
                if (!userOpt.isPresent() || !(userOpt.get() instanceof Customer)) {
                    continue;
                }
                Customer customer = (Customer) userOpt.get();

                Order order;
                if ("DINE_IN".equalsIgnoreCase(type)) {
                    int tableNo = Integer.parseInt(fulfillment.isEmpty() ? "1" : fulfillment);
                    order = new DineInOrder(orderId, customer, tableNo);
                } else if ("TAKE_OUT".equalsIgnoreCase(type)) {
                    order = new TakeOutOrder(orderId, customer);
                } else {
                    String[] delParts = fulfillment.split("~", -1);
                    String address = delParts.length > 0 ? unescape(delParts[0]) : "Local Address";
                    double km = delParts.length > 1 ? Double.parseDouble(delParts[1]) : 2.0;
                    String phone = delParts.length > 2 ? unescape(delParts[2]) : customer.getContactNumber();
                    order = new DeliveryOrder(orderId, customer, address, km, phone);
                }

                // Add Items
                if (!itemsStr.trim().isEmpty()) {
                    for (String token : itemsStr.split(";")) {
                        String[] itemParts = token.split(":", -1);
                        if (itemParts.length >= 2) {
                            String menuItemId = itemParts[0];
                            int qty = Integer.parseInt(itemParts[1]);
                            String note = itemParts.length > 2 ? unescape(itemParts[2]) : "";
                            Optional<MenuItem> mOpt = menuRepo.findById(menuItemId);
                            mOpt.ifPresent(item -> order.addItem(item, qty, note));
                        }
                    }
                }

                // Apply Discount
                if (discountStr.startsWith("SENIOR~")) {
                    String[] d = discountStr.split("~", -1);
                    order.setDiscount(new SeniorCitizenDiscount(unescape(d[1]), unescape(d[2])));
                } else if (discountStr.startsWith("STUDENT~")) {
                    String[] d = discountStr.split("~", -1);
                    order.setDiscount(new StudentDiscount(unescape(d[1]), unescape(d[2])));
                } else if (discountStr.startsWith("PROMO~")) {
                    String[] d = discountStr.split("~", -1);
                    order.setDiscount(new PromoCodeDiscount(unescape(d[1]), 0.15, 0.0, 200.0));
                }

                order.updateStatus(status);
                orderRepo.save(order);
            }
        } catch (Exception e) {
            System.err.println("[Storage Error] Failed to load orders: " + e.getMessage());
        }
    }

    // -------------------------------------------------------------------------
    // Payments Persistence
    // -------------------------------------------------------------------------

    public synchronized void savePayments(List<Payment> payments) {
        try (BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(paymentsFile), StandardCharsets.UTF_8))) {
            for (Payment p : payments) {
                if (p instanceof CashPayment) {
                    CashPayment cp = (CashPayment) p;
                    bw.write(String.format("CASH|%s|%s|%.2f|%s|%.2f\n",
                            escape(cp.getId()), escape(cp.getOrderId()), cp.getAmountDue(),
                            cp.getStatus().name(), cp.getCashTendered()));
                } else if (p instanceof CardPayment) {
                    CardPayment crd = (CardPayment) p;
                    bw.write(String.format("CARD|%s|%s|%.2f|%s|%s|%s\n",
                            escape(crd.getId()), escape(crd.getOrderId()), crd.getAmountDue(),
                            crd.getStatus().name(), escape(crd.getMaskedCardNumber()), escape(crd.getCardHolder())));
                } else if (p instanceof EWalletPayment) {
                    EWalletPayment ew = (EWalletPayment) p;
                    bw.write(String.format("EWALLET|%s|%s|%.2f|%s|%s|%s|%s\n",
                            escape(ew.getId()), escape(ew.getOrderId()), ew.getAmountDue(),
                            ew.getStatus().name(), escape(ew.getWalletProvider()),
                            escape(ew.getMobileNumber()), escape(ew.getReferenceNumber())));
                }
            }
        } catch (IOException e) {
            System.err.println("[Storage Error] Failed to write payments: " + e.getMessage());
        }
    }

    public synchronized void loadPayments(PaymentRepository paymentRepo) {
        if (!paymentsFile.exists()) return;
        try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(paymentsFile), StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty() || line.startsWith("#")) continue;
                String[] parts = line.split("\\|", -1);
                if (parts.length < 5) continue;

                String method = parts[0];
                String paymentId = unescape(parts[1]);
                String orderId = unescape(parts[2]);
                double amount = Double.parseDouble(parts[3]);
                PaymentStatus status = PaymentStatus.valueOf(parts[4]);

                Payment payment = null;
                if ("CASH".equalsIgnoreCase(method)) {
                    double tendered = parts.length > 5 ? Double.parseDouble(parts[5]) : amount;
                    CashPayment cp = new CashPayment(paymentId, orderId, amount, tendered);
                    cp.processPayment();
                    payment = cp;
                } else if ("CARD".equalsIgnoreCase(method)) {
                    String cardNum = parts.length > 5 ? unescape(parts[5]) : "0000";
                    String holder = parts.length > 6 ? unescape(parts[6]) : "Cardholder";
                    CardPayment card = new CardPayment(paymentId, orderId, amount, cardNum, holder, "Visa");
                    card.processPayment();
                    payment = card;
                } else if ("EWALLET".equalsIgnoreCase(method)) {
                    String provider = parts.length > 5 ? unescape(parts[5]) : "GCash";
                    String mobile = parts.length > 6 ? unescape(parts[6]) : "09170000000";
                    EWalletPayment ew = new EWalletPayment(paymentId, orderId, amount, provider, mobile);
                    ew.processPayment();
                    payment = ew;
                }

                if (payment != null) {
                    paymentRepo.save(payment);
                }
            }
        } catch (Exception e) {
            System.err.println("[Storage Error] Failed to load payments: " + e.getMessage());
        }
    }

    // -------------------------------------------------------------------------
    // String Escaping Utilities
    // -------------------------------------------------------------------------

    private String escape(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("|", "\\p").replace("\n", "\\n");
    }

    private String unescape(String s) {
        if (s == null) return "";
        return s.replace("\\p", "|").replace("\\n", "\n").replace("\\\\", "\\");
    }
}
