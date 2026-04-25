/**
 * SavingAccount - child class of Account.
 * Represents a savings account that earns monthly interest.
 *
 * Inherits everything from Account (balance, deposit, withdraw, history).
 * Adds its own unique field: interestRate.
 *
 * UML fields:
 *   - interestRate : double
 * UML methods:
 *   + applyInterest() : void
 *   + generateReport() : String
 */
public class SavingAccount extends Account {

    // unique to SavingAccount - not in the parent
    private double interestRate;

    /**
     * Creates a new SavingAccount.
     *
     * @param accountId    unique id
     * @param accountName  display name
     * @param balance      starting balance
     * @param interestRate monthly interest rate (ex: 0.03 = 3%)
     */
    public SavingAccount(String accountId, String accountName,
                         double balance, double interestRate) {
        super(accountId, accountName, balance); // pass shared fields up to Account
        this.interestRate = interestRate;
    }

    /**
     * Applies monthly interest to the current balance.
     * Interest earned = balance * interestRate.
     */
    public void applyInterest() {
        double interest = getBalance() * interestRate;
        setBalance(getBalance() + interest);
        addToHistory("Interest applied ("
                + String.format("%.1f", interestRate * 100) + "%): +$"
                + String.format("%.2f", interest)
                + " | New Balance: $" + String.format("%.2f", getBalance()));
    }

    /**
     * processTransaction for a savings account means making a deposit.
     * This is the Transaction interface method being fulfilled here.
     *
     * @param amount the amount to deposit
     */
    @Override
    public void processTransaction(double amount)
            throws OverBudgetException, InsufficientFundsException {
        // for savings, a transaction is a deposit
        deposit(amount);
    }

    /**
     * Generates a detailed report of this savings account.
     * @return formatted report string
     */
    @Override
    public String generateReport() {
        StringBuilder sb = new StringBuilder();
        sb.append("======== SAVING ACCOUNT REPORT ========\n");
        sb.append("Account:       ").append(getAccountName())
                .append(" (").append(getAccountId()).append(")\n");
        sb.append(String.format("Balance:       $%.2f%n", getBalance()));
        sb.append(String.format("Interest Rate: %.1f%%%n", interestRate * 100));
        sb.append("-------- History --------\n");
        for (String entry : getHistory()) {
            sb.append("  - ").append(entry).append("\n");
        }
        sb.append("=======================================\n");
        return sb.toString();
    }

    // --- Getters/Setters ---
    public double getInterestRate()              { return interestRate; }
    public void setInterestRate(double rate)     { this.interestRate = rate; }
}