package com.nira.core.security;

/** Risk classification assigned by trusted tool metadata, never by model output. */
public enum RiskLevel {
    READ_ONLY,
    LOW,
    MEDIUM,
    HIGH
}
