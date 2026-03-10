package com.example.service.controller;

import com.example.service.model.response.HealthResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;

/**
 * Lightweight liveness endpoint for load balancers and uptime monitors.
 *
 * <p>This is intentionally separate from Spring Actuator's /actuator/health.
 * The actuator endpoint is for deep infrastructure health checks (DB, cache, etc.).
 * This endpoint answers one question only: "Is the application process running?"
 *
 * <p>Convention: always map to the path defined in your org's platform contract.
 * Here we use /health, which is commonly expected by K8s liveness probes and
 * reverse proxies without actuator path exposure.
 */
@RestController
@RequestMapping("/health")
public class HealthController {

    @Value("${spring.application.version:unknown}")
    private String version;

    @GetMapping
    public ResponseEntity<HealthResponse> health() {
        return ResponseEntity.ok(
                HealthResponse.builder()
                        .status("UP")
                        .version(version)
                        .timestamp(Instant.now())
                        .build()
        );
    }
}
