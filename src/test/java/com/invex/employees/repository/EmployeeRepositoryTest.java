package com.invex.employees.repository;

import com.invex.employees.entity.Employee;
import com.invex.employees.mapper.EmployeeMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import static com.invex.employees.support.TestData.birthDateForAge;
import static com.invex.employees.support.TestData.request;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Runs the real queries against an in-memory H2 database.
 */
@DataJpaTest
class EmployeeRepositoryTest {

    @Autowired
    private EmployeeRepository repository;

    @BeforeEach
    void saveEmployees() {
        repository.save(EmployeeMapper.toEntity(request("Juan", 30, birthDateForAge(30))));
        repository.save(EmployeeMapper.toEntity(request("Ana María", 25, birthDateForAge(25))));
    }

    @Test
    void save_setsTheIdAndTheRegistrationDate() {
        Employee saved = repository.save(EmployeeMapper.toEntity(request("Luis", 40, birthDateForAge(40))));
        repository.flush();

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getCreatedAt()).isNotNull();
        assertThat(saved.isActive()).isTrue();
    }

    @Test
    void searchByName_findsPartialTextIgnoringCase() {
        assertThat(repository.searchByName("MAR")).extracting(Employee::getFirstName).containsExactly("Ana María");
    }

    @Test
    void searchByName_looksInEveryPartOfTheName() {
        assertThat(repository.searchByName("carl")).hasSize(2);
        assertThat(repository.searchByName("lóp")).hasSize(2);
        assertThat(repository.searchByName("pér")).hasSize(2);
    }

    @Test
    void searchByName_withoutMatches_returnsAnEmptyList() {
        assertThat(repository.searchByName("xyz")).isEmpty();
    }
}
