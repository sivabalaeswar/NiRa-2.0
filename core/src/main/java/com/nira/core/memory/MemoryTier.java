package com.nira.core.memory;

/** NiRa memory lifecycle. New candidates must start TEMPORARY. */
public enum MemoryTier {
    TEMPORARY,
    PERMANENT,
    ARCHIVE
}
