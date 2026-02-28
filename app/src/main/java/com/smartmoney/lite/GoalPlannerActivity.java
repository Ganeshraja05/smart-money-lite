package com.smartmoney.lite;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.smartmoney.lite.utils.FinanceCalculator;
import com.smartmoney.lite.utils.PreferencesManager;

import java.util.List;

/**
 * GoalPlannerActivity - Financial Goal Planner Module
 * 
 * This activity allows users to:
 * 1. Set financial goals with target amount and time period
 * 2. Calculate required monthly savings
 * 3. Save and track multiple goals
 * 
 * @author SmartMoney Lite Team
 * @version 1.0
 */
public class GoalPlannerActivity extends AppCompatActivity {

    // ==================== UI COMPONENTS ====================
    
    // Input fields
    private EditText etGoalName;
    private EditText etTargetAmount;
    private EditText etMonths;
    private Button btnCalculateGoal;
    
    // Result display
    private CardView cardResult;
    private TextView tvGoalNameResult;
    private TextView tvMonthlySavings;
    private TextView tvGoalDetails;
    private Button btnSaveGoal;
    
    // Saved goals
    private CardView cardSavedGoals;
    private LinearLayout layoutGoalsList;
    private Button btnClearGoals;

    // ==================== DATA COMPONENTS ====================
    
    private PreferencesManager preferencesManager;
    
    // Current calculation result
    private String currentGoalName;
    private double currentTargetAmount;
    private int currentMonths;
    private double currentMonthlySavings;

    // ==================== LIFECYCLE METHODS ====================

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_goal_planner);

        // Set action bar title
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(R.string.goal_planner_title);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // Initialize preferences manager
        preferencesManager = PreferencesManager.getInstance(this);

        // Initialize UI components
        initializeViews();
        
        // Setup click listeners
        setupClickListeners();
        
        // Load saved goals
        loadSavedGoals();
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
        etGoalName = findViewById(R.id.etGoalName);
        etTargetAmount = findViewById(R.id.etTargetAmount);
        etMonths = findViewById(R.id.etMonths);
        btnCalculateGoal = findViewById(R.id.btnCalculateGoal);
        
        // Result display
        cardResult = findViewById(R.id.cardResult);
        tvGoalNameResult = findViewById(R.id.tvGoalNameResult);
        tvMonthlySavings = findViewById(R.id.tvMonthlySavings);
        tvGoalDetails = findViewById(R.id.tvGoalDetails);
        btnSaveGoal = findViewById(R.id.btnSaveGoal);
        
        // Saved goals
        cardSavedGoals = findViewById(R.id.cardSavedGoals);
        layoutGoalsList = findViewById(R.id.layoutGoalsList);
        btnClearGoals = findViewById(R.id.btnClearGoals);
    }

    /**
     * Sets up click listeners for buttons.
     */
    private void setupClickListeners() {
        // Calculate button
        btnCalculateGoal.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateGoal();
            }
        });
        
        // Save goal button
        btnSaveGoal.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveCurrentGoal();
            }
        });
        
        // Clear goals button
        btnClearGoals.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showClearConfirmation();
            }
        });
    }

    // ==================== CALCULATION METHODS ====================

    /**
     * Calculates monthly savings needed for the goal.
     */
    private void calculateGoal() {
        // Validate inputs
        String name = etGoalName.getText().toString().trim();
        String amountStr = etTargetAmount.getText().toString().trim();
        String monthsStr = etMonths.getText().toString().trim();
        
        if (name.isEmpty()) {
            etGoalName.setError("Enter goal name");
            etGoalName.requestFocus();
            return;
        }
        
        if (amountStr.isEmpty()) {
            etTargetAmount.setError("Enter target amount");
            etTargetAmount.requestFocus();
            return;
        }
        
        if (monthsStr.isEmpty()) {
            etMonths.setError("Enter time period");
            etMonths.requestFocus();
            return;
        }
        
        try {
            double targetAmount = Double.parseDouble(amountStr);
            int months = Integer.parseInt(monthsStr);
            
            if (targetAmount <= 0) {
                etTargetAmount.setError("Amount must be greater than 0");
                return;
            }
            
            if (months <= 0) {
                etMonths.setError("Months must be greater than 0");
                return;
            }
            
            // Calculate monthly savings
            double monthlySavings = targetAmount / months;
            
            // Store current values
            currentGoalName = name;
            currentTargetAmount = targetAmount;
            currentMonths = months;
            currentMonthlySavings = monthlySavings;
            
            // Display result
            showResult(name, targetAmount, months, monthlySavings);
            
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter valid numbers", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Displays the calculation result.
     */
    private void showResult(String name, double amount, int months, double monthly) {
        tvGoalNameResult.setText("🎯 " + name);
        tvMonthlySavings.setText(FinanceCalculator.formatCurrency(monthly));
        tvGoalDetails.setText("To reach " + FinanceCalculator.formatCurrency(amount) + 
                " in " + months + " month" + (months != 1 ? "s" : ""));
        
        cardResult.setVisibility(View.VISIBLE);
    }

    // ==================== GOAL MANAGEMENT ====================

    /**
     * Saves the current goal.
     */
    private void saveCurrentGoal() {
        if (currentGoalName == null || currentGoalName.isEmpty()) {
            Toast.makeText(this, "Calculate a goal first", Toast.LENGTH_SHORT).show();
            return;
        }
        
        preferencesManager.saveGoal(currentGoalName, currentTargetAmount, currentMonths);
        
        Toast.makeText(this, "Goal saved!", Toast.LENGTH_SHORT).show();
        
        // Clear inputs
        etGoalName.setText("");
        etTargetAmount.setText("");
        etMonths.setText("");
        cardResult.setVisibility(View.GONE);
        
        // Reset current values
        currentGoalName = null;
        
        // Reload saved goals
        loadSavedGoals();
    }

    /**
     * Loads and displays saved goals.
     */
    private void loadSavedGoals() {
        List<String[]> goals = preferencesManager.getGoals();
        
        // Clear existing views
        layoutGoalsList.removeAllViews();
        
        if (goals.isEmpty()) {
            cardSavedGoals.setVisibility(View.GONE);
            return;
        }
        
        cardSavedGoals.setVisibility(View.VISIBLE);
        
        for (String[] goal : goals) {
            addGoalView(goal[0], 
                    Double.parseDouble(goal[1]), 
                    Integer.parseInt(goal[2]), 
                    Double.parseDouble(goal[3]));
        }
    }

    /**
     * Adds a goal view to the list.
     */
    private void addGoalView(String name, double target, int months, double monthly) {
        // Create container
        LinearLayout goalLayout = new LinearLayout(this);
        goalLayout.setOrientation(LinearLayout.VERTICAL);
        goalLayout.setPadding(0, 0, 0, 24);
        
        // Goal name
        TextView tvName = new TextView(this);
        tvName.setText("🎯 " + name);
        tvName.setTextSize(16);
        tvName.setTextColor(getResources().getColor(R.color.text_primary, getTheme()));
        tvName.setTypeface(null, android.graphics.Typeface.BOLD);
        goalLayout.addView(tvName);
        
        // Target and monthly savings
        TextView tvDetails = new TextView(this);
        tvDetails.setText("Target: " + FinanceCalculator.formatCurrency(target) + 
                " in " + months + " months\n" +
                "Save: " + FinanceCalculator.formatCurrency(monthly) + "/month");
        tvDetails.setTextSize(14);
        tvDetails.setTextColor(getResources().getColor(R.color.text_secondary, getTheme()));
        tvDetails.setPadding(0, 8, 0, 0);
        goalLayout.addView(tvDetails);
        
        // Divider
        View divider = new View(this);
        LinearLayout.LayoutParams dividerParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 1);
        dividerParams.topMargin = 16;
        divider.setLayoutParams(dividerParams);
        divider.setBackgroundColor(getResources().getColor(R.color.divider, getTheme()));
        goalLayout.addView(divider);
        
        layoutGoalsList.addView(goalLayout);
    }

    /**
     * Shows confirmation before clearing all goals.
     */
    private void showClearConfirmation() {
        new AlertDialog.Builder(this)
                .setTitle("Clear All Goals")
                .setMessage("Are you sure you want to clear all saved goals?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    preferencesManager.clearAllGoals();
                    loadSavedGoals();
                    Toast.makeText(this, "All goals cleared", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("No", null)
                .show();
    }
}
