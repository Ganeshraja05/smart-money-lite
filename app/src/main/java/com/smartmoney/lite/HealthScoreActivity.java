package com.smartmoney.lite;

import android.animation.ValueAnimator;
import android.os.Bundle;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.smartmoney.lite.utils.FinanceCalculator;
import com.smartmoney.lite.utils.HealthScoreCalculator;
import com.smartmoney.lite.utils.PreferencesManager;

import java.util.List;

/**
 * HealthScoreActivity - Financial Health Score Module
 * 
 * Calculates a comprehensive financial health score (0-100) based on:
 * - Expense Ratio (40% weight)
 * - Savings Rate (30% weight)
 * - EMI Burden (30% weight)
 * 
 * Features:
 * - Modern animated circular score display
 * - Category badges (Poor/Average/Good/Excellent)
 * - Personalized tips and strengths
 * - Auto-fills expenses from tracker
 * 
 * Looks AI-like without using AI!
 * 
 * @author SmartMoney Lite Team
 * @version 1.0
 */
public class HealthScoreActivity extends AppCompatActivity {

    // ==================== UI COMPONENTS ====================
    
    // Input fields
    private EditText etIncome;
    private EditText etExpenses;
    private EditText etSavings;
    private EditText etEmi;
    private Button btnCalculateScore;
    
    // Score display
    private CardView cardScore;
    private ProgressBar progressScore;
    private ProgressBar progressScoreBackground;
    private TextView tvScore;
    private TextView tvCategoryEmoji;
    private TextView tvCategoryName;
    private TextView tvMotivation;
    
    // Breakdown
    private CardView cardBreakdown;
    private ProgressBar progressExpense;
    private ProgressBar progressSavings;
    private ProgressBar progressEmi;
    private TextView tvExpenseScore;
    private TextView tvSavingsScore;
    private TextView tvEmiScore;
    
    // Tips and Strengths
    private CardView cardTips;
    private CardView cardStrengths;
    private TextView tvTips;
    private TextView tvStrengths;

    // ==================== DATA COMPONENTS ====================
    
    private PreferencesManager preferencesManager;

    // ==================== LIFECYCLE METHODS ====================

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_health_score);

        // Set action bar title
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(R.string.health_score_title);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // Initialize preferences manager
        preferencesManager = PreferencesManager.getInstance(this);

        // Initialize UI components
        initializeViews();
        
        // Setup click listeners
        setupClickListeners();
        
        // Auto-fill expenses from tracker if available
        autoFillExpenses();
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
        etIncome = findViewById(R.id.etIncome);
        etExpenses = findViewById(R.id.etExpenses);
        etSavings = findViewById(R.id.etSavings);
        etEmi = findViewById(R.id.etEmi);
        btnCalculateScore = findViewById(R.id.btnCalculateScore);
        
        // Score display
        cardScore = findViewById(R.id.cardScore);
        progressScore = findViewById(R.id.progressScore);
        progressScoreBackground = findViewById(R.id.progressScoreBackground);
        tvScore = findViewById(R.id.tvScore);
        tvCategoryEmoji = findViewById(R.id.tvCategoryEmoji);
        tvCategoryName = findViewById(R.id.tvCategoryName);
        tvMotivation = findViewById(R.id.tvMotivation);
        
        // Breakdown
        cardBreakdown = findViewById(R.id.cardBreakdown);
        progressExpense = findViewById(R.id.progressExpense);
        progressSavings = findViewById(R.id.progressSavings);
        progressEmi = findViewById(R.id.progressEmi);
        tvExpenseScore = findViewById(R.id.tvExpenseScore);
        tvSavingsScore = findViewById(R.id.tvSavingsScore);
        tvEmiScore = findViewById(R.id.tvEmiScore);
        
        // Tips and Strengths
        cardTips = findViewById(R.id.cardTips);
        cardStrengths = findViewById(R.id.cardStrengths);
        tvTips = findViewById(R.id.tvTips);
        tvStrengths = findViewById(R.id.tvStrengths);
    }

    /**
     * Sets up click listeners for buttons.
     */
    private void setupClickListeners() {
        btnCalculateScore.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateHealthScore();
            }
        });
    }

    /**
     * Auto-fills expenses from expense tracker if available.
     */
    private void autoFillExpenses() {
        double currentMonthExpenses = preferencesManager.getCurrentMonthTotal();
        if (currentMonthExpenses > 0) {
            etExpenses.setText(String.valueOf((int) currentMonthExpenses));
        }
    }

    // ==================== CALCULATION ====================

    /**
     * Calculates the health score and displays results.
     */
    private void calculateHealthScore() {
        // Validate and get inputs
        String incomeStr = etIncome.getText().toString().trim();
        String expensesStr = etExpenses.getText().toString().trim();
        String savingsStr = etSavings.getText().toString().trim();
        String emiStr = etEmi.getText().toString().trim();

        if (incomeStr.isEmpty()) {
            etIncome.setError("Required");
            etIncome.requestFocus();
            return;
        }

        try {
            double income = Double.parseDouble(incomeStr);
            double expenses = expensesStr.isEmpty() ? 0 : Double.parseDouble(expensesStr);
            double savings = savingsStr.isEmpty() ? 0 : Double.parseDouble(savingsStr);
            double emi = emiStr.isEmpty() ? 0 : Double.parseDouble(emiStr);

            if (income <= 0) {
                etIncome.setError("Must be greater than 0");
                return;
            }

            // Calculate health score
            HealthScoreCalculator.HealthScoreResult result = 
                    HealthScoreCalculator.calculateScore(income, expenses, savings, emi);

            // Display results with animations
            displayResults(result);

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter valid numbers", Toast.LENGTH_SHORT).show();
        }
    }

    // ==================== DISPLAY ====================

    /**
     * Displays the health score results with animations.
     */
    private void displayResults(HealthScoreCalculator.HealthScoreResult result) {
        // Show result cards
        cardScore.setVisibility(View.VISIBLE);
        cardBreakdown.setVisibility(View.VISIBLE);
        
        // Animate the main score
        animateScore(result.totalScore);
        
        // Set category display
        tvCategoryEmoji.setText(result.categoryEmoji);
        tvCategoryName.setText(result.categoryName);
        tvMotivation.setText(HealthScoreCalculator.getMotivationalMessage(result.totalScore));
        
        // Set breakdown scores with animation
        animateProgress(progressExpense, result.expenseScore);
        animateProgress(progressSavings, result.savingsScore);
        animateProgress(progressEmi, result.emiScore);
        
        tvExpenseScore.setText(result.expenseScore + "/100");
        tvSavingsScore.setText(result.savingsScore + "/100");
        tvEmiScore.setText(result.emiScore + "/100");
        
        // Display tips
        if (!result.tips.isEmpty()) {
            cardTips.setVisibility(View.VISIBLE);
            tvTips.setText(formatList(result.tips));
        } else {
            cardTips.setVisibility(View.GONE);
        }
        
        // Display strengths
        if (!result.strengths.isEmpty()) {
            cardStrengths.setVisibility(View.VISIBLE);
            tvStrengths.setText(formatList(result.strengths));
        } else {
            cardStrengths.setVisibility(View.GONE);
        }

        // Update progress bar color based on category
        updateScoreColor(result.category);
    }

    /**
     * Animates the main score counter and circular progress.
     */
    private void animateScore(int targetScore) {
        // Animate number counter
        ValueAnimator animator = ValueAnimator.ofInt(0, targetScore);
        animator.setDuration(1500);
        animator.setInterpolator(new DecelerateInterpolator());
        animator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator animation) {
                int value = (int) animation.getAnimatedValue();
                tvScore.setText(String.valueOf(value));
                progressScore.setProgress(value);
            }
        });
        animator.start();
    }

    /**
     * Animates a progress bar to target value.
     */
    private void animateProgress(ProgressBar progressBar, int targetProgress) {
        ValueAnimator animator = ValueAnimator.ofInt(0, targetProgress);
        animator.setDuration(1000);
        animator.setInterpolator(new DecelerateInterpolator());
        animator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator animation) {
                progressBar.setProgress((int) animation.getAnimatedValue());
            }
        });
        animator.start();
    }

    /**
     * Updates the score circle color based on category.
     */
    private void updateScoreColor(int category) {
        int colorRes;
        switch (category) {
            case HealthScoreCalculator.CATEGORY_POOR:
                colorRes = R.color.error;
                break;
            case HealthScoreCalculator.CATEGORY_AVERAGE:
                colorRes = R.color.warning;
                break;
            case HealthScoreCalculator.CATEGORY_GOOD:
                colorRes = R.color.success;
                break;
            case HealthScoreCalculator.CATEGORY_EXCELLENT:
                colorRes = R.color.primary;
                break;
            default:
                colorRes = R.color.text_secondary;
        }
        
        progressScore.setProgressTintList(getResources().getColorStateList(colorRes, getTheme()));
    }

    /**
     * Formats a list of strings for display.
     */
    private String formatList(List<String> items) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < items.size(); i++) {
            sb.append(items.get(i));
            if (i < items.size() - 1) {
                sb.append("\n\n");
            }
        }
        return sb.toString();
    }
}
