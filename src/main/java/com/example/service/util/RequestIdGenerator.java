package com.example.service.util;

import java.util.UUID;

/**
 * Utility for generating correlation / request IDs.
 *
 * <p>Centralizing UUID generation here means we can swap the strategy
 * (e.g., to a time-ordered UUID v7 for better DB index performance)
 * in a single place without touching business logic.
 */
public final class RequestIdGenerator {

    private RequestIdGenerator() {
        // Utility class — no instances.
    }

    public static String generate() {
        return UUID.randomUUID().toString();
    }
}
