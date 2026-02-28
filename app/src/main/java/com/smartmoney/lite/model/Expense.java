package com.smartmoney.lite.model;

/**
 * Expense - Data model class representing a single expense entry
 * 
 * This is a simple POJO (Plain Old Java Object) that holds expense data.
 * Used for both runtime operations and JSON serialization/deserialization.
 * 
 * Categories supported:
 * - Food
 * - Travel
 * - Others
 * 
 * @author SmartMoney Lite Team
 * @version 1.0
 */
public class Expense {

    // ==================== FIELDS ====================

    /**
     * The expense amount in the local currency (₹)
     */
    private double amount;

    /**
     * The category of the expense (Food, Travel, Others)
     */
    private String category;

    /**
     * Unix timestamp when the expense was added
     * Used for sorting and displaying expense history
     */
    private long timestamp;

    // ==================== CONSTANTS ====================

    /**
     * Available expense categories
     */
    public static final String CATEGORY_FOOD = "Food";
    public static final String CATEGORY_TRAVEL = "Travel";
    public static final String CATEGORY_OTHERS = "Others";

    /**
     * Array of all categories for spinner/dropdown
     */
    public static final String[] CATEGORIES = {
            CATEGORY_FOOD,
            CATEGORY_TRAVEL,
            CATEGORY_OTHERS
    };

    // ==================== CONSTRUCTORS ====================

    /**
     * Default constructor (required for some serialization libraries)
     */
    public Expense() {
        this.timestamp = System.currentTimeMillis();
    }

    /**
     * Constructor with amount and category.
     * Timestamp is set to current time automatically.
     * 
     * @param amount   The expense amount
     * @param category The expense category
     */
    public Expense(double amount, String category) {
        this.amount = amount;
        this.category = category;
        this.timestamp = System.currentTimeMillis();
    }

    /**
     * Full constructor with all fields.
     * Used when loading from SharedPreferences.
     * 
     * @param amount    The expense amount
     * @param category  The expense category
     * @param timestamp The Unix timestamp
     */
    public Expense(double amount, String category, long timestamp) {
        this.amount = amount;
        this.category = category;
        this.timestamp = timestamp;
    }

    // ==================== GETTERS AND SETTERS ====================

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    // ==================== UTILITY METHODS ====================

    /**
     * Returns formatted amount with currency symbol.
     * 
     * @return Formatted string like "₹1,500.00"
     */
    public String getFormattedAmount() {
        return String.format("₹%.2f", amount);
    }

    /**
     * Validates if the category is one of the allowed categories.
     * 
     * @return true if category is valid
     */
    public boolean isValidCategory() {
        return category != null && 
               (category.equals(CATEGORY_FOOD) || 
                category.equals(CATEGORY_TRAVEL) || 
                category.equals(CATEGORY_OTHERS));
    }

    /**
     * Returns a string representation of the expense.
     * Useful for debugging and logging.
     * 
     * @return String representation
     */
    @Override
    public String toString() {
        return "Expense{" +
                "amount=" + amount +
                ", category='" + category + '\'' +
                ", timestamp=" + timestamp +
                '}';
    }

    /**
     * Checks equality based on all fields.
     * 
     * @param obj Object to compare
     * @return true if all fields match
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        
        Expense expense = (Expense) obj;
        
        return Double.compare(expense.amount, amount) == 0 &&
               timestamp == expense.timestamp &&
               (category != null ? category.equals(expense.category) : expense.category == null);
    }

    /**
     * Generates hash code based on all fields.
     * 
     * @return Hash code
     */
    @Override
    public int hashCode() {
        int result;
        long temp;
        temp = Double.doubleToLongBits(amount);
        result = (int) (temp ^ (temp >>> 32));
        result = 31 * result + (category != null ? category.hashCode() : 0);
        result = 31 * result + (int) (timestamp ^ (timestamp >>> 32));
        return result;
    }
}
