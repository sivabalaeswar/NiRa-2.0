package com.nira.app.memory;

import java.util.Locale;

/** Extracts only facts that the user explicitly asks NiRa to remember. */
public final class ExplicitMemoryParser {
    private static final String[] SAVE_PHRASES = {
            "remember pannikko", "remember panniko", "nyabagam vechukko",
            "nyabagam vachukko", "nyabagam vechikko", "remember this",
            "please remember", "idha remember pannu", "idhai remember pannu",
            "idha nyabagam vechuko", "idhai nyabagam vechuko"
    };

    private ExplicitMemoryParser() {}

    public static String extract(String message) {
        if (message == null || message.trim().isEmpty()) return null;
        String lower = message.toLowerCase(Locale.ROOT);
        int marker = -1;
        int markerLength = 0;
        for (String phrase : SAVE_PHRASES) {
            int found = lower.indexOf(phrase);
            if (found >= 0 && (marker < 0 || found < marker)) {
                marker = found;
                markerLength = phrase.length();
            }
        }
        if (marker < 0) return null;
        String fact = message.substring(0, marker).trim();
        fact = fact.replaceAll("(?i)[\\s,;.!:-]*(idha|idhai|this|please)\\s*$", "").trim();
        fact = fact.replaceAll("[\\s,;.!:-]+$", "").trim();
        if (fact.length() < 3 || fact.length() > 500) return null;
        String normalized = fact.toLowerCase(Locale.ROOT);
        if (normalized.matches("(?s).*(password|passcode|otp|api\\s*key|secret|cvv|credit.?card|\u0baa\u0bbf\u0ba9\u0bcd).*")) {
            return null;
        }
        return fact;
    }
}
