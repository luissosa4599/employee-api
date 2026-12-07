package com.invex.employees.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.invex.employees.entity.Sex;
import io.swagger.v3.oas.annotations.media.Schema;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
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
import static com.invex.employees.constants.ValidationRules.NOT_BLANK_MESSAGE;
import static com.invex.employees.constants.ValidationRules.NOT_BLANK_REGEX;
import static com.invex.employees.constants.ValidationRules.POSITION_MAX_LENGTH;

/**
 * Partial update: every field is optional and only the fields sent are changed.
 * Required fields, when sent, cannot be blank. Optional names can be sent empty to remove them.
 */
@Schema(description = "Fields to change; the ones not sent keep their value")
public record EmployeeUpdateRequest(

        @Schema(example = "Juan")
        @Size(max = NAME_MAX_LENGTH)
        @Pattern(regexp = NAME_REGEX, message = NAME_MESSAGE)
        @Pattern(regexp = NOT_BLANK_REGEX, message = NOT_BLANK_MESSAGE)
        String firstName,

        @Schema(example = "Carlos")
        @Size(max = NAME_MAX_LENGTH) @Pattern(regexp = NAME_REGEX, message = NAME_MESSAGE)
        String middleName,

        @Schema(example = "Pérez")
        @Size(max = NAME_MAX_LENGTH)
        @Pattern(regexp = NAME_REGEX, message = NAME_MESSAGE)
        @Pattern(regexp = NOT_BLANK_REGEX, message = NOT_BLANK_MESSAGE)
        String paternalLastName,

        @Schema(example = "López")
        @Size(max = NAME_MAX_LENGTH) @Pattern(regexp = NAME_REGEX, message = NAME_MESSAGE)
        String maternalLastName,

        @Schema(example = "36")
        @Min(MIN_AGE) @Max(MAX_AGE)
        Integer age,

        @Schema(example = "FEMALE")
        Sex sex,

        @Schema(type = "string", example = "15-05-1990", description = "Format " + DATE_PATTERN)
        @Past @JsonFormat(pattern = DATE_PATTERN)
        LocalDate birthDate,

        @Schema(example = "Tech Lead")
        @Size(max = POSITION_MAX_LENGTH) @Pattern(regexp = NOT_BLANK_REGEX, message = NOT_BLANK_MESSAGE)
        String position,

        @Schema(example = "false")
        Boolean active) {
}
