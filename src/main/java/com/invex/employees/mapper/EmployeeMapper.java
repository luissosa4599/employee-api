package com.invex.employees.mapper;

import com.invex.employees.dto.EmployeeRequest;
import com.invex.employees.dto.EmployeeResponse;
import com.invex.employees.dto.EmployeeUpdateRequest;
import com.invex.employees.entity.Employee;

import java.util.Optional;

/**
 * Converts between the API DTOs and the JPA entity. Stateless, so its methods are static.
 */
public final class EmployeeMapper {

    private EmployeeMapper() {
    }

    public static Employee toEntity(EmployeeRequest request) {
        Employee employee = new Employee();
        employee.setFirstName(request.firstName().trim());
        employee.setMiddleName(trimToNull(request.middleName()));
        employee.setPaternalLastName(request.paternalLastName().trim());
        employee.setMaternalLastName(trimToNull(request.maternalLastName()));
        employee.setAge(request.age());
        employee.setSex(request.sex());
        employee.setBirthDate(request.birthDate());
        employee.setPosition(request.position().trim());
        employee.setActive(Optional.ofNullable(request.active()).orElse(true));
        return employee;
    }

    /**
     * Copies only the fields present in the request; the others keep their current value.
     */
    public static void applyChanges(EmployeeUpdateRequest request, Employee employee) {
        Optional.ofNullable(request.firstName()).map(String::trim).ifPresent(employee::setFirstName);
        Optional.ofNullable(request.middleName()).ifPresent(name -> employee.setMiddleName(trimToNull(name)));
        Optional.ofNullable(request.paternalLastName()).map(String::trim).ifPresent(employee::setPaternalLastName);
        Optional.ofNullable(request.maternalLastName()).ifPresent(name -> employee.setMaternalLastName(trimToNull(name)));
        Optional.ofNullable(request.age()).ifPresent(employee::setAge);
        Optional.ofNullable(request.sex()).ifPresent(employee::setSex);
        Optional.ofNullable(request.birthDate()).ifPresent(employee::setBirthDate);
        Optional.ofNullable(request.position()).map(String::trim).ifPresent(employee::setPosition);
        Optional.ofNullable(request.active()).ifPresent(employee::setActive);
    }

    public static EmployeeResponse toResponse(Employee employee) {
        return new EmployeeResponse(
                employee.getId(),
                employee.getFirstName(),
                employee.getMiddleName(),
                employee.getPaternalLastName(),
                employee.getMaternalLastName(),
                employee.getAge(),
                employee.getSex(),
                employee.getBirthDate(),
                employee.getPosition(),
                employee.isActive(),
                employee.getCreatedAt());
    }

    /** Optional names: an empty value means "no name". */
    private static String trimToNull(String value) {
        return Optional.ofNullable(value).map(String::trim).filter(text -> !text.isEmpty()).orElse(null);
    }
}
