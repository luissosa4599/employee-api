package com.invex.employees.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.invex.employees.entity.Sex;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.time.LocalDate;

import static com.invex.employees.constants.ValidationRules.DATE_PATTERN;

@Schema(description = "A registered employee")
public record EmployeeResponse(
        @Schema(example = "1") Long id,
        @Schema(example = "Juan") String firstName,
        @Schema(example = "Carlos") String middleName,
        @Schema(example = "Pérez") String paternalLastName,
        @Schema(example = "López") String maternalLastName,
        @Schema(example = "36") Integer age,
        @Schema(example = "MALE") Sex sex,
        @Schema(type = "string", example = "15-05-1990")
        @JsonFormat(pattern = DATE_PATTERN) LocalDate birthDate,
        @Schema(example = "Software Engineer") String position,
        @Schema(example = "true") boolean active,
        @Schema(description = "Registration timestamp, set by the server") Instant createdAt) {
}
