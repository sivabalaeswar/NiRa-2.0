package ai.nira.core.tools;

import org.junit.Test;
import static org.junit.Assert.*;

public class NiRaToolPolicyTest {
    @Test public void readOnlyOperationsDoNotRequireApproval() {
        assertEquals(NiRaToolPolicy.Decision.ALLOW_WITHOUT_APPROVAL,
                NiRaToolPolicy.decide(NiRaToolPolicy.Risk.READ_ONLY));
        assertTrue(NiRaToolPolicy.mayExecute(NiRaToolPolicy.Risk.READ_ONLY, false));
    }

    @Test public void everyMutatingRiskRequiresApproval() {
        NiRaToolPolicy.Risk[] risks = {
                NiRaToolPolicy.Risk.LOW,
                NiRaToolPolicy.Risk.MEDIUM,
                NiRaToolPolicy.Risk.HIGH,
                NiRaToolPolicy.Risk.UNKNOWN
        };
        for (NiRaToolPolicy.Risk risk : risks) {
            assertEquals(NiRaToolPolicy.Decision.REQUIRE_USER_APPROVAL,
                    NiRaToolPolicy.decide(risk));
            assertFalse(NiRaToolPolicy.mayExecute(risk, false));
            assertTrue(NiRaToolPolicy.mayExecute(risk, true));
        }
    }

    @Test public void nullRiskFailsClosed() {
        assertEquals(NiRaToolPolicy.Decision.REQUIRE_USER_APPROVAL,
                NiRaToolPolicy.decide(null));
        assertFalse(NiRaToolPolicy.mayExecute(null, false));
    }
}
