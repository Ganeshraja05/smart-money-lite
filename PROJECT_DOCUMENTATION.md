# SmartMoney Lite - Project Documentation

## College-Ready Project Abstract

### ABSTRACT

**SmartMoney Lite** is a lightweight Android application developed in Java that serves as a personal finance planner for everyday users. The application addresses three critical aspects of personal finance management: expense tracking, loan/investment calculations, and retirement planning.

#### Problem Statement
In today's fast-paced world, individuals struggle to track their daily expenses, understand loan implications, and plan for retirement. Existing solutions are often complex, require internet connectivity, or depend on external databases, making them unsuitable for simple personal use.

#### Solution
SmartMoney Lite provides an offline-first, database-free solution that uses SharedPreferences with JSON serialization for data persistence. This innovative approach eliminates the complexity of database management while providing reliable data storage.

#### Key Features
1. **Expense Tracker**: Track daily expenses across three categories (Food, Travel, Others) with real-time totals and category-wise breakdown.
2. **Loan & SIP Calculator**: Calculate EMI for loans and future value for SIP investments using industry-standard financial formulas.
3. **Retirement Planner**: Plan retirement corpus with inflation-adjusted calculations and suggested monthly investment amounts.

#### Technology Stack
- **Language**: Java
- **Platform**: Android (Min SDK 21, Target SDK 34)
- **IDE**: Android Studio
- **Data Storage**: SharedPreferences + JSON
- **UI Framework**: Material Design Components

#### Unique Aspects
- No database dependency (SQLite, Room, Firebase)
- Completely offline functionality
- Clean, interview-ready architecture
- Well-documented code with formula explanations

#### Conclusion
SmartMoney Lite demonstrates how complex financial calculations can be implemented in a simple, user-friendly Android application without relying on external dependencies or databases. The project is ideal for educational purposes and serves as an excellent example of Android application development.

---

## Project Structure (Visual)

```
SmartMoneyLite/
├── 📁 app/
│   ├── 📁 src/main/
│   │   ├── 📁 java/com/smartmoney/lite/
│   │   │   │
│   │   │   ├── 📄 MainActivity.java              ← Navigation Hub
│   │   │   ├── 📄 ExpenseTrackerActivity.java    ← Module 1: Expense Tracking
│   │   │   ├── 📄 LoanSipCalculatorActivity.java ← Module 2: EMI & SIP Calculator
│   │   │   ├── 📄 RetirementPlannerActivity.java ← Module 3: Retirement Planning
│   │   │   │
│   │   │   ├── 📁 utils/
│   │   │   │   ├── 📄 FinanceCalculator.java     ← All Financial Formulas
│   │   │   │   └── 📄 PreferencesManager.java    ← SharedPreferences + JSON
│   │   │   │
│   │   │   └── 📁 model/
│   │   │       └── 📄 Expense.java               ← Data Model
│   │   │
│   │   ├── 📁 res/
│   │   │   ├── 📁 layout/
│   │   │   │   ├── 📄 activity_main.xml
│   │   │   │   ├── 📄 activity_expense_tracker.xml
│   │   │   │   ├── 📄 activity_loan_sip_calculator.xml
│   │   │   │   └── 📄 activity_retirement_planner.xml
│   │   │   │
│   │   │   ├── 📁 values/
│   │   │   │   ├── 📄 colors.xml
│   │   │   │   ├── 📄 strings.xml
│   │   │   │   └── 📄 themes.xml
│   │   │   │
│   │   │   └── 📁 xml/
│   │   │       ├── 📄 backup_rules.xml
│   │   │       └── 📄 data_extraction_rules.xml
│   │   │
│   │   └── 📄 AndroidManifest.xml
│   │
│   ├── 📄 build.gradle
│   └── 📄 proguard-rules.pro
│
├── 📄 build.gradle
├── 📄 settings.gradle
└── 📄 gradle.properties
```

---

## App Flow Diagram (Text-Based)

```
╔══════════════════════════════════════════════════════════════════════════════╗
║                           SMARTMONEY LITE                                     ║
║                     Personal Finance Planner                                  ║
╚══════════════════════════════════════════════════════════════════════════════╝
                                    │
                                    ▼
┌──────────────────────────────────────────────────────────────────────────────┐
│                            MAIN ACTIVITY                                      │
│                        (Navigation Hub)                                       │
│                                                                              │
│   ┌────────────────────┐ ┌────────────────────┐ ┌────────────────────┐      │
│   │   💰 EXPENSE       │ │   🧮 LOAN & SIP    │ │   🏖️ RETIREMENT    │      │
│   │     TRACKER        │ │    CALCULATOR      │ │     PLANNER        │      │
│   │                    │ │                    │ │                    │      │
│   │ Track daily        │ │ Calculate EMI      │ │ Plan your          │      │
│   │ expenses           │ │ and SIP returns    │ │ retirement         │      │
│   └─────────┬──────────┘ └─────────┬──────────┘ └─────────┬──────────┘      │
└─────────────┼──────────────────────┼──────────────────────┼──────────────────┘
              │                      │                      │
              ▼                      ▼                      ▼
┌─────────────────────┐  ┌─────────────────────┐  ┌─────────────────────┐
│  EXPENSE TRACKER    │  │  LOAN/SIP CALC      │  │  RETIREMENT PLAN    │
│  ACTIVITY           │  │  ACTIVITY           │  │  ACTIVITY           │
│                     │  │                     │  │                     │
│  ┌───────────────┐  │  │  ┌───────────────┐  │  │  ┌───────────────┐  │
│  │ INPUTS:       │  │  │  │ TAB: LOAN     │  │  │  │ INPUTS:       │  │
│  │ • Amount      │  │  │  │ • Principal   │  │  │  │ • Current Age │  │
│  │ • Category    │  │  │  │ • Interest %  │  │  │  │ • Retire Age  │  │
│  │   (Dropdown)  │  │  │  │ • Tenure      │  │  │  │ • Monthly Exp │  │
│  │               │  │  │  │               │  │  │  │ • Inflation % │  │
│  │ [ADD EXPENSE] │  │  │  │ [CALCULATE]   │  │  │  │ • Return %    │  │
│  └───────────────┘  │  │  └───────────────┘  │  │  │               │  │
│                     │  │                     │  │  │ [CALCULATE]   │  │
│  ┌───────────────┐  │  │  ┌───────────────┐  │  │  └───────────────┘  │
│  │ DISPLAY:      │  │  │  │ TAB: SIP      │  │  │                     │
│  │               │  │  │  │ • Monthly Inv │  │  │  ┌───────────────┐  │
│  │ Total: ₹XXXXX │  │  │  │ • Return %    │  │  │  │ RESULTS:      │  │
│  │               │  │  │  │ • Duration    │  │  │  │               │  │
│  │ ─────────────│  │  │  │               │  │  │  │ Years: XX     │  │
│  │ Food:  ₹XXXX │  │  │  │ [CALCULATE]   │  │  │  │ Future: ₹XXX  │  │
│  │ Travel:₹XXXX │  │  │  └───────────────┘  │  │  │ Corpus: ₹XXX  │  │
│  │ Others:₹XXXX │  │  │                     │  │  │ SIP: ₹XXX     │  │
│  └───────────────┘  │  │  ┌───────────────┐  │  │  └───────────────┘  │
│                     │  │  │ RESULTS:      │  │  │                     │
│  [RESET ALL]        │  │  │ EMI/Maturity  │  │  │  [SAVE PLAN]        │
│                     │  │  │ Interest/Gain │  │  │  [LOAD PLAN]        │
│  ════════════════   │  │  │ Total Amount  │  │  │                     │
│  Data: JSON →       │  │  └───────────────┘  │  │  ════════════════   │
│  SharedPreferences  │  │                     │  │  Data: JSON → SP    │
│                     │  │  No persistence     │  │  (Optional)         │
└─────────────────────┘  └─────────────────────┘  └─────────────────────┘
              │                                               │
              ▼                                               ▼
┌─────────────────────────────────────────────────────────────────────────────┐
│                        SHARED PREFERENCES (Internal Storage)                 │
│                                                                             │
│   ┌─────────────────────────────────┐  ┌─────────────────────────────────┐ │
│   │ expenses_json:                  │  │ retirement_data_json:           │ │
│   │ [                               │  │ {                               │ │
│   │   {                             │  │   "currentAge": 30,             │ │
│   │     "amount": 500,              │  │   "retirementAge": 60,          │ │
│   │     "category": "Food",         │  │   "monthlyExpense": 50000,      │ │
│   │     "timestamp": 1706789012345  │  │   "inflationRate": 6,           │ │
│   │   },                            │  │   "expectedReturn": 12          │ │
│   │   ...                           │  │ }                               │ │
│   │ ]                               │  │                                 │ │
│   └─────────────────────────────────┘  └─────────────────────────────────┘ │
└─────────────────────────────────────────────────────────────────────────────┘
```

---

## Financial Formulas Reference

### 1. EMI (Equated Monthly Installment) Formula

```
EMI = [P × r × (1+r)^n] / [(1+r)^n - 1]

Where:
├── P = Principal loan amount
├── r = Monthly interest rate (Annual Rate / 12 / 100)
├── n = Total number of months (Years × 12)

Derived Values:
├── Total Payable = EMI × n
└── Total Interest = Total Payable - P
```

**Example:**
- Principal: ₹10,00,000
- Annual Rate: 10%
- Tenure: 10 years

```
r = 10 / 12 / 100 = 0.008333
n = 10 × 12 = 120 months
EMI = [10,00,000 × 0.008333 × (1.008333)^120] / [(1.008333)^120 - 1]
EMI ≈ ₹13,215/month

Total Payable = ₹13,215 × 120 = ₹15,85,800
Total Interest = ₹15,85,800 - ₹10,00,000 = ₹5,85,800
```

---

### 2. SIP (Systematic Investment Plan) Future Value Formula

```
FV = P × [((1+r)^n - 1) / r] × (1+r)

Where:
├── FV = Future Value (Maturity Amount)
├── P = Monthly investment amount
├── r = Monthly rate of return (Annual Return / 12 / 100)
├── n = Total number of months (Years × 12)

Note: The (1+r) at the end accounts for investments made at 
      the beginning of each month (annuity due).

Derived Values:
├── Total Invested = P × n
└── Wealth Gained = FV - Total Invested
```

**Example:**
- Monthly SIP: ₹10,000
- Annual Return: 12%
- Duration: 10 years

```
r = 12 / 12 / 100 = 0.01
n = 10 × 12 = 120 months
FV = 10,000 × [((1.01)^120 - 1) / 0.01] × 1.01
FV ≈ ₹23,23,391

Total Invested = ₹10,000 × 120 = ₹12,00,000
Wealth Gained = ₹23,23,391 - ₹12,00,000 = ₹11,23,391
```

---

### 3. Retirement Planning Formulas

#### 3.1 Inflation-Adjusted Future Expense
```
Future Expense = Current Expense × (1 + inflation)^years

Where:
├── Current Expense = Today's monthly expense
├── inflation = Annual inflation rate (as decimal)
└── years = Years until retirement
```

**Example:**
- Current Monthly Expense: ₹50,000
- Inflation Rate: 6%
- Years to Retirement: 25

```
Future Expense = 50,000 × (1.06)^25
Future Expense ≈ ₹2,14,594/month
```

#### 3.2 Required Corpus (4% Rule)
```
Required Corpus = (Future Monthly Expense × 12) / 0.04

The 4% rule: You can safely withdraw 4% of your corpus 
annually for 30 years without depleting it.
```

**Example:**
```
Annual Expense = ₹2,14,594 × 12 = ₹25,75,128
Required Corpus = ₹25,75,128 / 0.04 = ₹6,43,78,200
```

#### 3.3 Required Monthly SIP (Reverse SIP Formula)
```
P = FV × r / [((1+r)^n - 1) × (1+r)]

Where:
├── FV = Required Corpus (target amount)
├── r = Monthly return rate
├── n = Months until retirement
└── P = Required monthly SIP
```

**Example:**
```
Corpus = ₹6,43,78,200
Annual Return = 12%
Years = 25

r = 0.01, n = 300
P = 6,43,78,200 × 0.01 / [((1.01)^300 - 1) × 1.01]
P ≈ ₹34,120/month
```

---

## How Data Persistence Works (Without Database)

### The SharedPreferences + JSON Approach

Instead of using SQLite or Room database, SmartMoney Lite uses a simpler approach:

```
┌─────────────────────────────────────────────────────────────┐
│                    DATA FLOW DIAGRAM                        │
└─────────────────────────────────────────────────────────────┘

ADDING AN EXPENSE:
==================

         User Input                    PreferencesManager
              │                               │
              ▼                               ▼
    ┌─────────────────┐           ┌─────────────────────┐
    │ Amount: 500     │           │ 1. getString()      │
    │ Category: Food  │           │    ↓                │
    └────────┬────────┘           │ 2. Parse JSON to    │
             │                    │    ArrayList        │
             ▼                    │    ↓                │
    ┌─────────────────┐           │ 3. Add new expense  │
    │ Create Expense  │────────→  │    to ArrayList     │
    │ Object          │           │    ↓                │
    └─────────────────┘           │ 4. Convert to JSON  │
                                  │    ↓                │
                                  │ 5. putString()      │
                                  └──────────┬──────────┘
                                             │
                                             ▼
                                  ┌─────────────────────┐
                                  │  SharedPreferences  │
                                  │                     │
                                  │  expenses_json:     │
                                  │  "[{...},{...}]"    │
                                  └─────────────────────┘


JSON STRUCTURE:
===============

{
  "expenses_json": "[
    {\"amount\":500,\"category\":\"Food\",\"timestamp\":1706789012345},
    {\"amount\":1200,\"category\":\"Travel\",\"timestamp\":1706789112345},
    {\"amount\":300,\"category\":\"Others\",\"timestamp\":1706789212345}
  ]"
}
```

### Why This Approach?

| Aspect | SharedPreferences + JSON | SQLite/Room Database |
|--------|--------------------------|----------------------|
| Setup Complexity | Minimal | Requires schema, DAOs |
| Dependencies | None | Room annotations, etc. |
| Learning Curve | Easy | Moderate |
| Performance | Good for <1000 items | Better for large data |
| Query Support | Manual filtering | SQL queries |
| Migrations | Not needed | Required for schema changes |
| Backup/Export | Easy (one JSON string) | More complex |

### Trade-offs

**Pros of SharedPreferences + JSON:**
- No database schema to manage
- No migrations when adding fields
- Easy to understand and debug
- Complete data in a single string
- Perfect for small datasets

**Cons:**
- Entire dataset loaded into memory
- No complex queries (like "sum of last month")
- Slower for very large datasets
- No indexing

---

## Viva/Interview Questions & Answers

### Q1: Why did you choose SharedPreferences over SQLite for data storage?

**Answer:** 
SharedPreferences with JSON serialization was chosen because:
1. The app handles a small dataset (typically <100 expenses)
2. No complex queries are required (just totals and category sums)
3. It simplifies the codebase - no database schema, DAOs, or migrations
4. Data can be easily exported/backed up as a single JSON string
5. It demonstrates an alternative approach to data persistence

For a production app with thousands of records or complex queries, Room database would be more appropriate.

---

### Q2: Explain the EMI formula used in your application.

**Answer:**
EMI stands for Equated Monthly Installment. The formula is:

```
EMI = [P × r × (1+r)^n] / [(1+r)^n - 1]
```

Where:
- **P** = Principal loan amount
- **r** = Monthly interest rate (annual rate ÷ 12 ÷ 100)
- **n** = Total months (tenure in years × 12)

The formula derives from the time value of money concept, where we calculate the fixed monthly payment that would pay off both principal and interest over the loan tenure.

---

### Q3: How is SIP different from EMI calculation?

**Answer:**

| Aspect | EMI | SIP |
|--------|-----|-----|
| Purpose | Loan repayment | Investment growth |
| Money Flow | You pay the bank | You invest for yourself |
| Formula Type | Present value calculation | Future value calculation |
| Interest | You pay interest | You earn returns |
| Goal | Reduce debt | Build wealth |

EMI calculates how much to pay to clear a loan.
SIP calculates how much your investments will grow.

---

### Q4: What is the 4% rule in retirement planning?

**Answer:**
The 4% rule is a retirement planning guideline that suggests you can withdraw 4% of your retirement corpus annually without depleting it over a 30-year retirement period.

**Example:** If you need ₹12,00,000 per year in retirement:
- Required Corpus = ₹12,00,000 ÷ 0.04 = ₹3,00,00,000 (₹3 Crore)

The rule assumes a balanced investment portfolio that grows at a rate exceeding the withdrawal rate plus inflation.

---

### Q5: How do you handle configuration changes (screen rotation) in your app?

**Answer:**
The app handles configuration changes through Android's default behavior:
1. **Data Persistence**: All expense data is stored in SharedPreferences, so it survives configuration changes
2. **UI Refresh**: `onResume()` is called after configuration change, which triggers `refreshDisplay()` to reload data
3. **Input Fields**: Android automatically saves EditText content with IDs during configuration changes

For more complex scenarios, we could use ViewModel from Android Architecture Components.

---

### Q6: What architecture pattern does your app follow?

**Answer:**
The app follows a simplified **MVC-like pattern**:

- **Model**: `Expense.java` (data class) and `PreferencesManager.java` (data access)
- **View**: XML layout files
- **Controller**: Activity classes that handle user input and update views

For a more scalable app, I would recommend MVVM with:
- ViewModel for UI logic
- Repository for data operations
- LiveData for reactive UI updates

---

### Q7: How would you improve this app for production use?

**Answer:**
1. **Database Migration**: Replace SharedPreferences with Room database for better query support
2. **Architecture**: Implement MVVM with ViewModel and LiveData
3. **Dependency Injection**: Use Hilt or Dagger for dependency management
4. **Testing**: Add unit tests for FinanceCalculator and integration tests for Activities
5. **Charts**: Add pie charts for expense breakdown using MPAndroidChart
6. **Export**: Allow CSV/PDF export of expense data
7. **Categories**: Allow custom categories with icons and colors
8. **Recurring Expenses**: Support for monthly recurring expenses
9. **Budget Alerts**: Notifications when spending exceeds budget
10. **Multi-Currency**: Support for different currencies

---

### Q8: Explain the singleton pattern used in PreferencesManager.

**Answer:**
```java
private static PreferencesManager instance;

public static synchronized PreferencesManager getInstance(Context context) {
    if (instance == null) {
        instance = new PreferencesManager(context);
    }
    return instance;
}
```

**Why Singleton?**
1. **Single Source of Truth**: Only one instance manages SharedPreferences
2. **Memory Efficiency**: Avoids creating multiple objects
3. **Thread Safety**: `synchronized` ensures thread-safe initialization
4. **Context Handling**: Uses application context to prevent memory leaks

---

### Q9: How does your app handle input validation?

**Answer:**
The app validates inputs at multiple levels:

1. **XML Level**: `inputType="numberDecimal"` restricts input to numbers
2. **Logic Level**: 
   - Empty field checks with error messages
   - Range validation (age between 18-100, inflation 0-20%, etc.)
   - Logical validation (retirement age > current age)
3. **Error Display**: Uses `EditText.setError()` for inline error messages
4. **Toast Messages**: For general feedback

---

### Q10: What happens if the user uninstalls and reinstalls the app?

**Answer:**
All data stored in SharedPreferences is **deleted** when the app is uninstalled. This is because:
1. SharedPreferences uses internal storage `/data/data/package_name/shared_prefs/`
2. Android clears this directory on uninstall

To preserve data across reinstalls, we could:
1. Enable Auto Backup in AndroidManifest (already configured with backup_rules.xml)
2. Implement cloud sync (Firebase, etc.)
3. Provide manual export/import functionality

---

## Permissions Required

```xml
<!-- SmartMoney Lite requires NO special permissions! -->

<!-- Explanation: -->
<!-- SharedPreferences uses internal app storage that doesn't require permissions -->
<!-- The app works completely offline - no INTERNET permission needed -->
<!-- No camera, location, contacts, or external storage access required -->

<!-- This makes the app: -->
<!-- ✓ Privacy-friendly -->
<!-- ✓ Lightweight -->
<!-- ✓ Easy to install (no permission prompts) -->
```

---

## How to Run the Project

### Prerequisites
- Android Studio (Arctic Fox or later)
- JDK 8 or higher
- Android SDK 21 or higher

### Steps
1. Open Android Studio
2. Select "Open an Existing Project"
3. Navigate to `smart money lite` folder
4. Wait for Gradle sync to complete
5. Click Run (▶) or press Shift+F10
6. Select an emulator or connected device
7. App will install and launch

### Build APK
1. Go to Build → Build Bundle(s) / APK(s) → Build APK(s)
2. APK will be generated in `app/build/outputs/apk/debug/`

---

## Quality Checklist ✓

| Check | Status |
|-------|--------|
| No database (SQLite, Room, Firebase) | ✅ |
| All formulas are mathematically correct | ✅ |
| SharedPreferences + JSON for persistence | ✅ |
| Offline-only functionality | ✅ |
| Clean, readable code | ✅ |
| Well-commented code | ✅ |
| Material Design UI | ✅ |
| One Activity per module | ✅ |
| Utility class for calculations | ✅ |
| Helper class for preferences | ✅ |
| No unnecessary classes | ✅ |
| App explainable in < 3 minutes | ✅ |

---

*Documentation prepared for SmartMoney Lite v1.0*
*A College-Ready Android Finance Application*
