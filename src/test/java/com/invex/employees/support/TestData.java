package com.invex.employees.support;

import com.invex.employees.dto.EmployeeRequest;
import com.invex.employees.entity.Employee;
import com.invex.employees.entity.Sex;
import com.invex.employees.mapper.EmployeeMapper;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import static com.invex.employees.constants.ValidationRules.DATE_PATTERN;

/**
 * Valid sample data shared by the tests.
 */
public final class TestData {

    public static final int AGE = 30;
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern(DATE_PATTERN);

    private TestData() {
    }

    /** A birth date that gives exactly {@code age} years today. */
    public static LocalDate birthDateForAge(int age) {
        return LocalDate.now().minusYears(age).minusDays(1);
    }

    public static String formatted(LocalDate date) {
        return date.format(DATE_FORMAT);
    }

    public static EmployeeRequest validRequest() {
        return request("Juan", AGE, birthDateForAge(AGE));
    }

    public static EmployeeRequest request(String firstName, int age, LocalDate birthDate) {
        return new EmployeeRequest(firstName, "Carlos", "Pérez", "López", age, Sex.MALE, birthDate,
                "Software Engineer", null);
    }

    public static Employee employee(Long id) {
        Employee employee = EmployeeMapper.toEntity(validRequest());
        employee.setId(id);
        return employee;
    }

    /** JSON for one employee, in the format the API expects. */
    public static String employeeJson(String firstName, int age, String birthDate) {
        return """
                {"firstName": "%s", "middleName": "Carlos", "paternalLastName": "Pérez", "maternalLastName": "López",
                 "age": %d, "sex": "MALE", "birthDate": "%s", "position": "Software Engineer"}
                """.formatted(firstName, age, birthDate);
    }

    public static String validEmployeeJson(String firstName) {
        return employeeJson(firstName, AGE, formatted(birthDateForAge(AGE)));
    }
}
