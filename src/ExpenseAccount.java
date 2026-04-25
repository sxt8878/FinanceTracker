/**
 * ExpenseAccount - child class of Account.
 * Represents a spending category like Food, Rent, or Entertainment.
 * Tracks how much has been spent and enforces a budget limit.
 *
 * Inherits everything from Account (balance, history, deposit, withdraw).
 * Adds its own unique fields: budgetLimit and categoryName.
 *
 * UML fields:
 *   - budgetLimit : double
 *   - categoryName : String
 * UML methods:
 *   + getBudgetLimit() : double
 *   + setBudgetLimit(limit: double) : void
 *   + withdraw(amount: double) : void
 *   + generateReport() : String
 */
public class ExpenseAccount extends Account {

    // unique to ExpenseAccount
    private double budgetLimit;
    private String categoryName;

    /**
     * Creates a new ExpenseAccount.
     *
     * @param accountId    unique id
     * @param categoryName the spending category (ex: "Food")
     * @param budgetLimit  maximum spending allowed per month
     */
    public ExpenseAccount(String accountId, String categoryName, double budgetLimit) {
        super(accountId, categoryName, 0.0); // expense accounts start at 0 spent
        this.categoryName = categoryName;
        this.budgetLimit = budgetLimit;
    }

    /**
     * processTransaction for an expense account means logging a spending amount.
     * Throws OverBudgetException if spending would exceed the budget limit.
     * This is the Transaction interface method being fulfilled here.
     *
     * @param amount the amount being spent
     * @throws OverBudgetException if this would exceed the budget limit
     */
    @Override
    public void processTransaction(double amount)
            throws OverBudgetException, InsufficientFundsException {
        if (getBalance() + amount > budgetLimit) {
            double overage = (getBalance() + amount) - budgetLimit;
            throw new OverBudgetException(
                    "Spending $" + String.format("%.2f", amount)
                            + " in \"" + categoryName + "\" would exceed the $"
                            + String.format("%.2f", budgetLimit) + " limit by $"
                            + String.format("%.2f", overage) + ".");
        }
        // deposit() here is being used to track total spent (adds to running total)
        deposit(amount);
        addToHistory("Expense logged: $" + String.format("%.2f", amount)
                + " | Total Spent: $" + String.format("%.2f", getBalance())
                + " / $" + String.format("%.2f", budgetLimit));
    }

    /**
     * Overrides the parent withdraw() to add budget-limit checking.
     * In an ExpenseAccount, withdrawing money = spending money,
     * so we throw OverBudgetException if it would exceed the limit.
     * This matches the UML which shows withdraw() listed in ExpenseAccount.
     *
     * @param amount the amount being spent
     * @throws OverBudgetException        if spending would exceed the budget limit
     * @throws InsufficientFundsException required by parent signature
     */
    @Override
    public void withdraw(double amount) throws InsufficientFundsException {
        if (getBalance() + amount > budgetLimit) {
            double overage = (getBalance() + amount) - budgetLimit;
            // we wrap OverBudgetException message inside InsufficientFundsException
            // so the signature still matches the parent — both cases mean "can't spend this"
            throw new InsufficientFundsException(
                    "Spending $" + String.format("%.2f", amount)
                            + " in \"" + categoryName + "\" would exceed the $"
                            + String.format("%.2f", budgetLimit) + " limit by $"
                            + String.format("%.2f", overage) + ".");
        }
        // call parent withdraw to actually subtract and log it
        super.withdraw(amount);
        addToHistory("Budget check passed | Remaining: $"
                + String.format("%.2f", getRemainingBudget()));
    }

    /**
     * Returns how much budget is still available this month.
     * @return remaining budget
     */
    public double getRemainingBudget() {
        return budgetLimit - getBalance();
    }

    /**
     * Resets this category's spending at the start of a new month.
     */
    public void resetMonthlySpending() {
        addToHistory("-- Monthly reset. Previous total: $"
                + String.format("%.2f", getBalance()) + " --");
        setBalance(0.0);
    }

    /**
     * Generates a detailed report for this expense category.
     * @return formatted report string
     */
    @Override
    public String generateReport() {
        double pct = budgetLimit > 0 ? (getBalance() / budgetLimit) * 100 : 0;
        StringBuilder sb = new StringBuilder();
        sb.append("======== EXPENSE ACCOUNT REPORT ========\n");
        sb.append("Category:   ").append(categoryName)
                .append(" (").append(getAccountId()).append(")\n");
        sb.append(String.format("Budget:     $%.2f%n", budgetLimit));
        sb.append(String.format("Spent:      $%.2f (%.0f%%)%n", getBalance(), pct));
        sb.append(String.format("Remaining:  $%.2f%n", getRemainingBudget()));
        sb.append("-------- History --------\n");
        for (String entry : getHistory()) {
            sb.append("  - ").append(entry).append("\n");
        }
        sb.append("========================================\n");
        return sb.toString();
    }

    // --- Getters/Setters from UML ---
    public double getBudgetLimit()               { return budgetLimit; }
    public void setBudgetLimit(double limit)     { this.budgetLimit = limit; }
    public String getCategoryName()              { return categoryName; }
}