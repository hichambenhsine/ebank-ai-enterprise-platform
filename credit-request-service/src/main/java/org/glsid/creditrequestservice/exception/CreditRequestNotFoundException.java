package org.glsid.creditrequestservice.exception;

/**
 * Exception thrown when a requested credit request cannot be found.
 */
public class CreditRequestNotFoundException extends RuntimeException {

    public CreditRequestNotFoundException(String message) {
        super(message);
    }
}
