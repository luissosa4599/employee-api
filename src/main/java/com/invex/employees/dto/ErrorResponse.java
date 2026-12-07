package com.invex.employees.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.List;

/**
 * Body of every error response, so clients always parse errors the same way.
 */
@Schema(description = "Error returned by the API")
public record ErrorResponse(
        Instant timestamp,
        @Schema(example = "400") int status,
        @Schema(example = "Bad Request") String error,
        @Schema(example = "Validation failed") String message,
        @Schema(example = "/employees") String path,
        @Schema(example = "[\"employees[0].firstName: must not be blank\"]")
        @JsonInclude(JsonInclude.Include.NON_EMPTY) List<String> details) {
}
