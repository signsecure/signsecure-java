package com.signsecure.model;

/**
 * A recipient as returned by the API.
 *
 * @param id              the recipient id
 * @param name            the recipient's display name
 * @param email           the recipient's email (empty string for phone-only recipients)
 * @param phone           the recipient's E.164 phone, or {@code null} when none is set
 * @param role            the recipient role
 * @param order           the signing order
 * @param status          the recipient's completion status
 * @param signatureMethod the signature method the recipient must use
 */
public record Recipient(
        String id,
        String name,
        String email,
        String phone,
        RecipientRole role,
        Integer order,
        RecipientStatus status,
        SignatureMethod signatureMethod
) {
}
