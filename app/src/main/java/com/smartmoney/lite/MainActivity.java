package com.smartmoney.lite;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

/**
 * MainActivity - Navigation Hub for SmartMoney Lite
 * 
 * This is the main entry point of the application. It serves as a navigation
 * hub that allows users to access the six main modules:
 * 
 * 1. Expense Tracker - Track daily expenses by category
 * 2. Loan & SIP Calculator - Calculate EMI and SIP returns
 * 3. Retirement Planner - Plan retirement corpus
 * 4. Investment Calculator - FD, PPF & Gold calculators
 * 5. Goal Planner - Set and track financial goals
 * 6. Health Score - Check financial wellness
 * 
 * @author SmartMoney Lite Team
 * @version 1.3
 */
public class MainActivity extends AppCompatActivity {

    // UI Components - Cards for each module
    private CardView cardExpenseTracker;
    private CardView cardLoanSipCalculator;
    private CardView cardRetirementPlanner;
    private CardView cardInvestmentCalculator;
    private CardView cardGoalPlanner;
    private CardView cardHealthScore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize UI components
        initializeViews();
        
        // Setup click listeners
        setupClickListeners();
    }

    /**
     * Initializes all view references.
     * Called once in onCreate().
     */
    private void initializeViews() {
        cardExpenseTracker = findViewById(R.id.cardExpenseTracker);
        cardLoanSipCalculator = findViewById(R.id.cardLoanSipCalculator);
        cardRetirementPlanner = findViewById(R.id.cardRetirementPlanner);
        cardInvestmentCalculator = findViewById(R.id.cardInvestmentCalculator);
        cardGoalPlanner = findViewById(R.id.cardGoalPlanner);
        cardHealthScore = findViewById(R.id.cardHealthScore);
    }

    /**
     * Sets up click listeners for all navigation cards.
     * Each card opens its respective module activity.
     */
    private void setupClickListeners() {
        // Expense Tracker Card - Opens Module 1
        cardExpenseTracker.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openExpenseTracker();
            }
        });

        // Loan & SIP Calculator Card - Opens Module 2
        cardLoanSipCalculator.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openLoanSipCalculator();
            }
        });

        // Retirement Planner Card - Opens Module 3
        cardRetirementPlanner.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openRetirementPlanner();
            }
        });

        // Investment Calculator Card - Opens Module 4
        cardInvestmentCalculator.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openInvestmentCalculator();
            }
        });

        // Goal Planner Card - Opens Module 5
        cardGoalPlanner.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openGoalPlanner();
            }
        });

        // Health Score Card - Opens Module 6
        cardHealthScore.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openHealthScore();
            }
        });
    }

    /**
     * Opens the Expense Tracker module.
     * Module 1: Track daily expenses by category
     */
    private void openExpenseTracker() {
        Intent intent = new Intent(MainActivity.this, ExpenseTrackerActivity.class);
        startActivity(intent);
    }

    /**
     * Opens the Loan & SIP Calculator module.
     * Module 2: Calculate EMI and SIP returns
     */
    private void openLoanSipCalculator() {
        Intent intent = new Intent(MainActivity.this, LoanSipCalculatorActivity.class);
        startActivity(intent);
    }

    /**
     * Opens the Retirement Planner module.
     * Module 3: Plan retirement corpus
     */
    private void openRetirementPlanner() {
        Intent intent = new Intent(MainActivity.this, RetirementPlannerActivity.class);
        startActivity(intent);
    }

    /**
     * Opens the Investment Calculator module.
     * Module 4: FD, PPF & Gold calculator
     */
    private void openInvestmentCalculator() {
        Intent intent = new Intent(MainActivity.this, InvestmentCalculatorActivity.class);
        startActivity(intent);
    }

    /**
     * Opens the Goal Planner module.
     * Module 5: Set and track financial goals
     */
    private void openGoalPlanner() {
        Intent intent = new Intent(MainActivity.this, GoalPlannerActivity.class);
        startActivity(intent);
    }

    /**
     * Opens the Health Score module.
     * Module 6: Check financial wellness
     */
    private void openHealthScore() {
        Intent intent = new Intent(MainActivity.this, HealthScoreActivity.class);
        startActivity(intent);
    }
}
