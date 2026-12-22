package com.signsecure.model;

import java.util.List;
import java.util.Map;

/** Public models for reusable workflows. */
public final class WorkflowModels {
    private WorkflowModels() {}

    public record Definition(
            String id, String organizationId, String name, String description, String status,
            String ownerId, String custodianUserId, Integer latestPublishedVersion,
            String createdAt, String updatedAt, List<Version> versions) {}

    public record Version(
            String id, String workflowDefinitionId, int version, String status,
            Map<String, Object> config, String createdById, String publishedById,
            String publishedAt, String createdAt, String updatedAt) {}

    public record Dispatch(boolean attempted, Boolean success, String error) {}

    public record Run(
            String envelopeId, String workflowDefinitionId, String workflowVersionId,
            String approvalStatus, Dispatch dispatch) {
        public Run(String envelopeId, String workflowDefinitionId, String workflowVersionId, String approvalStatus) {
            this(envelopeId, workflowDefinitionId, workflowVersionId, approvalStatus, null);
        }
    }

    public record ListResponse(List<Definition> items) {}
}
