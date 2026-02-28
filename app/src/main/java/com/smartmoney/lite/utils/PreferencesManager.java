package com.smartmoney.lite.utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.smartmoney.lite.model.Expense;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * PreferencesManager - Handles all SharedPreferences operations with JSON serialization
 * 
 * This class provides a clean interface for storing and retrieving data using
 * SharedPreferences combined with JSON for complex objects.
 * 
 * WHY SharedPreferences + JSON instead of Database?
 * -------------------------------------------------
 * 1. No external dependencies (no Room, SQLite setup)
 * 2. Simple for small datasets (< 1000 items)
 * 3. Atomic operations via SharedPreferences.Editor.apply()
 * 4. Easy to understand for beginners
 * 5. Sufficient for a lightweight personal finance app
 * 
 * HOW UPDATES WORK WITHOUT DATABASE:
 * -----------------------------------
 * 1. Load entire JSON string from SharedPreferences
 * 2. Parse JSON to ArrayList using JSONArray
 * 3. Modify the ArrayList (add/remove/update)
 * 4. Serialize ArrayList back to JSON string
 * 5. Save entire JSON string to SharedPreferences
 * 
 * This approach is atomic at the SharedPreferences level and works well
 * for small datasets typical in personal finance apps.
 * 
 * @author SmartMoney Lite Team
 * @version 1.0
 */
public class PreferencesManager {

    // SharedPreferences file name
    private static final String PREF_NAME = "SmartMoneyLitePrefs";
    
    // Keys for different data types
    private static final String KEY_EXPENSES = "expenses_json";
    private static final String KEY_RETIREMENT_DATA = "retirement_data_json";
    
    // Singleton instance
    private static PreferencesManager instance;
    
    // SharedPreferences reference
    private final SharedPreferences sharedPreferences;

    /**
     * Private constructor for singleton pattern.
     * 
     * @param context Application context
     */
    private PreferencesManager(Context context) {
        // Use application context to prevent memory leaks
        sharedPreferences = context.getApplicationContext()
                .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    /**
     * Gets singleton instance of PreferencesManager.
     * 
     * @param context Any context (will use application context internally)
     * @return PreferencesManager instance
     */
    public static synchronized PreferencesManager getInstance(Context context) {
        if (instance == null) {
            instance = new PreferencesManager(context);
        }
        return instance;
    }

    // ==================== EXPENSE MANAGEMENT ====================

    /**
     * Saves a list of expenses to SharedPreferences as JSON.
     * 
     * Process:
     * 1. Convert List<Expense> to JSONArray
     * 2. Convert JSONArray to String
     * 3. Store String in SharedPreferences
     * 
     * @param expenses List of Expense objects to save
     */
    public void saveExpenses(List<Expense> expenses) {
        JSONArray jsonArray = new JSONArray();
        
        for (Expense expense : expenses) {
            try {
                JSONObject jsonObject = new JSONObject();
                jsonObject.put("amount", expense.getAmount());
                jsonObject.put("category", expense.getCategory());
                jsonObject.put("timestamp", expense.getTimestamp());
                jsonArray.put(jsonObject);
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
        
        // Save JSON string to SharedPreferences
        sharedPreferences.edit()
                .putString(KEY_EXPENSES, jsonArray.toString())
                .apply(); // apply() is async and preferred over commit()
    }

    /**
     * Retrieves all expenses from SharedPreferences.
     * 
     * Process:
     * 1. Get JSON String from SharedPreferences
     * 2. Parse String to JSONArray
     * 3. Convert JSONArray to List<Expense>
     * 
     * @return List of Expense objects (empty list if none stored)
     */
    public List<Expense> getExpenses() {
        List<Expense> expenses = new ArrayList<>();
        
        String jsonString = sharedPreferences.getString(KEY_EXPENSES, "[]");
        
        try {
            JSONArray jsonArray = new JSONArray(jsonString);
            
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject jsonObject = jsonArray.getJSONObject(i);
                
                double amount = jsonObject.getDouble("amount");
                String category = jsonObject.getString("category");
                long timestamp = jsonObject.getLong("timestamp");
                
                expenses.add(new Expense(amount, category, timestamp));
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        
        return expenses;
    }

    /**
     * Adds a single expense to the existing list.
     * 
     * This demonstrates HOW UPDATES WORK WITHOUT A DATABASE:
     * 1. Load all existing expenses (getExpenses)
     * 2. Add new expense to the list
     * 3. Save entire updated list (saveExpenses)
     * 
     * @param expense The new expense to add
     */
    public void addExpense(Expense expense) {
        // Step 1: Load existing expenses
        List<Expense> expenses = getExpenses();
        
        // Step 2: Add new expense
        expenses.add(expense);
        
        // Step 3: Save updated list
        saveExpenses(expenses);
    }

    /**
     * Removes an expense at specified index.
     * 
     * @param index Index of expense to remove
     * @return true if removed successfully, false otherwise
     */
    public boolean removeExpense(int index) {
        List<Expense> expenses = getExpenses();
        
        if (index >= 0 && index < expenses.size()) {
            expenses.remove(index);
            saveExpenses(expenses);
            return true;
        }
        
        return false;
    }

    /**
     * Clears all expense data.
     */
    public void clearAllExpenses() {
        sharedPreferences.edit()
                .remove(KEY_EXPENSES)
                .apply();
    }

    /**
     * Calculates total of all expenses.
     * 
     * @return Total expense amount
     */
    public double getTotalExpenses() {
        List<Expense> expenses = getExpenses();
        double total = 0;
        
        for (Expense expense : expenses) {
            total += expense.getAmount();
        }
        
        return total;
    }

    /**
     * Calculates total expenses for a specific category.
     * 
     * @param category Category to filter by (Food, Travel, Others)
     * @return Total for the specified category
     */
    public double getCategoryTotal(String category) {
        List<Expense> expenses = getExpenses();
        double total = 0;
        
        for (Expense expense : expenses) {
            if (expense.getCategory().equalsIgnoreCase(category)) {
                total += expense.getAmount();
            }
        }
        
        return total;
    }

    /**
     * Gets count of all expenses.
     * 
     * @return Number of expenses stored
     */
    public int getExpenseCount() {
        return getExpenses().size();
    }

    // ==================== RETIREMENT DATA MANAGEMENT ====================

    /**
     * Saves retirement planning data.
     * 
     * @param currentAge            Current age
     * @param retirementAge         Planned retirement age
     * @param monthlyExpense        Current monthly expense
     * @param inflationRate         Expected inflation rate
     * @param expectedReturn        Expected investment return rate
     */
    public void saveRetirementData(int currentAge, int retirementAge, 
                                    double monthlyExpense, double inflationRate,
                                    double expectedReturn) {
        try {
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("currentAge", currentAge);
            jsonObject.put("retirementAge", retirementAge);
            jsonObject.put("monthlyExpense", monthlyExpense);
            jsonObject.put("inflationRate", inflationRate);
            jsonObject.put("expectedReturn", expectedReturn);
            jsonObject.put("savedAt", System.currentTimeMillis());
            
            sharedPreferences.edit()
                    .putString(KEY_RETIREMENT_DATA, jsonObject.toString())
                    .apply();
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    /**
     * Retrieves saved retirement data.
     * 
     * @return double array: [currentAge, retirementAge, monthlyExpense, 
     *                        inflationRate, expectedReturn] or null if not saved
     */
    public double[] getRetirementData() {
        String jsonString = sharedPreferences.getString(KEY_RETIREMENT_DATA, null);
        
        if (jsonString == null) {
            return null;
        }
        
        try {
            JSONObject jsonObject = new JSONObject(jsonString);
            
            return new double[]{
                    jsonObject.getDouble("currentAge"),
                    jsonObject.getDouble("retirementAge"),
                    jsonObject.getDouble("monthlyExpense"),
                    jsonObject.getDouble("inflationRate"),
                    jsonObject.getDouble("expectedReturn")
            };
        } catch (JSONException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Checks if retirement data exists.
     * 
     * @return true if retirement data is saved
     */
    public boolean hasRetirementData() {
        return sharedPreferences.contains(KEY_RETIREMENT_DATA);
    }

    /**
     * Clears retirement data.
     */
    public void clearRetirementData() {
        sharedPreferences.edit()
                .remove(KEY_RETIREMENT_DATA)
                .apply();
    }

    // ==================== UTILITY METHODS ====================

    /**
     * Clears ALL app data from SharedPreferences.
     * Use with caution!
     */
    public void clearAllData() {
        sharedPreferences.edit()
                .clear()
                .apply();
    }

    /**
     * Checks if any data exists in SharedPreferences.
     * 
     * @return true if SharedPreferences has any data
     */
    public boolean hasAnyData() {
        return sharedPreferences.getAll().size() > 0;
    }

    // ==================== BUDGET MANAGEMENT ====================

    private static final String KEY_MONTHLY_BUDGET = "monthly_budget";

    /**
     * Saves monthly budget amount.
     * 
     * @param budget Monthly budget in rupees
     */
    public void saveMonthlyBudget(double budget) {
        sharedPreferences.edit()
                .putFloat(KEY_MONTHLY_BUDGET, (float) budget)
                .apply();
    }

    /**
     * Gets saved monthly budget.
     * 
     * @return Monthly budget or 0 if not set
     */
    public double getMonthlyBudget() {
        return sharedPreferences.getFloat(KEY_MONTHLY_BUDGET, 0f);
    }

    /**
     * Checks if budget is set.
     * 
     * @return true if budget is set and > 0
     */
    public boolean hasBudget() {
        return getMonthlyBudget() > 0;
    }

    /**
     * Gets expenses for current month only.
     * 
     * @return List of expenses from current calendar month
     */
    public List<Expense> getCurrentMonthExpenses() {
        List<Expense> allExpenses = getExpenses();
        List<Expense> monthlyExpenses = new ArrayList<>();
        
        java.util.Calendar cal = java.util.Calendar.getInstance();
        int currentMonth = cal.get(java.util.Calendar.MONTH);
        int currentYear = cal.get(java.util.Calendar.YEAR);
        
        for (Expense expense : allExpenses) {
            cal.setTimeInMillis(expense.getTimestamp());
            int expenseMonth = cal.get(java.util.Calendar.MONTH);
            int expenseYear = cal.get(java.util.Calendar.YEAR);
            
            if (expenseMonth == currentMonth && expenseYear == currentYear) {
                monthlyExpenses.add(expense);
            }
        }
        
        return monthlyExpenses;
    }

    /**
     * Gets total expenses for current month.
     * 
     * @return Total monthly expenses
     */
    public double getCurrentMonthTotal() {
        List<Expense> monthlyExpenses = getCurrentMonthExpenses();
        double total = 0;
        
        for (Expense expense : monthlyExpenses) {
            total += expense.getAmount();
        }
        
        return total;
    }

    /**
     * Gets budget usage percentage.
     * 
     * @return Percentage of budget used (0-100+)
     */
    public double getBudgetUsagePercent() {
        double budget = getMonthlyBudget();
        if (budget <= 0) return 0;
        
        double spent = getCurrentMonthTotal();
        return (spent / budget) * 100;
    }

    // ==================== GOAL MANAGEMENT ====================

    private static final String KEY_GOALS = "goals_json";

    /**
     * Saves a financial goal.
     * 
     * @param goalName     Name of the goal (e.g., "Buy a bike")
     * @param targetAmount Target amount in rupees
     * @param monthsToSave Number of months to achieve goal
     */
    public void saveGoal(String goalName, double targetAmount, int monthsToSave) {
        try {
            JSONObject goal = new JSONObject();
            goal.put("name", goalName);
            goal.put("targetAmount", targetAmount);
            goal.put("months", monthsToSave);
            goal.put("monthlyRequired", targetAmount / monthsToSave);
            goal.put("createdAt", System.currentTimeMillis());
            
            // Get existing goals
            JSONArray goals = getGoalsJsonArray();
            goals.put(goal);
            
            sharedPreferences.edit()
                    .putString(KEY_GOALS, goals.toString())
                    .apply();
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    /**
     * Gets all goals as JSONArray.
     */
    private JSONArray getGoalsJsonArray() {
        String json = sharedPreferences.getString(KEY_GOALS, "[]");
        try {
            return new JSONArray(json);
        } catch (JSONException e) {
            return new JSONArray();
        }
    }

    /**
     * Gets all goals.
     * 
     * @return List of goal arrays: [name, targetAmount, months, monthlyRequired]
     */
    public List<String[]> getGoals() {
        List<String[]> goals = new ArrayList<>();
        
        try {
            JSONArray jsonArray = getGoalsJsonArray();
            
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject obj = jsonArray.getJSONObject(i);
                String[] goal = new String[]{
                        obj.getString("name"),
                        String.valueOf(obj.getDouble("targetAmount")),
                        String.valueOf(obj.getInt("months")),
                        String.valueOf(obj.getDouble("monthlyRequired"))
                };
                goals.add(goal);
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        
        return goals;
    }

    /**
     * Clears all goals.
     */
    public void clearAllGoals() {
        sharedPreferences.edit()
                .remove(KEY_GOALS)
                .apply();
    }

    /**
     * Gets count of goals.
     */
    public int getGoalCount() {
        return getGoalsJsonArray().length();
    }
}
