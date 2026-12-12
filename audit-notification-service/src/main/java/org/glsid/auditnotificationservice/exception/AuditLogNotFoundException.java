package org.glsid.auditnotificationservice.exception;

/**
 * Exception thrown when a requested audit log entry cannot be found.
 */
public class AuditLogNotFoundException extends RuntimeException {

    public AuditLogNotFoundException(String message) {
        super(message);
    }
}
