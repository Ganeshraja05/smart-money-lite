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

import com.google.android.material.tabs.TabLayout;
import com.smartmoney.lite.utils.FinanceCalculator;

/**
 * InvestmentCalculatorActivity - Investment Calculator Module
 * 
 * This activity provides three calculators in a tabbed interface:
 * 
 * 1. FD CALCULATOR:
 *    - Compare Simple vs Compound Interest
 *    - Shows extra earnings from compound interest
 *    - Uses quarterly compounding by default
 * 
 * 2. PPF CALCULATOR:
 *    - Public Provident Fund returns
 *    - 15-year lock-in period
 *    - Current rate: 7.1% p.a.
 * 
 * 3. GOLD/INVESTMENT COMPARE:
 *    - Compare Gold, FD, Equity returns
 *    - Side-by-side comparison view
 *    - Based on historical average returns
 * 
 * NO DATA PERSISTENCE REQUIRED:
 * This module is calculation-only. Results are displayed but not stored.
 * 
 * @author SmartMoney Lite Team
 * @version 1.0
 */
public class InvestmentCalculatorActivity extends AppCompatActivity {

    // ==================== UI COMPONENTS ====================
    
    // Tab Layout
    private TabLayout tabLayout;
    
    // FD Calculator Views
    private LinearLayout layoutFDCalculator;
    private EditText etFDAmount;
    private EditText etFDRate;
    private EditText etFDTenure;
    private Button btnCalculateFD;
    private CardView layoutFDResults;
    private TextView tvFDSimpleMaturity;
    private TextView tvFDSimpleInterest;
    private TextView tvFDCompoundMaturity;
    private TextView tvFDCompoundInterest;
    private TextView tvFDExtraEarnings;
    
    // PPF Calculator Views
    private LinearLayout layoutPPFCalculator;
    private EditText etPPFDeposit;
    private Button btnCalculatePPF;
    private CardView layoutPPFResults;
    private TextView tvPPFMaturity;
    private TextView tvPPFTotalDeposit;
    private TextView tvPPFInterest;
    
    // Gold/Investment Compare Views
    private LinearLayout layoutGoldCalculator;
    private EditText etInvestmentAmount;
    private EditText etInvestmentDuration;
    private Button btnCompareInvestments;
    private CardView layoutInvestmentResults;
    private TextView tvGoldReturn;
    private TextView tvFDReturn;
    private TextView tvEquityModerateReturn;
    private TextView tvEquityAggressiveReturn;

    // ==================== LIFECYCLE METHODS ====================

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_investment_calculator);

        // Set action bar title
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(R.string.investment_title);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // Initialize UI components
        initializeViews();
        
        // Setup tab listener
        setupTabListener();
        
        // Setup click listeners
        setupClickListeners();
        
        // Show FD calculator by default
        showFDCalculator();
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
        // Tab Layout
        tabLayout = findViewById(R.id.tabLayout);
        
        // FD Calculator Views
        layoutFDCalculator = findViewById(R.id.layoutFDCalculator);
        etFDAmount = findViewById(R.id.etFDAmount);
        etFDRate = findViewById(R.id.etFDRate);
        etFDTenure = findViewById(R.id.etFDTenure);
        btnCalculateFD = findViewById(R.id.btnCalculateFD);
        layoutFDResults = findViewById(R.id.layoutFDResults);
        tvFDSimpleMaturity = findViewById(R.id.tvFDSimpleMaturity);
        tvFDSimpleInterest = findViewById(R.id.tvFDSimpleInterest);
        tvFDCompoundMaturity = findViewById(R.id.tvFDCompoundMaturity);
        tvFDCompoundInterest = findViewById(R.id.tvFDCompoundInterest);
        tvFDExtraEarnings = findViewById(R.id.tvFDExtraEarnings);
        
        // PPF Calculator Views
        layoutPPFCalculator = findViewById(R.id.layoutPPFCalculator);
        etPPFDeposit = findViewById(R.id.etPPFDeposit);
        btnCalculatePPF = findViewById(R.id.btnCalculatePPF);
        layoutPPFResults = findViewById(R.id.layoutPPFResults);
        tvPPFMaturity = findViewById(R.id.tvPPFMaturity);
        tvPPFTotalDeposit = findViewById(R.id.tvPPFTotalDeposit);
        tvPPFInterest = findViewById(R.id.tvPPFInterest);
        
        // Gold/Investment Compare Views
        layoutGoldCalculator = findViewById(R.id.layoutGoldCalculator);
        etInvestmentAmount = findViewById(R.id.etInvestmentAmount);
        etInvestmentDuration = findViewById(R.id.etInvestmentDuration);
        btnCompareInvestments = findViewById(R.id.btnCompareInvestments);
        layoutInvestmentResults = findViewById(R.id.layoutInvestmentResults);
        tvGoldReturn = findViewById(R.id.tvGoldReturn);
        tvFDReturn = findViewById(R.id.tvFDReturn);
        tvEquityModerateReturn = findViewById(R.id.tvEquityModerateReturn);
        tvEquityAggressiveReturn = findViewById(R.id.tvEquityAggressiveReturn);
    }

    /**
     * Sets up the tab selection listener.
     */
    private void setupTabListener() {
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                switch (tab.getPosition()) {
                    case 0:
                        showFDCalculator();
                        break;
                    case 1:
                        showPPFCalculator();
                        break;
                    case 2:
                        showGoldCalculator();
                        break;
                }
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
                // Not needed
            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
                // Not needed
            }
        });
    }

    /**
     * Sets up click listeners for calculate buttons.
     */
    private void setupClickListeners() {
        // FD Calculate Button
        btnCalculateFD.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateFD();
            }
        });

        // PPF Calculate Button
        btnCalculatePPF.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculatePPF();
            }
        });

        // Investment Compare Button
        btnCompareInvestments.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                compareInvestments();
            }
        });
    }

    // ==================== TAB SWITCHING ====================

    /**
     * Shows the FD Calculator view.
     */
    private void showFDCalculator() {
        layoutFDCalculator.setVisibility(View.VISIBLE);
        layoutPPFCalculator.setVisibility(View.GONE);
        layoutGoldCalculator.setVisibility(View.GONE);
    }

    /**
     * Shows the PPF Calculator view.
     */
    private void showPPFCalculator() {
        layoutFDCalculator.setVisibility(View.GONE);
        layoutPPFCalculator.setVisibility(View.VISIBLE);
        layoutGoldCalculator.setVisibility(View.GONE);
    }

    /**
     * Shows the Gold/Investment Compare view.
     */
    private void showGoldCalculator() {
        layoutFDCalculator.setVisibility(View.GONE);
        layoutPPFCalculator.setVisibility(View.GONE);
        layoutGoldCalculator.setVisibility(View.VISIBLE);
    }

    // ==================== FD CALCULATIONS ====================

    /**
     * Calculates FD returns comparing simple and compound interest.
     */
    private void calculateFD() {
        // Get input values
        String amountStr = etFDAmount.getText().toString().trim();
        String rateStr = etFDRate.getText().toString().trim();
        String tenureStr = etFDTenure.getText().toString().trim();

        // Validate inputs
        if (amountStr.isEmpty()) {
            etFDAmount.setError(getString(R.string.error_empty_fields));
            etFDAmount.requestFocus();
            return;
        }
        if (rateStr.isEmpty()) {
            etFDRate.setError(getString(R.string.error_empty_fields));
            etFDRate.requestFocus();
            return;
        }
        if (tenureStr.isEmpty()) {
            etFDTenure.setError(getString(R.string.error_empty_fields));
            etFDTenure.requestFocus();
            return;
        }

        try {
            double principal = Double.parseDouble(amountStr);
            double rate = Double.parseDouble(rateStr);
            int tenure = Integer.parseInt(tenureStr);

            // Validate ranges
            if (principal <= 0 || rate < 0 || tenure <= 0) {
                Toast.makeText(this, "Values must be positive", Toast.LENGTH_SHORT).show();
                return;
            }

            // Calculate using FinanceCalculator utility
            double[] results = FinanceCalculator.calculateFDDetails(principal, rate, tenure);

            double simpleMaturity = results[0];
            double compoundMaturity = results[1];
            double simpleInterest = results[2];
            double compoundInterest = results[3];
            double extraEarnings = results[4];

            // Display results
            tvFDSimpleMaturity.setText(FinanceCalculator.formatCurrency(simpleMaturity));
            tvFDSimpleInterest.setText("Interest: " + FinanceCalculator.formatCurrency(simpleInterest));
            tvFDCompoundMaturity.setText(FinanceCalculator.formatCurrency(compoundMaturity));
            tvFDCompoundInterest.setText("Interest: " + FinanceCalculator.formatCurrency(compoundInterest));
            tvFDExtraEarnings.setText(FinanceCalculator.formatCurrency(extraEarnings));

            // Show results layout
            layoutFDResults.setVisibility(View.VISIBLE);

        } catch (NumberFormatException e) {
            Toast.makeText(this, getString(R.string.error_invalid_input), Toast.LENGTH_SHORT).show();
        }
    }

    // ==================== PPF CALCULATIONS ====================

    /**
     * Calculates PPF returns for 15-year tenure.
     */
    private void calculatePPF() {
        // Get input values
        String depositStr = etPPFDeposit.getText().toString().trim();

        // Validate inputs
        if (depositStr.isEmpty()) {
            etPPFDeposit.setError(getString(R.string.error_empty_fields));
            etPPFDeposit.requestFocus();
            return;
        }

        try {
            double yearlyDeposit = Double.parseDouble(depositStr);

            // Validate ranges
            if (yearlyDeposit <= 0) {
                Toast.makeText(this, "Deposit must be positive", Toast.LENGTH_SHORT).show();
                return;
            }

            // Warn if exceeding max limit
            if (yearlyDeposit > FinanceCalculator.PPF_MAX_DEPOSIT) {
                Toast.makeText(this, "Note: Max PPF deposit is ₹1,50,000/year", Toast.LENGTH_LONG).show();
            }

            // Calculate using FinanceCalculator utility
            double[] results = FinanceCalculator.calculatePPFDetails(yearlyDeposit);

            double totalDeposit = results[0];
            double maturityAmount = results[1];
            double interestEarned = results[2];

            // Display results
            tvPPFTotalDeposit.setText(FinanceCalculator.formatCurrency(totalDeposit));
            tvPPFMaturity.setText(FinanceCalculator.formatCurrency(maturityAmount));
            tvPPFInterest.setText(FinanceCalculator.formatCurrency(interestEarned));

            // Show results layout
            layoutPPFResults.setVisibility(View.VISIBLE);

        } catch (NumberFormatException e) {
            Toast.makeText(this, getString(R.string.error_invalid_input), Toast.LENGTH_SHORT).show();
        }
    }

    // ==================== INVESTMENT COMPARISON ====================

    /**
     * Compares different investment options.
     */
    private void compareInvestments() {
        // Get input values
        String amountStr = etInvestmentAmount.getText().toString().trim();
        String durationStr = etInvestmentDuration.getText().toString().trim();

        // Validate inputs
        if (amountStr.isEmpty()) {
            etInvestmentAmount.setError(getString(R.string.error_empty_fields));
            etInvestmentAmount.requestFocus();
            return;
        }
        if (durationStr.isEmpty()) {
            etInvestmentDuration.setError(getString(R.string.error_empty_fields));
            etInvestmentDuration.requestFocus();
            return;
        }

        try {
            double principal = Double.parseDouble(amountStr);
            int years = Integer.parseInt(durationStr);

            // Validate ranges
            if (principal <= 0 || years <= 0) {
                Toast.makeText(this, "Values must be positive", Toast.LENGTH_SHORT).show();
                return;
            }

            // Calculate using FinanceCalculator utility
            // Rates: Gold 8%, FD 7%, Equity Moderate 12%, Equity Aggressive 15%
            double[][] results = FinanceCalculator.compareInvestments(
                    principal, FinanceCalculator.TYPICAL_RETURNS, years);

            // Display results
            tvGoldReturn.setText(FinanceCalculator.formatCurrency(results[0][1]));
            tvFDReturn.setText(FinanceCalculator.formatCurrency(results[1][1]));
            tvEquityModerateReturn.setText(FinanceCalculator.formatCurrency(results[2][1]));
            tvEquityAggressiveReturn.setText(FinanceCalculator.formatCurrency(results[3][1]));

            // Show results layout
            layoutInvestmentResults.setVisibility(View.VISIBLE);

        } catch (NumberFormatException e) {
            Toast.makeText(this, getString(R.string.error_invalid_input), Toast.LENGTH_SHORT).show();
        }
    }
}
