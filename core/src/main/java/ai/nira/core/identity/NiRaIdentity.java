package ai.nira.core.identity;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** Immutable product identity, independent of UI labels, avatars and model providers. */
public final class NiRaIdentity {
    private final String id;
    private final String displayName;
    private final List<String> languages;

    public NiRaIdentity(String id, String displayName, List<String> languages) {
        if (id == null || id.trim().isEmpty()) throw new IllegalArgumentException("id is required");
        if (displayName == null || displayName.trim().isEmpty()) {
            throw new IllegalArgumentException("displayName is required");
        }
        if (languages == null || languages.isEmpty()) {
            throw new IllegalArgumentException("at least one language is required");
        }
        this.id = id;
        this.displayName = displayName;
        this.languages = Collections.unmodifiableList(new ArrayList<>(languages));
    }

    public static NiRaIdentity defaultProfile() {
        return new NiRaIdentity("nira", "NiRa",
                Arrays.asList("ta", "ta-Latn", "en"));
    }

    public String getId() { return id; }
    public String getDisplayName() { return displayName; }
    public List<String> getLanguages() { return languages; }
}
