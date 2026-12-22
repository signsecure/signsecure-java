package com.signsecure.model;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Optional validation rules applied when a recipient fills a form field.
 *
 * @param min       minimum numeric value (for {@code number} fields)
 * @param max       maximum numeric value (for {@code number} fields)
 * @param pattern   regular expression the value must match
 * @param minLength minimum text length
 * @param maxLength maximum text length (also enforced by the PDF engine)
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record FieldValidationRules(
        Double min,
        Double max,
        String pattern,
        Integer minLength,
        Integer maxLength
) {
}
