package com.example.service.model.response;

import lombok.Builder;
import lombok.Value;
import lombok.extern.jackson.Jacksonized;

/**
 * Response envelope for the /example endpoint.
 */
@Value
@Builder
@Jacksonized
public class ExampleResponse {

    String status;
    String requestId;
}
