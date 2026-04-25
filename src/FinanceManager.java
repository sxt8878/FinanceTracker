import java.util.ArrayList;
import java.util.List;

/**
 * FinanceManager - the central class that manages all accounts.
 * Has a composition relationship with Account (the diamond on the UML diagram).
 * This means FinanceManager OWNS and controls its list of accounts —
 * if the FinanceManager is gone, so are the accounts.
 *
 * UML fields:
 *   - accounts : List<Account>
 *   - totalIncome : double
 *   - totalExpenses : double
 *
 * UML methods:
 *   + addAccount(ac: Account) : void
 *   + removeAccount(acId: String) : void
 *   + generateMonthlySummary() : String
 *   + checkLowBudgetAlerts() : List<String>
 *   + viewSummary() : String
 */
public class FinanceManager {

    // composition - FinanceManager owns these accounts (UML diamond relationship)
    private List<Account> accounts;
    private double totalIncome;
    private double totalExpenses;

    /**
     * Creates a new FinanceManager with no accounts yet.
     */
    public FinanceManager() {
        this.accounts = new ArrayList<>();
        this.totalIncome = 0.0;
        this.totalExpenses = 0.0;
    }

    // ─────────────────────────────────────────────
    //  ACCOUNT MANAGEMENT (from UML)
    // ─────────────────────────────────────────────

    /**
     * Adds an account to this manager.
     * Works for both SavingAccount and ExpenseAccount since they both extend Account.
     *
     * @param ac the account to add
     */
    public void addAccount(Account ac) {
        accounts.add(ac);
        System.out.println("Account added: " + ac);
    }

    /**
     * Removes an account by its ID.
     *
     * @param acId the account ID to remove
     */
    public void removeAccount(String acId) {
        Account found = findById(acId);
        if (found != null) {
            accounts.remove(found);
            System.out.println("Removed account: " + found.getAccountName());
        } else {
            System.out.println("No account found with ID: " + acId);
        }
    }

    // ─────────────────────────────────────────────
    //  TRANSACTIONS
    // ─────────────────────────────────────────────

    /**
     * Deposits income into a SavingAccount by name.
     *
     * @param accountName name of the savings account
     * @param amount      amount to deposit
     */
    public void depositIncome(String accountName, double amount) {
        Account acc = findByName(accountName);
        if (acc instanceof SavingAccount) {
            acc.deposit(amount);
            totalIncome += amount;
            System.out.printf("Deposited $%.2f into \"%s\". Balance: $%.2f%n",
                    amount, accountName, acc.getBalance());
        } else {
            System.out.println("Could not find savings account named: " + accountName);
        }
    }

    /**
     * Logs an expense to an ExpenseAccount by name.
     * Uses processTransaction which checks against the budget limit.
     *
     * @param categoryName name of the expense category
     * @param amount       amount spent
     */
    public void logExpense(String categoryName, double amount) {
        Account acc = findByName(categoryName);
        if (acc instanceof ExpenseAccount) {
            try {
                acc.processTransaction(amount);
                totalExpenses += amount;
                System.out.printf("Logged $%.2f to \"%s\". Remaining: $%.2f%n",
                        amount, categoryName,
                        ((ExpenseAccount) acc).getRemainingBudget());
            } catch (OverBudgetException e) {
                System.out.println("Over budget: " + e.getMessage());
            } catch (InsufficientFundsException e) {
                System.out.println("Insufficient funds: " + e.getMessage());
            }
        } else {
            System.out.println("Could not find expense account named: " + categoryName);
        }
    }

    /**
     * Applies monthly interest to all SavingAccounts in this manager.
     */
    public void applyInterestToAll() {
        for (Account acc : accounts) {
            if (acc instanceof SavingAccount) {
                ((SavingAccount) acc).applyInterest();
                System.out.printf("Interest applied to \"%s\". Balance: $%.2f%n",
                        acc.getAccountName(), acc.getBalance());
            }
        }
    }

    // ─────────────────────────────────────────────
    //  SUMMARIES (from UML)
    // ─────────────────────────────────────────────

    /**
     * Generates a monthly summary across all accounts.
     * The complex math of totaling everything up is hidden inside here (abstraction).
     *
     * @return formatted summary string
     */
    public String generateMonthlySummary() {
        double totalSavings = 0;
        double totalSpent = 0;
        double totalBudget = 0;

        for (Account acc : accounts) {
            if (acc instanceof SavingAccount) {
                totalSavings += acc.getBalance();
            } else if (acc instanceof ExpenseAccount) {
                totalSpent  += acc.getBalance();
                totalBudget += ((ExpenseAccount) acc).getBudgetLimit();
            }
        }

        double netFlow = totalIncome - totalSpent;

        StringBuilder sb = new StringBuilder();
        sb.append("\n╔══════════════════════════════════════╗\n");
        sb.append("║        MONTHLY FINANCE SUMMARY       ║\n");
        sb.append("╠══════════════════════════════════════╣\n");
        sb.append(String.format("  Total Income:        $%10.2f%n", totalIncome));
        sb.append(String.format("  Total Expenses:      $%10.2f%n", totalSpent));
        sb.append(String.format("  Total Budget Limit:  $%10.2f%n", totalBudget));
        sb.append(String.format("  Net Cash Flow:       $%10.2f%n", netFlow));
        sb.append(String.format("  Total Savings:       $%10.2f%n", totalSavings));
        sb.append("──────────────────────────────────────\n");

        // savings breakdown
        sb.append("  Savings Accounts:\n");
        for (Account acc : accounts) {
            if (acc instanceof SavingAccount) {
                sb.append(String.format("    %-18s $%.2f%n",
                        acc.getAccountName() + ":", acc.getBalance()));
            }
        }

        // expense breakdown
        sb.append("  Expense Categories:\n");
        for (Account acc : accounts) {
            if (acc instanceof ExpenseAccount) {
                ExpenseAccount ea = (ExpenseAccount) acc;
                double pct = ea.getBudgetLimit() > 0
                        ? (ea.getBalance() / ea.getBudgetLimit()) * 100 : 0;
                sb.append(String.format("    %-14s $%.2f / $%.2f (%.0f%%)%n",
                        ea.getCategoryName() + ":",
                        ea.getBalance(), ea.getBudgetLimit(), pct));
            }
        }

        sb.append("──────────────────────────────────────\n");
        if (netFlow >= 0) {
            sb.append("  Status: ON TRACK\n");
        } else {
            sb.append(String.format("  Status: OVER BUDGET by $%.2f%n", Math.abs(netFlow)));
        }
        sb.append("╚══════════════════════════════════════╝\n");
        return sb.toString();
    }

    /**
     * Checks all ExpenseAccounts and returns alerts for any that are
     * at 80% or more of their budget limit.
     *
     * @return list of warning strings (empty list if all is fine)
     */
    public List<String> checkLowBudgetAlerts() {
        List<String> alerts = new ArrayList<>();
        for (Account acc : accounts) {
            if (acc instanceof ExpenseAccount) {
                ExpenseAccount ea = (ExpenseAccount) acc;
                double pct = ea.getBudgetLimit() > 0
                        ? (ea.getBalance() / ea.getBudgetLimit()) * 100 : 0;
                if (pct >= 80) {
                    alerts.add("WARNING: \"" + ea.getCategoryName()
                            + "\" is at " + String.format("%.0f", pct)
                            + "% of its budget ($"
                            + String.format("%.2f", ea.getRemainingBudget())
                            + " remaining).");
                }
            }
        }
        return alerts;
    }

    /**
     * Simple method the user calls to see the summary printed out.
     * Hides the fact that generateMonthlySummary() is doing all the work (abstraction).
     *
     * @return formatted summary string
     */
    public String viewSummary() {
        return generateMonthlySummary();
    }

    // ─────────────────────────────────────────────
    //  DETAILED REPORTS
    // ─────────────────────────────────────────────

    /**
     * Prints a full detailed report for every account.
     */
    public void generateDetailedReports() {
        System.out.println("\n===== DETAILED REPORTS =====");
        for (Account acc : accounts) {
            System.out.println(acc.generateReport());
        }
    }

    /**
     * Resets all expense accounts for a new month.
     */
    public void resetMonth() {
        totalIncome = 0.0;
        totalExpenses = 0.0;
        for (Account acc : accounts) {
            if (acc instanceof ExpenseAccount) {
                ((ExpenseAccount) acc).resetMonthlySpending();
            }
        }
        System.out.println("Month has been reset.");
    }

    // ─────────────────────────────────────────────
    //  PRIVATE HELPERS
    // ─────────────────────────────────────────────

    /** Finds an account by its ID. Returns null if not found. */
    private Account findById(String id) {
        for (Account acc : accounts) {
            if (acc.getAccountId().equalsIgnoreCase(id)) return acc;
        }
        return null;
    }

    /** Finds an account by its name. Returns null if not found. */
    private Account findByName(String name) {
        for (Account acc : accounts) {
            if (acc.getAccountName().equalsIgnoreCase(name)) return acc;
        }
        return null;
    }

    // --- Getters ---
    public double getTotalIncome()   { return totalIncome; }
    public double getTotalExpenses() { return totalExpenses; }
    public List<Account> getAccounts() { return new ArrayList<>(accounts); }
}