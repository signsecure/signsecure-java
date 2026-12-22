package com.signsecure.model;

import java.util.List;

/**
 * A form field as returned by the API. Same shape as {@link FormFieldInput} plus the server-assigned
 * {@link #id()}.
 *
 * @param id                    the field id
 * @param type                  the field type
 * @param fieldKey              unique key for the field within the envelope
 * @param pageNumber            1-indexed page number
 * @param x                     horizontal offset in PDF points from the left edge
 * @param y                     vertical offset in PDF points from the top edge
 * @param width                 field width in PDF points
 * @param height                field height in PDF points
 * @param label                 field label
 * @param required              whether the field is required
 * @param readOnly              whether the field is read-only
 * @param recipientId           the assigned recipient id
 * @param defaultValue          pre-filled value (string, number, or boolean)
 * @param placeholder           placeholder text
 * @param options               choices for {@code dropdown} fields
 * @param validation            validation rules
 * @param multiline             whether text/textarea renders multi-line
 * @param showLabel             whether the checkbox label is rendered
 * @param fontFamily            text font family
 * @param fontWeight            text font weight
 * @param fontStyle             text font style
 * @param fontSize              text font size in points
 * @param textColor             text color as a hex string
 * @param checkboxSize          checkbox glyph size in PDF points
 * @param checkboxLabelFontSize checkbox label font size
 * @param radioGroup            configuration for {@code radio} fields
 */
public record FormField(
        String id,
        FieldType type,
        String fieldKey,
        Integer pageNumber,
        Double x,
        Double y,
        Double width,
        Double height,
        String label,
        Boolean required,
        Boolean readOnly,
        String recipientId,
        Object defaultValue,
        String placeholder,
        List<String> options,
        FieldValidationRules validation,
        Boolean multiline,
        Boolean showLabel,
        FontFamily fontFamily,
        FontWeight fontWeight,
        FontStyle fontStyle,
        Double fontSize,
        String textColor,
        Double checkboxSize,
        Double checkboxLabelFontSize,
        RadioGroupConfig radioGroup
) {
}
