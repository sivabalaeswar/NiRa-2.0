package ai.nira.core.tools;

/**
 * NiRa's fail-closed approval rule.
 *
 * Only operations explicitly classified as read-only may run without a user prompt.
 * Unknown or future risk categories require approval by default.
 */
public final class NiRaToolPolicy {
    public enum Risk {
        READ_ONLY,
        LOW,
        MEDIUM,
        HIGH,
        UNKNOWN
    }

    public enum Decision {
        ALLOW_WITHOUT_APPROVAL,
        REQUIRE_USER_APPROVAL
    }

    private NiRaToolPolicy() { }

    public static Decision decide(Risk risk) {
        if (risk == null) return Decision.REQUIRE_USER_APPROVAL;
        return risk == Risk.READ_ONLY
                ? Decision.ALLOW_WITHOUT_APPROVAL
                : Decision.REQUIRE_USER_APPROVAL;
    }

    public static boolean mayExecute(Risk risk, boolean explicitlyApproved) {
        return decide(risk) == Decision.ALLOW_WITHOUT_APPROVAL || explicitlyApproved;
    }
}
