package com.signsecure.model;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

/**
 * Configuration for a {@code radio} form field.
 *
 * <p>In {@link RadioLayout#AUTO} layout, options are laid out starting at the field's x/y using
 * {@code direction} and {@code spacing}. In {@link RadioLayout#MANUAL} layout, each option carries
 * its own page position.</p>
 *
 * @param options       the selectable options (required)
 * @param layout        the layout mode; {@code AUTO} by default server-side (optional)
 * @param direction     stacking direction for AUTO layout (optional)
 * @param spacing       origin-to-origin stride between options in PDF points (optional)
 * @param radioSize     diameter of the radio button in PDF points (optional)
 * @param labelFontSize font size for the option labels (optional)
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record RadioGroupConfig(
        List<RadioOption> options,
        RadioLayout layout,
        RadioDirection direction,
        Double spacing,
        Double radioSize,
        Double labelFontSize
) {
    /**
     * Creates a config with just options (AUTO layout defaults apply server-side).
     *
     * @param options the selectable options
     */
    public RadioGroupConfig(List<RadioOption> options) {
        this(options, null, null, null, null, null);
    }
}
