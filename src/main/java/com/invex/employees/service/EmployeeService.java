package com.invex.employees.service;

import com.invex.employees.dto.EmployeeRequest;
import com.invex.employees.dto.EmployeeResponse;
import com.invex.employees.dto.EmployeeUpdateRequest;

import java.util.List;

/**
 * Employee operations. The controller depends on this interface, not on the implementation.
 */
public interface EmployeeService {

    List<EmployeeResponse> findAll();

    EmployeeResponse findById(Long id);

    /** Registers one or more employees: all of them or none. */
    List<EmployeeResponse> create(List<EmployeeRequest> requests);

    /** Changes only the fields present in the request. */
    EmployeeResponse update(Long id, EmployeeUpdateRequest request);

    void delete(Long id);

    List<EmployeeResponse> searchByName(String name);
}
