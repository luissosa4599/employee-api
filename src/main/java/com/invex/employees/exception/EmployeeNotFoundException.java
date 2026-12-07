package com.invex.employees.exception;

/**
 * The requested employee does not exist. Answered with 404.
 */
public class EmployeeNotFoundException extends RuntimeException {

    public EmployeeNotFoundException(Long id) {
        super("Employee with id " + id + " was not found");
    }
}
