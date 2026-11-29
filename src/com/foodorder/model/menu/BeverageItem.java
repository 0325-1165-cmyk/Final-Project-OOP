package com.foodorder.model.menu;

/**
 * =========================================================================
 * OOP PILLARS DEMONSTRATED:
 * 1. INHERITANCE:
 *    - Extends `MenuItem` to inherit core food properties.
 * 2. POLYMORPHISM:
 *    - Overrides `calculatePrice()`: dynamic price scaling based on cup size!
 *    - Overrides `getItemType()` and `getSpecificDetails()`.
 * 3. ENCAPSULATION:
 *    - Private attributes (size, isHot, sugarLevelPercent).
 *    - Validation on sugar level range [0, 100].
 * =========================================================================
 */
public class BeverageItem extends MenuItem {

    private Size size;
    private boolean isHot;
    private int sugarLevelPercent;

    /**
     * Fully-parameterized constructor.
     */
    public BeverageItem(String id, String name, String description, double basePrice, int stock,
                        Size size, boolean isHot, int sugarLevelPercent) {
        super(id, name, description, basePrice, stock, Category.BEVERAGE);
        this.size = (size != null) ? size : Size.REGULAR;
        this.isHot = isHot;
        setSugarLevelPercent(sugarLevelPercent);
    }

    /**
     * Overloaded constructor for customized size, temperature, and sweetness with default description.
     * Demonstrates Compile-Time Polymorphism.
     */
    public BeverageItem(String id, String name, double basePrice, int stock,
                        Size size, boolean isHot, int sugarLevelPercent) {
        this(id, name, "Refreshing beverage served iced or hot.", basePrice, stock, size, isHot, sugarLevelPercent);
    }

    /**
     * Overloaded constructor for standard cold regular drink with normal sugar.
     * Demonstrates Compile-Time Polymorphism.
     */
    public BeverageItem(String id, String name, double basePrice, int stock) {
        this(id, name, "Refreshing beverage served iced or hot.", basePrice, stock, Size.REGULAR, false, 100);
    }

    // -------------------------------------------------------------------------
    // Polymorphic Method Implementations (Runtime Polymorphism)
    // -------------------------------------------------------------------------

    /**
     * Polymorphic price calculation:
     * Regular: 1.00x basePrice, Large: 1.25x basePrice, Jumbo: 1.50x basePrice.
     */
    @Override
    public double calculatePrice() {
        return getBasePrice() * size.getPriceMultiplier();
    }

    @Override
    public String getItemType() {
        return "Beverage";
    }

    @Override
    public String getSpecificDetails() {
        return String.format("Size: %-7s | Temp: %-4s | Sugar: %d%%",
                size.name(),
                (isHot ? "Hot ☕" : "Cold 🧊"),
                sugarLevelPercent);
    }

    // -------------------------------------------------------------------------
    // Getters and Setters (ENCAPSULATION)
    // -------------------------------------------------------------------------

    public Size getSize() {
        return size;
    }

    public void setSize(Size size) {
        if (size == null) {
            throw new IllegalArgumentException("Size cannot be null.");
        }
        this.size = size;
    }

    public boolean isHot() {
        return isHot;
    }

    public void setHot(boolean hot) {
        isHot = hot;
    }

    public int getSugarLevelPercent() {
        return sugarLevelPercent;
    }

    public void setSugarLevelPercent(int sugarLevelPercent) {
        if (sugarLevelPercent < 0 || sugarLevelPercent > 100) {
            throw new IllegalArgumentException("Sugar level must be between 0% and 100%.");
        }
        this.sugarLevelPercent = sugarLevelPercent;
    }
}
