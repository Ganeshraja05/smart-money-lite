package com.smartmoney.lite;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.smartmoney.lite.utils.FinanceCalculator;
import com.smartmoney.lite.utils.PreferencesManager;

/**
 * RetirementPlannerActivity - Module 3: Retirement Planner
 * 
 * This activity helps users plan their retirement by calculating:
 * 
 * 1. INFLATION-ADJUSTED FUTURE EXPENSE:
 *    - How much today's expenses will cost at retirement
 *    - Formula: Future Expense = Current × (1 + inflation)^years
 * 
 * 2. REQUIRED RETIREMENT CORPUS:
 *    - Total amount needed at retirement
 *    - Uses 4% safe withdrawal rule (industry standard)
 *    - Formula: Corpus = Annual Expense / 0.04
 * 
 * 3. SUGGESTED MONTHLY SIP:
 *    - How much to invest monthly to achieve corpus
 *    - Reuses SIP calculation logic from Module 2
 *    - Formula: P = FV × r / [((1+r)^n - 1) × (1+r)]
 * 
 * OPTIONAL PERSISTENCE:
 * Unlike the calculator module, retirement plans can be saved
 * to SharedPreferences for future reference.
 * 
 * @author SmartMoney Lite Team
 * @version 1.0
 */
public class RetirementPlannerActivity extends AppCompatActivity {

    // ==================== UI COMPONENTS ====================
    
    // Input fields
    private EditText etCurrentAge;
    private EditText etRetirementAge;
    private EditText etMonthlyExpense;
    private EditText etInflationRate;
    private EditText etExpectedReturn;
    
    // Buttons
    private Button btnCalculatePlan;
    private Button btnSavePlan;
    private Button btnLoadPlan;
    
    // Results display
    private CardView layoutResults;
    private TextView tvYearsToRetirement;
    private TextView tvFutureExpense;
    private TextView tvRequiredCorpus;
    private TextView tvMonthlySip;

    // ==================== DATA COMPONENTS ====================
    
    private PreferencesManager preferencesManager;

    // ==================== LIFECYCLE METHODS ====================

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_retirement_planner);

        // Set action bar title
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(R.string.retirement_title);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // Initialize preferences manager
        preferencesManager = PreferencesManager.getInstance(this);

        // Initialize UI components
        initializeViews();
        
        // Setup click listeners
        setupClickListeners();
        
        // Load saved plan if exists
        loadSavedPlanIfExists();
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
        etCurrentAge = findViewById(R.id.etCurrentAge);
        etRetirementAge = findViewById(R.id.etRetirementAge);
        etMonthlyExpense = findViewById(R.id.etMonthlyExpense);
        etInflationRate = findViewById(R.id.etInflationRate);
        etExpectedReturn = findViewById(R.id.etExpectedReturn);
        
        // Buttons
        btnCalculatePlan = findViewById(R.id.btnCalculatePlan);
        btnSavePlan = findViewById(R.id.btnSavePlan);
        btnLoadPlan = findViewById(R.id.btnLoadPlan);
        
        // Results display
        layoutResults = findViewById(R.id.layoutResults);
        tvYearsToRetirement = findViewById(R.id.tvYearsToRetirement);
        tvFutureExpense = findViewById(R.id.tvFutureExpense);
        tvRequiredCorpus = findViewById(R.id.tvRequiredCorpus);
        tvMonthlySip = findViewById(R.id.tvMonthlySip);
    }

    /**
     * Sets up click listeners for buttons.
     */
    private void setupClickListeners() {
        // Calculate Plan button
        btnCalculatePlan.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateRetirementPlan();
            }
        });

        // Save Plan button
        btnSavePlan.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                savePlan();
            }
        });

        // Load Plan button
        btnLoadPlan.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                loadSavedPlan();
            }
        });
    }

    // ==================== RETIREMENT CALCULATIONS ====================

    /**
     * Calculates the complete retirement plan.
     * 
     * CALCULATION STEPS:
     * 
     * Step 1: Calculate Years to Retirement
     * yearsToRetirement = retirementAge - currentAge
     * 
     * Step 2: Calculate Inflation-Adjusted Future Expense
     * futureExpense = currentExpense × (1 + inflation)^years
     * 
     * Example: If you spend ₹50,000/month today and inflation is 6%,
     * in 25 years you'll need: 50,000 × (1.06)^25 = ₹2,14,594/month
     * 
     * Step 3: Calculate Required Corpus (using 4% rule)
     * annualExpense = futureExpense × 12
     * corpus = annualExpense / 0.04
     * 
     * The 4% rule means you can safely withdraw 4% of your corpus
     * each year without depleting it over 30 years of retirement.
     * 
     * Example: Annual expense ₹25,75,128 → Corpus = ₹6,43,78,200
     * 
     * Step 4: Calculate Required Monthly SIP (reusing SIP logic)
     * This is the reverse SIP formula:
     * P = FV × r / [((1+r)^n - 1) × (1+r)]
     * 
     * Where:
     * FV = Required corpus
     * r = Monthly return rate
     * n = Number of months until retirement
     */
    private void calculateRetirementPlan() {
        // Get input values
        String currentAgeStr = etCurrentAge.getText().toString().trim();
        String retirementAgeStr = etRetirementAge.getText().toString().trim();
        String monthlyExpenseStr = etMonthlyExpense.getText().toString().trim();
        String inflationStr = etInflationRate.getText().toString().trim();
        String returnStr = etExpectedReturn.getText().toString().trim();

        // Validate inputs
        if (currentAgeStr.isEmpty()) {
            etCurrentAge.setError(getString(R.string.error_empty_fields));
            etCurrentAge.requestFocus();
            return;
        }
        if (retirementAgeStr.isEmpty()) {
            etRetirementAge.setError(getString(R.string.error_empty_fields));
            etRetirementAge.requestFocus();
            return;
        }
        if (monthlyExpenseStr.isEmpty()) {
            etMonthlyExpense.setError(getString(R.string.error_empty_fields));
            etMonthlyExpense.requestFocus();
            return;
        }
        if (inflationStr.isEmpty()) {
            etInflationRate.setError(getString(R.string.error_empty_fields));
            etInflationRate.requestFocus();
            return;
        }
        if (returnStr.isEmpty()) {
            etExpectedReturn.setError(getString(R.string.error_empty_fields));
            etExpectedReturn.requestFocus();
            return;
        }

        try {
            int currentAge = Integer.parseInt(currentAgeStr);
            int retirementAge = Integer.parseInt(retirementAgeStr);
            double monthlyExpense = Double.parseDouble(monthlyExpenseStr);
            double inflationRate = Double.parseDouble(inflationStr);
            double expectedReturn = Double.parseDouble(returnStr);

            // Validate ranges
            if (currentAge < 18 || currentAge > 100) {
                etCurrentAge.setError("Age must be between 18-100");
                return;
            }
            if (retirementAge <= currentAge) {
                etRetirementAge.setError("Must be greater than current age");
                return;
            }
            if (monthlyExpense <= 0) {
                etMonthlyExpense.setError("Must be greater than 0");
                return;
            }
            if (inflationRate < 0 || inflationRate > 20) {
                etInflationRate.setError("Typical range: 3-8%");
                return;
            }
            if (expectedReturn < 0 || expectedReturn > 30) {
                etExpectedReturn.setError("Typical range: 8-15%");
                return;
            }

            // Calculate using FinanceCalculator utility
            // This reuses the retirement calculation logic
            double[] results = FinanceCalculator.calculateRetirementPlan(
                    currentAge, retirementAge, monthlyExpense, inflationRate, expectedReturn);

            int yearsToRetirement = (int) results[0];
            double futureMonthlyExpense = results[1];
            double requiredCorpus = results[2];
            double monthlySip = results[3];

            // Display results
            tvYearsToRetirement.setText(yearsToRetirement + " years");
            tvFutureExpense.setText(FinanceCalculator.formatCurrency(futureMonthlyExpense) + "/month");
            tvRequiredCorpus.setText(FinanceCalculator.formatCurrency(requiredCorpus));
            tvMonthlySip.setText(FinanceCalculator.formatCurrency(monthlySip) + "/month");

            // Show results layout and save button
            layoutResults.setVisibility(View.VISIBLE);
            btnSavePlan.setVisibility(View.VISIBLE);

        } catch (NumberFormatException e) {
            Toast.makeText(this, getString(R.string.error_invalid_input), Toast.LENGTH_SHORT).show();
        }
    }

    // ==================== DATA PERSISTENCE ====================

    /**
     * Saves current plan inputs to SharedPreferences.
     * Allows users to reload their plan later.
     */
    private void savePlan() {
        try {
            int currentAge = Integer.parseInt(etCurrentAge.getText().toString().trim());
            int retirementAge = Integer.parseInt(etRetirementAge.getText().toString().trim());
            double monthlyExpense = Double.parseDouble(etMonthlyExpense.getText().toString().trim());
            double inflationRate = Double.parseDouble(etInflationRate.getText().toString().trim());
            double expectedReturn = Double.parseDouble(etExpectedReturn.getText().toString().trim());

            // Save using PreferencesManager
            preferencesManager.saveRetirementData(
                    currentAge, retirementAge, monthlyExpense, inflationRate, expectedReturn);

            Toast.makeText(this, R.string.plan_saved, Toast.LENGTH_SHORT).show();

        } catch (NumberFormatException e) {
            Toast.makeText(this, getString(R.string.error_invalid_input), Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Loads saved plan from SharedPreferences.
     */
    private void loadSavedPlan() {
        double[] savedData = preferencesManager.getRetirementData();

        if (savedData != null) {
            // Populate input fields
            etCurrentAge.setText(String.valueOf((int) savedData[0]));
            etRetirementAge.setText(String.valueOf((int) savedData[1]));
            etMonthlyExpense.setText(String.valueOf(savedData[2]));
            etInflationRate.setText(String.valueOf(savedData[3]));
            etExpectedReturn.setText(String.valueOf(savedData[4]));

            Toast.makeText(this, "Plan loaded", Toast.LENGTH_SHORT).show();

            // Recalculate with loaded values
            calculateRetirementPlan();
        } else {
            Toast.makeText(this, R.string.no_saved_plan, Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Automatically loads saved plan if exists (on activity creation).
     */
    private void loadSavedPlanIfExists() {
        if (preferencesManager.hasRetirementData()) {
            // Show load button
            btnLoadPlan.setVisibility(View.VISIBLE);
        } else {
            btnLoadPlan.setVisibility(View.GONE);
        }
    }
}
