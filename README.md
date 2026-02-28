# SmartMoney Lite 💰

A lightweight Android personal finance planner built with Java. No database, no internet - just simple, effective financial tools.

![Min SDK](https://img.shields.io/badge/Min%20SDK-21-green)
![Target SDK](https://img.shields.io/badge/Target%20SDK-34-blue)
![Language](https://img.shields.io/badge/Language-Java-orange)

## Features

### 📊 Expense Tracker
- Add expenses with amount and category
- Categories: Food, Travel, Others
- View total and category-wise breakdown
- Reset all data with confirmation

### 🧮 Loan & SIP Calculator
**Loan Calculator:**
- Calculate EMI (Equated Monthly Installment)
- View total interest and total payable

**SIP Calculator:**
- Calculate maturity amount
- View wealth gained from investments

### 🏖️ Retirement Planner
- Input current age, retirement age, expenses
- Calculate inflation-adjusted future expenses
- Get required corpus using 4% rule
- Find suggested monthly SIP

### 💰 Investment Calculator (NEW)
**FD Calculator:**
- Compare Simple vs Compound Interest
- Shows extra earnings from compound interest
- Quarterly compounding calculation

**PPF Calculator:**
- 15-year maturity projection
- Current rate: 7.1% p.a.
- Government rate information

**Gold/Investment Compare:**
- Compare Gold, FD, Equity returns
- Side-by-side comparison view
- Based on historical average returns

## Architecture

```
SmartMoneyLite/
├── app/src/main/java/com/smartmoney/lite/
│   ├── MainActivity.java                # Navigation hub
│   ├── ExpenseTrackerActivity.java      # Module 1
│   ├── LoanSipCalculatorActivity.java   # Module 2
│   ├── RetirementPlannerActivity.java   # Module 3
│   ├── InvestmentCalculatorActivity.java # Module 4 (NEW)
│   ├── utils/
│   │   ├── FinanceCalculator.java       # All formulas
│   │   └── PreferencesManager.java      # Data persistence
│   └── model/
│       └── Expense.java                 # Data model
```

## Data Storage

Uses **SharedPreferences + JSON** instead of database:
- No SQLite, Room, or Firebase
- Simple JSON serialization
- Perfect for small datasets
- Easy to backup and restore

## Requirements

- Android Studio Arctic Fox or later
- JDK 8+
- Min SDK 21 (Android 5.0)

## Getting Started

1. Clone or download the project
2. Open in Android Studio
3. Wait for Gradle sync
4. Run on emulator or device

## Formulas Used

### EMI Formula
```
EMI = [P × r × (1+r)^n] / [(1+r)^n - 1]
```

### SIP Future Value
```
FV = P × [((1+r)^n - 1) / r] × (1+r)
```

### Retirement Corpus (4% Rule)
```
Corpus = (Future Annual Expense) / 0.04
```

### FD Simple Interest
```
Maturity = Principal + (Principal × Rate × Time / 100)
```

### FD Compound Interest
```
Maturity = Principal × (1 + Rate/n)^(n×Time)
```

### PPF Maturity
```
Each year's deposit earns compound interest for remaining years
Rate: 7.1% p.a. (Government rate)
```

## Screenshots

*Run the app to see the beautiful Material Design UI!*

## License

This project is created for educational purposes.

---

Made with ❤️ for learning Android development

