package ai.nira.core.conversation;

/** Safe provider failure boundary; callers should not expose secret-bearing raw responses. */
public class ProviderException extends Exception {
    public ProviderException(String message) { super(message); }
    public ProviderException(String message, Throwable cause) { super(message, cause); }
}
