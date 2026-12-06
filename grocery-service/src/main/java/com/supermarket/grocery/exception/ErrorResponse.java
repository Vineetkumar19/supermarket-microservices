package com.supermarket.grocery.exception;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;

import java.time.Instant;
import java.util.Map;

// Same error JSON in every service
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)    // hide "errors" when empty
public record ErrorResponse(
        Instant timestamp,
        int status,
        String error,
        String message,
        String path,
        Map<String, String> errors          // field errors, only for validation failures
) {
}
