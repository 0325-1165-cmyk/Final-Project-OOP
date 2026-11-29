package com.foodorder.util;

import com.foodorder.model.discount.SeniorCitizenDiscount;
import com.foodorder.model.discount.StudentDiscount;
import com.foodorder.model.menu.*;
import com.foodorder.model.order.*;
import com.foodorder.model.payment.CashPayment;
import com.foodorder.model.payment.EWalletPayment;
import com.foodorder.model.user.Admin;
import com.foodorder.model.user.Customer;
import com.foodorder.model.user.CustomerType;
import com.foodorder.repository.MenuItemRepository;
import com.foodorder.repository.OrderRepository;
import com.foodorder.repository.PaymentRepository;
import com.foodorder.repository.UserRepository;

/**
 * Initializes in-memory repositories with realistic sample seed data.
 */
public class DataInitializer {

    public static void initializeData(MenuItemRepository menuRepo,
                                      UserRepository userRepo,
                                      OrderRepository orderRepo,
                                      PaymentRepository paymentRepo) {

        // 1. Seed Menu Items - Meals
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

        // 2. Seed Menu Items - Beverages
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

        // 3. Seed Menu Items - Desserts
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

        // 4. Seed Value Combos (Composite Pattern demonstrating Composition & Polymorphism)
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

        // 5. Seed Users
        Admin admin = new Admin("ADM-001", "Admin Shiro", "admin@restaurant.com", "EMP-777", "IT & Operations", "1234");
        userRepo.save(admin);

        Customer studentCust = new Customer("CUST-101", "Juan Dela Cruz", "juan@lspu.edu.ph", "0917-123-4567", CustomerType.STUDENT, 120);
        Customer seniorCust = new Customer("CUST-102", "Maria Santos", "maria@gmail.com", "0918-987-6543", CustomerType.SENIOR_PWD, 250);
        Customer regularCust = new Customer("CUST-103", "Pedro Penduko", "pedro@yahoo.com", "0920-555-1234", CustomerType.REGULAR, 80);

        userRepo.save(studentCust);
        userRepo.save(seniorCust);
        userRepo.save(regularCust);

        // 6. Seed Sample Initial Orders & Payments to populate reports
        // Sample 1: Completed Dine-in Order
        DineInOrder sampleOrder1 = new DineInOrder("ORD-1001", studentCust, 4);
        sampleOrder1.addItem(burger, 2, "Extra cheese on one");
        sampleOrder1.addItem(milkTea, 2);
        sampleOrder1.setDiscount(new StudentDiscount("LSPU-2026-001", "LSPU Sta. Cruz"));
        sampleOrder1.updateStatus(OrderStatus.COMPLETED);
        orderRepo.save(sampleOrder1);

        CashPayment payment1 = new CashPayment("PAY-5001", sampleOrder1.getId(), sampleOrder1.getPayableAmount(), 1000.00);
        payment1.processPayment();
        paymentRepo.save(payment1);

        // Sample 2: Completed Delivery Order
        DeliveryOrder sampleOrder2 = new DeliveryOrder("ORD-1002", seniorCust,
                "Brgy. Bubukal, Santa Cruz, Laguna", 3.5, "0918-987-6543");
        sampleOrder2.addItem(steak, 1, "Medium rare please");
        sampleOrder2.addItem(matcha, 1);
        sampleOrder2.addItem(cheesecake, 1);
        sampleOrder2.setDiscount(new SeniorCitizenDiscount("OSCA-LAGUNA-8821", "Maria Santos"));
        sampleOrder2.updateStatus(OrderStatus.COMPLETED);
        orderRepo.save(sampleOrder2);

        EWalletPayment payment2 = new EWalletPayment("PAY-5002", sampleOrder2.getId(), sampleOrder2.getPayableAmount(),
                "GCash", "09189876543");
        payment2.processPayment();
        paymentRepo.save(payment2);

        // Sample 3: Active Takeout Order
        TakeOutOrder sampleOrder3 = new TakeOutOrder("ORD-1003", regularCust);
        sampleOrder3.addItem(feastCombo, 1);
        sampleOrder3.updateStatus(OrderStatus.PREPARING);
        orderRepo.save(sampleOrder3);

        CashPayment payment3 = new CashPayment("PAY-5003", sampleOrder3.getId(), sampleOrder3.getPayableAmount(), 600.00);
        payment3.processPayment();
        paymentRepo.save(payment3);
    }
}
