package com.invex.employees.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.invex.employees.entity.Sex;
import io.swagger.v3.oas.annotations.media.Schema;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Past;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.time.LocalDate;

import static com.invex.employees.constants.ValidationRules.DATE_PATTERN;
import static com.invex.employees.constants.ValidationRules.MAX_AGE;
import static com.invex.employees.constants.ValidationRules.MIN_AGE;
import static com.invex.employees.constants.ValidationRules.NAME_MAX_LENGTH;
import static com.invex.employees.constants.ValidationRules.NAME_MESSAGE;
import static com.invex.employees.constants.ValidationRules.NAME_REGEX;
import static com.invex.employees.constants.ValidationRules.POSITION_MAX_LENGTH;

/**
 * Data to register an employee. It has no id or registration date: the server sets them.
 */
@Schema(description = "Data to register an employee")
public record EmployeeRequest(

        @Schema(example = "Juan")
        @NotBlank @Size(max = NAME_MAX_LENGTH) @Pattern(regexp = NAME_REGEX, message = NAME_MESSAGE)
        String firstName,

        @Schema(example = "Carlos", nullable = true)
        @Size(max = NAME_MAX_LENGTH) @Pattern(regexp = NAME_REGEX, message = NAME_MESSAGE)
        String middleName,

        @Schema(example = "Pérez")
        @NotBlank @Size(max = NAME_MAX_LENGTH) @Pattern(regexp = NAME_REGEX, message = NAME_MESSAGE)
        String paternalLastName,

        @Schema(example = "López", nullable = true)
        @Size(max = NAME_MAX_LENGTH) @Pattern(regexp = NAME_REGEX, message = NAME_MESSAGE)
        String maternalLastName,

        @Schema(example = "36", description = "Must match the age calculated from birthDate")
        @NotNull @Min(MIN_AGE) @Max(MAX_AGE)
        Integer age,

        @Schema(example = "MALE")
        @NotNull
        Sex sex,

        @Schema(type = "string", example = "15-05-1990", description = "Format " + DATE_PATTERN)
        @NotNull @Past @JsonFormat(pattern = DATE_PATTERN)
        LocalDate birthDate,

        @Schema(example = "Software Engineer")
        @NotBlank @Size(max = POSITION_MAX_LENGTH)
        String position,

        @Schema(example = "true", description = "Optional, true by default")
        Boolean active) {
}
