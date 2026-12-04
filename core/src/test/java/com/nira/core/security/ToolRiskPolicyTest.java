package com.nira.core.security;

import org.junit.Test;
import static org.junit.Assert.*;

public class ToolRiskPolicyTest {
    private final ToolRiskPolicy policy = new ToolRiskPolicy();

    @Test public void readOnlyAllowedWhenCapabilityExists() {
        assertEquals(ToolRiskPolicy.Decision.ALLOW, policy.decide(RiskLevel.READ_ONLY, true, false));
    }
    @Test public void everyMutationRequiresApproval() {
        for (RiskLevel risk : new RiskLevel[]{RiskLevel.LOW, RiskLevel.MEDIUM, RiskLevel.HIGH}) {
            assertEquals(ToolRiskPolicy.Decision.REQUIRE_APPROVAL, policy.decide(risk, true, false));
        }
    }
    @Test public void unavailableOrBlockedCapabilityIsBlocked() {
        assertEquals(ToolRiskPolicy.Decision.BLOCK, policy.decide(RiskLevel.READ_ONLY, false, false));
        assertEquals(ToolRiskPolicy.Decision.BLOCK, policy.decide(RiskLevel.LOW, true, true));
    }
    @Test public void approvalMustBeExplicit() {
        assertFalse(policy.mayExecute(ToolRiskPolicy.Decision.REQUIRE_APPROVAL, false));
        assertTrue(policy.mayExecute(ToolRiskPolicy.Decision.REQUIRE_APPROVAL, true));
    }
}
