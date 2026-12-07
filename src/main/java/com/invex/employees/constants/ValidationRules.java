package com.invex.employees.constants;

/**
 * Limits and formats used to validate employee data.
 */
public final class ValidationRules {

    public static final int NAME_MAX_LENGTH = 50;
    public static final int POSITION_MAX_LENGTH = 100;
    public static final int SEARCH_MAX_LENGTH = 100;
    public static final int MIN_AGE = 18;
    public static final int MAX_AGE = 100;
    public static final int MAX_EMPLOYEES_PER_REQUEST = 100;

    public static final String DATE_PATTERN = "dd-MM-yyyy";

    /** Letters (accents included), spaces, apostrophes and hyphens. */
    public static final String NAME_REGEX = "^[\\p{L} '\\-]*$";
    public static final String NAME_MESSAGE = "must contain only letters, spaces, apostrophes or hyphens";

    /** For optional fields that, when present, cannot be empty or only spaces. */
    public static final String NOT_BLANK_REGEX = "^(?!\\s*$).+$";
    public static final String NOT_BLANK_MESSAGE = "must not be blank";

    private ValidationRules() {
    }
}
