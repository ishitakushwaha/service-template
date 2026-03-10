package com.example.service.model.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Value;
import lombok.extern.jackson.Jacksonized;

/**
 * Incoming payload for the /example endpoint.
 *
 * <p>Immutable by design: request objects should never be mutated after deserialization.
 * Using {@code @Value} + {@code @Builder} + {@code @Jacksonized} gives us an immutable,
 * builder-constructable POJO that Jackson can deserialize without a no-arg constructor.
 */
@Value
@Builder
@Jacksonized
public class ExampleRequest {

    @NotBlank(message = "userId must not be blank")
    String userId;

    @NotNull(message = "value must not be null")
    Integer value;
}
