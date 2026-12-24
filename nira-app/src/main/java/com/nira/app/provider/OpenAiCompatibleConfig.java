package com.nira.app.provider;

import java.net.URI;

/** Runtime provider settings. API keys are held in memory and must never be persisted here. */
public final class OpenAiCompatibleConfig {
    private final String endpoint;
    private final String model;
    private final String apiKey;
    private final int timeoutMs;

    public OpenAiCompatibleConfig(String endpoint, String model, String apiKey, int timeoutMs) {
        this.endpoint = endpoint == null ? "" : endpoint.trim();
        this.model = model == null ? "" : model.trim();
        this.apiKey = apiKey == null ? "" : apiKey;
        this.timeoutMs = timeoutMs;
    }

    public String getEndpoint() { return endpoint; }
    public String getModel() { return model; }
    public String getApiKey() { return apiKey; }
    public int getTimeoutMs() { return timeoutMs; }

    public String validate() {
        if (endpoint.isEmpty()) return "Provider endpoint is required";
        if (model.isEmpty()) return "Model name is required";
        if (timeoutMs < 1000 || timeoutMs > 600000) return "Timeout must be between 1 and 600 seconds";
        try {
            URI uri = URI.create(endpoint);
            String scheme = uri.getScheme();
            String host = uri.getHost();
            if (host == null || !(("https".equalsIgnoreCase(scheme))
                    || ("http".equalsIgnoreCase(scheme) && isLoopback(host)))) {
                return "Use HTTPS; HTTP is allowed only for localhost providers";
            }
            if (uri.getUserInfo() != null || uri.getFragment() != null || uri.getQuery() != null) {
                return "Endpoint must not contain embedded credentials, query parameters or a fragment";
            }
        } catch (IllegalArgumentException e) {
            return "Provider endpoint is not a valid URL";
        }
        return null;
    }

    private static boolean isLoopback(String host) {
        String h = host.toLowerCase(java.util.Locale.ROOT);
        return h.equals("localhost") || h.equals("127.0.0.1");
    }
}
