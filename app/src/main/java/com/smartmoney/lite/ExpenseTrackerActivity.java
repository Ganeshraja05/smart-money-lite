package com.smartmoney.lite;

import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.smartmoney.lite.model.Expense;
import com.smartmoney.lite.utils.FinanceCalculator;
import com.smartmoney.lite.utils.InsightGenerator;
import com.smartmoney.lite.utils.PreferencesManager;

import java.util.List;

/**
 * ExpenseTrackerActivity - Module 1: Expense Tracker
 * 
 * This activity allows users to:
 * 1. Add new expenses with amount and category
 * 2. View total expenses
 * 3. View category-wise breakdown (Food, Travel, Others)
 * 4. Set and track monthly budget with 70%/100% alerts
 * 5. View smart spending insights
 * 6. Reset all expense data
 * 
 * @author SmartMoney Lite Team
 * @version 1.1
 */
public class ExpenseTrackerActivity extends AppCompatActivity {

    // ==================== UI COMPONENTS ====================
    
    // Input fields
    private EditText etAmount;
    private Spinner spinnerCategory;
    private Button btnAddExpense;
    
    // Display components
    private TextView tvTotalExpenses;
    private TextView tvFoodTotal;
    private TextView tvTravelTotal;
    private TextView tvOthersTotal;
    private TextView tvExpenseCount;
    
    // Budget components
    private CardView cardBudget;
    private Button btnSetBudget;
    private TextView tvBudgetSpent;
    private TextView tvBudgetTotal;
    private TextView tvBudgetPercent;
    private ProgressBar progressBudget;
    
    // Insights components
    private CardView cardInsights;
    private TextView tvInsight1;
    private TextView tvInsight2;
    
    // Reset button
    private Button btnResetAll;
    
    // Recent expenses list
    private RecyclerView rvRecentExpenses;

    // ==================== DATA COMPONENTS ====================
    
    // Preferences manager for data persistence
    private PreferencesManager preferencesManager;
    
    // Track if budget alert was already shown this session
    private boolean budgetWarningShown = false;
    private boolean budgetExceededShown = false;

    // ==================== LIFECYCLE METHODS ====================

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_expense_tracker);

        // Set action bar title
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(R.string.expense_tracker_title);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // Initialize preferences manager
        preferencesManager = PreferencesManager.getInstance(this);

        // Initialize UI components
        initializeViews();
        
        // Setup category spinner
        setupCategorySpinner();
        
        // Setup click listeners
        setupClickListeners();
        
        // Load and display existing data
        refreshDisplay();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh display when returning to this activity
        refreshDisplay();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    // ==================== INITIALIZATION ====================

    /**
     * Initializes all view references from the layout.
     */
    private void initializeViews() {
        // Input fields
        etAmount = findViewById(R.id.etAmount);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        btnAddExpense = findViewById(R.id.btnAddExpense);
        
        // Display components
        tvTotalExpenses = findViewById(R.id.tvTotalExpenses);
        tvFoodTotal = findViewById(R.id.tvFoodTotal);
        tvTravelTotal = findViewById(R.id.tvTravelTotal);
        tvOthersTotal = findViewById(R.id.tvOthersTotal);
        tvExpenseCount = findViewById(R.id.tvExpenseCount);
        
        // Budget components
        cardBudget = findViewById(R.id.cardBudget);
        btnSetBudget = findViewById(R.id.btnSetBudget);
        tvBudgetSpent = findViewById(R.id.tvBudgetSpent);
        tvBudgetTotal = findViewById(R.id.tvBudgetTotal);
        tvBudgetPercent = findViewById(R.id.tvBudgetPercent);
        progressBudget = findViewById(R.id.progressBudget);
        
        // Insights components
        cardInsights = findViewById(R.id.cardInsights);
        tvInsight1 = findViewById(R.id.tvInsight1);
        tvInsight2 = findViewById(R.id.tvInsight2);
        
        // Reset button
        btnResetAll = findViewById(R.id.btnResetAll);
        
        // Recent expenses RecyclerView (optional enhancement)
        rvRecentExpenses = findViewById(R.id.rvRecentExpenses);
    }

    /**
     * Sets up the category spinner with available options.
     * Categories: Food, Travel, Others
     */
    private void setupCategorySpinner() {
        // Create adapter with category options using custom layout for black text
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                R.layout.spinner_item,
                Expense.CATEGORIES
        );
        
        // Set dropdown layout with black text
        adapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
        
        // Apply adapter to spinner
        spinnerCategory.setAdapter(adapter);
    }

    /**
     * Sets up click listeners for buttons.
     */
    private void setupClickListeners() {
        // Add Expense button
        btnAddExpense.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                addExpense();
            }
        });

        // Reset All button
        btnResetAll.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showResetConfirmation();
            }
        });
        
        // Set Budget button
        btnSetBudget.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showBudgetDialog();
            }
        });
    }

    // ==================== BUDGET OPERATIONS ====================

    /**
     * Shows dialog to set monthly budget.
     */
    private void showBudgetDialog() {
        // Create input field
        final EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        input.setHint("Enter budget amount");
        
        // Pre-fill with existing budget if any
        double existingBudget = preferencesManager.getMonthlyBudget();
        if (existingBudget > 0) {
            input.setText(String.valueOf((int) existingBudget));
        }
        
        new AlertDialog.Builder(this)
                .setTitle("Set Monthly Budget")
                .setMessage("Enter your monthly spending limit:")
                .setView(input)
                .setPositiveButton("Save", (dialog, which) -> {
                    String budgetStr = input.getText().toString().trim();
                    if (!budgetStr.isEmpty()) {
                        try {
                            double budget = Double.parseDouble(budgetStr);
                            if (budget > 0) {
                                preferencesManager.saveMonthlyBudget(budget);
                                Toast.makeText(this, "Budget set: " + 
                                        FinanceCalculator.formatCurrency(budget), 
                                        Toast.LENGTH_SHORT).show();
                                refreshDisplay();
                            }
                        } catch (NumberFormatException e) {
                            Toast.makeText(this, "Invalid amount", Toast.LENGTH_SHORT).show();
                        }
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    /**
     * Checks budget status and shows alerts.
     */
    private void checkBudgetAlerts() {
        double usagePercent = preferencesManager.getBudgetUsagePercent();
        
        // Check for 100% exceeded
        if (usagePercent >= 100 && !budgetExceededShown) {
            budgetExceededShown = true;
            showBudgetAlert(
                    "🚨 Budget Exceeded!",
                    "You have exceeded your monthly budget!\n\n" +
                    "Spent: " + FinanceCalculator.formatCurrency(preferencesManager.getCurrentMonthTotal()) +
                    "\nBudget: " + FinanceCalculator.formatCurrency(preferencesManager.getMonthlyBudget()),
                    true
            );
        }
        // Check for 70% warning
        else if (usagePercent >= 70 && !budgetWarningShown) {
            budgetWarningShown = true;
            showBudgetAlert(
                    "⚠️ Budget Warning",
                    "You've used " + String.format("%.0f", usagePercent) + "% of your monthly budget.\n\n" +
                    "Remaining: " + FinanceCalculator.formatCurrency(
                            preferencesManager.getMonthlyBudget() - preferencesManager.getCurrentMonthTotal()),
                    false
            );
        }
    }

    /**
     * Shows budget alert dialog.
     */
    private void showBudgetAlert(String title, String message, boolean isExceeded) {
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("Got it", null)
                .setIcon(isExceeded ? android.R.drawable.ic_dialog_alert : android.R.drawable.ic_dialog_info)
                .show();
    }

    // ==================== EXPENSE OPERATIONS ====================

    /**
     * Adds a new expense to the data store.
     */
    private void addExpense() {
        // Get input values
        String amountStr = etAmount.getText().toString().trim();
        
        // Validate amount
        if (amountStr.isEmpty()) {
            etAmount.setError(getString(R.string.error_empty_fields));
            etAmount.requestFocus();
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountStr);
            if (amount <= 0) {
                etAmount.setError("Amount must be greater than 0");
                etAmount.requestFocus();
                return;
            }
        } catch (NumberFormatException e) {
            etAmount.setError(getString(R.string.error_invalid_input));
            etAmount.requestFocus();
            return;
        }

        // Get selected category
        String category = spinnerCategory.getSelectedItem().toString();

        // Create new expense
        Expense expense = new Expense(amount, category);

        // Save expense using PreferencesManager
        preferencesManager.addExpense(expense);

        // Clear input
        etAmount.setText("");
        etAmount.clearFocus();

        // Show success message
        Toast.makeText(this, R.string.expense_added, Toast.LENGTH_SHORT).show();

        // Refresh display
        refreshDisplay();
        
        // Check budget alerts after adding expense
        checkBudgetAlerts();
    }

    /**
     * Shows confirmation dialog before resetting all data.
     */
    private void showResetConfirmation() {
        new AlertDialog.Builder(this)
                .setTitle("Reset All Data")
                .setMessage(R.string.reset_confirm)
                .setPositiveButton(R.string.yes, (dialog, which) -> {
                    resetAllData();
                })
                .setNegativeButton(R.string.no, null)
                .show();
    }

    /**
     * Resets all expense data.
     */
    private void resetAllData() {
        // Clear all expenses from SharedPreferences
        preferencesManager.clearAllExpenses();
        
        // Reset alert flags
        budgetWarningShown = false;
        budgetExceededShown = false;
        
        // Show confirmation
        Toast.makeText(this, "All data cleared", Toast.LENGTH_SHORT).show();
        
        // Refresh display
        refreshDisplay();
    }

    // ==================== DISPLAY METHODS ====================

    /**
     * Refreshes all displayed values.
     * Called after adding/removing expenses or on activity resume.
     */
    private void refreshDisplay() {
        // Get all expenses
        List<Expense> expenses = preferencesManager.getExpenses();
        
        // Calculate totals
        double totalExpenses = 0;
        double foodTotal = 0;
        double travelTotal = 0;
        double othersTotal = 0;

        for (Expense expense : expenses) {
            totalExpenses += expense.getAmount();
            
            switch (expense.getCategory()) {
                case Expense.CATEGORY_FOOD:
                    foodTotal += expense.getAmount();
                    break;
                case Expense.CATEGORY_TRAVEL:
                    travelTotal += expense.getAmount();
                    break;
                case Expense.CATEGORY_OTHERS:
                    othersTotal += expense.getAmount();
                    break;
            }
        }

        // Update display
        tvTotalExpenses.setText(FinanceCalculator.formatCurrency(totalExpenses));
        tvFoodTotal.setText(FinanceCalculator.formatCurrency(foodTotal));
        tvTravelTotal.setText(FinanceCalculator.formatCurrency(travelTotal));
        tvOthersTotal.setText(FinanceCalculator.formatCurrency(othersTotal));
        
        // Update expense count
        int count = expenses.size();
        tvExpenseCount.setText(count + " expense" + (count != 1 ? "s" : "") + " recorded");
        
        // Show/hide reset button based on data
        btnResetAll.setVisibility(count > 0 ? View.VISIBLE : View.GONE);
        
        // Update budget display
        updateBudgetDisplay();
        
        // Update insights
        updateInsights(expenses);
    }

    /**
     * Updates the budget progress section.
     */
    private void updateBudgetDisplay() {
        double budget = preferencesManager.getMonthlyBudget();
        double spent = preferencesManager.getCurrentMonthTotal();
        double usagePercent = preferencesManager.getBudgetUsagePercent();
        
        // Update text displays
        tvBudgetSpent.setText(FinanceCalculator.formatCurrency(spent));
        
        if (budget > 0) {
            tvBudgetTotal.setText(FinanceCalculator.formatCurrency(budget));
            tvBudgetPercent.setText(String.format("%.0f%%", usagePercent));
            btnSetBudget.setText("Edit");
            
            // Update progress bar (cap at 100 for display)
            progressBudget.setProgress((int) Math.min(usagePercent, 100));
            
            // Change progress color based on usage
            if (usagePercent >= 100) {
                progressBudget.setProgressTintList(getResources().getColorStateList(R.color.error, getTheme()));
            } else if (usagePercent >= 70) {
                progressBudget.setProgressTintList(getResources().getColorStateList(R.color.warning, getTheme()));
            } else {
                progressBudget.setProgressTintList(getResources().getColorStateList(R.color.success, getTheme()));
            }
        } else {
            tvBudgetTotal.setText("Not set");
            tvBudgetPercent.setText("");
            progressBudget.setProgress(0);
            btnSetBudget.setText("Set");
        }
    }

    /**
     * Updates the insights section.
     */
    private void updateInsights(List<Expense> expenses) {
        // Get current month expenses for insights
        List<Expense> monthlyExpenses = preferencesManager.getCurrentMonthExpenses();
        
        // Generate insights
        List<String[]> insights = InsightGenerator.generateInsights(monthlyExpenses);
        
        // Display first insight
        if (insights.size() > 0) {
            tvInsight1.setText(insights.get(0)[0]);
            tvInsight1.setVisibility(View.VISIBLE);
        }
        
        // Display second insight if available
        if (insights.size() > 1) {
            tvInsight2.setText(insights.get(1)[0]);
            tvInsight2.setVisibility(View.VISIBLE);
        } else {
            tvInsight2.setVisibility(View.GONE);
        }
    }
}
