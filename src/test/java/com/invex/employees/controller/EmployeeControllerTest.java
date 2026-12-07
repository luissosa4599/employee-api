package com.invex.employees.controller;

import com.invex.employees.dto.EmployeeRequest;
import com.invex.employees.dto.EmployeeResponse;
import com.invex.employees.exception.BusinessRuleException;
import com.invex.employees.exception.EmployeeNotFoundException;
import com.invex.employees.mapper.EmployeeMapper;
import com.invex.employees.service.EmployeeService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.util.List;

import static com.invex.employees.support.TestData.employee;
import static com.invex.employees.support.TestData.employeeJson;
import static com.invex.employees.support.TestData.formatted;
import static com.invex.employees.support.TestData.validEmployeeJson;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * HTTP layer only: status codes, validation and error bodies. The service is a mock.
 */
@WebMvcTest(EmployeeController.class)
class EmployeeControllerTest {

    private static final EmployeeResponse JUAN = EmployeeMapper.toResponse(employee(1L));

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private EmployeeService employeeService;

    @Test
    void findAll_returns200WithTheList() throws Exception {
        when(employeeService.findAll()).thenReturn(List.of(JUAN));

        mockMvc.perform(get("/employees"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].birthDate").value(formatted(JUAN.birthDate())));
    }

    @Test
    void findById_whenEmployeeExists_returns200() throws Exception {
        when(employeeService.findById(1L)).thenReturn(JUAN);

        mockMvc.perform(get("/employees/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Juan"));
    }

    @Test
    void findById_whenEmployeeDoesNotExist_returns404WithErrorBody() throws Exception {
        when(employeeService.findById(99L)).thenThrow(new EmployeeNotFoundException(99L));

        mockMvc.perform(get("/employees/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Employee with id 99 was not found"))
                .andExpect(jsonPath("$.path").value("/employees/99"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void findById_withTextInsteadOfANumber_returns400() throws Exception {
        mockMvc.perform(get("/employees/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Parameter 'id' has an invalid value: abc"));
    }

    @Test
    void findById_withNegativeId_returns400() throws Exception {
        mockMvc.perform(get("/employees/-1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details[0]").value("id: must be greater than 0"));
    }

    @Test
    void create_withOneObject_returns201() throws Exception {
        when(employeeService.create(anyList())).thenReturn(List.of(JUAN));

        postEmployees(validEmployeeJson("Juan"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$[0].id").value(1));
    }

    @Test
    void create_withAList_sendsEveryEmployeeToTheService() throws Exception {
        when(employeeService.create(anyList())).thenReturn(List.of(JUAN, JUAN));

        postEmployees("[" + validEmployeeJson("Juan") + "," + validEmployeeJson("Ana") + "]")
                .andExpect(status().isCreated());

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<EmployeeRequest>> sent = ArgumentCaptor.forClass(List.class);
        verify(employeeService).create(sent.capture());
        assertThat(sent.getValue()).extracting(EmployeeRequest::firstName).containsExactly("Juan", "Ana");
    }

    @Test
    void create_withInvalidFields_returns400ListingEachProblem() throws Exception {
        postEmployees("[" + validEmployeeJson("Juan") + "," + employeeJson("", 10, "01-01-2099") + "]")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.details", containsInAnyOrder(
                        "employees[1].firstName: must not be blank",
                        "employees[1].age: must be greater than or equal to 18",
                        "employees[1].birthDate: must be a past date")));
        verifyNoInteractions(employeeService);
    }

    @Test
    void create_withNamesThatContainDigits_returns400() throws Exception {
        postEmployees(validEmployeeJson("Juan2"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details[0]").value(
                        "employees[0].firstName: must contain only letters, spaces, apostrophes or hyphens"));
    }

    @Test
    void create_withAnEmptyList_returns400() throws Exception {
        postEmployees("[]")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details[0]").value("employees: must not be empty"));
    }

    @Test
    void create_withDateInAnotherFormat_returns400ExplainingTheFormat() throws Exception {
        postEmployees("[" + employeeJson("Juan", 30, "1990-05-15") + "]")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details[0]").value(
                        "[0].birthDate: invalid value '1990-05-15', expected format dd-MM-yyyy"));
    }

    @Test
    void create_withUnknownSex_returns400ListingTheAllowedValues() throws Exception {
        String json = validEmployeeJson("Juan").replace("\"MALE\"", "\"OTHER\"");

        postEmployees("[" + json + "]")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details[0]").value("[0].sex: invalid value 'OTHER', allowed values: [MALE, FEMALE]"));
    }

    @Test
    void create_withMalformedJson_returns400() throws Exception {
        postEmployees("{\"firstName\": ")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Request body is missing or is not valid JSON"));
    }

    @Test
    void create_whenAgeDoesNotMatchBirthDate_returns422() throws Exception {
        when(employeeService.create(anyList()))
                .thenThrow(new BusinessRuleException("employees[0]: age 40 does not match birthDate"));

        postEmployees(validEmployeeJson("Juan"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.error").value("Unprocessable Entity"))
                .andExpect(jsonPath("$.message").value("employees[0]: age 40 does not match birthDate"));
    }

    @Test
    void create_withAnotherContentType_returns415() throws Exception {
        mockMvc.perform(post("/employees").contentType(MediaType.TEXT_PLAIN).content("Juan"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.status").value(415));
    }

    @Test
    void update_withValidChanges_returns200() throws Exception {
        when(employeeService.update(eq(1L), any())).thenReturn(JUAN);

        mockMvc.perform(put("/employees/1").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"position\": \"Tech Lead\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void update_withBlankRequiredField_returns400() throws Exception {
        mockMvc.perform(put("/employees/1").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstName\": \"  \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details[0]").value("firstName: must not be blank"));
        verifyNoInteractions(employeeService);
    }

    @Test
    void update_whenEmployeeDoesNotExist_returns404() throws Exception {
        when(employeeService.update(eq(99L), any())).thenThrow(new EmployeeNotFoundException(99L));

        mockMvc.perform(put("/employees/99").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"position\": \"Tech Lead\"}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void delete_whenEmployeeExists_returns204() throws Exception {
        mockMvc.perform(delete("/employees/1"))
                .andExpect(status().isNoContent());

        verify(employeeService).delete(1L);
    }

    @Test
    void delete_whenEmployeeDoesNotExist_returns404() throws Exception {
        doThrow(new EmployeeNotFoundException(99L)).when(employeeService).delete(99L);

        mockMvc.perform(delete("/employees/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void search_returns200WithTheMatches() throws Exception {
        when(employeeService.searchByName("jua")).thenReturn(List.of(JUAN));

        mockMvc.perform(get("/employees/search").param("name", "jua"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].firstName").value("Juan"));
    }

    @Test
    void search_withBlankName_returns400() throws Exception {
        mockMvc.perform(get("/employees/search").param("name", " "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details", hasItem("name: must not be blank")));
    }

    @Test
    void search_withoutName_returns400() throws Exception {
        mockMvc.perform(get("/employees/search"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Parameter 'name' is required"));
    }

    @Test
    void unsupportedMethod_returns405() throws Exception {
        mockMvc.perform(patch("/employees/1"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.status").value(405));
    }

    @Test
    void unexpectedError_returns500WithoutInternalDetails() throws Exception {
        when(employeeService.findAll()).thenThrow(new IllegalStateException("connection pool exhausted"));

        mockMvc.perform(get("/employees"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.message").value("Unexpected error, please try again later"))
                .andExpect(jsonPath("$.message", not(containsString("pool"))));
    }

    private ResultActions postEmployees(String json) throws Exception {
        return mockMvc.perform(post("/employees").contentType(MediaType.APPLICATION_JSON).content(json));
    }
}
