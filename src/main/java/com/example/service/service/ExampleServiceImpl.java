package com.example.service.service;

import com.example.service.model.request.ExampleRequest;
import com.example.service.model.response.ExampleResponse;
import com.example.service.util.RequestIdGenerator;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Default implementation of {@link ExampleService}.
 *
 * <p>Intentionally thin for a template: the processing logic is a placeholder.
 * The important patterns demonstrated here are:
 * <ul>
 *   <li>Structured, contextual logging with MDC-sourced request IDs.</li>
 *   <li>Micrometer metrics (counter + timer) for every operation.</li>
 *   <li>Clear separation of "orchestration" (this class) from utility concerns.</li>
 * </ul>
 */
@Slf4j
@Service
public class ExampleServiceImpl implements ExampleService {

    private static final String STATUS_SUCCESS = "SUCCESS";

    private final Counter processedCounter;
    private final Timer processingTimer;

    public ExampleServiceImpl(MeterRegistry meterRegistry) {
        this.processedCounter = Counter.builder("example.requests.processed")
                .description("Total number of successfully processed example requests")
                .register(meterRegistry);
        this.processingTimer = Timer.builder("example.requests.duration")
                .description("Time taken to process example requests")
                .register(meterRegistry);
    }

    @Override
    public ExampleResponse process(ExampleRequest request) {
        return processingTimer.record(() -> doProcess(request));
    }

    private ExampleResponse doProcess(ExampleRequest request) {
        String requestId = RequestIdGenerator.generate();

        log.info("Processing request: userId={}, value={}, requestId={}",
                request.getUserId(), request.getValue(), requestId);

        // --- Business logic placeholder ---
        // Replace this block with actual domain logic.
        // Keeping it isolated here ensures the controller stays clean
        // and this logic is independently testable.

        processedCounter.increment();

        log.info("Request processed successfully: requestId={}", requestId);

        return ExampleResponse.builder()
                .status(STATUS_SUCCESS)
                .requestId(requestId)
                .build();
    }
}
