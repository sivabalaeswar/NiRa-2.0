package ai.nira.core.conversation;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Small, testable single-turn conversation orchestrator owned by NiRa. */
public final class ConversationEngine {
    public ChatResult respond(String systemPrompt, List<ChatTurn> history, String userMessage,
                              ChatProvider provider, StreamListener listener,
                              CancellationSignal cancellation) throws ProviderException {
        Objects.requireNonNull(userMessage, "userMessage");
        Objects.requireNonNull(provider, "provider");
        Objects.requireNonNull(cancellation, "cancellation");
        if (userMessage.trim().isEmpty()) throw new IllegalArgumentException("User message cannot be blank");

        List<ChatTurn> turns = new ArrayList<>();
        if (systemPrompt != null && !systemPrompt.trim().isEmpty()) {
            turns.add(new ChatTurn(ChatTurn.Role.SYSTEM, systemPrompt));
        }
        if (history != null) {
            for (ChatTurn turn : history) {
                if (turn == null) throw new IllegalArgumentException("History cannot contain null turns");
                if (turn.getRole() != ChatTurn.Role.SYSTEM) turns.add(turn);
            }
        }
        turns.add(new ChatTurn(ChatTurn.Role.USER, userMessage));

        cancellation.throwIfCancelled();
        ChatResult result = provider.generate(new ChatRequest(turns),
                listener == null ? StreamListener.NONE : listener, cancellation);
        cancellation.throwIfCancelled();
        if (result == null) throw new ProviderException("Provider returned an empty result");
        return result;
    }
}
