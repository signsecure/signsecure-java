package com.signsecure.model;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Signing-workflow settings applied when creating an envelope or template.
 *
 * <p>All fields are optional. Use {@link #builder()} to construct instances fluently.</p>
 *
 * @param mode                  sequential vs. parallel signing (optional)
 * @param verificationMethod    identity verification method (optional)
 * @param message               a message shown to recipients (optional)
 * @param redirectUrl           URL to redirect signers/approvers to after completion (optional). The
 *                              server appends {@code envelopeId}, {@code signerEmail}, {@code role},
 *                              {@code status}, and {@code event} query params.
 * @param emailNotifications    email notification preference (defaults to {@code all} server-side)
 * @param whatsappNotifications WhatsApp notification preference (defaults to {@code none} server-side)
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record WorkflowConfig(
        WorkflowMode mode,
        VerificationMethod verificationMethod,
        String message,
        String redirectUrl,
        EmailNotificationPreference emailNotifications,
        WhatsappNotificationPreference whatsappNotifications
) {
    /** @return a new {@link Builder}. */
    public static Builder builder() {
        return new Builder();
    }

    /** Fluent builder for {@link WorkflowConfig}. */
    public static final class Builder {
        private WorkflowMode mode;
        private VerificationMethod verificationMethod;
        private String message;
        private String redirectUrl;
        private EmailNotificationPreference emailNotifications;
        private WhatsappNotificationPreference whatsappNotifications;

        private Builder() {
        }

        /** @param mode the workflow mode @return this builder */
        public Builder mode(WorkflowMode mode) { this.mode = mode; return this; }
        /** @param verificationMethod the verification method @return this builder */
        public Builder verificationMethod(VerificationMethod verificationMethod) { this.verificationMethod = verificationMethod; return this; }
        /** @param message the recipient-facing message @return this builder */
        public Builder message(String message) { this.message = message; return this; }
        /** @param redirectUrl the post-completion redirect URL @return this builder */
        public Builder redirectUrl(String redirectUrl) { this.redirectUrl = redirectUrl; return this; }
        /** @param emailNotifications the email notification preference @return this builder */
        public Builder emailNotifications(EmailNotificationPreference emailNotifications) { this.emailNotifications = emailNotifications; return this; }
        /** @param whatsappNotifications the WhatsApp notification preference @return this builder */
        public Builder whatsappNotifications(WhatsappNotificationPreference whatsappNotifications) { this.whatsappNotifications = whatsappNotifications; return this; }

        /** @return the constructed {@link WorkflowConfig} */
        public WorkflowConfig build() {
            return new WorkflowConfig(mode, verificationMethod, message, redirectUrl,
                    emailNotifications, whatsappNotifications);
        }
    }
}
