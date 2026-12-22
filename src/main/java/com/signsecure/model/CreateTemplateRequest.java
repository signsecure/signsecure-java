package com.signsecure.model;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;
import java.util.Map;

/**
 * Request body for creating a template ({@code POST /templates}).
 *
 * <p>Use API field maps with id, fieldKey, and assignee. Keep field-specific options
 * such as defaultValue and validationRules in their original camelCase form.</p>
 *
 * @param name        the template name (required)
 * @param fileName    name for the PDF file, e.g. {@code nda-template.pdf} (required)
 * @param description the template description (optional)
 * @param recipients  recipient placeholders (optional)
 * @param workflow    signing-workflow settings (optional)
 * @param formFields  template field definitions (optional)
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record CreateTemplateRequest(
        String name,
        String fileName,
        String description,
        List<RecipientInput> recipients,
        WorkflowConfig workflow,
        List<Map<String, Object>> formFields
) {
    /**
     * Starts building a request with the required name and file name.
     *
     * @param name     the template name
     * @param fileName name for the PDF file
     * @return a new {@link Builder}
     */
    public static Builder builder(String name, String fileName) {
        return new Builder(name, fileName);
    }

    /** Fluent builder for {@link CreateTemplateRequest}. */
    public static final class Builder {
        private final String name;
        private final String fileName;
        private String description;
        private List<RecipientInput> recipients;
        private WorkflowConfig workflow;
        private List<Map<String, Object>> formFields;

        private Builder(String name, String fileName) {
            this.name = name;
            this.fileName = fileName;
        }

        /** @param description the template description @return this builder */
        public Builder description(String description) { this.description = description; return this; }
        /** @param recipients the recipient placeholders @return this builder */
        public Builder recipients(List<RecipientInput> recipients) { this.recipients = recipients; return this; }
        /** @param workflow the workflow settings @return this builder */
        public Builder workflow(WorkflowConfig workflow) { this.workflow = workflow; return this; }
        /** @param formFields template field definitions @return this builder */
        public Builder formFields(List<Map<String, Object>> formFields) { this.formFields = formFields; return this; }

        /** @return the constructed {@link CreateTemplateRequest} */
        public CreateTemplateRequest build() {
            return new CreateTemplateRequest(name, fileName, description, recipients, workflow, formFields);
        }
    }
}
