package ai.nira.core.conversation;

/** Raised when a conversation is cancelled before or during provider work. */
public final class ConversationCancelledException extends RuntimeException {
    public ConversationCancelledException() {
        super("Conversation cancelled");
    }
}
