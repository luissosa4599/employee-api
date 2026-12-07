package com.invex.employees.controller;

import com.invex.employees.constants.ApiPaths;
import com.invex.employees.dto.EmployeeRequest;
import com.invex.employees.dto.EmployeeResponse;
import com.invex.employees.dto.EmployeeUpdateRequest;
import com.invex.employees.dto.ErrorResponse;
import com.invex.employees.service.EmployeeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.Positive;
import javax.validation.constraints.Size;
import java.util.List;

import static com.invex.employees.constants.ValidationRules.MAX_EMPLOYEES_PER_REQUEST;
import static com.invex.employees.constants.ValidationRules.SEARCH_MAX_LENGTH;

/**
 * HTTP layer: receives and validates requests, delegates to the service and returns the status code.
 * {@code @Validated} enables validation of the list elements, path variables and query parameters.
 */
@RestController
@RequestMapping(ApiPaths.EMPLOYEES)
@Validated
@Tag(name = "Employees", description = "Employee management")
@ApiResponse(responseCode = "400", description = "Invalid request",
        content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @GetMapping
    @Operation(summary = "List all employees")
    @ApiResponse(responseCode = "200", description = "Employees found (the list may be empty)")
    public List<EmployeeResponse> findAll() {
        return employeeService.findAll();
    }

    @GetMapping(ApiPaths.BY_ID)
    @Operation(summary = "Get an employee by id")
    @ApiResponse(responseCode = "200", description = "Employee found")
    @ApiResponse(responseCode = "404", description = "Employee not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public EmployeeResponse findById(@PathVariable @Positive Long id) {
        return employeeService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Register one or several employees",
            description = "Accepts a single object or a list of up to " + MAX_EMPLOYEES_PER_REQUEST
                    + " employees. If one is invalid, none is saved.")
    @ApiResponse(responseCode = "201", description = "Employees registered")
    @ApiResponse(responseCode = "422", description = "The age does not match the birth date",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public List<EmployeeResponse> create(
            @RequestBody @NotEmpty @Size(max = MAX_EMPLOYEES_PER_REQUEST) List<@Valid EmployeeRequest> employees) {
        return employeeService.create(employees);
    }

    @PutMapping(ApiPaths.BY_ID)
    @Operation(summary = "Update some or all fields of an employee",
            description = "Only the fields sent are changed.")
    @ApiResponse(responseCode = "200", description = "Employee updated")
    @ApiResponse(responseCode = "404", description = "Employee not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "422", description = "The age does not match the birth date",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public EmployeeResponse update(@PathVariable @Positive Long id,
                                   @RequestBody @Valid EmployeeUpdateRequest request) {
        return employeeService.update(id, request);
    }

    @DeleteMapping(ApiPaths.BY_ID)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete an employee")
    @ApiResponse(responseCode = "204", description = "Employee deleted")
    @ApiResponse(responseCode = "404", description = "Employee not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public void delete(@PathVariable @Positive Long id) {
        employeeService.delete(id);
    }

    @GetMapping(ApiPaths.SEARCH)
    @Operation(summary = "Search employees by name",
            description = "Partial and case-insensitive: the text can appear in any part of the name.")
    @ApiResponse(responseCode = "200", description = "Matching employees (the list may be empty)")
    public List<EmployeeResponse> search(@RequestParam @NotBlank @Size(max = SEARCH_MAX_LENGTH) String name) {
        return employeeService.searchByName(name);
    }
}
