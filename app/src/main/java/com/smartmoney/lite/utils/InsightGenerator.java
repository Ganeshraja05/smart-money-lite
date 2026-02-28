package com.smartmoney.lite.utils;

import com.smartmoney.lite.model.Expense;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * InsightGenerator - Rule-based "Smart" Expense Insights
 * 
 * This class provides intelligent feedback about spending patterns using
 * simple rule-based logic. No AI or ML required!
 * 
 * HOW IT WORKS:
 * -------------
 * 1. Analyze expense data by category
 * 2. Apply predefined rules to detect patterns
 * 3. Generate human-readable insight messages
 * 
 * RULES IMPLEMENTED:
 * ------------------
 * - Highest spending category
 * - Category exceeding 50% of total
 * - Zero spending categories
 * - Budget overflow warnings
 * 
 * @author SmartMoney Lite Team
 * @version 1.0
 */
public class InsightGenerator {

    // Insight types for styling
    public static final int TYPE_INFO = 0;
    public static final int TYPE_WARNING = 1;
    public static final int TYPE_SUCCESS = 2;
    public static final int TYPE_TIP = 3;

    /**
     * Generates spending insights based on expense data.
     * 
     * @param expenses List of expenses to analyze
     * @return List of insight strings with type markers
     */
    public static List<String[]> generateInsights(List<Expense> expenses) {
        List<String[]> insights = new ArrayList<>();
        
        if (expenses == null || expenses.isEmpty()) {
            insights.add(new String[]{"💡 Start tracking expenses to get insights!", String.valueOf(TYPE_INFO)});
            return insights;
        }

        // Calculate totals by category
        Map<String, Double> categoryTotals = new HashMap<>();
        double totalSpent = 0;
        
        for (Expense expense : expenses) {
            String category = expense.getCategory();
            double current = categoryTotals.getOrDefault(category, 0.0);
            categoryTotals.put(category, current + expense.getAmount());
            totalSpent += expense.getAmount();
        }

        if (totalSpent == 0) {
            insights.add(new String[]{"💡 No spending recorded yet!", String.valueOf(TYPE_INFO)});
            return insights;
        }

        // Find highest spending category
        String highestCategory = null;
        double highestAmount = 0;
        
        for (Map.Entry<String, Double> entry : categoryTotals.entrySet()) {
            if (entry.getValue() > highestAmount) {
                highestAmount = entry.getValue();
                highestCategory = entry.getKey();
            }
        }

        // Rule 1: Highest spending category
        if (highestCategory != null) {
            double percent = (highestAmount / totalSpent) * 100;
            String emoji = getCategoryEmoji(highestCategory);
            
            if (percent >= 50) {
                insights.add(new String[]{
                        emoji + " You spend most on " + highestCategory + " (" + 
                                String.format("%.0f", percent) + "% of total)",
                        String.valueOf(TYPE_WARNING)
                });
            } else {
                insights.add(new String[]{
                        emoji + " Top spending: " + highestCategory + " (" + 
                                FinanceCalculator.formatCurrency(highestAmount) + ")",
                        String.valueOf(TYPE_INFO)
                });
            }
        }

        // Rule 2: Check for category exceeding 40%
        for (Map.Entry<String, Double> entry : categoryTotals.entrySet()) {
            double percent = (entry.getValue() / totalSpent) * 100;
            if (percent > 40 && !entry.getKey().equals(highestCategory)) {
                insights.add(new String[]{
                        "📊 Consider reducing " + entry.getKey() + " spending",
                        String.valueOf(TYPE_TIP)
                });
            }
        }

        // Rule 3: Check for zero spending in any main category
        for (String category : Expense.CATEGORIES) {
            if (!categoryTotals.containsKey(category) || categoryTotals.get(category) == 0) {
                // This could be positive or just informational
                if (category.equals(Expense.CATEGORY_TRAVEL)) {
                    insights.add(new String[]{
                            "🏠 No travel expenses - staying local saves money!",
                            String.valueOf(TYPE_SUCCESS)
                    });
                }
            }
        }

        // Rule 4: Multiple small expenses tip
        if (expenses.size() > 10) {
            double avgExpense = totalSpent / expenses.size();
            if (avgExpense < 200) {
                insights.add(new String[]{
                        "💸 Many small expenses add up! Track discretionary spending.",
                        String.valueOf(TYPE_TIP)
                });
            }
        }

        // Rule 5: Total spending feedback
        if (totalSpent > 50000) {
            insights.add(new String[]{
                    "📈 High spending this month! Review big-ticket items.",
                    String.valueOf(TYPE_WARNING)
            });
        } else if (totalSpent < 5000 && expenses.size() >= 5) {
            insights.add(new String[]{
                    "✨ Great job keeping expenses low!",
                    String.valueOf(TYPE_SUCCESS)
            });
        }

        // Ensure at least one insight
        if (insights.isEmpty()) {
            insights.add(new String[]{
                    "📊 Your spending is balanced across categories.",
                    String.valueOf(TYPE_SUCCESS)
            });
        }

        return insights;
    }

    /**
     * Gets emoji for category.
     */
    private static String getCategoryEmoji(String category) {
        switch (category) {
            case Expense.CATEGORY_FOOD:
                return "🍔";
            case Expense.CATEGORY_TRAVEL:
                return "🚗";
            case Expense.CATEGORY_OTHERS:
                return "📦";
            default:
                return "💰";
        }
    }

    /**
     * Generates budget-specific insight.
     * 
     * @param budgetUsagePercent Percentage of budget used (0-100+)
     * @return Insight string with type
     */
    public static String[] getBudgetInsight(double budgetUsagePercent) {
        if (budgetUsagePercent <= 0) {
            return new String[]{"Set a monthly budget to track spending!", String.valueOf(TYPE_INFO)};
        } else if (budgetUsagePercent < 50) {
            return new String[]{"✅ Good control! " + String.format("%.0f", budgetUsagePercent) + "% of budget used.", String.valueOf(TYPE_SUCCESS)};
        } else if (budgetUsagePercent < 70) {
            return new String[]{"📊 " + String.format("%.0f", budgetUsagePercent) + "% of budget used. You're doing fine!", String.valueOf(TYPE_INFO)};
        } else if (budgetUsagePercent < 100) {
            return new String[]{"⚠️ Alert: " + String.format("%.0f", budgetUsagePercent) + "% of budget used. Slow down!", String.valueOf(TYPE_WARNING)};
        } else {
            return new String[]{"🚨 BUDGET EXCEEDED! " + String.format("%.0f", budgetUsagePercent) + "% used.", String.valueOf(TYPE_WARNING)};
        }
    }
}
