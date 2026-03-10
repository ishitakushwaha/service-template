package com.example.service.controller;

import com.example.service.model.response.ExampleResponse;
import com.example.service.service.ExampleService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Slice test for ExampleController.
 *
 * <p>Uses {@code @WebMvcTest} to load only the web layer—fast and focused.
 * The service is mocked so these tests verify controller concerns only:
 * HTTP wiring, validation, and response serialization.
 */
@WebMvcTest(ExampleController.class)
class ExampleControllerTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @MockBean
    ExampleService exampleService;

    @Test
    void process_validRequest_returns200WithSuccessStatus() throws Exception {
        when(exampleService.process(any())).thenReturn(
                ExampleResponse.builder()
                        .status("SUCCESS")
                        .requestId("test-request-id")
                        .build()
        );

        String requestBody = """
                {
                  "userId": "user-123",
                  "value": 42
                }
                """;

        mockMvc.perform(post("/example")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value("SUCCESS"))
                .andExpect(jsonPath("$.requestId").value("test-request-id"));
    }

    @Test
    void process_missingUserId_returns400WithFieldError() throws Exception {
        String requestBody = """
                {
                  "value": 42
                }
                """;

        mockMvc.perform(post("/example")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("userId"));
    }

    @Test
    void process_missingValue_returns400WithFieldError() throws Exception {
        String requestBody = """
                {
                  "userId": "user-123"
                }
                """;

        mockMvc.perform(post("/example")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("value"));
    }
}
