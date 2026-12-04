package com.nira.app.provider;

import org.junit.Test;
import static org.junit.Assert.*;

public class OpenAiCompatibleConfigTest {
    @Test public void stripsGeminiModelsPrefixAtWireBoundary() {
        assertEquals("gemini-3.5-flash",
                OpenAiCompatibleProvider.normalizeModelId("models/gemini-3.5-flash"));
    }

    @Test public void leavesPlainModelIdUnchanged() {
        assertEquals("gemini-3.5-flash",
                OpenAiCompatibleProvider.normalizeModelId("gemini-3.5-flash"));
    }

    @Test public void acceptsHttpsProviderEndpoint() {
        OpenAiCompatibleConfig config = new OpenAiCompatibleConfig(
                "https://api.example.com/v1/chat/completions", "model-x", "secret", 120000);
        assertNull(config.validate());
    }

    @Test public void acceptsLoopbackHttpForLocalModel() {
        OpenAiCompatibleConfig config = new OpenAiCompatibleConfig(
                "http://127.0.0.1:1234/v1/chat/completions", "local-model", "", 30000);
        assertNull(config.validate());
    }

    @Test public void rejectsPublicHttpEndpoint() {
        OpenAiCompatibleConfig config = new OpenAiCompatibleConfig(
                "http://api.example.com/v1/chat/completions", "model-x", "", 30000);
        assertNotNull(config.validate());
    }

    @Test public void rejectsEmbeddedCredentials() {
        OpenAiCompatibleConfig config = new OpenAiCompatibleConfig(
                "https://user:pass@example.com/v1/chat/completions", "model-x", "", 30000);
        assertNotNull(config.validate());
    }

    @Test public void rejectsQueryParametersInEndpoint() {
        OpenAiCompatibleConfig config = new OpenAiCompatibleConfig(
                "https://api.example.com/v1/chat/completions?key=secret", "model-x", "", 30000);
        assertNotNull(config.validate());
    }

    @Test public void rejectsInvalidTimeout() {
        OpenAiCompatibleConfig config = new OpenAiCompatibleConfig(
                "https://api.example.com/v1/chat/completions", "model-x", "", 500);
        assertNotNull(config.validate());
    }
}
