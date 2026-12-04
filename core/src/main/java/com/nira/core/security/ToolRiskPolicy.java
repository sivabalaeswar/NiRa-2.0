package com.nira.core.security;

import java.util.Objects;

/**
 * NiRa v2 default policy: read-only calls may proceed; every mutating call requires approval.
 * This policy intentionally has no autonomous/never-ask mode.
 */
public final class ToolRiskPolicy {
    public enum Decision { ALLOW, REQUIRE_APPROVAL, BLOCK }

    public Decision decide(RiskLevel risk, boolean capabilityAvailable, boolean explicitlyBlocked) {
        Objects.requireNonNull(risk, "risk");
        if (!capabilityAvailable || explicitlyBlocked) return Decision.BLOCK;
        return risk == RiskLevel.READ_ONLY ? Decision.ALLOW : Decision.REQUIRE_APPROVAL;
    }

    /** Approval is required before execution; denial, timeout or cancellation must prevent execution. */
    public boolean mayExecute(Decision decision, boolean userApproved) {
        return decision == Decision.ALLOW
                || (decision == Decision.REQUIRE_APPROVAL && userApproved);
    }
}
