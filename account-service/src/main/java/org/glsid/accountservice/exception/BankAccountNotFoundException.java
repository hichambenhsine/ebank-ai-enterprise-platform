package org.glsid.accountservice.exception;

/**
 * Exception thrown when a requested bank account is not found in the database.
 */
public class BankAccountNotFoundException extends RuntimeException {
    public BankAccountNotFoundException(String message) {
        super(message);
    }
}