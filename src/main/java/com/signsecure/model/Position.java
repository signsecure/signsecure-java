package com.signsecure.model;

/**
 * An exact coordinate rectangle on a specific PDF page, used by
 * {@link SignaturePlacement.CoordinatePlacement}.
 *
 * @param pageNumber 1-indexed page number (minimum 1)
 * @param x          horizontal offset in PDF points from the left edge
 * @param y          vertical offset in PDF points from the top edge
 * @param width      width in PDF points
 * @param height     height in PDF points
 */
public record Position(
        int pageNumber,
        double x,
        double y,
        double width,
        double height
) {
}
