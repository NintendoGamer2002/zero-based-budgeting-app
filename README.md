# Zero-Based Budgeting (ZBB) Web Application

A Java and Jakarta Server Pages (JSP) personal finance web application built around the **Zero-Based Budgeting (ZBB)** methodology, where every dollar of monthly take-home income is assigned a specific category until unallocated funds equal **$0.00** (`Income - Total Allocations = $0.00`).

---

## Architecture & Rubric Components

* **Model Layer (`com.budgetapp.model`):**
  * `CategoryType` *(Enum)*: Classifies budget categories (`FIXED_EXPENSE`, `VARIABLE_NECESSITY`, `DISCRETIONARY`, `SAVINGS`, `DEBT_PAYMENT`).
  * `BudgetItem` *(Abstract Class)*: Defines shared attributes (`name`, `amount`) and enforces the abstract `getSummary()` method across financial items.
  * `Category` *(Extends `BudgetItem`)*: Tracks allocated funds, spent amounts, remaining balance, and category type.
  * `Transaction` *(Extends `BudgetItem`)*: Logs individual expenses with timestamps and category links.
  * `Budget`: Manages monthly income, categories, transactions, and enforces the zero-sum balance rule.
  * `User`: Associates a unique username with their personal `Budget`.
* **Service Layer (`com.budgetapp.service`):**
  * `BudgetService`: Handles business logic, category-to-category fund transfers, expense logging, and uniquely serializes each user's data to `~/zbb_user_data/<username>.dat`.
* **Controller & View (`com.budgetapp.controller` & `src/main/webapp`):**
  * `BudgetServlet`: Processes HTTP POST/GET form requests and persists user updates.
  * `index.jsp` & `dashboard.jsp`: Interactive JSP graphical user interface.

---

## Prerequisites & Setup Instructions

1. **Software Required:**
   * Java Development Kit (**JDK 17** or newer)
   * **Apache Maven** (bundled with IntelliJ IDEA)
   * **Apache Tomcat 10.1+** (Jakarta EE 10 compatible)
2. **Clone & Build:**
   ```bash
   git clone https://github.com/NintendoGamer2002/zero-based-budgeting-app.git
   ```
   * Open the project folder in **IntelliJ IDEA** and allow Maven to load `pom.xml`.
3. **Configure & Run Tomcat:**
   * Open **Run > Edit Configurations... > `+` > Tomcat Server > Local**.
   * Under the **Deployment** tab, click **`+` > Artifact...** and select `zero-based-budgeting-app:war exploded` with Application Context `/`.
   * Click **Run** and open `http://localhost:8080/` in your browser.

---

## User Guide (How to Use the App)

1. **Sign In / Create Profile (`index.jsp`):** Enter any username (e.g., `Isaac`) and click **Open My Budget**. If the username exists, your saved budget loads automatically; otherwise, a new profile is created and saved uniquely to your user directory.
2. **Set Monthly Income:** Enter your monthly take-home pay under **1. Set Monthly Income** and click **Update Income**.
3. **Allocate Every Dollar to Zero:** Add categories (e.g., *Rent*, *Groceries*, *Savings*) under **2. Add Budget Category** until **Unallocated Funds** reaches **$0.00** (*Zero-Sum Balanced!*).
4. **Log Expenses:** Record spending under **3. Log an Expense** to deduct from a category's remaining balance and add an entry to **Recent Transactions**.
5. **Reallocate Funds:** If an unexpected expense occurs, use **4. Reallocate Funds** to move available money from one category to another while keeping your zero-based budget intact.
6. **Switch Users:** Click **Switch User** in the top-right corner to test loading a separate user's isolated budget data.
