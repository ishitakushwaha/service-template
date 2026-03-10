package com.example.service.model.response;

import lombok.Builder;
import lombok.Value;
import lombok.extern.jackson.Jacksonized;

import java.time.Instant;

/**
 * Response for the custom /health endpoint.
 *
 * <p>Spring Actuator's /actuator/health gives deep infrastructure health.
 * This lightweight endpoint is intentionally simple: a quick liveness signal
 * for load balancers and uptime monitors.
 */
@Value
@Builder
@Jacksonized
public class HealthResponse {

    String status;
    String version;
    Instant timestamp;
}
