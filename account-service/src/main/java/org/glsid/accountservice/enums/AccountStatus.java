package org.glsid.accountservice.enums;

/**
 * Represents the lifecycle status of a bank account in accordance with banking domain invariants.
 */
public enum AccountStatus {
    /**
     * Account created and pending first deposit or administrative compliance validation.
     */
    PENDING_ACTIVATION,

    /**
     * Account is active and fully operational for financial transactions.
     */
    ACTIVATED,

    /**
     * Account is temporarily restricted due to risk management or customer request.
     */
    SUSPENDED,

    /**
     * Account is strictly frozen by legal, compliance, or administrative authority.
     */
    BLOCKED
}
