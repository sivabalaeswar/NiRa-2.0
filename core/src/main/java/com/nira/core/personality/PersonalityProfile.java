package com.nira.core.personality;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/** NiRa identity is independent of avatar, Android UI and model provider. */
public final class PersonalityProfile {
    private final String id;
    private final String displayName;
    private final String identityPrompt;
    private final List<String> supportedLanguages;

    public PersonalityProfile(String id, String displayName, String identityPrompt, List<String> supportedLanguages) {
        this.id = require(id, "id");
        this.displayName = require(displayName, "displayName");
        this.identityPrompt = require(identityPrompt, "identityPrompt");
        this.supportedLanguages = Collections.unmodifiableList(
                supportedLanguages == null ? Arrays.asList("Tamil", "Tanglish", "English") : supportedLanguages);
    }

    public static PersonalityProfile niraDefault() {
        return new PersonalityProfile("nira", "NiRa",
                "You are NiRa, the user's private, user-controlled AI companion. Be truthful, warm and useful. "
                        + "Support Tamil, Tanglish and English. Never claim an action succeeded without verified evidence. "
                        + "Respect user privacy and tool approval boundaries.",
                Arrays.asList("Tamil", "Tanglish", "English"));
    }

    public String id() { return id; }
    public String displayName() { return displayName; }
    public String identityPrompt() { return identityPrompt; }
    public List<String> supportedLanguages() { return supportedLanguages; }

    private static String require(String value, String field) {
        Objects.requireNonNull(value, field);
        if (value.trim().isEmpty()) throw new IllegalArgumentException(field + " must not be blank");
        return value.trim();
    }
}
