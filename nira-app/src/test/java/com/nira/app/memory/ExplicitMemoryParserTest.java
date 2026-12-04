package com.nira.app.memory;

import org.junit.Test;
import static org.junit.Assert.*;

public class ExplicitMemoryParserTest {
    @Test public void extractsFactOnlyAfterExplicitTanglishSaveRequest() {
        assertEquals("Naan Indian Railways la work panren",
                ExplicitMemoryParser.extract("Naan Indian Railways la work panren. Idhai remember pannikko."));
    }

    @Test public void doesNotSaveWithoutExplicitRequest() {
        assertNull(ExplicitMemoryParser.extract("Naan Indian Railways la work panren."));
    }

    @Test public void blocksApiKeyLikeContent() {
        assertNull(ExplicitMemoryParser.extract("My API key is abc123 remember this"));
    }
}
