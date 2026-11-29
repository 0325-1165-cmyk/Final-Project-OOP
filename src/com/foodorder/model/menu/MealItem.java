package com.foodorder.model.menu;

/**
 * =========================================================================
 * OOP PILLARS DEMONSTRATED:
 * 1. INHERITANCE:
 *    - Extends the abstract class `MenuItem`.
 *    - Reuses id, name, description, basePrice, stock, and category fields.
 * 2. POLYMORPHISM:
 *    - Overrides `calculatePrice()`, `getItemType()`, and `getSpecificDetails()`.
 *    - Overloaded constructors provide multiple ways to instantiate a meal.
 * 3. ENCAPSULATION:
 *    - Private attributes (spiceLevel, isVegetarian, prepTimeMinutes).
 * =========================================================================
 */
public class MealItem extends MenuItem {

    public enum SpiceLevel {
        NON_SPICY("Non-Spicy"),
        MILD("Mild"),
        MEDIUM("Medium"),
        SPICY("Spicy"),
        EXTRA_HOT("Extra Hot 🔥");

        private final String label;

        SpiceLevel(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }
    }

    private SpiceLevel spiceLevel;
    private boolean vegetarian;
    private int prepTimeMinutes;

    /**
     * Fully-parameterized constructor.
     */
    public MealItem(String id, String name, String description, double basePrice, int stock,
                    SpiceLevel spiceLevel, boolean vegetarian, int prepTimeMinutes) {
        super(id, name, description, basePrice, stock, Category.MEAL);
        this.spiceLevel = (spiceLevel != null) ? spiceLevel : SpiceLevel.NON_SPICY;
        this.vegetarian = vegetarian;
        setPrepTimeMinutes(prepTimeMinutes);
    }

    /**
     * Overloaded constructor with default prep time and non-spicy.
     * Demonstrates Compile-Time Polymorphism (Overloading).
     */
    public MealItem(String id, String name, double basePrice, int stock) {
        this(id, name, "Chef-crafted fresh entree.", basePrice, stock, SpiceLevel.NON_SPICY, false, 15);
    }

    // -------------------------------------------------------------------------
    // Polymorphic Method Implementations (Runtime Polymorphism)
    // -------------------------------------------------------------------------

    @Override
    public double calculatePrice() {
        // Meals have a stable base price
        return getBasePrice();
    }

    @Override
    public String getItemType() {
        return "Meal";
    }

    @Override
    public String getSpecificDetails() {
        return String.format("Spice: %-10s | %s | Prep: %d min",
                spiceLevel.getLabel(),
                (vegetarian ? "🌱 Veggie" : "🥩 Meat"),
                prepTimeMinutes);
    }

    // -------------------------------------------------------------------------
    // Getters and Setters (ENCAPSULATION)
    // -------------------------------------------------------------------------

    public SpiceLevel getSpiceLevel() {
        return spiceLevel;
    }

    public void setSpiceLevel(SpiceLevel spiceLevel) {
        this.spiceLevel = (spiceLevel != null) ? spiceLevel : SpiceLevel.NON_SPICY;
    }

    public boolean isVegetarian() {
        return vegetarian;
    }

    public void setVegetarian(boolean vegetarian) {
        this.vegetarian = vegetarian;
    }

    public int getPrepTimeMinutes() {
        return prepTimeMinutes;
    }

    public void setPrepTimeMinutes(int prepTimeMinutes) {
        if (prepTimeMinutes < 0) {
            throw new IllegalArgumentException("Preparation time cannot be negative.");
        }
        this.prepTimeMinutes = prepTimeMinutes;
    }
}
