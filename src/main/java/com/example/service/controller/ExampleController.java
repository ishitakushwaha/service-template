package com.example.service.controller;

import com.example.service.model.request.ExampleRequest;
import com.example.service.model.response.ExampleResponse;
import com.example.service.service.ExampleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for the example data processor endpoint.
 *
 * <p>Controller responsibilities are strictly limited to:
 * <ul>
 *   <li>Deserializing and validating the incoming request.</li>
 *   <li>Delegating to the service layer.</li>
 *   <li>Serializing and returning the response.</li>
 * </ul>
 *
 * <p>No business logic lives here. Controllers that grow business logic become
 * untestable and fragile—keep them thin.
 */
@Slf4j
@RestController
@RequestMapping("/example")
@RequiredArgsConstructor
public class ExampleController {

    private final ExampleService exampleService;

    @PostMapping
    public ResponseEntity<ExampleResponse> process(@Valid @RequestBody ExampleRequest request) {
        ExampleResponse response = exampleService.process(request);
        return ResponseEntity.ok(response);
    }
}
