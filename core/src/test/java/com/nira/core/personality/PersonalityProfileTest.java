package com.nira.core.personality;

import org.junit.Test;
import static org.junit.Assert.*;

public class PersonalityProfileTest {
    @Test public void defaultIdentityIsNiraAndSupportsThreeLanguages() {
        PersonalityProfile p = PersonalityProfile.niraDefault();
        assertEquals("NiRa", p.displayName());
        assertTrue(p.supportedLanguages().contains("Tamil"));
        assertTrue(p.supportedLanguages().contains("Tanglish"));
        assertTrue(p.supportedLanguages().contains("English"));
    }
}
