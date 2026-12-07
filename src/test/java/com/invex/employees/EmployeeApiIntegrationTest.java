package com.invex.employees;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static com.invex.employees.support.TestData.validEmployeeJson;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * The whole application with an in-memory database: every layer working together.
 */
@SpringBootTest
@AutoConfigureMockMvc
class EmployeeApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void employeeLifecycle_createReadSearchUpdateDelete() throws Exception {
        String created = mockMvc.perform(post("/employees").contentType(MediaType.APPLICATION_JSON)
                        .content("[" + validEmployeeJson("Rosa") + "," + validEmployeeJson("Elena") + "]"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].createdAt").exists())
                .andReturn().getResponse().getContentAsString();
        int id = JsonPath.read(created, "$[0].id");

        mockMvc.perform(get("/employees/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Rosa"));

        mockMvc.perform(get("/employees/search").param("name", "ROS"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(id));

        mockMvc.perform(put("/employees/{id}", id).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"position\": \"Tech Lead\", \"active\": false}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.position").value("Tech Lead"))
                .andExpect(jsonPath("$.active").value(false))
                .andExpect(jsonPath("$.firstName").value("Rosa"));

        mockMvc.perform(delete("/employees/{id}", id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/employees/{id}", id))
                .andExpect(status().isNotFound());
    }

    @Test
    void create_whenOneEmployeeIsInvalid_savesNone() throws Exception {
        String wrongAge = validEmployeeJson("Marta").replace("\"age\": 30", "\"age\": 31");

        mockMvc.perform(post("/employees").contentType(MediaType.APPLICATION_JSON)
                        .content("[" + validEmployeeJson("Sofia") + "," + wrongAge + "]"))
                .andExpect(status().isUnprocessableEntity());

        mockMvc.perform(get("/employees/search").param("name", "Sofia"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void health_isUp() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void apiContract_describesTheEmployeeEndpoints() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("/employees/search")))
                .andExpect(content().string(containsString("ErrorResponse")));
    }
}
