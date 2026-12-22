package com.signsecure.model;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * A recipient to add to an envelope or template. A recipient needs a {@code name} plus at least one
 * way to reach them — an {@code email}, a {@code phone} (E.164, used for WhatsApp), or both.
 *
 * <p>Use {@link #builder(String)} to construct instances fluently.</p>
 *
 * @param name               the recipient's display name (required)
 * @param email              the recipient's email (optional when a phone is provided)
 * @param phone              E.164 phone, e.g. {@code +14155552671} (optional when an email is provided)
 * @param order              the signing order (optional)
 * @param role               the recipient role (optional)
 * @param signatureMethod    the signature method the recipient must use (optional)
 * @param verificationMethod the identity verification method (optional)
 * @param signaturePlacement where the signature appears on the PDF (optional)
 * @param id                 an optional template-recipient placeholder id (template context only)
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record RecipientInput(
        String name,
        String email,
        String phone,
        Integer order,
        RecipientRole role,
        SignatureMethod signatureMethod,
        VerificationMethod verificationMethod,
        SignaturePlacement signaturePlacement,
        String id
) {
    /**
     * Starts building a recipient with the required name.
     *
     * @param name the recipient's display name
     * @return a new {@link Builder}
     */
    public static Builder builder(String name) {
        return new Builder(name);
    }

    /** Fluent builder for {@link RecipientInput}. */
    public static final class Builder {
        private final String name;
        private String email;
        private String phone;
        private Integer order;
        private RecipientRole role;
        private SignatureMethod signatureMethod;
        private VerificationMethod verificationMethod;
        private SignaturePlacement signaturePlacement;
        private String id;

        private Builder(String name) {
            this.name = name;
        }

        /** @param email the recipient's email @return this builder */
        public Builder email(String email) { this.email = email; return this; }
        /** @param phone E.164 phone @return this builder */
        public Builder phone(String phone) { this.phone = phone; return this; }
        /** @param order the signing order @return this builder */
        public Builder order(Integer order) { this.order = order; return this; }
        /** @param role the recipient role @return this builder */
        public Builder role(RecipientRole role) { this.role = role; return this; }
        /** @param signatureMethod the signature method @return this builder */
        public Builder signatureMethod(SignatureMethod signatureMethod) { this.signatureMethod = signatureMethod; return this; }
        /** @param verificationMethod the verification method @return this builder */
        public Builder verificationMethod(VerificationMethod verificationMethod) { this.verificationMethod = verificationMethod; return this; }
        /** @param signaturePlacement the signature placement @return this builder */
        public Builder signaturePlacement(SignaturePlacement signaturePlacement) { this.signaturePlacement = signaturePlacement; return this; }
        /** @param id a template-recipient placeholder id (template context only) @return this builder */
        public Builder id(String id) { this.id = id; return this; }

        /** @return the constructed {@link RecipientInput} */
        public RecipientInput build() {
            return new RecipientInput(name, email, phone, order, role,
                    signatureMethod, verificationMethod, signaturePlacement, id);
        }
    }
}
