/**
 * InsufficientFundsException - thrown when a withdrawal is attempted
 * but the account does not have enough balance to cover it.
 * Extends Exception as shown in the UML diagram.
 */
public class InsufficientFundsException extends Exception {

    /**
     * @param msg description of the insufficient funds situation
     */
    public InsufficientFundsException(String msg) {
        super(msg);
    }
}

