package com.signsecure.model;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

/**
 * Request body for creating an envelope ({@code POST /envelopes}).
 *
 * <p>Use {@link #builder(String)} to construct instances fluently.</p>
 *
 * @param fileName   name for the PDF file, e.g. {@code contract.pdf} (required)
 * @param title      envelope title; defaults to {@code fileName} server-side if omitted (optional)
 * @param recipients recipients to attach at creation time (optional)
 * @param workflow   signing-workflow settings (optional)
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record CreateEnvelopeRequest(
        String fileName,
        String title,
        List<RecipientInput> recipients,
        WorkflowConfig workflow
) {
    /**
     * Starts building a request with the required file name.
     *
     * @param fileName name for the PDF file
     * @return a new {@link Builder}
     */
    public static Builder builder(String fileName) {
        return new Builder(fileName);
    }

    /** Fluent builder for {@link CreateEnvelopeRequest}. */
    public static final class Builder {
        private final String fileName;
        private String title;
        private List<RecipientInput> recipients;
        private WorkflowConfig workflow;

        private Builder(String fileName) {
            this.fileName = fileName;
        }

        /** @param title the envelope title @return this builder */
        public Builder title(String title) { this.title = title; return this; }
        /** @param recipients the recipients to attach @return this builder */
        public Builder recipients(List<RecipientInput> recipients) { this.recipients = recipients; return this; }
        /** @param workflow the workflow settings @return this builder */
        public Builder workflow(WorkflowConfig workflow) { this.workflow = workflow; return this; }

        /** @return the constructed {@link CreateEnvelopeRequest} */
        public CreateEnvelopeRequest build() {
            return new CreateEnvelopeRequest(fileName, title, recipients, workflow);
        }
    }
}
