package ai.nira.core.conversation;

import java.util.Objects;

/** Normalized response returned by any NiRa model provider. */
public final class ChatResult {
    private final String content;
    private final String provider;
    private final String model;

    public ChatResult(String content, String provider, String model) {
        this.content = Objects.requireNonNull(content, "content");
        this.provider = provider == null ? "" : provider;
        this.model = model == null ? "" : model;
    }

    public String getContent() { return content; }
    public String getProvider() { return provider; }
    public String getModel() { return model; }
}
