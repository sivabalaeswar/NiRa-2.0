package com.nira.app.provider;

import ai.nira.core.conversation.CancellationSignal;
import ai.nira.core.conversation.ChatProvider;
import ai.nira.core.conversation.ChatRequest;
import ai.nira.core.conversation.ChatResult;
import ai.nira.core.conversation.ChatTurn;
import ai.nira.core.conversation.ConversationCancelledException;
import ai.nira.core.conversation.ProviderException;
import ai.nira.core.conversation.StreamListener;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.SocketTimeoutException;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/**
 * Minimal non-streaming OpenAI-compatible adapter.
 * Streaming transport and tool calls are deliberately deferred until protocol tests exist.
 */
public final class OpenAiCompatibleProvider implements ChatProvider {
    private final OpenAiCompatibleConfig config;

    public OpenAiCompatibleProvider(OpenAiCompatibleConfig config) {
        if (config == null) throw new IllegalArgumentException("config is required");
        String invalid = config.validate();
        if (invalid != null) throw new IllegalArgumentException(invalid);
        this.config = config;
    }

    @Override
    public ChatResult generate(ChatRequest request, StreamListener listener,
                               CancellationSignal cancellation) throws ProviderException {
        if (request == null || cancellation == null) throw new IllegalArgumentException("request and cancellation are required");
        cancellation.throwIfCancelled();

        HttpURLConnection connection = null;
        final HttpURLConnection[] holder = new HttpURLConnection[1];
        Runnable disconnect = () -> {
            HttpURLConnection current = holder[0];
            if (current != null) current.disconnect();
        };
        cancellation.addCancelListener(disconnect);
        try {
            JSONObject body = new JSONObject();
            body.put("model", normalizeModelId(config.getModel()));
            body.put("stream", false);
            JSONArray messages = new JSONArray();
            for (ChatTurn turn : request.getTurns()) {
                JSONObject message = new JSONObject();
                message.put("role", turn.getRole().name().toLowerCase(java.util.Locale.ROOT));
                message.put("content", turn.getContent());
                messages.put(message);
            }
            body.put("messages", messages);

            connection = (HttpURLConnection) new URL(config.getEndpoint()).openConnection();
            holder[0] = connection;
            connection.setRequestMethod("POST");
            connection.setConnectTimeout(config.getTimeoutMs());
            connection.setReadTimeout(config.getTimeoutMs());
            connection.setUseCaches(false);
            connection.setInstanceFollowRedirects(false);
            connection.setDoOutput(true);
            connection.setRequestProperty("Content-Type", "application/json");
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("User-Agent", "NiRa-Android/0.1");
            if (!config.getApiKey().isEmpty()) {
                connection.setRequestProperty("Authorization", "Bearer " + config.getApiKey());
            }
            byte[] payload = body.toString().getBytes(StandardCharsets.UTF_8);
            connection.setFixedLengthStreamingMode(payload.length);
            try (OutputStream output = connection.getOutputStream()) {
                output.write(payload);
            }
            cancellation.throwIfCancelled();

            int status = connection.getResponseCode();
            if (status < 200 || status >= 300) {
                String providerDetail = readProviderError(connection);
                throw new ProviderException(safeHttpMessage(status, providerDetail));
            }
            String response = readAll(connection.getInputStream());
            cancellation.throwIfCancelled();
            JSONObject json = new JSONObject(response);
            JSONArray choices = json.optJSONArray("choices");
            if (choices == null || choices.length() == 0) {
                throw new ProviderException("Provider response did not contain a completion");
            }
            JSONObject first = choices.optJSONObject(0);
            JSONObject message = first == null ? null : first.optJSONObject("message");
            if (message == null) throw new ProviderException("Provider response was missing its message");
            Object rawContent = message.opt("content");
            if (!(rawContent instanceof String)) {
                throw new ProviderException("Provider returned an unsupported response content format");
            }
            String content = ((String) rawContent).trim();
            if (content.isEmpty()) throw new ProviderException("Provider returned an empty response");
            if (listener != null) listener.onTextDelta(content);
            return new ChatResult(content, "openai-compatible",
                    json.optString("model", config.getModel()));
        } catch (ConversationCancelledException e) {
            throw e;
        } catch (SocketTimeoutException e) {
            if (cancellation.isCancelled()) throw new ConversationCancelledException();
            throw new ProviderException("Provider request timed out");
        } catch (IOException e) {
            if (cancellation.isCancelled()) throw new ConversationCancelledException();
            throw new ProviderException("Network error while contacting the provider");
        } catch (JSONException e) {
            throw new ProviderException("Provider returned invalid JSON");
        } finally {
            cancellation.removeCancelListener(disconnect);
            if (connection != null) connection.disconnect();
        }
    }

    static String normalizeModelId(String model) {
        if (model == null) return "";
        String normalized = model.trim();
        while (normalized.startsWith("models/")) {
            normalized = normalized.substring("models/".length());
        }
        return normalized;
    }

    private static String safeHttpMessage(int status, String detail) {
        String prefix;
        if (status == 401 || status == 403) prefix = "Provider rejected the API key (HTTP " + status + ")";
        else if (status == 429) prefix = "Provider rate limit reached (HTTP 429)";
        else if (status >= 500) prefix = "Provider server error (HTTP " + status + ")";
        else prefix = "Provider rejected the request (HTTP " + status + ")";
        return detail == null || detail.isEmpty() ? prefix : prefix + ": " + detail;
    }

    private static String readProviderError(HttpURLConnection connection) {
        InputStream errorStream = connection.getErrorStream();
        if (errorStream == null) return "";
        try {
            String raw = readAll(errorStream);
            JSONObject json = new JSONObject(raw);
            JSONObject error = json.optJSONObject("error");
            String message = error == null ? json.optString("message", "") : error.optString("message", "");
            if (message.isEmpty() && error != null) message = error.optString("status", "");
            if (message.isEmpty()) return "";
            message = message.replaceAll("[\\r\\n\\t]+", " ").trim();
            return message.length() > 240 ? message.substring(0, 240) : message;
        } catch (Exception ignored) {
            return "";
        }
    }

    private static String readAll(InputStream input) throws IOException {
        if (input == null) throw new IOException("Missing response body");
        try (InputStream in = input; ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[8192];
            int count;
            while ((count = in.read(buffer)) != -1) {
                out.write(buffer, 0, count);
                if (out.size() > 4 * 1024 * 1024) throw new IOException("Response too large");
            }
            return out.toString(StandardCharsets.UTF_8.name());
        }
    }
}
