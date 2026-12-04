package ai.nira.core.conversation;

import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;

/** Cooperative cancellation signal shared by the UI, engine and provider adapter. */
public final class CancellationSignal {
    private final AtomicBoolean cancelled = new AtomicBoolean(false);
    private final CopyOnWriteArrayList<Runnable> listeners = new CopyOnWriteArrayList<>();

    public void cancel() {
        if (!cancelled.compareAndSet(false, true)) return;
        for (Runnable listener : listeners) {
            try { listener.run(); } catch (RuntimeException ignored) { }
        }
        listeners.clear();
    }

    public boolean isCancelled() { return cancelled.get(); }

    public void throwIfCancelled() {
        if (isCancelled()) throw new ConversationCancelledException();
    }

    /** Registers an interruption callback; it runs immediately if cancellation already happened. */
    public void addCancelListener(Runnable listener) {
        if (listener == null) throw new IllegalArgumentException("listener is required");
        if (cancelled.get()) {
            listener.run();
            return;
        }
        listeners.add(listener);
        if (cancelled.get() && listeners.remove(listener)) listener.run();
    }

    public void removeCancelListener(Runnable listener) {
        listeners.remove(listener);
    }
}
