package com.nira.core.memory;

import org.junit.Test;
import static org.junit.Assert.*;

public class MemoryRecordTest {
    @Test public void newMemoryStartsTemporary() {
        MemoryRecord record = new MemoryRecord("m1", "Tamil preference", "conversation", 0.9, 3);
        assertEquals(MemoryTier.TEMPORARY, record.tier());
        assertFalse(record.validated());
    }
    @Test(expected = IllegalStateException.class)
    public void permanentPromotionNeedsValidationOrExplicitRequest() {
        new MemoryRecord("m1", "fact", "conversation", 0.8, 3).promoteToPermanent(false);
    }
    @Test public void explicitRequestCanPromote() {
        MemoryRecord record = new MemoryRecord("m1", "fact", "user request", 1.0, 4);
        record.promoteToPermanent(true);
        assertEquals(MemoryTier.PERMANENT, record.tier());
    }
    @Test public void validatedMemoryCanPromote() {
        MemoryRecord record = new MemoryRecord("m1", "fact", "conversation", 0.8, 3);
        record.markValidated();
        record.promoteToPermanent(false);
        assertEquals(MemoryTier.PERMANENT, record.tier());
    }
}
