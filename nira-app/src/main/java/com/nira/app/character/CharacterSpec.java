package com.nira.app.character;

/** NiRa-owned character identity and appearance presets. */
public final class CharacterSpec {
    public static final String ID = "nira-original";
    public static final String DISPLAY_NAME = "NiRa";
    public static final String VISUAL_AGE = "22–25";
    public static final String IDENTITY_NOTE = "Original adult virtual character; same face across all looks.";

    public enum Outfit {
        TRADITIONAL("Traditional", 0),
        CASUAL("Casual", 1),
        MODERN("Modern", 2),
        INTIMACY("Intimacy", 3);

        public final String label;
        public final int index;
        Outfit(String label, int index) { this.label = label; this.index = index; }
        public static Outfit fromIndex(int index) {
            Outfit[] all = values();
            return all[Math.max(0, Math.min(all.length - 1, index))];
        }
    }

    private CharacterSpec() { }
}
