package com.invex.employees.service;

import com.invex.employees.dto.EmployeeRequest;
import com.invex.employees.dto.EmployeeResponse;
import com.invex.employees.dto.EmployeeUpdateRequest;
import com.invex.employees.entity.Employee;
import com.invex.employees.exception.BusinessRuleException;
import com.invex.employees.exception.EmployeeNotFoundException;
import com.invex.employees.mapper.EmployeeMapper;
import com.invex.employees.repository.EmployeeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.IntStream;

import static com.invex.employees.constants.ValidationRules.DATE_PATTERN;

@Service
@Transactional(readOnly = true)
public class EmployeeServiceImpl implements EmployeeService {

    private static final Logger log = LoggerFactory.getLogger(EmployeeServiceImpl.class);
    private static final Sort BY_ID = Sort.by("id");
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern(DATE_PATTERN);

    private final EmployeeRepository repository;

    public EmployeeServiceImpl(EmployeeRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<EmployeeResponse> findAll() {
        return repository.findAll(BY_ID).stream()
                .map(EmployeeMapper::toResponse)
                .toList();
    }

    @Override
    public EmployeeResponse findById(Long id) {
        return EmployeeMapper.toResponse(findExisting(id));
    }

    /**
     * One transaction for the whole list: if any employee breaks a rule, none is saved.
     */
    @Override
    @Transactional
    public List<EmployeeResponse> create(List<EmployeeRequest> requests) {
        List<Employee> employees = IntStream.range(0, requests.size())
                .mapToObj(index -> toValidEntity(index, requests.get(index)))
                .toList();
        List<Employee> saved = repository.saveAll(employees);
        log.info("Registered {} employee(s)", saved.size());
        return saved.stream()
                .map(EmployeeMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public EmployeeResponse update(Long id, EmployeeUpdateRequest request) {
        Employee employee = findExisting(id);
        EmployeeMapper.applyChanges(request, employee);
        if (request.age() != null || request.birthDate() != null) {
            requireAgeMatchesBirthDate(employee.getAge(), employee.getBirthDate(), "");
        }
        Employee saved = repository.save(employee);
        log.info("Updated employee {}", id);
        return EmployeeMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new EmployeeNotFoundException(id);
        }
        repository.deleteById(id);
        log.info("Deleted employee {}", id);
    }

    @Override
    public List<EmployeeResponse> searchByName(String name) {
        return repository.searchByName(name.trim()).stream()
                .map(EmployeeMapper::toResponse)
                .toList();
    }

    private Employee findExisting(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException(id));
    }

    /** The index tells the client which element of the list has to be fixed. */
    private static Employee toValidEntity(int index, EmployeeRequest request) {
        requireAgeMatchesBirthDate(request.age(), request.birthDate(), "employees[" + index + "]: ");
        return EmployeeMapper.toEntity(request);
    }

    /** Age and birth date are both stored, so they must agree. */
    private static void requireAgeMatchesBirthDate(int age, LocalDate birthDate, String prefix) {
        int expected = Period.between(birthDate, LocalDate.now()).getYears();
        if (age != expected) {
            throw new BusinessRuleException("%sage %d does not match birthDate %s: expected %d"
                    .formatted(prefix, age, birthDate.format(DATE_FORMAT), expected));
        }
    }
}
