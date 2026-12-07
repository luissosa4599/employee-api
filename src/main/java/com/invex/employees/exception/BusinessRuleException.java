package com.invex.employees.exception;

/**
 * The data is well formed but breaks a business rule (for example, the age does not match the
 * birth date). Answered with 422 Unprocessable Entity.
 */
public class BusinessRuleException extends RuntimeException {

    public BusinessRuleException(String message) {
        super(message);
    }
}
