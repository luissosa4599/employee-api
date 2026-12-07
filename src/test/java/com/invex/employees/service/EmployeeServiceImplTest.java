package com.invex.employees.service;

import com.invex.employees.dto.EmployeeRequest;
import com.invex.employees.dto.EmployeeResponse;
import com.invex.employees.dto.EmployeeUpdateRequest;
import com.invex.employees.entity.Employee;
import com.invex.employees.entity.Sex;
import com.invex.employees.exception.BusinessRuleException;
import com.invex.employees.exception.EmployeeNotFoundException;
import com.invex.employees.repository.EmployeeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

import static com.invex.employees.support.TestData.birthDateForAge;
import static com.invex.employees.support.TestData.employee;
import static com.invex.employees.support.TestData.request;
import static com.invex.employees.support.TestData.validRequest;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceImplTest {

    @Mock
    private EmployeeRepository repository;

    @InjectMocks
    private EmployeeServiceImpl service;

    @Test
    void findAll_returnsEveryEmployee() {
        when(repository.findAll(any(Sort.class))).thenReturn(List.of(employee(1L), employee(2L)));

        assertThat(service.findAll()).extracting(EmployeeResponse::id).containsExactly(1L, 2L);
    }

    @Test
    void findById_whenEmployeeExists_returnsIt() {
        when(repository.findById(1L)).thenReturn(Optional.of(employee(1L)));

        EmployeeResponse found = service.findById(1L);

        assertThat(found.id()).isEqualTo(1L);
        assertThat(found.firstName()).isEqualTo("Juan");
    }

    @Test
    void findById_whenEmployeeDoesNotExist_throwsNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(99L))
                .isInstanceOf(EmployeeNotFoundException.class)
                .hasMessage("Employee with id 99 was not found");
    }

    @Test
    void create_withValidEmployees_savesAllOfThem() {
        AtomicLong ids = new AtomicLong();
        when(repository.saveAll(anyList())).thenAnswer(invocation -> {
            List<Employee> employees = invocation.getArgument(0);
            employees.forEach(employee -> employee.setId(ids.incrementAndGet()));
            return employees;
        });

        List<EmployeeResponse> created = service.create(List.of(validRequest(), request("Ana", 25, birthDateForAge(25))));

        assertThat(created).extracting(EmployeeResponse::id).containsExactly(1L, 2L);
        assertThat(created).extracting(EmployeeResponse::firstName).containsExactly("Juan", "Ana");
        assertThat(created).allMatch(EmployeeResponse::active);
    }

    @Test
    void create_trimsNamesAndStoresEmptyOptionalNamesAsNull() {
        when(repository.saveAll(anyList())).thenAnswer(invocation -> invocation.getArgument(0));
        EmployeeRequest request = new EmployeeRequest("  Juan ", "", "Pérez", null, 30, Sex.MALE,
                birthDateForAge(30), " Developer ", false);

        service.create(List.of(request));

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<Employee>> saved = ArgumentCaptor.forClass(List.class);
        verify(repository).saveAll(saved.capture());
        Employee employee = saved.getValue().get(0);
        assertThat(employee.getFirstName()).isEqualTo("Juan");
        assertThat(employee.getMiddleName()).isNull();
        assertThat(employee.getPosition()).isEqualTo("Developer");
        assertThat(employee.isActive()).isFalse();
    }

    @Test
    void create_whenOneAgeDoesNotMatchItsBirthDate_savesNothingAndSaysWhichOne() {
        List<EmployeeRequest> requests = List.of(validRequest(), request("Ana", 40, birthDateForAge(25)));

        assertThatThrownBy(() -> service.create(requests))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageStartingWith("employees[1]: age 40 does not match birthDate")
                .hasMessageEndingWith("expected 25");
        verify(repository, never()).saveAll(anyList());
    }

    @Test
    void update_changesOnlyTheFieldsSent() {
        Employee existing = employee(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);
        EmployeeUpdateRequest changes = new EmployeeUpdateRequest(null, "", null, null, null, null, null,
                "Tech Lead", false);

        EmployeeResponse updated = service.update(1L, changes);

        assertThat(updated.position()).isEqualTo("Tech Lead");
        assertThat(updated.active()).isFalse();
        assertThat(updated.middleName()).isNull();
        assertThat(updated.firstName()).isEqualTo("Juan");
        assertThat(updated.age()).isEqualTo(30);
    }

    @Test
    void update_withNewAgeAndMatchingBirthDate_savesThem() {
        Employee existing = employee(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);
        EmployeeUpdateRequest changes = new EmployeeUpdateRequest(null, null, null, null, 45, null,
                birthDateForAge(45), null, null);

        EmployeeResponse updated = service.update(1L, changes);

        assertThat(updated.age()).isEqualTo(45);
        assertThat(updated.birthDate()).isEqualTo(birthDateForAge(45));
    }

    @Test
    void update_whenAgeNoLongerMatchesBirthDate_throwsAndSavesNothing() {
        when(repository.findById(1L)).thenReturn(Optional.of(employee(1L)));
        EmployeeUpdateRequest changes = new EmployeeUpdateRequest(null, null, null, null, 50, null, null, null, null);

        assertThatThrownBy(() -> service.update(1L, changes))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageStartingWith("age 50 does not match birthDate");
        verify(repository, never()).save(any());
    }

    @Test
    void update_whenEmployeeDoesNotExist_throwsNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        EmployeeUpdateRequest changes = new EmployeeUpdateRequest("Ana", null, null, null, null, null, null, null, null);

        assertThatThrownBy(() -> service.update(99L, changes)).isInstanceOf(EmployeeNotFoundException.class);
    }

    @Test
    void delete_whenEmployeeExists_deletesIt() {
        when(repository.existsById(1L)).thenReturn(true);

        service.delete(1L);

        verify(repository).deleteById(1L);
    }

    @Test
    void delete_whenEmployeeDoesNotExist_throwsNotFoundAndDeletesNothing() {
        when(repository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> service.delete(99L)).isInstanceOf(EmployeeNotFoundException.class);
        verify(repository, never()).deleteById(any());
    }

    @Test
    void searchByName_trimsTheTextBeforeSearching() {
        when(repository.searchByName("ana")).thenReturn(List.of(employee(1L)));

        assertThat(service.searchByName("  ana ")).hasSize(1);
    }
}
