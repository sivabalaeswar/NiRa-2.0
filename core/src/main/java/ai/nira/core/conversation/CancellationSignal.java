package ai.nira.core.conversation;

import java.util.concurrent.atomic.AtomicBoolean;

/** Cooperative cancellation signal shared by the UI, engine and provider adapter. */
public final class CancellationSignal {
    private final AtomicBoolean cancelled = new AtomicBoolean(false);

    public void cancel() { cancelled.set(true); }
    public boolean isCancelled() { return cancelled.get(); }
    public void throwIfCancelled() {
        if (isCancelled()) throw new ConversationCancelledException();
    }
}
