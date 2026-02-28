package com.smartmoney.lite;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.google.android.material.tabs.TabLayout;
import com.smartmoney.lite.utils.FinanceCalculator;

/**
 * LoanSipCalculatorActivity - Module 2: Loan & SIP Calculator
 * 
 * This activity provides two calculators in a tabbed interface:
 * 
 * 1. LOAN CALCULATOR (EMI):
 *    - Inputs: Principal amount, Interest rate (% p.a.), Tenure (years)
 *    - Outputs: Monthly EMI, Total Interest, Total Payable
 *    - Formula: EMI = [P × r × (1+r)^n] / [(1+r)^n - 1]
 * 
 * 2. SIP CALCULATOR (Systematic Investment Plan):
 *    - Inputs: Monthly investment, Expected return (% p.a.), Duration (years)
 *    - Outputs: Total Invested, Maturity Amount, Wealth Gained
 *    - Formula: FV = P × [((1+r)^n - 1) / r] × (1+r)
 * 
 * NO DATA PERSISTENCE REQUIRED:
 * This module is calculation-only. Results are displayed but not stored.
 * Users can recalculate as many times as needed.
 * 
 * @author SmartMoney Lite Team
 * @version 1.0
 */
public class LoanSipCalculatorActivity extends AppCompatActivity {

    // ==================== UI COMPONENTS ====================
    
    // Tab Layout
    private TabLayout tabLayout;
    
    // Loan Calculator Views
    private LinearLayout layoutLoanCalculator;
    private EditText etPrincipal;
    private EditText etInterestRate;
    private EditText etTenure;
    private Button btnCalculateLoan;
    private CardView layoutLoanResults;
    private TextView tvEmi;
    private TextView tvTotalInterest;
    private TextView tvTotalPayable;
    
    // SIP Calculator Views
    private LinearLayout layoutSipCalculator;
    private EditText etMonthlyInvestment;
    private EditText etExpectedReturn;
    private EditText etDuration;
    private Button btnCalculateSip;
    private CardView layoutSipResults;
    private TextView tvTotalInvested;
    private TextView tvMaturityAmount;
    private TextView tvWealthGained;

    // ==================== LIFECYCLE METHODS ====================

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_loan_sip_calculator);

        // Set action bar title
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(R.string.loan_sip_title);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // Initialize UI components
        initializeViews();
        
        // Setup tab listener
        setupTabListener();
        
        // Setup click listeners
        setupClickListeners();
        
        // Show loan calculator by default
        showLoanCalculator();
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
        
        // Loan Calculator Views
        layoutLoanCalculator = findViewById(R.id.layoutLoanCalculator);
        etPrincipal = findViewById(R.id.etPrincipal);
        etInterestRate = findViewById(R.id.etInterestRate);
        etTenure = findViewById(R.id.etTenure);
        btnCalculateLoan = findViewById(R.id.btnCalculateLoan);
        layoutLoanResults = findViewById(R.id.layoutLoanResults);
        tvEmi = findViewById(R.id.tvEmi);
        tvTotalInterest = findViewById(R.id.tvTotalInterest);
        tvTotalPayable = findViewById(R.id.tvTotalPayable);
        
        // SIP Calculator Views
        layoutSipCalculator = findViewById(R.id.layoutSipCalculator);
        etMonthlyInvestment = findViewById(R.id.etMonthlyInvestment);
        etExpectedReturn = findViewById(R.id.etExpectedReturn);
        etDuration = findViewById(R.id.etDuration);
        btnCalculateSip = findViewById(R.id.btnCalculateSip);
        layoutSipResults = findViewById(R.id.layoutSipResults);
        tvTotalInvested = findViewById(R.id.tvTotalInvested);
        tvMaturityAmount = findViewById(R.id.tvMaturityAmount);
        tvWealthGained = findViewById(R.id.tvWealthGained);
    }

    /**
     * Sets up the tab selection listener.
     */
    private void setupTabListener() {
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                if (tab.getPosition() == 0) {
                    showLoanCalculator();
                } else {
                    showSipCalculator();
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
        // Loan Calculate Button
        btnCalculateLoan.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateLoan();
            }
        });

        // SIP Calculate Button
        btnCalculateSip.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateSip();
            }
        });
    }

    // ==================== TAB SWITCHING ====================

    /**
     * Shows the loan calculator view and hides SIP calculator.
     */
    private void showLoanCalculator() {
        layoutLoanCalculator.setVisibility(View.VISIBLE);
        layoutSipCalculator.setVisibility(View.GONE);
    }

    /**
     * Shows the SIP calculator view and hides loan calculator.
     */
    private void showSipCalculator() {
        layoutLoanCalculator.setVisibility(View.GONE);
        layoutSipCalculator.setVisibility(View.VISIBLE);
    }

    // ==================== LOAN CALCULATIONS ====================

    /**
     * Calculates EMI and displays results.
     * 
     * EMI FORMULA EXPLANATION:
     * EMI = [P × r × (1+r)^n] / [(1+r)^n - 1]
     * 
     * Where:
     * P = Principal loan amount
     * r = Monthly interest rate (annual rate / 12 / 100)
     * n = Total number of monthly payments (tenure in years × 12)
     * 
     * Example:
     * Principal: ₹10,00,000
     * Annual Rate: 10%
     * Tenure: 10 years
     * 
     * r = 10 / 12 / 100 = 0.00833
     * n = 10 × 12 = 120 months
     * EMI = [10,00,000 × 0.00833 × (1.00833)^120] / [(1.00833)^120 - 1]
     * EMI ≈ ₹13,215
     */
    private void calculateLoan() {
        // Get input values
        String principalStr = etPrincipal.getText().toString().trim();
        String rateStr = etInterestRate.getText().toString().trim();
        String tenureStr = etTenure.getText().toString().trim();

        // Validate inputs
        if (principalStr.isEmpty()) {
            etPrincipal.setError(getString(R.string.error_empty_fields));
            etPrincipal.requestFocus();
            return;
        }
        if (rateStr.isEmpty()) {
            etInterestRate.setError(getString(R.string.error_empty_fields));
            etInterestRate.requestFocus();
            return;
        }
        if (tenureStr.isEmpty()) {
            etTenure.setError(getString(R.string.error_empty_fields));
            etTenure.requestFocus();
            return;
        }

        try {
            double principal = Double.parseDouble(principalStr);
            double annualRate = Double.parseDouble(rateStr);
            int tenureYears = Integer.parseInt(tenureStr);

            // Validate ranges
            if (principal <= 0 || annualRate < 0 || tenureYears <= 0) {
                etPrincipal.setError("Values must be positive");
                return;
            }

            // Calculate using FinanceCalculator utility
            double[] results = FinanceCalculator.calculateLoanDetails(
                    principal, annualRate, tenureYears);

            double emi = results[0];
            double totalInterest = results[1];
            double totalPayable = results[2];

            // Display results
            tvEmi.setText(FinanceCalculator.formatCurrency(emi));
            tvTotalInterest.setText(FinanceCalculator.formatCurrency(totalInterest));
            tvTotalPayable.setText(FinanceCalculator.formatCurrency(totalPayable));

            // Show results layout
            layoutLoanResults.setVisibility(View.VISIBLE);

        } catch (NumberFormatException e) {
            etPrincipal.setError(getString(R.string.error_invalid_input));
        }
    }

    // ==================== SIP CALCULATIONS ====================

    /**
     * Calculates SIP maturity and displays results.
     * 
     * SIP FORMULA EXPLANATION:
     * FV = P × [((1+r)^n - 1) / r] × (1+r)
     * 
     * Where:
     * FV = Future Value (Maturity Amount)
     * P = Monthly investment amount
     * r = Monthly rate of return (annual return / 12 / 100)
     * n = Total number of months (duration in years × 12)
     * 
     * The (1+r) at the end is because SIP investments are made at the
     * beginning of each month (annuity due), not the end.
     * 
     * Example:
     * Monthly Investment: ₹10,000
     * Annual Return: 12%
     * Duration: 10 years
     * 
     * r = 12 / 12 / 100 = 0.01
     * n = 10 × 12 = 120 months
     * FV = 10,000 × [((1.01)^120 - 1) / 0.01] × 1.01
     * FV ≈ ₹23,23,391
     * 
     * Total Invested = ₹10,000 × 120 = ₹12,00,000
     * Wealth Gained = ₹23,23,391 - ₹12,00,000 = ₹11,23,391
     */
    private void calculateSip() {
        // Get input values
        String investmentStr = etMonthlyInvestment.getText().toString().trim();
        String returnStr = etExpectedReturn.getText().toString().trim();
        String durationStr = etDuration.getText().toString().trim();

        // Validate inputs
        if (investmentStr.isEmpty()) {
            etMonthlyInvestment.setError(getString(R.string.error_empty_fields));
            etMonthlyInvestment.requestFocus();
            return;
        }
        if (returnStr.isEmpty()) {
            etExpectedReturn.setError(getString(R.string.error_empty_fields));
            etExpectedReturn.requestFocus();
            return;
        }
        if (durationStr.isEmpty()) {
            etDuration.setError(getString(R.string.error_empty_fields));
            etDuration.requestFocus();
            return;
        }

        try {
            double monthlyInvestment = Double.parseDouble(investmentStr);
            double annualReturn = Double.parseDouble(returnStr);
            int durationYears = Integer.parseInt(durationStr);

            // Validate ranges
            if (monthlyInvestment <= 0 || annualReturn < 0 || durationYears <= 0) {
                etMonthlyInvestment.setError("Values must be positive");
                return;
            }

            // Calculate using FinanceCalculator utility
            double[] results = FinanceCalculator.calculateSIPDetails(
                    monthlyInvestment, annualReturn, durationYears);

            double totalInvested = results[0];
            double maturityAmount = results[1];
            double wealthGained = results[2];

            // Display results
            tvTotalInvested.setText(FinanceCalculator.formatCurrency(totalInvested));
            tvMaturityAmount.setText(FinanceCalculator.formatCurrency(maturityAmount));
            tvWealthGained.setText(FinanceCalculator.formatCurrency(wealthGained));

            // Show results layout
            layoutSipResults.setVisibility(View.VISIBLE);

        } catch (NumberFormatException e) {
            etMonthlyInvestment.setError(getString(R.string.error_invalid_input));
        }
    }
}
