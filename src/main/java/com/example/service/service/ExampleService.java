package com.example.service.service;

import com.example.service.model.request.ExampleRequest;
import com.example.service.model.response.ExampleResponse;

/**
 * Contract for the core business logic of the example data processor.
 *
 * <p>Defining an interface here:
 * <ul>
 *   <li>Decouples the controller from implementation details.</li>
 *   <li>Makes swapping implementations (e.g., for testing or feature-flagging) trivial.</li>
 *   <li>Is the right default for any service with non-trivial logic.</li>
 * </ul>
 */
public interface ExampleService {

    ExampleResponse process(ExampleRequest request);
}
