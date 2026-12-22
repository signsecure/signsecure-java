package com.signsecure.model;

import com.fasterxml.jackson.annotation.JsonAlias;

/**
 * Credit balance ({@code GET /credits/balance}). The response shape varies by the API key's
 * context, so this is modeled as a single record with all context-specific fields nullable plus a
 * {@link #context()} discriminator.
 *
 * <ul>
 *   <li><b>Personal</b> ({@code context = "personal"}): {@code balance}, {@code totalUsed},
 *       {@code totalAdded} are set.</li>
 *   <li><b>Organization owner/admin</b> ({@code context = "organization"} with
 *       {@code walletBalance} set): {@code organizationId}, {@code balance},
 *       {@code walletBalance}, {@code totalUsed}, {@code totalAdded} are set.</li>
 *   <li><b>Workspace member</b> ({@code context = "workspace_member"}): returns the member's
 *       allocation, usage and remaining credits.</li>
 * </ul>
 *
 * @param context        personal, organization or workspace_member
 * @param balance        current spendable credit balance
 * @param totalUsed      lifetime credits consumed (personal / org owner)
 * @param totalAdded     lifetime credits added (personal / org owner)
 * @param organizationId the organization id (organization contexts only)
 * @param walletBalance  total org wallet credits (org owner/admin only)
 * @param allocatedCredits credits allocated to this member
 * @param usedAllocatedCredits credits consumed from this allocation
 * @param remainingCredits unused allocation
 */
public record CreditBalance(
        String context,
        Double balance,
        Double totalUsed,
        Double totalAdded,
        String organizationId,
        Double walletBalance,
        @JsonAlias("allocated") Double allocatedCredits,
        @JsonAlias("used") Double usedAllocatedCredits,
        Double remainingCredits
) {
    public CreditBalance(String context, Double balance, Double totalUsed, Double totalAdded,
                         String organizationId, Double walletBalance, Double allocated, Double used) {
        this(context, balance, totalUsed, totalAdded, organizationId, walletBalance, allocated, used, null);
    }

    public Double allocated() { return allocatedCredits; }
    public Double used() { return usedAllocatedCredits; }

    /** @return {@code true} if this is a personal balance ({@code context == "personal"}). */
    public boolean isPersonal() {
        return "personal".equals(context);
    }

    /** @return {@code true} for both workspace owners and members. */
    public boolean isOrganization() {
        return "organization".equals(context) || "workspace_member".equals(context);
    }

    /** @return {@code true} if this looks like an org owner/admin balance (has {@code walletBalance}). */
    public boolean isOrganizationOwner() {
        return isOrganization() && walletBalance != null;
    }

    /** @return {@code true} if this looks like an org member balance (has {@code allocated}). */
    public boolean isOrganizationMember() {
        return "workspace_member".equals(context) || ("organization".equals(context) && allocatedCredits != null);
    }
}
