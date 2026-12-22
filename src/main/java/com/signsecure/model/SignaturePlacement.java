package com.signsecure.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

import java.util.List;

/**
 * Defines where a recipient's signature appears on the PDF. A discriminated union on the
 * {@code type} field: either {@link TextPlacement} (search for a string in the PDF) or
 * {@link CoordinatePlacement} (exact page coordinates).
 *
 * <p>Text placement works with {@link SignatureMethod#ELECTRONIC},
 * {@link SignatureMethod#AADHAAR_OTP} and {@link SignatureMethod#ALL}.
 * Use coordinates for {@link SignatureMethod#DSC_USB}.</p>
 */
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.EXISTING_PROPERTY, property = "type", visible = true)
@JsonSubTypes({
        @JsonSubTypes.Type(value = SignaturePlacement.TextPlacement.class, name = "text"),
        @JsonSubTypes.Type(value = SignaturePlacement.CoordinatePlacement.class, name = "coordinates")
})
public sealed interface SignaturePlacement
        permits SignaturePlacement.TextPlacement, SignaturePlacement.CoordinatePlacement {

    /** @return the discriminator value ({@code "text"} or {@code "coordinates"}). */
    String type();

    /**
     * Search for text in the PDF and place the signature relative to it. Works with
     * {@link SignatureMethod#ELECTRONIC} and {@link SignatureMethod#AADHAAR_OTP}.
     *
     * @param type       always {@code "text"}
     * @param searchText the text string to search for inside the PDF (required)
     * @param pages      page numbers to search; {@code null}, empty, or {@code [0]} searches all pages
     * @param position   place the signature above or below the found text (default {@code below})
     * @param gap        gap in PDF points between the found text and the signature (default 0)
     * @param width      signature width in PDF points (default 200)
     * @param height     signature height in PDF points (default 50)
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    record TextPlacement(
            String type,
            String searchText,
            List<Integer> pages,
            TextPlacementPosition position,
            Double gap,
            Double width,
            Double height
    ) implements SignaturePlacement {

        /**
         * Convenience constructor that sets {@code type} to {@code "text"} and leaves optional
         * fields unset.
         *
         * @param searchText the text string to search for inside the PDF
         */
        public TextPlacement(String searchText) {
            this(searchText, null, null, null, null, null);
        }

        /**
         * Constructs a text placement with the given fields; {@code type} is fixed to {@code "text"}.
         *
         * @param searchText the text string to search for inside the PDF
         * @param pages      page numbers to search (nullable)
         * @param position   above/below the found text (nullable)
         * @param gap        gap in points (nullable)
         * @param width      signature width in points (nullable)
         * @param height     signature height in points (nullable)
         */
        public TextPlacement(String searchText, List<Integer> pages, TextPlacementPosition position,
                             Double gap, Double width, Double height) {
            this("text", searchText, pages, position, gap, width, height);
        }
    }

    /**
     * Place the signature at exact coordinates on specific pages. Works with all signature methods.
     *
     * @param type      always {@code "coordinates"}
     * @param positions the coordinate rectangles (required, non-empty)
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    record CoordinatePlacement(
            String type,
            List<Position> positions
    ) implements SignaturePlacement {

        /**
         * Convenience constructor that sets {@code type} to {@code "coordinates"}.
         *
         * @param positions the coordinate rectangles
         */
        public CoordinatePlacement(List<Position> positions) {
            this("coordinates", positions);
        }
    }
}
