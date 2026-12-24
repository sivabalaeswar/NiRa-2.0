package ai.nira.core.conversation;

import java.util.Objects;

/** One provider-independent message in a NiRa conversation. */
public final class ChatTurn {
    public enum Role { SYSTEM, USER, ASSISTANT }

    private final Role role;
    private final String content;

    public ChatTurn(Role role, String content) {
        this.role = Objects.requireNonNull(role, "role");
        this.content = Objects.requireNonNull(content, "content");
    }

    public Role getRole() { return role; }
    public String getContent() { return content; }
}
