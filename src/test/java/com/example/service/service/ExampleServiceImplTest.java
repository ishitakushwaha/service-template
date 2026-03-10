package com.example.service.service;

import com.example.service.model.request.ExampleRequest;
import com.example.service.model.response.ExampleResponse;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit test for ExampleServiceImpl.
 *
 * <p>No Spring context loaded — pure, fast JUnit 5.
 * Uses AssertJ for fluent, readable assertions.
 * Uses SimpleMeterRegistry so Micrometer metrics don't require a running registry.
 */
class ExampleServiceImplTest {

    private ExampleService service;

    @BeforeEach
    void setUp() {
        service = new ExampleServiceImpl(new SimpleMeterRegistry());
    }

    @Test
    void process_validRequest_returnsSuccessStatus() {
        ExampleRequest request = ExampleRequest.builder()
                .userId("user-123")
                .value(42)
                .build();

        ExampleResponse response = service.process(request);

        assertThat(response.getStatus()).isEqualTo("SUCCESS");
        assertThat(response.getRequestId()).isNotBlank();
    }

    @Test
    void process_generatesUniqueRequestIdPerCall() {
        ExampleRequest request = ExampleRequest.builder()
                .userId("user-123")
                .value(1)
                .build();

        String id1 = service.process(request).getRequestId();
        String id2 = service.process(request).getRequestId();

        assertThat(id1).isNotEqualTo(id2);
    }
}
