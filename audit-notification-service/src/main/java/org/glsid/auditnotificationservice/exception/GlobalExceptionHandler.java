package org.glsid.auditnotificationservice.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Global REST exception handler converting domain exceptions into structured HTTP error responses.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handles missing audit log lookups.
     *
     * @param ex The raised exception.
     * @return Structured 404 error payload.
     */
    @ExceptionHandler(AuditLogNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleAuditLogNotFoundException(AuditLogNotFoundException ex) {
        return buildNotFoundResponse(ex);
    }

    /**
     * Handles missing notification lookups.
     *
     * @param ex The raised exception.
     * @return Structured 404 error payload.
     */
    @ExceptionHandler(NotificationNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleNotificationNotFoundException(NotificationNotFoundException ex) {
        return buildNotFoundResponse(ex);
    }

    /**
     * Builds the common 404 error body shared by both handlers.
     *
     * @param ex The raised exception.
     * @return Response entity carrying the structured error payload.
     */
    private ResponseEntity<Map<String, Object>> buildNotFoundResponse(RuntimeException ex) {
        Map<String, Object> errorResponse = new LinkedHashMap<>();
        errorResponse.put("timestamp", LocalDateTime.now());
        errorResponse.put("status", HttpStatus.NOT_FOUND.value());
        errorResponse.put("error", HttpStatus.NOT_FOUND.getReasonPhrase());
        errorResponse.put("message", ex.getMessage());

        return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
    }
}
