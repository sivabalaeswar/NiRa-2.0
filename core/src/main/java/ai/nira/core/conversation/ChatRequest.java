package ai.nira.core.conversation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Immutable conversation input passed to a model provider. */
public final class ChatRequest {
    private final List<ChatTurn> turns;

    public ChatRequest(List<ChatTurn> turns) {
        if (turns == null || turns.isEmpty()) {
            throw new IllegalArgumentException("At least one conversation turn is required");
        }
        List<ChatTurn> copy = new ArrayList<>(turns);
        for (ChatTurn turn : copy) {
            if (turn == null) throw new IllegalArgumentException("Conversation turns cannot contain null");
        }
        this.turns = Collections.unmodifiableList(copy);
    }

    public List<ChatTurn> getTurns() { return turns; }
}
