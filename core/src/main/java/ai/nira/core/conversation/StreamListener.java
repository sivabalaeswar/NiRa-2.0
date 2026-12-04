package ai.nira.core.conversation;

/** Receives incremental assistant text; implementations must not assume a UI thread. */
public interface StreamListener {
    void onTextDelta(String delta);

    StreamListener NONE = delta -> { };
}
