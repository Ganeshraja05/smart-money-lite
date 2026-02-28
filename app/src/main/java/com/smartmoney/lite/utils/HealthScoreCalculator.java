package com.smartmoney.lite.utils;

import java.util.ArrayList;
import java.util.List;

/**
 * HealthScoreCalculator - Rule-based Financial Health Score Generator
 * 
 * Calculates a financial health score (0-100) based on:
 * - Expense Ratio (40% weight): How much income goes to expenses
 * - Savings Rate (30% weight): Percentage of income saved
 * - EMI Burden (30% weight): Portion of income going to EMIs
 * 
 * Score Categories:
 * - 0-40: Poor (🔴)
 * - 41-60: Average (🟡)
 * - 61-80: Good (🟢)
 * - 81-100: Excellent (🌟)
 * 
 * Looks AI-like without using AI!
 * 
 * @author SmartMoney Lite Team
 * @version 1.0
 */
public class HealthScoreCalculator {

    // Score category constants
    public static final int CATEGORY_POOR = 0;
    public static final int CATEGORY_AVERAGE = 1;
    public static final int CATEGORY_GOOD = 2;
    public static final int CATEGORY_EXCELLENT = 3;

    // Score thresholds
    private static final int THRESHOLD_POOR = 40;
    private static final int THRESHOLD_AVERAGE = 60;
    private static final int THRESHOLD_GOOD = 80;

    // Weight factors
    private static final double WEIGHT_EXPENSE_RATIO = 0.40;
    private static final double WEIGHT_SAVINGS_RATE = 0.30;
    private static final double WEIGHT_EMI_BURDEN = 0.30;

    /**
     * Result class containing score and breakdown details.
     */
    public static class HealthScoreResult {
        public final int totalScore;
        public final int expenseScore;
        public final int savingsScore;
        public final int emiScore;
        public final int category;
        public final String categoryName;
        public final String categoryEmoji;
        public final List<String> tips;
        public final List<String> strengths;

        public HealthScoreResult(int totalScore, int expenseScore, int savingsScore, 
                                  int emiScore, int category, String categoryName,
                                  String categoryEmoji, List<String> tips, List<String> strengths) {
            this.totalScore = totalScore;
            this.expenseScore = expenseScore;
            this.savingsScore = savingsScore;
            this.emiScore = emiScore;
            this.category = category;
            this.categoryName = categoryName;
            this.categoryEmoji = categoryEmoji;
            this.tips = tips;
            this.strengths = strengths;
        }
    }

    /**
     * Calculates the financial health score.
     * 
     * @param monthlyIncome Total monthly income
     * @param monthlyExpenses Total monthly expenses (excluding savings and EMI)
     * @param monthlySavings Amount saved each month
     * @param monthlyEmi Total EMI payments per month
     * @return HealthScoreResult with score breakdown and tips
     */
    public static HealthScoreResult calculateScore(double monthlyIncome, double monthlyExpenses, 
                                                    double monthlySavings, double monthlyEmi) {
        // Validate inputs
        if (monthlyIncome <= 0) {
            return new HealthScoreResult(0, 0, 0, 0, CATEGORY_POOR, "Poor", "🔴",
                    List.of("Please enter a valid income"), new ArrayList<>());
        }

        // Calculate individual scores (each out of 100)
        int expenseScore = calculateExpenseRatioScore(monthlyIncome, monthlyExpenses);
        int savingsScore = calculateSavingsRateScore(monthlyIncome, monthlySavings);
        int emiScore = calculateEmiBurdenScore(monthlyIncome, monthlyEmi);

        // Calculate weighted total score
        int totalScore = (int) Math.round(
                expenseScore * WEIGHT_EXPENSE_RATIO +
                savingsScore * WEIGHT_SAVINGS_RATE +
                emiScore * WEIGHT_EMI_BURDEN
        );

        // Ensure score is within bounds
        totalScore = Math.max(0, Math.min(100, totalScore));

        // Determine category
        int category = getCategory(totalScore);
        String categoryName = getCategoryName(category);
        String categoryEmoji = getCategoryEmoji(category);

        // Generate personalized tips and strengths
        List<String> tips = generateTips(expenseScore, savingsScore, emiScore, 
                monthlyIncome, monthlyExpenses, monthlySavings, monthlyEmi);
        List<String> strengths = generateStrengths(expenseScore, savingsScore, emiScore);

        return new HealthScoreResult(totalScore, expenseScore, savingsScore, emiScore,
                category, categoryName, categoryEmoji, tips, strengths);
    }

    /**
     * Calculates expense ratio score.
     * Formula: ((Income - Expenses) / Income) * 100
     * Better score when expenses are lower relative to income.
     */
    private static int calculateExpenseRatioScore(double income, double expenses) {
        if (income <= 0) return 0;
        
        double expenseRatio = expenses / income;
        
        // Ideal: expenses < 50% of income = 100 points
        // Worst: expenses >= 100% of income = 0 points
        if (expenseRatio <= 0.3) return 100;  // Excellent
        if (expenseRatio <= 0.5) return 85;   // Very Good
        if (expenseRatio <= 0.6) return 70;   // Good
        if (expenseRatio <= 0.7) return 55;   // Average
        if (expenseRatio <= 0.8) return 40;   // Below Average
        if (expenseRatio <= 0.9) return 25;   // Poor
        return 10;  // Critical
    }

    /**
     * Calculates savings rate score.
     * Formula: (Savings / Income) * 100
     * Better score when savings are higher.
     */
    private static int calculateSavingsRateScore(double income, double savings) {
        if (income <= 0) return 0;
        
        double savingsRate = savings / income;
        
        // Ideal: savings >= 30% of income = 100 points
        if (savingsRate >= 0.30) return 100;  // Excellent
        if (savingsRate >= 0.25) return 90;   // Very Good
        if (savingsRate >= 0.20) return 80;   // Good
        if (savingsRate >= 0.15) return 65;   // Above Average
        if (savingsRate >= 0.10) return 50;   // Average
        if (savingsRate >= 0.05) return 35;   // Below Average
        if (savingsRate > 0) return 20;       // Poor
        return 0;  // No savings
    }

    /**
     * Calculates EMI burden score.
     * Formula: Lower EMI relative to income = higher score
     */
    private static int calculateEmiBurdenScore(double income, double emi) {
        if (income <= 0) return 0;
        if (emi <= 0) return 100;  // No EMI = Perfect score
        
        double emiRatio = emi / income;
        
        // Ideal: EMI < 20% of income
        if (emiRatio <= 0.10) return 95;   // Excellent
        if (emiRatio <= 0.20) return 80;   // Good
        if (emiRatio <= 0.30) return 65;   // Average
        if (emiRatio <= 0.40) return 50;   // Below Average
        if (emiRatio <= 0.50) return 35;   // Poor
        return 15;  // Critical (EMI > 50% income)
    }

    /**
     * Determines score category.
     */
    private static int getCategory(int score) {
        if (score <= THRESHOLD_POOR) return CATEGORY_POOR;
        if (score <= THRESHOLD_AVERAGE) return CATEGORY_AVERAGE;
        if (score <= THRESHOLD_GOOD) return CATEGORY_GOOD;
        return CATEGORY_EXCELLENT;
    }

    /**
     * Returns category display name.
     */
    public static String getCategoryName(int category) {
        switch (category) {
            case CATEGORY_POOR: return "Poor";
            case CATEGORY_AVERAGE: return "Average";
            case CATEGORY_GOOD: return "Good";
            case CATEGORY_EXCELLENT: return "Excellent";
            default: return "Unknown";
        }
    }

    /**
     * Returns category emoji.
     */
    public static String getCategoryEmoji(int category) {
        switch (category) {
            case CATEGORY_POOR: return "🔴";
            case CATEGORY_AVERAGE: return "🟡";
            case CATEGORY_GOOD: return "🟢";
            case CATEGORY_EXCELLENT: return "🌟";
            default: return "❓";
        }
    }

    /**
     * Returns category color resource name.
     */
    public static String getCategoryColor(int category) {
        switch (category) {
            case CATEGORY_POOR: return "error";
            case CATEGORY_AVERAGE: return "warning";
            case CATEGORY_GOOD: return "success";
            case CATEGORY_EXCELLENT: return "primary";
            default: return "text_secondary";
        }
    }

    /**
     * Generates personalized improvement tips based on weak areas.
     */
    private static List<String> generateTips(int expenseScore, int savingsScore, int emiScore,
                                              double income, double expenses, double savings, double emi) {
        List<String> tips = new ArrayList<>();

        // Expense-related tips
        if (expenseScore < 50) {
            double expenseRatio = expenses / income * 100;
            tips.add(String.format("💸 Your expenses are %.0f%% of income. Try reducing to under 50%%.", expenseRatio));
        } else if (expenseScore < 70) {
            tips.add("📉 Consider tracking discretionary spending to reduce unnecessary expenses.");
        }

        // Savings-related tips
        if (savingsScore < 50) {
            double idealSavings = income * 0.20;
            tips.add(String.format("💰 Aim to save at least ₹%.0f/month (20%% of income).", idealSavings));
        } else if (savingsScore < 80) {
            tips.add("🎯 Great start on savings! Try to reach 25% of your income.");
        }

        // EMI-related tips
        if (emiScore < 50) {
            tips.add("🏦 EMI burden is high. Consider consolidating or prepaying loans.");
        } else if (emiScore < 80 && emi > 0) {
            tips.add("💳 Managing EMIs well! Consider prepaying when possible.");
        }

        // General tips based on overall pattern
        if (tips.isEmpty()) {
            tips.add("✨ You're doing great! Keep up the good financial habits.");
        }

        // Add a motivational tip
        if (expenseScore >= 70 && savingsScore >= 70) {
            tips.add("🚀 Consider investing surplus funds for wealth growth.");
        }

        return tips;
    }

    /**
     * Generates strengths based on high-scoring areas.
     */
    private static List<String> generateStrengths(int expenseScore, int savingsScore, int emiScore) {
        List<String> strengths = new ArrayList<>();

        if (expenseScore >= 70) {
            strengths.add("✅ Excellent expense management");
        }
        if (savingsScore >= 70) {
            strengths.add("✅ Strong savings habit");
        }
        if (emiScore >= 80) {
            strengths.add("✅ Low debt burden");
        }
        if (expenseScore >= 85 && savingsScore >= 85 && emiScore >= 85) {
            strengths.add("🏆 Financial discipline master!");
        }

        return strengths;
    }

    /**
     * Gets a motivational message based on the score.
     */
    public static String getMotivationalMessage(int score) {
        if (score >= 81) {
            return "Outstanding! You're a financial superstar! 🌟";
        } else if (score >= 61) {
            return "Great job! Your finances are in good shape. 💪";
        } else if (score >= 41) {
            return "You're on the right track. Small changes can help! 📈";
        } else {
            return "Don't worry! Every journey starts with the first step. 🚶";
        }
    }
}
