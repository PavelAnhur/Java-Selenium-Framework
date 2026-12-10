package org.example.core;

/**
 * Defines standard audit log actions recorded during test execution.
 */
public enum AuditAction {
    LOGIN_SUCCESS("LOGIN_SUCCESS"),
    LOGIN_FAILURE("LOGIN_FAILURE");

    private final String value;

    AuditAction(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
