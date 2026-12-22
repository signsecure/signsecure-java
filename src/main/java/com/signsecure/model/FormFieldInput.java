package com.signsecure.model;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

/**
 * Request model for a single interactive form field ({@code POST /envelopes/{envelopeId}/fields}).
 *
 * <p>The seven positional fields ({@code type}, {@code fieldKey}, {@code pageNumber}, {@code x},
 * {@code y}, {@code width}, {@code height}) are required; the rest are optional and type-specific.
 * Use {@link #builder(FieldType, String, int, double, double, double, double)} to construct
 * instances fluently.</p>
 *
 * @param type                  the field type (required)
 * @param fieldKey              unique key for the field within the envelope (required)
 * @param pageNumber            1-indexed page number (required, minimum 1)
 * @param x                     horizontal offset in PDF points from the left edge (required)
 * @param y                     vertical offset in PDF points from the top edge (required)
 * @param width                 field width in PDF points (required)
 * @param height                field height in PDF points (required)
 * @param label                 field label; required for {@code checkbox} when {@code showLabel} is true
 * @param required              whether the field is required; defaults to {@code false} server-side
 * @param placeholder           placeholder text
 * @param recipientId           assigns the field to a recipient that exists on the envelope
 * @param defaultValue          pre-filled value (string, number, or boolean)
 * @param multiline             render text/textarea as multi-line
 * @param showLabel             render the checkbox label
 * @param options               choices for {@code dropdown} fields
 * @param radioGroup            configuration for {@code radio} fields
 * @param validation            validation rules
 * @param readOnly              whether the field is read-only; defaults to {@code false} server-side
 * @param fontFamily            text font family
 * @param fontWeight            text font weight
 * @param fontStyle             text font style
 * @param fontSize              text font size in points (6–72); auto-sized when omitted
 * @param textColor             text color as a hex string, e.g. {@code #1a1a1a}
 * @param checkboxSize          checkbox glyph size in PDF points
 * @param checkboxLabelFontSize checkbox label font size (8–24)
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record FormFieldInput(
        FieldType type,
        String fieldKey,
        int pageNumber,
        double x,
        double y,
        double width,
        double height,
        String label,
        Boolean required,
        String placeholder,
        String recipientId,
        Object defaultValue,
        Boolean multiline,
        Boolean showLabel,
        List<String> options,
        RadioGroupConfig radioGroup,
        FieldValidationRules validation,
        Boolean readOnly,
        FontFamily fontFamily,
        FontWeight fontWeight,
        FontStyle fontStyle,
        Double fontSize,
        String textColor,
        Double checkboxSize,
        Double checkboxLabelFontSize
) {
    /**
     * Starts building a form field with the seven required positional attributes.
     *
     * @param type       the field type
     * @param fieldKey   unique key within the envelope
     * @param pageNumber 1-indexed page number
     * @param x          horizontal offset in PDF points
     * @param y          vertical offset in PDF points
     * @param width      field width in PDF points
     * @param height     field height in PDF points
     * @return a new {@link Builder}
     */
    public static Builder builder(FieldType type, String fieldKey, int pageNumber,
                                  double x, double y, double width, double height) {
        return new Builder(type, fieldKey, pageNumber, x, y, width, height);
    }

    /** Fluent builder for {@link FormFieldInput}. */
    public static final class Builder {
        private final FieldType type;
        private final String fieldKey;
        private final int pageNumber;
        private final double x;
        private final double y;
        private final double width;
        private final double height;
        private String label;
        private Boolean required;
        private String placeholder;
        private String recipientId;
        private Object defaultValue;
        private Boolean multiline;
        private Boolean showLabel;
        private List<String> options;
        private RadioGroupConfig radioGroup;
        private FieldValidationRules validation;
        private Boolean readOnly;
        private FontFamily fontFamily;
        private FontWeight fontWeight;
        private FontStyle fontStyle;
        private Double fontSize;
        private String textColor;
        private Double checkboxSize;
        private Double checkboxLabelFontSize;

        private Builder(FieldType type, String fieldKey, int pageNumber,
                        double x, double y, double width, double height) {
            this.type = type;
            this.fieldKey = fieldKey;
            this.pageNumber = pageNumber;
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
        }

        /** @param label the field label @return this builder */
        public Builder label(String label) { this.label = label; return this; }
        /** @param required whether the field is required @return this builder */
        public Builder required(Boolean required) { this.required = required; return this; }
        /** @param placeholder placeholder text @return this builder */
        public Builder placeholder(String placeholder) { this.placeholder = placeholder; return this; }
        /** @param recipientId the assigned recipient id @return this builder */
        public Builder recipientId(String recipientId) { this.recipientId = recipientId; return this; }
        /** @param defaultValue pre-filled value (string, number, or boolean) @return this builder */
        public Builder defaultValue(Object defaultValue) { this.defaultValue = defaultValue; return this; }
        /** @param multiline multi-line text @return this builder */
        public Builder multiline(Boolean multiline) { this.multiline = multiline; return this; }
        /** @param showLabel render the checkbox label @return this builder */
        public Builder showLabel(Boolean showLabel) { this.showLabel = showLabel; return this; }
        /** @param options dropdown choices @return this builder */
        public Builder options(List<String> options) { this.options = options; return this; }
        /** @param radioGroup radio configuration @return this builder */
        public Builder radioGroup(RadioGroupConfig radioGroup) { this.radioGroup = radioGroup; return this; }
        /** @param validation validation rules @return this builder */
        public Builder validation(FieldValidationRules validation) { this.validation = validation; return this; }
        /** @param readOnly whether the field is read-only @return this builder */
        public Builder readOnly(Boolean readOnly) { this.readOnly = readOnly; return this; }
        /** @param fontFamily text font family @return this builder */
        public Builder fontFamily(FontFamily fontFamily) { this.fontFamily = fontFamily; return this; }
        /** @param fontWeight text font weight @return this builder */
        public Builder fontWeight(FontWeight fontWeight) { this.fontWeight = fontWeight; return this; }
        /** @param fontStyle text font style @return this builder */
        public Builder fontStyle(FontStyle fontStyle) { this.fontStyle = fontStyle; return this; }
        /** @param fontSize text font size (6–72) @return this builder */
        public Builder fontSize(Double fontSize) { this.fontSize = fontSize; return this; }
        /** @param textColor hex text color @return this builder */
        public Builder textColor(String textColor) { this.textColor = textColor; return this; }
        /** @param checkboxSize checkbox glyph size @return this builder */
        public Builder checkboxSize(Double checkboxSize) { this.checkboxSize = checkboxSize; return this; }
        /** @param checkboxLabelFontSize checkbox label font size (8–24) @return this builder */
        public Builder checkboxLabelFontSize(Double checkboxLabelFontSize) { this.checkboxLabelFontSize = checkboxLabelFontSize; return this; }

        /** @return the constructed {@link FormFieldInput} */
        public FormFieldInput build() {
            return new FormFieldInput(type, fieldKey, pageNumber, x, y, width, height,
                    label, required, placeholder, recipientId, defaultValue, multiline, showLabel,
                    options, radioGroup, validation, readOnly, fontFamily, fontWeight, fontStyle,
                    fontSize, textColor, checkboxSize, checkboxLabelFontSize);
        }
    }
}
