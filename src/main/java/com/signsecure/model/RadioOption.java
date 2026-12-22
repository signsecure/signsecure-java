package com.signsecure.model;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * A single option in a {@link RadioGroupConfig}. Position fields apply only to
 * {@link RadioLayout#MANUAL} layout.
 *
 * @param value      the stored value when this option is selected (required)
 * @param label      the text rendered next to the radio button; defaults to {@code value} (optional)
 * @param pageNumber page for this option (MANUAL layout only)
 * @param x          horizontal position in PDF points (MANUAL layout only)
 * @param y          vertical position in PDF points (MANUAL layout only)
 * @param width      option width in PDF points (MANUAL layout only)
 * @param height     option height in PDF points (MANUAL layout only)
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record RadioOption(
        String value,
        String label,
        Integer pageNumber,
        Double x,
        Double y,
        Double width,
        Double height
) {
    /**
     * Creates a simple option with only a value.
     *
     * @param value the stored value
     */
    public RadioOption(String value) {
        this(value, null, null, null, null, null, null);
    }

    /**
     * Creates an option with a value and label.
     *
     * @param value the stored value
     * @param label the rendered label
     */
    public RadioOption(String value, String label) {
        this(value, label, null, null, null, null, null);
    }
}
