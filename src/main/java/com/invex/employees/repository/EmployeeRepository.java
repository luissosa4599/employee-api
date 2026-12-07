package com.invex.employees.repository;

import com.invex.employees.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    /**
     * Partial, case-insensitive search: the text can appear in any part of the name.
     */
    @Query("SELECT e FROM Employee e"
            + " WHERE LOWER(e.firstName) LIKE LOWER(CONCAT('%', :name, '%'))"
            + " OR LOWER(e.middleName) LIKE LOWER(CONCAT('%', :name, '%'))"
            + " OR LOWER(e.paternalLastName) LIKE LOWER(CONCAT('%', :name, '%'))"
            + " OR LOWER(e.maternalLastName) LIKE LOWER(CONCAT('%', :name, '%'))"
            + " ORDER BY e.id")
    List<Employee> searchByName(@Param("name") String name);
}
