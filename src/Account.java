import java.util.ArrayList;
import java.util.List;

/**
 * Account - Abstract base class for all account types.
 * Implements the Transaction interface, meaning every account
 * must define how it processes a transaction.
 *
 * Fields match UML exactly:
 *   - accountId : String
 *   - accountName : String
 *   - balance : double
 *   - history : List<String>
 *
 * This class cannot be created on its own (abstract).
 * SavingAccount and ExpenseAccount both inherit from this.
 */
public abstract class Account implements Transaction {

    // private fields - only accessible through getters/setters (encapsulation)
    private String accountId;
    private String accountName;
    private double balance;
    private List<String> history;

    /**
     * Sets up the basic info every account needs.
     * Called by child classes using super().
     *
     * @param accountId   unique id for this account
     * @param accountName display name for this account
     * @param balance     starting balance
     */
    public Account(String accountId, String accountName, double balance) {
        this.accountId = accountId;
        this.accountName = accountName;
        this.balance = balance;
        this.history = new ArrayList<>();
        history.add("Account opened with balance: $" + String.format("%.2f", balance));
    }

    // --- Methods shown in UML ---

    /**
     * Returns the current balance.
     * @return balance
     */
    public double getBalance() {
        return balance;
    }

    /**
     * Returns the account name.
     * @return accountName
     */
    public String getAccountName() {
        return accountName;
    }

    /**
     * Adds money into this account.
     * @param amount how much to deposit
     */
    public void deposit(double amount) {
        balance += amount;
        history.add("Deposit: +$" + String.format("%.2f", amount)
                + " | Balance: $" + String.format("%.2f", balance));
    }

    /**
     * Takes money out of this account.
     * @param amount how much to withdraw
     * @throws InsufficientFundsException if balance would go below zero
     */
    public void withdraw(double amount) throws InsufficientFundsException {
        if (amount > balance) {
            throw new InsufficientFundsException(
                    "Cannot withdraw $" + String.format("%.2f", amount)
                            + " — only $" + String.format("%.2f", balance) + " available.");
        }
        balance -= amount;
        history.add("Withdrawal: -$" + String.format("%.2f", amount)
                + " | Balance: $" + String.format("%.2f", balance));
    }

    /**
     * Abstract method - each account type generates its own report.
     * Required by the UML and the rubric.
     * @return formatted report string
     */
    public abstract String generateReport();

    // processTransaction is from the Transaction interface.
    // Each child class defines what that means for their account type.

    // --- Protected helper so child classes can log their own entries ---
    protected void addToHistory(String entry) {
        history.add(entry);
    }

    // --- Protected setter so child classes can update the balance directly ---
    protected void setBalance(double balance) {
        this.balance = balance;
    }

    // --- Getters ---
    public String getAccountId()         { return accountId; }
    public List<String> getHistory()     { return new ArrayList<>(history); }

    @Override
    public String toString() {
        return "[" + accountId + "] " + accountName
                + " | Balance: $" + String.format("%.2f", balance);
    }
}