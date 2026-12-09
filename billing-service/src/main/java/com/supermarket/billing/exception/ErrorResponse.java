package com.supermarket.billing.exception;

import lombok.Builder;

import java.time.Instant;
import java.util.Map;

// Same error JSON in every service
@Builder
public record ErrorResponse(
        Instant timestamp,
        int status,
        String error,
        String message,
        String path,
        Map<String, String> errors          // field errors, only for validation failures
) {
}
