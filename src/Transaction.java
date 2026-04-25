/**
 * Transaction - Interface that enforces a standard processTransaction method.
 * Any class that handles money movement must implement this.
 * This is our interface requirement for the OOP rubric.
 */
public interface Transaction {

    /**
     * Processes a financial transaction for the given amount.
     * @param amount the dollar amount to process
     * @throws OverBudgetException if the transaction exceeds a budget limit
     * @throws InsufficientFundsException if there is not enough balance
     */
    void processTransaction(double amount) throws OverBudgetException, InsufficientFundsException;
}