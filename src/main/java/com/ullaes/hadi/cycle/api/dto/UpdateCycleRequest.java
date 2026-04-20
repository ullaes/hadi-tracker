package com.ullaes.hadi.cycle.api.dto;

import jakarta.validation.constraints.Size;

public record UpdateCycleRequest(
    @Size(max = 255, message = "title must be <= 255 chars")
    String title,
    @Size(max = 4000, message = "description must be <= 4000 chars")
    String description
) {
}
