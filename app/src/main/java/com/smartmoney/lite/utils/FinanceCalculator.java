package com.smartmoney.lite.utils;

/**
 * FinanceCalculator - Utility class containing all financial calculation methods
 * 
 * This class provides static methods for:
 * 1. EMI (Equated Monthly Installment) calculations for loans
 * 2. SIP (Systematic Investment Plan) future value calculations
 * 3. Retirement corpus and planning calculations
 * 
 * All methods are static as they don't require object state.
 * 
 * @author SmartMoney Lite Team
 * @version 1.0
 */
public class FinanceCalculator {

    // Private constructor to prevent instantiation
    private FinanceCalculator() {
        throw new UnsupportedOperationException("Utility class - cannot be instantiated");
    }

    // ==================== LOAN EMI CALCULATIONS ====================

    /**
     * Calculates EMI (Equated Monthly Installment) for a loan.
     * 
     * Formula: EMI = [P × r × (1+r)^n] / [(1+r)^n - 1]
     * 
     * @param principal      The loan principal amount
     * @param annualRate     Annual interest rate in percentage (e.g., 10 for 10%)
     * @param tenureYears    Loan tenure in years
     * @return               Monthly EMI amount
     */
    public static double calculateEMI(double principal, double annualRate, int tenureYears) {
        // Convert annual rate to monthly rate (divide by 12 and by 100 for percentage)
        double monthlyRate = annualRate / 12 / 100;
        
        // Total number of monthly payments
        int totalMonths = tenureYears * 12;
        
        // Handle edge case: 0% interest rate
        if (monthlyRate == 0) {
            return principal / totalMonths;
        }
        
        // EMI formula: [P × r × (1+r)^n] / [(1+r)^n - 1]
        double power = Math.pow(1 + monthlyRate, totalMonths);
        double emi = principal * monthlyRate * power / (power - 1);
        
        return emi;
    }

    /**
     * Calculates total interest payable over the loan tenure.
     * 
     * @param principal      The loan principal amount
     * @param annualRate     Annual interest rate in percentage
     * @param tenureYears    Loan tenure in years
     * @return               Total interest amount
     */
    public static double calculateTotalInterest(double principal, double annualRate, int tenureYears) {
        double emi = calculateEMI(principal, annualRate, tenureYears);
        int totalMonths = tenureYears * 12;
        double totalPayable = emi * totalMonths;
        return totalPayable - principal;
    }

    /**
     * Calculates total amount payable (principal + interest).
     * 
     * @param principal      The loan principal amount
     * @param annualRate     Annual interest rate in percentage
     * @param tenureYears    Loan tenure in years
     * @return               Total payable amount
     */
    public static double calculateTotalPayable(double principal, double annualRate, int tenureYears) {
        double emi = calculateEMI(principal, annualRate, tenureYears);
        int totalMonths = tenureYears * 12;
        return emi * totalMonths;
    }

    /**
     * Returns complete loan calculation results as an array.
     * 
     * @param principal      The loan principal amount
     * @param annualRate     Annual interest rate in percentage
     * @param tenureYears    Loan tenure in years
     * @return               Array: [EMI, Total Interest, Total Payable]
     */
    public static double[] calculateLoanDetails(double principal, double annualRate, int tenureYears) {
        double emi = calculateEMI(principal, annualRate, tenureYears);
        int totalMonths = tenureYears * 12;
        double totalPayable = emi * totalMonths;
        double totalInterest = totalPayable - principal;
        
        return new double[]{emi, totalInterest, totalPayable};
    }

    // ==================== SIP CALCULATIONS ====================

    /**
     * Calculates SIP (Systematic Investment Plan) maturity amount.
     * 
     * Formula: FV = P × [((1+r)^n - 1) / r] × (1+r)
     * 
     * This uses the future value of annuity due formula (investment at beginning of period).
     * 
     * @param monthlyInvestment  Monthly SIP amount
     * @param annualReturn       Expected annual return rate in percentage (e.g., 12 for 12%)
     * @param years              Investment duration in years
     * @return                   Maturity amount (future value)
     */
    public static double calculateSIPMaturity(double monthlyInvestment, double annualReturn, int years) {
        // Convert annual return to monthly return
        double monthlyRate = annualReturn / 12 / 100;
        
        // Total number of months
        int totalMonths = years * 12;
        
        // Handle edge case: 0% return
        if (monthlyRate == 0) {
            return monthlyInvestment * totalMonths;
        }
        
        // SIP Future Value formula: P × [((1+r)^n - 1) / r] × (1+r)
        double power = Math.pow(1 + monthlyRate, totalMonths);
        double maturityAmount = monthlyInvestment * ((power - 1) / monthlyRate) * (1 + monthlyRate);
        
        return maturityAmount;
    }

    /**
     * Calculates total amount invested in SIP.
     * 
     * @param monthlyInvestment  Monthly SIP amount
     * @param years              Investment duration in years
     * @return                   Total invested amount
     */
    public static double calculateTotalInvested(double monthlyInvestment, int years) {
        return monthlyInvestment * years * 12;
    }

    /**
     * Calculates wealth gained from SIP (profit/returns).
     * 
     * @param monthlyInvestment  Monthly SIP amount
     * @param annualReturn       Expected annual return rate in percentage
     * @param years              Investment duration in years
     * @return                   Wealth gained (maturity - invested)
     */
    public static double calculateWealthGained(double monthlyInvestment, double annualReturn, int years) {
        double maturity = calculateSIPMaturity(monthlyInvestment, annualReturn, years);
        double invested = calculateTotalInvested(monthlyInvestment, years);
        return maturity - invested;
    }

    /**
     * Returns complete SIP calculation results as an array.
     * 
     * @param monthlyInvestment  Monthly SIP amount
     * @param annualReturn       Expected annual return rate in percentage
     * @param years              Investment duration in years
     * @return                   Array: [Total Invested, Maturity Amount, Wealth Gained]
     */
    public static double[] calculateSIPDetails(double monthlyInvestment, double annualReturn, int years) {
        double totalInvested = calculateTotalInvested(monthlyInvestment, years);
        double maturityAmount = calculateSIPMaturity(monthlyInvestment, annualReturn, years);
        double wealthGained = maturityAmount - totalInvested;
        
        return new double[]{totalInvested, maturityAmount, wealthGained};
    }

    // ==================== RETIREMENT PLANNING CALCULATIONS ====================

    /**
     * Calculates inflation-adjusted future monthly expense.
     * 
     * Formula: Future Expense = Current Expense × (1 + inflation)^years
     * 
     * @param currentMonthlyExpense  Current monthly expense
     * @param inflationRate          Expected annual inflation rate in percentage
     * @param yearsToRetirement      Number of years until retirement
     * @return                       Inflation-adjusted future monthly expense
     */
    public static double calculateFutureExpense(double currentMonthlyExpense, 
                                                 double inflationRate, 
                                                 int yearsToRetirement) {
        double inflationDecimal = inflationRate / 100;
        return currentMonthlyExpense * Math.pow(1 + inflationDecimal, yearsToRetirement);
    }

    /**
     * Calculates required retirement corpus using 4% safe withdrawal rule.
     * 
     * The 4% rule suggests you can safely withdraw 4% of your corpus annually
     * without depleting it over a 30-year retirement.
     * 
     * Formula: Corpus = (Future Annual Expense) / 0.04
     * 
     * @param futureMonthlyExpense   Inflation-adjusted future monthly expense
     * @return                       Required retirement corpus
     */
    public static double calculateRetirementCorpus(double futureMonthlyExpense) {
        double futureAnnualExpense = futureMonthlyExpense * 12;
        // Using 4% safe withdrawal rule
        return futureAnnualExpense / 0.04;
    }

    /**
     * Calculates required monthly SIP to achieve target corpus.
     * 
     * This is the reverse of SIP maturity calculation.
     * Formula: P = FV × r / [((1+r)^n - 1) × (1+r)]
     * 
     * @param targetCorpus      Target amount to achieve
     * @param annualReturn      Expected annual return rate in percentage
     * @param years             Number of years to invest
     * @return                  Required monthly SIP amount
     */
    public static double calculateRequiredMonthlySIP(double targetCorpus, 
                                                      double annualReturn, 
                                                      int years) {
        double monthlyRate = annualReturn / 12 / 100;
        int totalMonths = years * 12;
        
        // Handle edge case: 0% return
        if (monthlyRate == 0) {
            return targetCorpus / totalMonths;
        }
        
        // Reverse SIP formula: P = FV × r / [((1+r)^n - 1) × (1+r)]
        double power = Math.pow(1 + monthlyRate, totalMonths);
        double monthlySIP = targetCorpus * monthlyRate / ((power - 1) * (1 + monthlyRate));
        
        return monthlySIP;
    }

    /**
     * Returns complete retirement planning results as an array.
     * 
     * @param currentAge             Current age
     * @param retirementAge          Planned retirement age
     * @param currentMonthlyExpense  Current monthly expense
     * @param inflationRate          Expected annual inflation rate in percentage
     * @param expectedReturn         Expected annual return rate in percentage
     * @return                       Array: [Years to Retirement, Future Monthly Expense, 
     *                                       Required Corpus, Suggested Monthly SIP]
     */
    public static double[] calculateRetirementPlan(int currentAge, 
                                                    int retirementAge,
                                                    double currentMonthlyExpense, 
                                                    double inflationRate,
                                                    double expectedReturn) {
        int yearsToRetirement = retirementAge - currentAge;
        
        // Calculate inflation-adjusted future expense
        double futureMonthlyExpense = calculateFutureExpense(
                currentMonthlyExpense, inflationRate, yearsToRetirement);
        
        // Calculate required corpus
        double requiredCorpus = calculateRetirementCorpus(futureMonthlyExpense);
        
        // Calculate required monthly SIP
        double monthlySIP = calculateRequiredMonthlySIP(
                requiredCorpus, expectedReturn, yearsToRetirement);
        
        return new double[]{yearsToRetirement, futureMonthlyExpense, requiredCorpus, monthlySIP};
    }

    // ==================== UTILITY METHODS ====================

    /**
     * Formats a number to Indian currency format (₹).
     * Example: 1234567.89 -> "₹12,34,567.89"
     * 
     * @param amount  The amount to format
     * @return        Formatted string with ₹ symbol
     */
    public static String formatCurrency(double amount) {
        // Round to 2 decimal places
        amount = Math.round(amount * 100.0) / 100.0;
        
        // Convert to string and split by decimal
        String amountStr = String.format("%.2f", amount);
        String[] parts = amountStr.split("\\.");
        String integerPart = parts[0];
        String decimalPart = parts[1];
        
        // Add Indian number formatting (lakhs, crores pattern)
        StringBuilder formatted = new StringBuilder();
        int length = integerPart.length();
        
        if (length <= 3) {
            formatted.append(integerPart);
        } else {
            // Last 3 digits
            formatted.insert(0, integerPart.substring(length - 3));
            
            // Remaining digits in groups of 2
            int remaining = length - 3;
            int pos = 0;
            while (pos < remaining) {
                int end = remaining - pos;
                int start = Math.max(0, end - 2);
                formatted.insert(0, ",");
                formatted.insert(0, integerPart.substring(start, end));
                pos += 2;
            }
        }
        
        return "₹" + formatted.toString() + "." + decimalPart;
    }

    /**
     * Rounds a double to specified decimal places.
     * 
     * @param value   The value to round
     * @param places  Number of decimal places
     * @return        Rounded value
     */
    public static double round(double value, int places) {
        if (places < 0) throw new IllegalArgumentException("Decimal places must be non-negative");
        
        double factor = Math.pow(10, places);
        return Math.round(value * factor) / factor;
    }

    // ==================== FIXED DEPOSIT (FD) CALCULATIONS ====================

    /**
     * Calculates FD maturity amount using Simple Interest.
     * 
     * Formula: Maturity = Principal + (Principal × Rate × Time / 100)
     * 
     * @param principal    The deposit amount
     * @param annualRate   Annual interest rate in percentage
     * @param years        Tenure in years
     * @return             Maturity amount with simple interest
     */
    public static double calculateFDSimpleInterest(double principal, double annualRate, int years) {
        double interest = principal * annualRate * years / 100;
        return principal + interest;
    }

    /**
     * Calculates FD maturity amount using Compound Interest.
     * 
     * Formula: Maturity = Principal × (1 + Rate/n)^(n×Time)
     * where n = compounding frequency per year
     * 
     * @param principal           The deposit amount
     * @param annualRate          Annual interest rate in percentage
     * @param years               Tenure in years
     * @param compoundingPerYear  Number of times interest compounds per year (1=yearly, 4=quarterly, 12=monthly)
     * @return                    Maturity amount with compound interest
     */
    public static double calculateFDCompoundInterest(double principal, double annualRate, 
                                                      int years, int compoundingPerYear) {
        double ratePerPeriod = annualRate / 100 / compoundingPerYear;
        int totalPeriods = compoundingPerYear * years;
        return principal * Math.pow(1 + ratePerPeriod, totalPeriods);
    }

    /**
     * Returns complete FD calculation results comparing simple and compound interest.
     * 
     * @param principal    The deposit amount
     * @param annualRate   Annual interest rate in percentage
     * @param years        Tenure in years
     * @return             Array: [Simple Interest Maturity, Compound Interest Maturity (Quarterly), 
     *                            Simple Interest Earned, Compound Interest Earned, Extra Earnings from Compound]
     */
    public static double[] calculateFDDetails(double principal, double annualRate, int years) {
        double simpleMaturity = calculateFDSimpleInterest(principal, annualRate, years);
        double compoundMaturity = calculateFDCompoundInterest(principal, annualRate, years, 4); // Quarterly
        
        double simpleInterest = simpleMaturity - principal;
        double compoundInterest = compoundMaturity - principal;
        double extraEarnings = compoundInterest - simpleInterest;
        
        return new double[]{simpleMaturity, compoundMaturity, simpleInterest, compoundInterest, extraEarnings};
    }

    // ==================== PPF (PUBLIC PROVIDENT FUND) CALCULATIONS ====================

    /**
     * Current PPF interest rate as per Government of India (as of 2024).
     * This should be updated when the government revises rates.
     */
    public static final double PPF_INTEREST_RATE = 7.1;
    
    /**
     * PPF lock-in period in years.
     */
    public static final int PPF_TENURE_YEARS = 15;
    
    /**
     * Maximum annual PPF deposit allowed.
     */
    public static final double PPF_MAX_DEPOSIT = 150000;

    /**
     * Calculates PPF maturity amount for 15-year tenure.
     * 
     * PPF compounds annually. Each year's deposit earns interest from the following year.
     * Formula: Uses future value of annuity due formula
     * 
     * @param yearlyDeposit  Annual deposit amount (max ₹1,50,000)
     * @return               Maturity amount after 15 years
     */
    public static double calculatePPFMaturity(double yearlyDeposit) {
        return calculatePPFMaturity(yearlyDeposit, PPF_TENURE_YEARS);
    }

    /**
     * Calculates PPF maturity amount for custom tenure (for extensions).
     * 
     * @param yearlyDeposit  Annual deposit amount
     * @param years          Number of years
     * @return               Maturity amount
     */
    public static double calculatePPFMaturity(double yearlyDeposit, int years) {
        double rate = PPF_INTEREST_RATE / 100;
        double maturity = 0;
        
        // Each year's deposit earns compound interest for remaining years
        for (int year = 1; year <= years; year++) {
            int yearsRemaining = years - year + 1;
            maturity += yearlyDeposit * Math.pow(1 + rate, yearsRemaining);
        }
        
        return maturity;
    }

    /**
     * Returns complete PPF calculation results.
     * 
     * @param yearlyDeposit  Annual deposit amount
     * @return               Array: [Total Invested, Maturity Amount, Interest Earned]
     */
    public static double[] calculatePPFDetails(double yearlyDeposit) {
        return calculatePPFDetails(yearlyDeposit, PPF_TENURE_YEARS);
    }
    
    /**
     * Returns complete PPF calculation results for custom tenure.
     * 
     * @param yearlyDeposit  Annual deposit amount
     * @param years          Number of years
     * @return               Array: [Total Invested, Maturity Amount, Interest Earned]
     */
    public static double[] calculatePPFDetails(double yearlyDeposit, int years) {
        double totalInvested = yearlyDeposit * years;
        double maturityAmount = calculatePPFMaturity(yearlyDeposit, years);
        double interestEarned = maturityAmount - totalInvested;
        
        return new double[]{totalInvested, maturityAmount, interestEarned};
    }

    // ==================== GOLD/INVESTMENT CALCULATIONS ====================

    /**
     * Calculates future value of a lump sum investment.
     * 
     * Formula: FV = Principal × (1 + Rate/100)^Years
     * 
     * @param principal    Initial investment amount
     * @param annualReturn Expected annual return rate in percentage
     * @param years        Investment duration in years
     * @return             Future value of investment
     */
    public static double calculateInvestmentReturn(double principal, double annualReturn, int years) {
        return principal * Math.pow(1 + annualReturn / 100, years);
    }

    /**
     * Returns investment calculation details.
     * 
     * @param principal    Initial investment amount
     * @param annualReturn Expected annual return rate in percentage
     * @param years        Investment duration in years
     * @return             Array: [Principal, Future Value, Returns Earned, Return Percentage]
     */
    public static double[] calculateInvestmentDetails(double principal, double annualReturn, int years) {
        double futureValue = calculateInvestmentReturn(principal, annualReturn, years);
        double returns = futureValue - principal;
        double returnPercentage = (returns / principal) * 100;
        
        return new double[]{principal, futureValue, returns, returnPercentage};
    }

    /**
     * Compares multiple investment options with different expected returns.
     * 
     * @param principal   Initial investment amount
     * @param rates       Array of expected annual return rates
     * @param years       Investment duration in years
     * @return            2D Array: [rate index][Principal, Future Value, Returns, Return %]
     */
    public static double[][] compareInvestments(double principal, double[] rates, int years) {
        double[][] results = new double[rates.length][4];
        
        for (int i = 0; i < rates.length; i++) {
            results[i] = calculateInvestmentDetails(principal, rates[i], years);
        }
        
        return results;
    }

    /**
     * Standard investment return rates for comparison.
     * Gold, FD, Equity, Real Estate
     */
    public static final String[] INVESTMENT_TYPES = {"Gold", "FD", "Equity (Moderate)", "Equity (Aggressive)"};
    public static final double[] TYPICAL_RETURNS = {8.0, 7.0, 12.0, 15.0};
}
