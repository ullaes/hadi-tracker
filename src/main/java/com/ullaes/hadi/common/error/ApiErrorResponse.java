package com.ullaes.hadi.common.error;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.Instant;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiErrorResponse(
    ErrorCode code,
    String message,
    Map<String, Object> details,
    Instant timestamp
) {
}
