package ai.nira.core.identity;

import org.junit.Test;
import static org.junit.Assert.*;

public class NiRaIdentityTest {
    @Test public void defaultProfileUsesNiRaIdentityAndLanguages() {
        NiRaIdentity identity = NiRaIdentity.defaultProfile();
        assertEquals("nira", identity.getId());
        assertEquals("NiRa", identity.getDisplayName());
        assertEquals(3, identity.getLanguages().size());
        assertTrue(identity.getLanguages().contains("ta"));
        assertTrue(identity.getLanguages().contains("ta-Latn"));
        assertTrue(identity.getLanguages().contains("en"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsBlankIdentity() {
        new NiRaIdentity(" ", "NiRa", java.util.Collections.singletonList("en"));
    }

    @Test public void constructorDefensivelyCopiesLanguages() {
        java.util.List<String> source = new java.util.ArrayList<>();
        source.add("ta");
        NiRaIdentity identity = new NiRaIdentity("nira", "NiRa", source);
        source.add("fr");
        assertEquals(1, identity.getLanguages().size());
    }

    @Test(expected = UnsupportedOperationException.class)
    public void languagesCannotBeMutatedThroughGetter() {
        NiRaIdentity.defaultProfile().getLanguages().add("fr");
    }
}
