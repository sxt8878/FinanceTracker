/**
 * OverBudgetException - thrown when an expense would push spending
 * past the set budget limit for an ExpenseAccount.
 * Extends Exception as shown in the UML diagram.
 */
public class OverBudgetException extends Exception {

    /**
     * @param msg description of why the budget was exceeded
     */
    public OverBudgetException(String msg) {
        super(msg);
    }
}