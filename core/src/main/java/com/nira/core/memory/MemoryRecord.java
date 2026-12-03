package com.nira.core.memory;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/** Platform-independent memory record. Persistence and UI are implemented by adapters. */
public final class MemoryRecord {
    private final String id;
    private String content;
    private MemoryTier tier;
    private final String source;
    private final Instant createdAt;
    private Instant updatedAt;
    private double confidence;
    private int importance;
    private boolean validated;
    private final List<String> tags;

    public MemoryRecord(String id, String content, String source, double confidence, int importance) {
        this.id = requireText(id, "id");
        this.content = requireText(content, "content");
        this.source = source == null ? "" : source;
        if (Double.isNaN(confidence) || confidence < 0 || confidence > 1) throw new IllegalArgumentException("confidence must be 0..1");
        if (importance < 1 || importance > 5) throw new IllegalArgumentException("importance must be 1..5");
        this.confidence = confidence;
        this.importance = importance;
        this.tier = MemoryTier.TEMPORARY;
        this.validated = false;
        this.createdAt = Instant.now();
        this.updatedAt = createdAt;
        this.tags = new ArrayList<>();
    }

    public synchronized void edit(String newContent) {
        content = requireText(newContent, "content");
        updatedAt = Instant.now();
    }

    /** Promotion is guarded: permanent memory requires validation or explicit user instruction. */
    public synchronized void promoteToPermanent(boolean explicitlyRequestedByUser) {
        if (!validated && !explicitlyRequestedByUser) {
            throw new IllegalStateException("Permanent memory requires validation or explicit user request");
        }
        tier = MemoryTier.PERMANENT;
        updatedAt = Instant.now();
    }

    public synchronized void archive() {
        tier = MemoryTier.ARCHIVE;
        updatedAt = Instant.now();
    }

    public synchronized void markValidated() {
        validated = true;
        updatedAt = Instant.now();
    }

    public synchronized void addTag(String tag) {
        String value = requireText(tag, "tag");
        if (!tags.contains(value)) tags.add(value);
        updatedAt = Instant.now();
    }

    public String id() { return id; }
    public synchronized String content() { return content; }
    public synchronized MemoryTier tier() { return tier; }
    public String source() { return source; }
    public Instant createdAt() { return createdAt; }
    public synchronized Instant updatedAt() { return updatedAt; }
    public synchronized double confidence() { return confidence; }
    public synchronized int importance() { return importance; }
    public synchronized boolean validated() { return validated; }
    public synchronized List<String> tags() { return Collections.unmodifiableList(new ArrayList<>(tags)); }

    private static String requireText(String value, String field) {
        Objects.requireNonNull(value, field);
        if (value.trim().isEmpty()) throw new IllegalArgumentException(field + " must not be blank");
        return value.trim();
    }
}
