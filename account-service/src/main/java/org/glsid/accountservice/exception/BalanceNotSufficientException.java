package org.glsid.accountservice.exception;

/**
 * Exception thrown when an account balance is insufficient for a debit or transfer operation.
 */
public class BalanceNotSufficientException extends RuntimeException {
    public BalanceNotSufficientException(String message) {
        super(message);
    }
}
