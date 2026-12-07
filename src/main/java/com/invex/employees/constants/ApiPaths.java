package com.invex.employees.constants;

/**
 * Paths of the REST API, kept in one place so controllers and tests use the same values.
 */
public final class ApiPaths {

    public static final String EMPLOYEES = "/employees";
    public static final String BY_ID = "/{id}";
    public static final String SEARCH = "/search";

    private ApiPaths() {
    }
}
